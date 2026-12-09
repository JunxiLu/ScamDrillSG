package sg.scamdrill.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sg.scamdrill.data.Msg
import sg.scamdrill.data.Role
import sg.scamdrill.data.Strings

fun initials(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty() || !trimmed.first().isLetter()) return "?"
    val first = trimmed.first()
    if (Character.UnicodeScript.of(first.code) == Character.UnicodeScript.HAN) return first.toString()
    return trimmed.split(" ")
        .filter { it.isNotBlank() && it.first().isLetter() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
}

fun mmss(sec: Int) = "%d:%02d".format(sec / 60, sec % 60)

@Composable
fun Avatar(label: String, size: Dp, bg: Color = AccentSoft, fg: Color = Accent) {
    Box(
        modifier = Modifier.size(size).background(bg, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = fg, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.36f).sp)
    }
}

@Composable
fun Notice(text: String, bg: Color = Color(0xFFFFF7E6), fg: Color = Color(0xFF92400E)) {
    Surface(color = bg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
        Text(text, color = fg, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
    }
}

@Composable
fun ErrorRow(message: String, ui: String, onRetry: () -> Unit) {
    Surface(color = Color(0xFFFEE2E2), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                Strings.error(ui).format(message),
                color = Danger, fontSize = 13.sp, modifier = Modifier.weight(1f).padding(vertical = 10.dp),
            )
            TextButton(onClick = onRetry) { Text(Strings.retry(ui)) }
        }
    }
}

/** Bubble used in the call transcript and the debrief transcript. */
@Composable
fun TranscriptBubble(msg: Msg, persona: String, ui: String) {
    val mine = msg.role == Role.USER
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Surface(
            color = if (mine) Ink else Color.White,
            shape = RoundedCornerShape(14.dp),
            shadowElevation = if (mine) 0.dp else 1.dp,
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    if (mine) Strings.you(ui) else "$persona · ${Strings.aiRoleplay(ui)}",
                    fontSize = 11.sp, color = if (mine) Color(0xFFD1D5DB) else Muted,
                )
                Spacer(Modifier.size(4.dp))
                Text(msg.text, color = if (mine) Color.White else Ink, fontSize = 16.sp)
                msg.romanization?.let {
                    Spacer(Modifier.size(4.dp))
                    Text(it, color = Muted, fontSize = 13.sp, fontStyle = FontStyle.Italic)
                }
            }
        }
    }
}

@Composable
fun MessageInput(
    placeholder: String,
    enabled: Boolean,
    onSend: (String) -> Unit,
    whatsappStyle: Boolean = false,
) {
    var text by rememberSaveable { mutableStateOf("") }
    val submit = {
        if (enabled && text.isNotBlank()) {
            onSend(text)
            text = ""
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text(placeholder) },
            maxLines = 4,
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { submit() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (whatsappStyle) WaGreen else Accent,
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
            ),
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Button(
            onClick = { submit() },
            enabled = enabled && text.isNotBlank(),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = if (whatsappStyle) WaGreen else Accent),
            modifier = Modifier.size(52.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        ) {
            Text("➤", fontSize = 20.sp)
        }
    }
}
