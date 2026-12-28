package com.saish.nirva.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.saish.nirva.ui.components.*
import com.saish.nirva.ui.theme.*

internal enum class Topic(val title: String, val description: String, val question: String,
                          val nextQuestion: String, val mark: Mark, val keywords: Regex) {
    Wildlife("Wildlife", "Animals, birds and their habitats.", "What wildlife can I find in Dandeli?",
        "Which birds can I see in Dandeli?", Mark.Wildlife, Regex("wildlife|animal|bird|tiger", RegexOption.IGNORE_CASE)),
    Adventure("Adventure", "Rafting and outdoor activities.", "What adventure activities are available in Dandeli?",
        "Where can I go rafting near Dandeli?", Mark.Adventure, Regex("adventure|rafting|outdoor", RegexOption.IGNORE_CASE)),
    Explore("Explore", "Places to visit around Dandeli.", "What are the best places to visit in Dandeli?",
        "Where is Kali Tiger Reserve?", Mark.Explore, Regex("visit|place|reserve", RegexOption.IGNORE_CASE)),
    Nature("Nature", "Forests, rivers and local ecosystems.", "What is special about Dandeli's forests and rivers?",
        "Which rivers flow through Dandeli?", Mark.Nature, Regex("forest|river|ecosystem", RegexOption.IGNORE_CASE))
}

@Composable
fun DiscoveryScreen(draft: String, onChange: (String) -> Unit, enabled: Boolean, submit: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        NirvaMark(Mark.Forest, Modifier.size(84.dp, 48.dp))
        Text("nirva.", style = MaterialTheme.typography.displaySmall)
        Text("Discover beyond the signal.", color = SecondaryText, style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        MessageComposer(draft, onChange, "Ask anything about Dandeli...", enabled) { submit(draft) }
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Topic.entries.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { topic ->
                        val shape = RoundedCornerShape(18.dp)
                        Column(Modifier.weight(1f).fillMaxHeight().clip(shape).background(CardSurface)
                            .border(1.dp, Border, shape)
                            .clickable(enabled = enabled, role = Role.Button) { submit(topic.question) }
                            .padding(16.dp)) {
                            NirvaMark(topic.mark, Modifier.size(24.dp), if (enabled) Accent else MutedText)
                            Spacer(Modifier.height(12.dp))
                            Text(topic.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(topic.description, color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Intelligence, rooted locally.", color = MutedText, style = MaterialTheme.typography.labelMedium)
    }
}
