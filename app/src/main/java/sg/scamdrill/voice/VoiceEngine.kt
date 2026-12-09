package sg.scamdrill.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Wraps Android's built-in TextToSpeech and SpeechRecognizer.
 * All callbacks are delivered on the main thread.
 */
class VoiceEngine(context: Context) {
    private val appContext = context.applicationContext
    private val main = Handler(Looper.getMainLooper())

    private var tts: TextToSpeech? = null
    private var ttsInitDone = false
    private var ttsReady = false
    private val waitingForTts = mutableListOf<(Boolean) -> Unit>()

    private var recognizer: SpeechRecognizer? = null

    var onSpeakDone: (() -> Unit)? = null
    var onPartial: ((String) -> Unit)? = null
    var onFinalResult: ((String) -> Unit)? = null
    /** Recognition stopped without text (silence, no match or an error). */
    var onListenEnded: (() -> Unit)? = null

    val recognitionAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(appContext)

    /** Runs [action] once the TTS engine has finished starting up. */
    fun whenTtsReady(action: (Boolean) -> Unit) {
        if (ttsInitDone) action(ttsReady) else waitingForTts += action
    }

    /** Picks the first installed voice from [tags]. Returns false if none is installed. */
    fun selectVoice(tags: List<String>, needCountry: Boolean): Boolean {
        val engine = tts ?: return false
        if (!ttsReady) return false
        for (tag in tags) {
            val locale = Locale.forLanguageTag(tag)
            val availability = engine.isLanguageAvailable(locale)
            val ok = if (needCountry) availability >= TextToSpeech.LANG_COUNTRY_AVAILABLE
            else availability >= TextToSpeech.LANG_AVAILABLE
            if (ok && engine.setLanguage(locale) >= TextToSpeech.LANG_AVAILABLE) return true
        }
        return false
    }

    fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "u${System.nanoTime()}")
    }

    /** Stops speech without firing [onSpeakDone]. */
    fun stopSpeaking() {
        tts?.stop()
    }

    fun startListening(languageTag: String) {
        stopSpeaking()
        val r = recognizer ?: SpeechRecognizer.createSpeechRecognizer(appContext).also {
            it.setRecognitionListener(recognitionListener)
            recognizer = it
        }
        r.cancel()
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        r.startListening(intent)
    }

    fun stopListening() {
        recognizer?.cancel()
    }

    fun shutdown() {
        recognizer?.destroy()
        recognizer = null
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private val utteranceListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {}
        override fun onDone(utteranceId: String?) {
            main.post { onSpeakDone?.invoke() }
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
            main.post { onSpeakDone?.invoke() }
        }
    }

    private val recognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}

        override fun onPartialResults(partialResults: Bundle?) {
            partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.takeIf { it.isNotBlank() }
                ?.let { onPartial?.invoke(it) }
        }

        override fun onResults(results: Bundle?) {
            val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
            if (text.isBlank()) onListenEnded?.invoke() else onFinalResult?.invoke(text)
        }

        override fun onError(error: Int) {
            onListenEnded?.invoke()
        }
    }

    // Declared last so the listeners above are initialised before the engine can call back.
    init {
        tts = TextToSpeech(appContext) { status ->
            main.post {
                ttsInitDone = true
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) tts?.setOnUtteranceProgressListener(utteranceListener)
                val callbacks = waitingForTts.toList()
                waitingForTts.clear()
                callbacks.forEach { it(ttsReady) }
            }
        }
    }
}
