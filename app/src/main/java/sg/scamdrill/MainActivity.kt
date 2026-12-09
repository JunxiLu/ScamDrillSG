package sg.scamdrill

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import sg.scamdrill.data.Mode
import sg.scamdrill.game.GameViewModel
import sg.scamdrill.game.Screen
import sg.scamdrill.ui.Bg
import sg.scamdrill.ui.CallScreen
import sg.scamdrill.ui.ChatScreen
import sg.scamdrill.ui.DebriefScreen
import sg.scamdrill.ui.HomeScreen
import sg.scamdrill.ui.ScamDrillTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScamDrillTheme { App() }
        }
    }
}

@Composable
private fun App(vm: GameViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.start(micGranted = granted)
    }

    // Call mode asks for the microphone. If refused, the call still works with typed replies.
    val startGame = {
        if (state.mode == Mode.CALL) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) vm.start(micGranted = true) else micPermission.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            vm.start(micGranted = false)
        }
    }

    BackHandler(enabled = state.screen != Screen.HOME) {
        if (state.inSession) vm.endSession() else vm.backHome()
    }

    Box(Modifier.fillMaxSize().background(Bg).safeDrawingPadding()) {
        when (state.screen) {
            Screen.HOME -> HomeScreen(
                state = state,
                aiConfigured = vm.aiConfigured,
                onLanguage = vm::selectLanguage,
                onScenario = vm::selectScenario,
                onMode = vm::selectMode,
                onStart = startGame,
            )
            Screen.CALL -> CallScreen(
                state = state,
                onMute = vm::toggleMute,
                onTalk = vm::tapToTalk,
                onEnd = vm::endSession,
                onToggleTranscript = vm::toggleTranscript,
                onSend = vm::sendReply,
                onRetry = vm::retryTurn,
            )
            Screen.CHAT -> ChatScreen(
                state = state,
                onEnd = vm::endSession,
                onSend = vm::sendReply,
                onRetry = vm::retryTurn,
            )
            Screen.DEBRIEF -> DebriefScreen(
                state = state,
                onRetry = vm::loadDebrief,
                onPlayAgain = startGame,
                onHome = vm::backHome,
            )
        }
    }
}
