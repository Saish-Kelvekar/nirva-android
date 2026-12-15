package com.saish.nirva

import android.content.Context
import com.arm.aichat.AiChat
import com.arm.aichat.InferenceEngine
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.flow.collect

class LocalModelEngine(context: Context) {

    private val engine: InferenceEngine =
        AiChat.getInferenceEngine(context.applicationContext)

    private val modelFile = File(
        context.filesDir,
        "models/nirva-Q4_K_M.gguf"
    )

    suspend fun loadModel() {

        val state = withTimeout(30_000L) {
            engine.state.first {
                it is InferenceEngine.State.Initialized ||
                        it is InferenceEngine.State.ModelReady ||
                        it is InferenceEngine.State.Error
            }
        }

        when (state) {
            is InferenceEngine.State.ModelReady -> return

            is InferenceEngine.State.Initialized -> {
                engine.loadModel(modelFile.absolutePath)
            }

            is InferenceEngine.State.Error -> {
                throw state.exception
            }

            else -> error("Unexpected inference engine state")
        }
    }

    suspend fun generate(
        systemPrompt:String,question:String
    ):String{
        engine.setSystemPrompt(systemPrompt)

        val  response=StringBuilder()
        engine.sendUserPrompt(
            message=question, predictLength =200
        ).collect{
            chunk-> response.append(chunk)
        }

        return response.toString()
    }
}