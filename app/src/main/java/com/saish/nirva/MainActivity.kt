package com.saish.nirva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.saish.nirva.connectivity.ConnectivityObserver
import com.saish.nirva.ui.components.NirvaHeader
import com.saish.nirva.ui.screens.ConversationScreen
import com.saish.nirva.ui.screens.DiscoveryScreen
import com.saish.nirva.ui.theme.NirvaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val systemBars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(systemBars, systemBars)
        setContent {
            NirvaTheme {
                Surface(color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground) {
                    ChatScreen()
                }
            }
        }
    }
}

@Composable
fun ChatScreen(chatViewModel: ChatViewModel = viewModel()) {
    val messages by chatViewModel.messages.collectAsStateWithLifecycle()
    val ready by chatViewModel.isModelReady.collectAsStateWithLifecycle()
    val generating by chatViewModel.isGenerating.collectAsStateWithLifecycle()
    val error by chatViewModel.modelError.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val network = remember(context) { ConnectivityObserver(context) }
    val online by network.online.collectAsStateWithLifecycle(initialValue = null)
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var draft by rememberSaveable { mutableStateOf("") }
    val conversation = remember(messages) { messages.dropWhile { !it.isUser } }
    val latest = conversation.lastOrNull()
    val thinking = generating && (latest == null || latest.isUser || latest.text.isBlank())
    val enabled = ready && !generating && error == null
    val submit: (String) -> Unit = { question ->
        if (enabled && question.isNotBlank()) {
            chatViewModel.sendMessage(question)
            draft = ""
            focus.clearFocus()
            keyboard?.hide()
        }
    }
    val status = when {
        error != null && latest?.status == ReplyStatus.Failed -> "Generation failed"
        error != null -> "Model unavailable"
        !ready -> "Loading model"
        thinking -> "NIRVA is thinking"
        generating -> "Generating response"
        else -> "Model ready"
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
        .windowInsetsPadding(WindowInsets.safeDrawing).imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 680.dp).fillMaxSize()) {
            NirvaHeader(online, status, error, thinking)
            Crossfade(conversation.isNotEmpty(), animationSpec = tween(180), label = "Screen") { hasQuestion ->
                if (hasQuestion) ConversationScreen(conversation, draft, { draft = it }, enabled, submit)
                else DiscoveryScreen(draft, { draft = it }, enabled, submit)
            }
        }
    }
}
