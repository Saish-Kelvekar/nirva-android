package com.saish.nirva

enum class ReplyStatus { Streaming, Complete, Failed }

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val status: ReplyStatus = ReplyStatus.Complete
)
