package com.saish.nirva
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import  android.app.Application
import  androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import android.util.Log

class ChatViewModel(application: Application): AndroidViewModel(application){
    private val facts= FactLoader.loadFacts(application)
    private val localModelEngine = LocalModelEngine(application)


    private val _isModelReady = MutableStateFlow(false)

    val isModelReady: StateFlow<Boolean> =
        _isModelReady.asStateFlow()

    private val _modelError = MutableStateFlow<String?>(null)

    val modelError: StateFlow<String?> =
        _modelError.asStateFlow()
    private val _isGenerating = MutableStateFlow(false)

    val isGenerating: StateFlow<Boolean> =
        _isGenerating.asStateFlow()



    private  val _messages= MutableStateFlow(
        listOf(
            ChatMessage(
                text = "Hello Im your dandeli assistant",
                isUser = false
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    init {
        viewModelScope.launch {
            try {
                Log.d("NIRVA_MODEL", "Loading model...")

                localModelEngine.loadModel()
                _isModelReady.value = true

                Log.d("NIRVA_MODEL", "Model loaded successfully")

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NIRVA_MODEL", "Model loading failed", e)

                _isModelReady.value = false
                _modelError.value =
                    "Unable to load the local AI model. Please restart NIRVA."
            }
        }
    }
    fun sendMessage(question:String){
        if(question.isBlank())return
        if (!_isModelReady.value) return

        if (_isGenerating.value) return

        val trimmedQuestion=question.trim()
        _isGenerating.value=true
        _messages.value+=ChatMessage(
            text=trimmedQuestion,
            isUser = true
        )

        viewModelScope.launch {
            var responseIndex: Int? = null
            try {
                val retrievalStart = SystemClock.elapsedRealtime()

                val retrievedFacts = BM25Retriever.retrieve(
                    trimmedQuestion, facts
                )
                Log.d(
                    "NIRVA_PERF",
                    "Retrieval: ${SystemClock.elapsedRealtime() - retrievalStart} ms"
                )

                Log.d("NIRVA_PERF", "Retrieved facts: ${retrievedFacts.size}")


                if (retrievedFacts.isEmpty()) {
                    _messages.value += ChatMessage(
                        text = "I don't have enough verified information to answer that question.",
                        isUser = false
                    )
                } else {
                    val promptStart = SystemClock.elapsedRealtime()
                    val systemPrompt = PromptBuilder.buildSystemPrompt(
                        retrievedFacts
                    )
                    Log.d(
                        "NIRVA_PERF",
                        "Augmentation: ${SystemClock.elapsedRealtime() - promptStart} ms"
                    )

                    Log.d(
                        "NIRVA_PERF",
                        "System prompt characters: ${systemPrompt.length}"
                    )

                    val index = _messages.value.size
                    responseIndex = index

                    _messages.value += ChatMessage(
                        text = "",
                        isUser = false,
                        status = ReplyStatus.Streaming
                    )

                    val response = localModelEngine.generate(
                        systemPrompt = systemPrompt,
                        question = trimmedQuestion,
                        onChunk = { chunk ->
                            val updatedMessages = _messages.value.toMutableList()
                            val currentMessage = updatedMessages[index]

                            updatedMessages[index] = currentMessage.copy(
                                text = currentMessage.text + chunk
                            )

                            _messages.value = updatedMessages
                        }
                    )

                    val updatedMessages = _messages.value.toMutableList()
                    updatedMessages[index] = if (response.isBlank()) {
                        updatedMessages[index].copy(
                            text = "I couldn't generate a response.",
                            status = ReplyStatus.Failed
                        )
                    } else {
                        updatedMessages[index].copy(status = ReplyStatus.Complete)
                    }
                    _messages.value = updatedMessages
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NIRVA_MODEL", "Generation failed", e)

                val errorMessage = ChatMessage(
                    text = "Unable to complete the response. Please restart NIRVA.",
                    isUser = false,
                    status = ReplyStatus.Failed
                )

                val index = responseIndex

                if (index != null) {
                    val updatedMessages = _messages.value.toMutableList()
                    updatedMessages[index] = errorMessage
                    _messages.value = updatedMessages
                } else {
                    _messages.value += errorMessage
                }

                _isModelReady.value = false
                _modelError.value = "Generation failed. Please restart NIRVA."
            } finally {
                _isGenerating.value = false
            }
        }
    }
}


