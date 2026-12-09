package sg.scamdrill.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import sg.scamdrill.BuildConfig
import sg.scamdrill.ai.LlmClient
import sg.scamdrill.ai.Prompts
import sg.scamdrill.data.Debrief
import sg.scamdrill.data.GameLanguage
import sg.scamdrill.data.Languages
import sg.scamdrill.data.Mode
import sg.scamdrill.data.Msg
import sg.scamdrill.data.Role
import sg.scamdrill.data.Scenario
import sg.scamdrill.data.Scenarios
import sg.scamdrill.voice.VoiceEngine

const val MAX_REPLIES = 12
const val MAX_SECONDS = 180

enum class Screen { HOME, CALL, CHAT, DEBRIEF }

enum class Status { CONNECTING, THINKING, SPEAKING, LISTENING, YOUR_TURN, ERROR }

data class GameState(
    val screen: Screen = Screen.HOME,
    val languageId: String = "en",
    val scenarioId: String = "bank",
    val mode: Mode = Mode.CALL,
    val messages: List<Msg> = emptyList(),
    val replies: Int = 0,
    val elapsedSec: Int = 0,
    val status: Status = Status.CONNECTING,
    val partialSpeech: String = "",
    val muted: Boolean = false,
    val showTranscript: Boolean = false,
    /** Scammer lines are spoken aloud (call mode with an installed voice). */
    val voiceOut: Boolean = false,
    /** The user can answer by voice (call mode, mic permission and a recogniser for this language). */
    val voiceIn: Boolean = false,
    val error: String? = null,
    val debrief: Debrief? = null,
    val debriefLoading: Boolean = false,
    val debriefError: String? = null,
) {
    val language: GameLanguage get() = Languages.byId(languageId)
    val scenario: Scenario get() = Scenarios.byId(scenarioId)
    val persona: String get() = scenario.personas(language.ui)
    val inSession: Boolean get() = screen == Screen.CALL || screen == Screen.CHAT
}

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val llm = LlmClient(BuildConfig.LLM_BASE_URL, BuildConfig.LLM_API_KEY, BuildConfig.LLM_MODEL)
    val aiConfigured: Boolean = llm.isConfigured

    private val voice = VoiceEngine(app)
    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val s get() = _state.value
    private fun set(f: (GameState) -> GameState) = _state.update(f)

    /** Bumped on every start/end so late callbacks from an old session are ignored. */
    private var session = 0
    private var timerJob: Job? = null
    private var turnJob: Job? = null
    private var endAfterSpeaking = false

    init {
        voice.onSpeakDone = { onSpeakDone() }
        voice.onPartial = { text ->
            if (s.status == Status.LISTENING) set { it.copy(partialSpeech = text) }
        }
        voice.onFinalResult = { text ->
            if (s.status == Status.LISTENING) sendReply(text)
        }
        voice.onListenEnded = {
            if (s.status == Status.LISTENING) set { it.copy(status = Status.YOUR_TURN, partialSpeech = "") }
        }
    }

    // ---- Setup screen ----

    fun selectLanguage(id: String) = set {
        val lang = Languages.byId(id)
        it.copy(languageId = lang.id, mode = Scenarios.pickMode(it.scenario, lang, it.mode))
    }

    fun selectScenario(id: String) = set {
        val scn = Scenarios.byId(id)
        it.copy(scenarioId = scn.id, mode = Scenarios.pickMode(scn, it.language, it.mode))
    }

    fun selectMode(mode: Mode) = set {
        if (mode in Scenarios.allowedModes(it.scenario, it.language)) it.copy(mode = mode) else it
    }

    // ---- Session ----

    fun start(micGranted: Boolean) {
        stopEverything()
        session++
        val sid = session
        val lang = s.language
        val mode = s.mode
        set {
            it.copy(
                screen = if (mode == Mode.CALL) Screen.CALL else Screen.CHAT,
                messages = emptyList(), replies = 0, elapsedSec = 0,
                status = Status.CONNECTING, partialSpeech = "", muted = false,
                showTranscript = false, voiceOut = false, voiceIn = false, error = null,
                debrief = null, debriefLoading = false, debriefError = null,
            )
        }

        if (mode == Mode.CALL) {
            voice.whenTtsReady { ttsOk ->
                if (sid != session) return@whenTtsReady
                val out = ttsOk && voice.selectVoice(lang.tts, lang.ttsNeedsCountry)
                val inp = micGranted && lang.stt != null && voice.recognitionAvailable
                // Without a voice the transcript is the only way to read the scammer, so show it.
                set { it.copy(voiceOut = out, voiceIn = inp, showTranscript = !out) }
                startTimer(sid)
                requestScammerTurn(sid)
            }
        } else {
            startTimer(sid)
            requestScammerTurn(sid)
        }
    }

    private fun startTimer(sid: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (sid == session) {
                delay(1000)
                if (sid != session) break
                set { it.copy(elapsedSec = it.elapsedSec + 1) }
                if (s.elapsedSec >= MAX_SECONDS) {
                    endSession()
                    break
                }
            }
        }
    }

    private fun requestScammerTurn(sid: Int) {
        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            if (s.messages.isNotEmpty()) set { it.copy(status = Status.THINKING, error = null) }
            else set { it.copy(error = null) }
            try {
                val st = s
                val raw = llm.complete(
                    Prompts.scammerConversation(st.scenario, st.language, st.mode, st.persona, st.messages),
                    temperature = 0.9,
                )
                if (sid != session) return@launch
                val ended = raw.contains(Prompts.END_TOKEN)
                val (text, roman) = Prompts.parseScammerReply(raw, s.language)
                if (text.isNotBlank()) set { it.copy(messages = it.messages + Msg(Role.SCAMMER, text, roman)) }

                if (s.screen == Screen.CALL && s.voiceOut && text.isNotBlank()) {
                    endAfterSpeaking = ended
                    set { it.copy(status = Status.SPEAKING) }
                    voice.speak(text)
                } else {
                    set { it.copy(status = Status.YOUR_TURN) }
                    if (ended) {
                        delay(2500) // give the user time to read the final message
                        if (sid == session) endSession()
                    } else {
                        maybeListen()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (sid == session) {
                    set { it.copy(status = Status.ERROR, error = e.message ?: e.javaClass.simpleName) }
                }
            }
        }
    }

    fun retryTurn() {
        if (s.inSession && s.status == Status.ERROR) requestScammerTurn(session)
    }

    private fun onSpeakDone() {
        if (s.status != Status.SPEAKING) return
        if (endAfterSpeaking) {
            endSession()
            return
        }
        set { it.copy(status = Status.YOUR_TURN) }
        maybeListen()
    }

    private fun maybeListen() {
        if (s.screen == Screen.CALL && s.voiceIn && !s.muted) listen()
    }

    private fun listen() {
        val tag = s.language.stt ?: return
        set { it.copy(status = Status.LISTENING, partialSpeech = "") }
        voice.startListening(tag)
    }

    /** Mic button: interrupt the scammer or start listening again after silence. */
    fun tapToTalk() {
        if (s.screen != Screen.CALL || !s.voiceIn) return
        if (s.status != Status.SPEAKING && s.status != Status.YOUR_TURN) return
        if (endAfterSpeaking) {
            endSession()
            return
        }
        voice.stopSpeaking()
        set { it.copy(muted = false) }
        listen()
    }

    fun toggleMute() {
        val muted = !s.muted
        set { it.copy(muted = muted) }
        if (muted && s.status == Status.LISTENING) {
            voice.stopListening()
            set { it.copy(status = Status.YOUR_TURN, partialSpeech = "") }
        } else if (!muted && s.status == Status.YOUR_TURN) {
            maybeListen()
        }
    }

    fun toggleTranscript() = set { it.copy(showTranscript = !it.showTranscript) }

    fun sendReply(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || !s.inSession) return
        if (s.status == Status.CONNECTING || s.status == Status.THINKING) return
        if (Languages.isStopWord(text, s.language) || endAfterSpeaking) {
            endSession()
            return
        }
        voice.stopSpeaking()
        voice.stopListening()
        set {
            it.copy(
                messages = it.messages + Msg(Role.USER, text),
                replies = it.replies + 1,
                partialSpeech = "",
            )
        }
        if (s.replies >= MAX_REPLIES) {
            endSession()
            return
        }
        requestScammerTurn(session)
    }

    fun endSession() {
        if (!s.inSession) return
        stopEverything()
        session++
        val hasReplies = s.replies > 0
        set {
            it.copy(
                screen = Screen.DEBRIEF, partialSpeech = "",
                debrief = null, debriefError = null, debriefLoading = hasReplies,
            )
        }
        if (hasReplies) loadDebrief()
    }

    fun loadDebrief() {
        val sid = session
        set { it.copy(debriefLoading = true, debriefError = null) }
        viewModelScope.launch {
            try {
                val st = s
                val raw = llm.complete(
                    Prompts.debriefConversation(st.scenario, st.language, st.persona, st.messages),
                    temperature = 0.3,
                    jsonOutput = true,
                )
                if (sid != session) return@launch
                val debrief = Prompts.parseDebrief(raw)
                set { it.copy(debrief = debrief, debriefLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (sid == session) {
                    set { it.copy(debriefLoading = false, debriefError = e.message ?: e.javaClass.simpleName) }
                }
            }
        }
    }

    fun backHome() {
        stopEverything()
        session++
        set { it.copy(screen = Screen.HOME) }
    }

    private fun stopEverything() {
        timerJob?.cancel()
        turnJob?.cancel()
        endAfterSpeaking = false
        voice.stopSpeaking()
        voice.stopListening()
    }

    override fun onCleared() {
        voice.shutdown()
    }
}
