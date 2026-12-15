
package com.saish.nirva

import android.os.Bundle
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.saish.nirva.ui.theme.NirvaTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))


        setContent {
            MaterialTheme(colorScheme = fieldColors) {
                ChatScreen()
            }
        }
    }
}

data class ChatMessage(val text:String,val isUser:Boolean)
private val ink = Color(0xFF10100F)
private val paper = Color(0xFFF1EDE3)
private val muted = Color(0xFFB9B6AD)
private val rule = Color(0xFF44433E)
private val fieldColors = darkColorScheme(primary = paper, onPrimary = ink, background = ink,
    surface = ink, onSurface = paper, onBackground = paper, onSurfaceVariant = muted, outline = rule)

@Composable
private fun Caption(text: String) {
    Text(text, color = muted, fontFamily = FontFamily.Monospace, fontSize = 11.sp, letterSpacing = 1.sp)
}

@Composable
private fun GuideIntro() {
    Column(Modifier.fillMaxWidth().padding(top = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Caption("01  /  LOCAL KNOWLEDGE")
        Text("A field guide\nto Dandeli.", fontFamily = FontFamily.Serif, fontSize = 46.sp, lineHeight = 48.sp)
        Text("Ask about the forests, wildlife and places around Dandeli.", color = muted)
        val reveal = remember { Animatable(0f) }
        LaunchedEffect(reveal) { reveal.animateTo(1f, tween(650)) }
        Canvas(Modifier.fillMaxWidth().height(64.dp).graphicsLayer { alpha = reveal.value; clip = true }) {
            // Overlapping broadleaf crowns and forked trunks along a forest edge.
            for (layer in 0..1) {
                val spacing = if (layer == 0) 23.dp.toPx() else 43.dp.toPx()
                val bark = if (layer == 0) Color(0xFF41453F) else Color(0xFF777B6C)
                val leaves = if (layer == 0) Color(0xFF30352F) else Color(0xFF545B4E)
                for (i in 0..(size.width / spacing).toInt() + 1) {
                    val x = spacing * (i + layer * 0.35f)
                    val crown = size.height * (0.22f + (i * 7 % 11) * 0.024f + layer * 0.1f)
                    val radius = spacing * 0.32f
                    drawLine(bark, Offset(x, size.height), Offset(x, crown), 2.dp.toPx())
                    for (side in listOf(-1, 1)) {
                        val fork = Offset(x + side * radius, crown + radius * 0.5f)
                        drawLine(bark, Offset(x, crown + radius * 2), fork, 1.5.dp.toPx())
                        drawCircle(leaves, radius, fork)
                    }
                    drawCircle(leaves, radius * 1.15f, Offset(x, crown))
                }
            }
        }
        HorizontalDivider(color = rule)
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chatViewModel: ChatViewModel= viewModel()
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var message by remember { mutableStateOf("") }



    val messages by chatViewModel.messages.collectAsStateWithLifecycle()
    val isModelReady by chatViewModel.isModelReady.collectAsStateWithLifecycle()

    val isGenerating by chatViewModel.isGenerating.collectAsStateWithLifecycle()
    val modelError by chatViewModel.modelError.collectAsStateWithLifecycle()
    val listState=rememberLazyListState()
    var followLatest by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }
    val scrollObserver = remember(listState) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (consumed.y != 0f) followLatest = !listState.canScrollForward
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length, followLatest) {
        if (followLatest && messages.size > 1) {
            // Anchor after the reply so even a message taller than the viewport follows its last line.
            listState.requestScrollToItem(messages.size + 1)
        }
    }


    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column(Modifier.background(ink).statusBarsPadding()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Nirva", fontFamily = FontFamily.Serif, fontSize = 28.sp)
                    Caption("DANDELI  /  FIELD GUIDE")
                }
                HorizontalDivider(color = rule)
            }
        },
        bottomBar = {
            Column(Modifier.background(ink).navigationBarsPadding().imePadding().padding(horizontal = 16.dp, vertical = 10.dp)) {
                HorizontalDivider(color = rule)
                val status = when {
                    modelError != null -> modelError.orEmpty()
                    !isModelReady -> "Loading NIRVA model..."
                    isGenerating -> "NIRVA is thinking..."
                    else -> "Ready"
                }
                Crossfade(targetState = status, animationSpec = tween(160), label = "Model status") { label ->
                    Text(text = label, modifier = Modifier.padding(8.dp), color = muted)
                }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    shape = CircleShape,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (isModelReady && !isGenerating && message.isNotBlank()) {
                                val question = message.trim()

                               followLatest = true
                               chatViewModel.sendMessage(question)

                                message = ""
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            }
                        }
                    ),
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask NIRVA...") },
                    singleLine = true
                )

                Button(
                    enabled = isModelReady && !isGenerating && message.isNotBlank(),
                    onClick = {
                        if (message.isNotBlank()) {
                            val question = message.trim()

                            followLatest = true
                            chatViewModel.sendMessage(question)

                            message = ""

                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    },
                    modifier = Modifier.align(
                        androidx.compose.ui.Alignment.CenterVertically
                    )
                ) {
                    Text("Send")
                }
            }
            }
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .nestedScroll(scrollObserver)
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
                state = listState,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { GuideIntro() }
            items(messages) { chatMessage ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if(chatMessage.isUser){
                        Arrangement.End
                    }else{
                        Arrangement.Start
                    }
                ){
                    Column(Modifier.fillMaxWidth(if (chatMessage.isUser) 0.85f else 1f)
                        .background(if (chatMessage.isUser) Color(0xFF242421) else ink).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Caption(if (chatMessage.isUser) "YOU" else "NIRVA")
                        Text(
                            text=chatMessage.text,
                            color = paper,
                            lineHeight = 24.sp
                        )
                    }
                }
            }
            item(key = "conversation-end") { Spacer(Modifier.height(1.dp)) }
        }
    }
}
