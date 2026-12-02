package com.saish.nirva
import android.view.View
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


class ChatViewModel: ViewModel() {
    private  val _messages= MutableStateFlow(
        listOf(
            ChatMessage(
                text = "Hello Im your dandeli assistant",
                isUser = false
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    fun sendMessage(question:String){
        if(question.isBlank())return

        _messages.value+=ChatMessage(
            text=question.trim(),
            isUser = true
        )

        _messages.value+= ChatMessage(
            text="Thats a great question",
            isUser = false
        )
    }
}


