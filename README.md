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

## Day 3 – Sampling: temperature, Top-K and Top-P

Built a playground screen that shows how a model picks its next word, using made-up scores for "The best thing about Android is that it's ___".

- Turned scores into probabilities with **softmax**, dividing by the **temperature** first (low = the favourite almost always wins, high = unlikely words get a real chance)
- Cut the list with **Top-K** (keep the best K words) and **Top-P** (stop once the total reaches P), then rescaled what was left to add up to 1
- Picked a word with a weighted random draw; a **Pick 20 words** button shows how often each word wins
- Sliders update the bars live, words cut by Top-K/Top-P are greyed out, and state lives in a ViewModel `StateFlow`; no AI model is called
- Unit tests check that probabilities add up to 1 and that Top-K = 1 always picks "flexible"
- Note: Gemini 3.x and later ignore these settings; open models like Gemma still use them

**Key files:** `Sampler.kt`, `SamplingViewModel.kt`, `SamplingScreen.kt`, `SamplingUiState.kt`, `SamplerTest.kt`
