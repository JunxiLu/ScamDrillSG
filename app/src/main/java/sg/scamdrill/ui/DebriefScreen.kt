package sg.scamdrill.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sg.scamdrill.data.Debrief
import sg.scamdrill.data.Strings
import sg.scamdrill.game.GameState

@Composable
fun DebriefScreen(
    state: GameState,
    onRetry: () -> Unit,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit,
) {
    val ui = state.language.ui
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(Strings.debriefTitle(ui), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("${state.scenario.emoji} ${state.scenario.title(ui)} · ${state.language.native}", color = Muted)

        when {
            state.debriefLoading -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text(Strings.analysing(ui), color = Muted)
            }
            state.debriefError != null -> ErrorRow(state.debriefError, ui, onRetry)
            state.replies == 0 -> Notice(Strings.nothingToReview(ui), bg = Color(0xFFF3F4F6), fg = Muted)
            state.debrief != null -> DebriefBody(state.debrief, ui)
        }

        Card(Strings.realHelp(ui), bg = AccentSoft) {
            Strings.realHelpLines.forEach { Bullet(it(ui)) }
        }

        if (state.messages.isNotEmpty()) {
            Text(Strings.transcript(ui), fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
            state.messages.forEach { TranscriptBubble(it, state.persona, ui) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onPlayAgain, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(50.dp)) {
                Text(Strings.tryAgain(ui))
            }
            OutlinedButton(onClick = onHome, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(50.dp)) {
                Text(Strings.changeScenario(ui))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DebriefBody(d: Debrief, ui: String) {
    val (label, fg, bg) = when (d.outcome) {
        "resisted" -> Triple(Strings.resisted(ui), Color(0xFF15803D), Color(0xFFDCFCE7))
        "scammed" -> Triple(Strings.scammed(ui), Danger, Color(0xFFFEE2E2))
        else -> Triple(Strings.partial(ui), Color(0xFFB45309), Color(0xFFFEF3C7))
    }
    Surface(color = bg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(Strings.score(ui).format(d.score), color = fg, fontWeight = FontWeight.SemiBold)
            if (d.summary.isNotBlank()) Text(d.summary, color = Ink)
        }
    }

    if (d.leaked.isNotEmpty()) Card(Strings.leaked(ui)) { d.leaked.forEach { Bullet(it) } }

    if (d.redFlags.isNotEmpty()) Card(Strings.redFlags(ui)) {
        d.redFlags.forEach { flag ->
            Column(Modifier.padding(vertical = 4.dp)) {
                if (flag.quote.isNotBlank()) Text("🚩 “${flag.quote}”", fontStyle = FontStyle.Italic, color = Ink)
                Text(flag.why, color = Muted, fontSize = 14.sp)
            }
        }
    }

    if (d.didWell.isNotEmpty()) Card(Strings.didWell(ui)) { d.didWell.forEach { Bullet(it) } }
    if (d.tips.isNotEmpty()) Card(Strings.tips(ui)) { d.tips.forEach { Bullet(it) } }
}

@Composable
private fun Card(title: String, bg: Color = Color.White, content: @Composable () -> Unit) {
    Surface(color = bg, shape = RoundedCornerShape(14.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp)
            content()
        }
    }
}

@Composable
private fun Bullet(text: String) {
    Row {
        Text("•", color = Accent, modifier = Modifier.padding(end = 8.dp))
        Text(text, color = Ink, fontSize = 15.sp)
    }
}
