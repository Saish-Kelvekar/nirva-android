# NIRVA Native Inference Module

This module integrates llama.cpp into NIRVA for offline, on-device LLM inference on Android.

## Upstream Attribution

- Repository: https://github.com/ggml-org/llama.cpp
- Revision: `6d8a8886fa44a4a404c58ace93052ea680193981`
- Original wrapper: `examples/llama.android/lib`
- License: MIT
- Copyright: (c) 2023-2026 The ggml authors

The upstream license is preserved in the `LICENSE` file.

## NIRVA Modifications

- Adapted Gradle configuration for the NIRVA Android project.
- Configured CMake to use the pinned Git submodule.
- Restricted native builds to `arm64-v8a`.
- Changed sampling temperature to `0.0`.
- Added sampler reset between independent requests.
- Corrected generation token-position accounting.
- Enabled repeated system-prompt updates for independent RAG requests.

## Build Requirements

- Android NDK: `29.0.13113456`
- CMake: `3.31.6`
- Java: 17
- Minimum Android API: 33
- Architecture: ARM64

## Current Status

On-device model loading, grounded response generation and offline inference have been successfully smoke-tested on a physical Android device.

Model weights are not included in the Git repository.

## Known Limitations

- High response-generation latency.
- Inconsistent fact citation generation.
- Manual model installation.
- Limited runtime error recovery.
- Comprehensive automated testing is pending.