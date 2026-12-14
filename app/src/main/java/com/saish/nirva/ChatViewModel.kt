package com.saish.nirva

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import  android.app.Application
import  androidx.lifecycle.AndroidViewModel

class ChatViewModel(application: Application): AndroidViewModel(application){
    private val facts= FactLoader.loadFacts(application)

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

        val retrievedFacts = BM25Retriever.retrieve(question, facts)
        val response = if (retrievedFacts.isEmpty()) {
            "I don't have enough verified information to answer that question."
        } else {
            val modelMessages = PromptBuilder.buildMessages(
                question = question.trim(),
                facts = retrievedFacts
            )

            modelMessages.joinToString(separator = "\n\n") {
                "${it.role.uppercase()}:\n${it.content}"
            }
        }

        _messages.value += ChatMessage(
            text = response,
            isUser = false
        )
    }
}


