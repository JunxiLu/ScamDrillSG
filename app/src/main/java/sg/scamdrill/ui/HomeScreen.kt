@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package sg.scamdrill.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sg.scamdrill.data.Languages
import sg.scamdrill.data.Mode
import sg.scamdrill.data.Scenarios
import sg.scamdrill.data.Strings
import sg.scamdrill.game.GameState

@Composable
fun HomeScreen(
    state: GameState,
    aiConfigured: Boolean,
    onLanguage: (String) -> Unit,
    onScenario: (String) -> Unit,
    onMode: (Mode) -> Unit,
    onStart: () -> Unit,
) {
    val lang = state.language
    val ui = lang.ui
    val allowed = Scenarios.allowedModes(state.scenario, lang)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(Strings.appTitle(ui), color = Accent, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(Strings.tagline(ui), color = Muted, fontSize = 15.sp)
        if (!aiConfigured) Notice(Strings.noKey(ui), bg = Color(0xFFFEE2E2), fg = Danger)

        SectionTitle(Strings.language(ui))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Languages.all.forEach { l ->
                FilterChip(
                    selected = l.id == state.languageId,
                    onClick = { onLanguage(l.id) },
                    label = { Text(if (l.native == l.english) l.native else "${l.native} · ${l.english}") },
                )
            }
        }
        if (lang.dialect) {
            Notice(Strings.dialectNote(ui).format(lang.native, lang.romanization) + "\n" + Strings.dialectAi(ui))
        }

        SectionTitle(Strings.scenario(ui))
        Scenarios.all.forEach { scn ->
            val selected = scn.id == state.scenarioId
            Surface(
                onClick = { onScenario(scn.id) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) AccentSoft else Color.White,
                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Accent else Line),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(scn.emoji, fontSize = 26.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(scn.title(ui), fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 16.sp)
                        Text(
                            Strings.playing(ui).format(scn.role(ui)) +
                                (if (Mode.CALL in scn.modes) "  📞" else "") + "  💬",
                            color = Muted, fontSize = 13.sp,
                        )
                    }
                }
            }
        }

        SectionTitle(Strings.mode(ui))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.mode == Mode.CALL,
                onClick = { onMode(Mode.CALL) },
                enabled = Mode.CALL in allowed,
                label = { Text(Strings.modeCall(ui)) },
            )
            FilterChip(
                selected = state.mode == Mode.CHAT,
                onClick = { onMode(Mode.CHAT) },
                enabled = Mode.CHAT in allowed,
                label = { Text(Strings.modeChat(ui)) },
            )
        }

        Notice(Strings.privacy(ui), bg = Color(0xFFF3F4F6), fg = Muted)

        Button(
            onClick = onStart,
            enabled = aiConfigured,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp),
        ) {
            Text(Strings.start(ui), fontSize = 17.sp)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp, modifier = Modifier.padding(top = 8.dp))
}
