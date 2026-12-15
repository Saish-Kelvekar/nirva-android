\# NIRVA — Offline AI Field Guide



NIRVA is an offline, on-device AI assistant focused on Dandeli, Karnataka, India. It combines a fine-tuned small language model with Retrieval-Augmented Generation (RAG) to provide locally grounded information about tourism, wildlife, geography and outdoor activities.



The application performs knowledge retrieval and language model inference directly on Android, without requiring an internet connection, cloud API or external inference server during operation.



\## Features



\- Fully offline, on-device AI inference.

\- Domain-specific fine-tuned language model.

\- BM25-based knowledge retrieval.

\- Grounded prompt construction using verified local facts.

\- Real-time response streaming.

\- Automatic chat scrolling.

\- Minimalist dark-themed Jetpack Compose interface.

\- Model readiness and generation status indicators.

\- Basic model-loading and generation error handling.



\## Technology Stack



| Component | Technology |

|---|---|

| Programming language | Kotlin |

| UI framework | Jetpack Compose |

| UI components | Material 3 |

| Architecture | ViewModel-based MVVM |

| Reactive state management | StateFlow |

| Asynchronous programming | Kotlin Coroutines |

| JSON deserialization | Gson |

| Retrieval algorithm | BM25 |

| Base language model | Qwen2.5-0.5B-Instruct |

| Fine-tuning | LoRA |

| Model format | GGUF |

| Quantization | Q4\_K\_M |

| Inference runtime | llama.cpp |

| Native integration | Android NDK, JNI and CMake |

| Version control | Git and GitHub |



\## System Architecture



```mermaid

flowchart TD

&#x20;   A\[Jetpack Compose UI] --> B\[ChatViewModel]

&#x20;   B --> C\[BM25Retriever]

&#x20;   D\[Verified JSON Knowledge Base] --> E\[FactLoader]

&#x20;   E --> C

&#x20;   C --> F\[PromptBuilder]

&#x20;   F --> G\[LocalModelEngine]

&#x20;   G --> H\[Kotlin Inference Wrapper]

&#x20;   H --> I\[JNI Bridge]

&#x20;   I --> J\[llama.cpp]

&#x20;   K\[Quantized GGUF Model] --> J

&#x20;   J --> L\[Streaming Response]

&#x20;   L --> B

&#x20;   B -->|StateFlow| A

```



\## Retrieval-Augmented Generation



NIRVA implements a lightweight lexical RAG pipeline entirely in Kotlin.



1\. The user submits a question.

2\. The question is tokenized and expanded using predefined query terms.

3\. BM25 ranks relevant facts from the local knowledge base.

4\. The highest-ranked facts are incorporated into a grounded system prompt.

5\. The prompt and user question are passed to the local inference engine.

6\. Generated text is streamed back to the Compose interface.



The retrieval pipeline does not require embeddings, vector databases or external retrieval services.



\## Model Development

The model training, dataset preparation, evaluation and
quantization pipeline is maintained in a separate repository:

[ NIRVA — AI Engineering Repository](https://github.com/Saish-Kelvekar/NIRVA)

The language model is based on Qwen2.5-0.5B-Instruct and was adapted using LoRA fine-tuning.



The model development workflow included:



\- Collection and verification of domain-specific facts.

\- Preparation of instruction-tuning examples.

\- Behaviour-oriented training examples.

\- Fine-tuning experiments.

\- Automated evaluation and blinded human review.

\- Adapter merging.

\- GGUF conversion and quantization.

\- Local inference verification.

\- Android deployment.



The selected deployment model uses Q4\_K\_M quantization and occupies approximately 379 MiB of storage.



\## Performance Optimization



Inference latency was instrumented using Android's SystemClock and Logcat.



A compact evidence representation was introduced to reduce prompt-processing overhead while retaining retrieved facts and their identifiers.



| Metric | Before optimization | After optimization |

|---|---:|---:|

| System prompt length | 1,800 characters | 1,186 characters |

| Total inference latency | 54.03 seconds | 9.14 seconds |

| Observed latency reduction | — | 83.1% |

| Observed speedup | — | 5.91× |



These measurements represent a single-question benchmark on the development Android device. The optimized latency is the average of three runs. Results may vary depending on device hardware, thermal conditions, prompt length and generated response length.



\## Project Structure



```text

nirva-android/

├── app/

│   └── src/main/

│       ├── assets/

│       │   └── raw\_facts.json

│       └── java/com/saish/nirva/

│           ├── MainActivity.kt

│           ├── ChatViewModel.kt

│           ├── Fact.kt

│           ├── FactLoader.kt

│           ├── FactTokenizer.kt

│           ├── BM25Retriever.kt

│           ├── PromptBuilder.kt

│           ├── ModelMessage.kt

│           └── LocalModelEngine.kt

├── llama/

├── third\_party/

│   └── llama.cpp/

├── gradle/

├── build.gradle.kts

└── settings.gradle.kts

```



\## Build Requirements



\- Android Studio.

\- JDK 17 or a compatible Gradle runtime.

\- Android SDK 37.

\- Android NDK 29.0.13113456.

\- CMake 3.31.6.

\- ARM64 Android device running Android 13 or later.

\- Sufficient storage and memory for local model inference.



\## Getting Started



Clone the repository along with its native inference dependency:



```bash

git clone --recurse-submodules https://github.com/Saish-Kelvekar/nirva-android.git

cd nirva-android

```



Open the project in Android Studio, synchronize Gradle and install the debug application on a compatible Android device.



Alternatively, on Windows:



```cmd

gradlew.bat :app:installDebug

```



\### Model Provisioning



The GGUF model is not included in the Git repository or bundled with the APK.



A compatible NIRVA model file must be obtained separately and placed in the application's private storage.



For a debug installation with USB debugging enabled:



```bash

adb push nirva-Q4\_K\_M.gguf /data/local/tmp/nirva-Q4\_K\_M.gguf



adb shell run-as com.saish.nirva mkdir -p files/models



adb shell run-as com.saish.nirva cp /data/local/tmp/nirva-Q4\_K\_M.gguf files/models/nirva-Q4\_K\_M.gguf



adb shell rm /data/local/tmp/nirva-Q4\_K\_M.gguf

```



Launch the application and wait for the model readiness indicator.



After provisioning, the application can operate entirely offline.



\## Testing



Manual testing on a physical Android device covered:



\- Model initialization.

\- Knowledge retrieval and grounded generation.

\- Real-time response streaming.

\- Consecutive questions.

\- Keyboard and system bar handling.

\- Chat auto-scrolling.

\- Missing-model error handling.

\- Offline operation in airplane mode.

\- Uncertainty handling and out-of-domain questions.



\## Known Limitations



\- Model provisioning currently requires manual installation.

\- Generated factual citations are not consistently reliable.

\- Small language model capacity limits reasoning and response quality.

\- Lexical retrieval may miss semantically related questions.

\- Android support is currently limited to ARM64 devices running API 33 or later.

\- Automatic inference-engine recovery is not implemented.

\- Generation exception handling has not been independently fault-tested.

\- Comprehensive automated tests and device compatibility benchmarks remain pending.



\## Future Improvements



\- Automatic model downloading and integrity verification.

\- Semantic and hybrid retrieval.

\- Improved citation reliability.

\- Persistent conversation history.

\- Automated testing and evaluation.

\- Further inference optimization.

\- Expanded verified local knowledge base.



\## Acknowledgements



\- Qwen — base language model.

\- llama.cpp — native language model inference.

\- Android Jetpack — application architecture and UI development.



\## Developer



\*\*Saish Kelvekar\*\*



GitHub: \[Saish-Kelvekar](https://github.com/Saish-Kelvekar)



NIRVA is an independent engineering project exploring offline Android applications, small language models and on-device AI systems.


## Screenshots

| Welcome | Conversation | Offline inference |
|---|---|---|
| <img src="docs/screenshots/welcome.jpeg" width="240"> | <img src="docs/screenshots/conversation.jpeg" width="240"> | <img src="docs/screenshots/offline.jpeg" width="240"> |

| Keyboard handling | Offline conversation |
|---|---|
| <img src="docs/screenshots/keyboard.jpeg" width="240"> | <img src="docs/screenshots/offline_2.jpeg" width="240"> |

