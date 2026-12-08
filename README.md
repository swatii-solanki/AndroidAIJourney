# AndroidAIJourney

A day-by-day log of building AI features into an Android app.

## Day 1 – Calling an LLM from an Android app

Built an Android app that sends a prompt to Gemini and shows the response.

- Called the LLM with **Firebase AI Logic** (`generateContent`) and checked prompt size with `countTokens`
- Kept the API key out of the app: requests go through Firebase, and **App Check** (debug provider in debug builds, Play Integrity in release builds) blocks unauthorized callers
- Built the UI in **Jetpack Compose** driven by one `ChatUiState` held in a ViewModel `StateFlow`
- Showed the loading, success and error states on screen; a failed call becomes an `error` message in the state instead of crashing the app

**Key files:** `ChatViewModel.kt`, `ChatScreen.kt`, `ChatUiState.kt`, `AIJourneyApp.kt`, `AppCheckSetup.kt` (debug/release)

## Day 2 – Streaming the reply

Made Gemini's reply appear token by token instead of all at once.

- Switched to `generateContentStream()` and appended each chunk's text to the `StateFlow` the UI observes
- Measured **time to first token (TTFT)** and **total time** with `kotlin.time.TimeSource.Monotonic`, shown as `TTFT: X ms · Total: Y s` under the reply
- Disabled **Send** while a reply is streaming and added a **Stop** button that cancels the coroutine `Job`, keeping the text received so far
- Kept Day 1's prompt token count (`countTokens`); the timer starts after it, so TTFT measures only the generation request

**Key files:** `ChatViewModel.kt`, `ChatScreen.kt`, `ChatUiState.kt`
