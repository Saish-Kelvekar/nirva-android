
package com.saish.nirva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.saish.nirva.ui.theme.NirvaTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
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
fun ChatScreen() {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var message by remember { mutableStateOf("") }



    var messages by remember {
        mutableStateOf(
            listOf(
                ChatMessage(
                    text = "Hello ! I'm your Dandeli assistant",
                    isUser=false
                )
            )
        )
    }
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
                            if (message.isNotBlank()) {
                                val question = message.trim()

                                messages = messages + ChatMessage(
                                    text=question,
                                    isUser=true
                                )
                                messages = messages +
                                        ChatMessage(
                                            text="That's a great question! I'm still learing",
                                            isUser = false
                                        )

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
                    onClick = {
                        if (message.isNotBlank()) {
                            val question = message.trim()

                            messages = messages + ChatMessage(
                                text = question,
                                isUser = true
                            )

                            messages = messages + ChatMessage(
                                text = "That's a great question! I'm still learning.",
                                isUser = false
                            )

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
