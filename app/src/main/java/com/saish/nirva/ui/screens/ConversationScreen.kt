package com.saish.nirva.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.saish.nirva.ChatMessage
import com.saish.nirva.ReplyStatus
import com.saish.nirva.R
import com.saish.nirva.ui.components.*
import com.saish.nirva.ui.theme.*

@Composable
fun ConversationScreen(messages: List<ChatMessage>, draft: String, onChange: (String) -> Unit,
                       enabled: Boolean, submit: (String) -> Unit) {
    val state = rememberLazyListState()
    var follow by rememberSaveable { mutableStateOf(true) }
    val threshold = with(LocalDensity.current) { 36.dp.roundToPx() }
    val scrollObserver = remember(state, threshold) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (consumed.y > 0) follow = false
                if (consumed.y < 0) {
                    val layout = state.layoutInfo
                    val last = layout.visibleItemsInfo.lastOrNull()
                    follow = !state.canScrollForward || (last != null && last.index == layout.totalItemsCount - 1 &&
                        last.offset + last.size <= layout.viewportEndOffset + threshold)
                }
                return Offset.Zero
            }
        }
    }
    val send: (String) -> Unit = { question -> follow = true; submit(question) }
    // The final slot includes bottom breathing room and is always after the answer,
    // even when the answer alone is taller than the viewport.
    val currentMessages by rememberUpdatedState(messages)
    val canSubmit by rememberUpdatedState(enabled)
    LaunchedEffect(state) {
        snapshotFlow {
            val rows = currentMessages
            if (follow && !state.isScrollInProgress) {
                Triple(rows.size, rows.lastOrNull(), canSubmit)
            } else null
        }.collect { change ->
            if (change != null) state.requestScrollToItem(change.first + 1)
        }
    }
    Column(Modifier.fillMaxSize()) {
        LazyColumn(state = state, modifier = Modifier.weight(1f).fillMaxWidth().nestedScroll(scrollObserver),
            contentPadding = PaddingValues(horizontal = 20.dp)) {
            itemsIndexed(messages, key = { index, _ -> index }) { index, message ->
                if (message.isUser) {
                    if (index > 0) HorizontalDivider(color = Border)
                    Text(message.text, Modifier.padding(top = 24.dp, bottom = 16.dp).semantics { heading() },
                        style = MaterialTheme.typography.headlineSmall)
                } else Answer(message)
            }
            item(key = "suggestions") {
                val last = messages.lastOrNull()
                if (enabled && last != null && !last.isUser && last.status == ReplyStatus.Complete &&
                    last.text.isNotBlank()) {
                    val question = messages.lastOrNull { it.isUser }?.text.orEmpty()
                    Suggestions(question, send)
                }
            }
            item(key = "end") { Spacer(Modifier.height(16.dp)) }
        }
        HorizontalDivider(color = Border)
        Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            MessageComposer(draft, onChange, "Ask a follow-up...", enabled) { send(draft) }
        }
    }
}

@Composable
private fun Answer(message: ChatMessage) {
    val opacity = remember { Animatable(.8f) }
    LaunchedEffect(Unit) { opacity.animateTo(1f, tween(150)) }
    Column(Modifier.fillMaxWidth().graphicsLayer { alpha = opacity.value }.padding(bottom = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NirvaMark(Mark.Forest, Modifier.size(22.dp, 18.dp))
            Text("nirva.", color = Accent, style = MaterialTheme.typography.labelLarge)
        }
        if (message.text.isNotEmpty()) Text(message.text, Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge)
        if (message.status == ReplyStatus.Complete && message.text.isNotBlank()) AnswerActions(message.text)
    }
}

@Composable
private fun AnswerActions(answer: String) {
    val context = LocalContext.current
    val copy = stringResource(R.string.copy_answer)
    val share = stringResource(R.string.share_answer)
    Row {
        IconButton(onClick = {
            context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("NIRVA", answer))
        }, modifier = Modifier.size(48.dp).semantics { contentDescription = copy }) {
            NirvaMark(Mark.Copy, Modifier.size(18.dp), SecondaryText)
        }
        IconButton(onClick = {
            val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, answer)
            context.startActivity(Intent.createChooser(intent, share))
        }, modifier = Modifier.size(48.dp).semantics { contentDescription = share }) {
            NirvaMark(Mark.Share, Modifier.size(18.dp), SecondaryText)
        }
    }
}

@Composable
private fun Suggestions(question: String, send: (String) -> Unit) {
    val questions = remember(question) {
        val topic = Topic.entries.firstOrNull { it.keywords.containsMatchIn(question) } ?: Topic.Explore
        listOf(topic.nextQuestion, topic.question, Topic.Nature.question).distinct()
            .filterNot { it.equals(question, ignoreCase = true) }.take(2)
    }
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Text("Explore further", style = MaterialTheme.typography.titleMedium)
        Text("Independent questions", color = MutedText, style = MaterialTheme.typography.labelMedium)
        questions.forEach {
            Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { send(it) }
                .heightIn(min = 48.dp).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(it, Modifier.weight(1f), color = Accent, style = MaterialTheme.typography.bodyMedium)
                NirvaMark(Mark.Send, Modifier.padding(start = 8.dp).size(16.dp).graphicsLayer { rotationZ = 45f })
            }
            HorizontalDivider(color = Border)
        }
    }
}
