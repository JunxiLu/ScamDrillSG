package sg.scamdrill.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sg.scamdrill.data.Strings
import sg.scamdrill.game.GameState
import sg.scamdrill.game.MAX_REPLIES
import sg.scamdrill.game.MAX_SECONDS
import sg.scamdrill.game.Status

@Composable
fun CallScreen(
    state: GameState,
    onMute: () -> Unit,
    onTalk: () -> Unit,
    onEnd: () -> Unit,
    onToggleTranscript: () -> Unit,
    onSend: (String) -> Unit,
    onRetry: () -> Unit,
) {
    val lang = state.language
    val ui = lang.ui
    val persona = state.persona
    val ready = state.status != Status.CONNECTING

    val statusText = when (state.status) {
        Status.CONNECTING -> Strings.calling(ui)
        Status.THINKING -> Strings.thinking(ui).format(persona)
        Status.SPEAKING -> Strings.speaking(ui).format(persona)
        Status.LISTENING -> Strings.listening(ui)
        Status.YOUR_TURN -> if (state.voiceIn) Strings.yourTurnMic(ui) else Strings.yourTurnText(ui)
        Status.ERROR -> ""
    }
    val canType = state.status in setOf(Status.SPEAKING, Status.YOUR_TURN, Status.LISTENING, Status.ERROR)
    val canTalk = state.voiceIn && (state.status == Status.SPEAKING || state.status == Status.YOUR_TURN)

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Line),
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            Column {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(Strings.simulation(ui), color = Accent, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    Text(Strings.canEnd(ui), color = Muted, fontSize = 12.sp)
                }
                HorizontalDivider(color = Line)

                Column(
                    Modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Avatar(state.scenario.avatar ?: initials(persona), 72.dp)
                    Text(persona, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(Strings.playing(ui).format(state.scenario.role(ui)), color = Muted)
                    Spacer(Modifier.height(6.dp))
                    if (statusText.isNotEmpty()) {
                        Text(statusText, color = Accent, fontFamily = FontFamily.Monospace, textAlign = TextAlign.Center)
                    }
                    if (state.partialSpeech.isNotBlank()) {
                        Text("“${state.partialSpeech}”", color = Muted, fontStyle = FontStyle.Italic, textAlign = TextAlign.Center)
                    }
                    Text(
                        Strings.replies(ui).format(state.replies, MAX_REPLIES) +
                            " · ${mmss(state.elapsedSec)} / ${mmss(MAX_SECONDS)}",
                        color = Muted, fontSize = 12.sp,
                    )
                }

                Column(Modifier.padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.error?.let { ErrorRow(it, ui, onRetry) }
                    if (ready && !state.voiceOut) Notice(Strings.voiceMissing(ui).format(lang.native))
                    if (ready && !state.voiceIn) Notice(Strings.micMissing(ui))
                }

                HorizontalDivider(color = Line, modifier = Modifier.padding(top = 8.dp))
                TextButton(onClick = onToggleTranscript, modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        if (state.showTranscript) Strings.hideTranscript(ui) else Strings.showTranscript(ui),
                        textDecoration = TextDecoration.Underline,
                    )
                }

                if (state.showTranscript) {
                    val listState = rememberLazyListState()
                    LaunchedEffect(state.messages.size) {
                        if (state.messages.isNotEmpty()) listState.animateScrollToItem(state.messages.lastIndex)
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.messages) { TranscriptBubble(it, persona, ui) }
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onMute,
                enabled = state.voiceIn,
                colors = ButtonDefaults.buttonColors(containerColor = Ink),
                shape = RoundedCornerShape(10.dp),
            ) { Text(if (state.muted) Strings.unmute(ui) else Strings.mute(ui)) }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onTalk,
                enabled = canTalk,
                shape = CircleShape,
                modifier = Modifier.size(56.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            ) { Text("🎤", fontSize = 22.sp) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onEnd) {
                Text(Strings.end(ui), color = Danger, textDecoration = TextDecoration.Underline)
            }
        }
        if (!state.voiceIn || state.showTranscript) {
            Spacer(Modifier.height(8.dp))
            MessageInput(Strings.typeMessage(ui), enabled = canType, onSend = onSend)
        }
        Text(
            Strings.speakHint(ui).format(lang.native),
            color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp),
        )
    }
}
