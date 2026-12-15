
package com.saish.nirva

import android.os.Bundle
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
        enableEdgeToEdge()


        setContent {
            NirvaTheme {
                ChatScreen()
            }
        }
    }
}

data class ChatMessage(val text:String,val isUser:Boolean)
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
    val listState=rememberLazyListState()
    LaunchedEffect(messages.size) { //runs whenever the mesage size changes
        if(messages.isNotEmpty()){
            listState.animateScrollToItem(messages.size-1)
        }
    }


    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("NIRVA") }
            )
        },
        bottomBar = {
            Column {
                if (!isModelReady) {
                    Text(text = "Loading NIRVA model...", modifier = Modifier.padding(8.dp))
                } else if (isGenerating) {
                    Text(text = "NIRVA is thinking...", modifier = Modifier.padding(8.dp))
                }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (isModelReady && !isGenerating && message.isNotBlank()) {
                                val question = message.trim()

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
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
                state = listState,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { chatMessage ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if(chatMessage.isUser){
                        Arrangement.End
                    }else{
                        Arrangement.Start
                    }
                ){
                    Surface(
                        color=if(chatMessage.isUser){
                            MaterialTheme.colorScheme.primary
                        }else{
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = MaterialTheme.shapes.medium
                    ) {

                        Text(
                            text=chatMessage.text,
                            modifier = Modifier.padding(12.dp),
                            color=if(chatMessage.isUser){
                                MaterialTheme.colorScheme.onPrimary
                            }else{
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }
            }
        }
    }
}
