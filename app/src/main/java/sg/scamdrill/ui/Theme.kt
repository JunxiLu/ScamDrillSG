package sg.scamdrill.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFFFFFBF5)
val Accent = Color(0xFF4F46E5)
val AccentSoft = Color(0xFFE8E9FD)
val Ink = Color(0xFF1F2328)
val Muted = Color(0xFF6B7280)
val Line = Color(0xFFE5E7EB)
val WaGreen = Color(0xFF1B5E52)
val WaBg = Color(0xFFEFEAE2)
val WaOut = Color(0xFFDCF8C6)
val Danger = Color(0xFFB91C1C)

@Composable
fun ScamDrillTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Accent,
            onPrimary = Color.White,
            secondaryContainer = AccentSoft,
            background = Bg,
            surface = Color.White,
            onSurface = Ink,
            error = Danger,
        ),
        content = content,
    )
}
