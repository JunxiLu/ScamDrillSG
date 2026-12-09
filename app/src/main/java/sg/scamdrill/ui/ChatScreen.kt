package sg.scamdrill.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sg.scamdrill.data.Msg
import sg.scamdrill.data.Role
import sg.scamdrill.data.Strings
import sg.scamdrill.game.GameState
import sg.scamdrill.game.MAX_REPLIES
import sg.scamdrill.game.Status

@Composable
fun ChatScreen(
    state: GameState,
    onEnd: () -> Unit,
    onSend: (String) -> Unit,
    onRetry: () -> Unit,
) {
    val ui = state.language.ui
    val persona = state.persona
    val waiting = state.status == Status.CONNECTING || state.status == Status.THINKING

    Column(Modifier.fillMaxSize().background(WaBg)) {
        Row(
            Modifier.fillMaxWidth().background(WaGreen).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(state.scenario.avatar ?: initials(persona), 44.dp, bg = Color.White, fg = WaGreen)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(persona, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    if (waiting) Strings.typing(ui) else Strings.aiNotReal(ui),
                    color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp,
                )
            }
            Button(
                onClick = onEnd,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Danger),
                shape = RoundedCornerShape(10.dp),
            ) { Text("■ " + Strings.end(ui), fontWeight = FontWeight.SemiBold) }
        }
        Text(
            Strings.simulation(ui) + " · " + Strings.canEnd(ui),
            color = Muted, fontSize = 11.sp, fontFamily = FontFamily.Monospace,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )

        val listState = rememberLazyListState()
        LaunchedEffect(state.messages.size, waiting) {
            val count = state.messages.size + if (waiting) 1 else 0
            if (count > 0) listState.animateScrollToItem(count - 1)
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(state.messages) { ChatBubble(it) }
            if (waiting) item { ChatBubble(Msg(Role.SCAMMER, "• • •")) }
        }

        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            state.error?.let { ErrorRow(it, ui, onRetry) }
            MessageInput(
                Strings.typeMessage(ui),
                enabled = !waiting,
                onSend = onSend,
                whatsappStyle = true,
            )
            Text(Strings.replies(ui).format(state.replies, MAX_REPLIES), color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ChatBubble(msg: Msg) {
    val mine = msg.role == Role.USER
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Surface(
            color = if (mine) WaOut else Color.White,
            shape = RoundedCornerShape(10.dp),
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(msg.text, color = Ink, fontSize = 16.sp)
                msg.romanization?.let {
                    Text(it, color = Muted, fontSize = 13.sp, fontStyle = FontStyle.Italic, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}
