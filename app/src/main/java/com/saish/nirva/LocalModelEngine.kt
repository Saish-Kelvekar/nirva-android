package com.saish.nirva
import android.os.SystemClock
import android.util.Log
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
        systemPrompt: String,
        question: String,
        onChunk: (String) -> Unit = {}
    ): String {

        val startTime = SystemClock.elapsedRealtime()

        engine.setSystemPrompt(systemPrompt)

        val systemPromptEnd = SystemClock.elapsedRealtime()

        Log.d(
            "NIRVA_PERF",
            "System prompt processing: ${systemPromptEnd - startTime} ms"
        )

        val response = StringBuilder()
        var firstChunkTime: Long? = null
        var chunkCount = 0

        engine.sendUserPrompt(
            message = question,
            predictLength = 200
        ).collect { chunk ->

            if (chunk.isNotEmpty()) {
                if (firstChunkTime == null) {
                    firstChunkTime = SystemClock.elapsedRealtime()

                    Log.d(
                        "NIRVA_PERF",
                        "Time to first chunk: ${firstChunkTime!! - startTime} ms"
                    )
                }

                chunkCount++
                response.append(chunk)
                onChunk(chunk)
            }
        }

        val endTime = SystemClock.elapsedRealtime()

        Log.d(
            "NIRVA_PERF",
            "User prompt and generation: ${endTime - systemPromptEnd} ms"
        )

        Log.d(
            "NIRVA_PERF",
            "Total inference: ${endTime - startTime} ms"
        )

        Log.d("NIRVA_PERF", "Response chunks: $chunkCount")

        return response.toString()
    }
}