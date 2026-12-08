package com.example.androidaijourney

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

class ChatViewModel : ViewModel() {

    // No API key here: Firebase AI Logic authenticates through the app's Firebase project (google-services.json).
    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3.5-flash-lite")

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var streamJob: Job? = null

    fun onPromptChange(prompt: String) {
        _uiState.update { it.copy(prompt = prompt) }
    }

    fun send() {
        val prompt = _uiState.value.prompt.trim()
        if (prompt.isEmpty() || _uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true, error = null, reply = null, tokenCount = null,
                timeToFirstToken = null, totalTime = null,
            )
        }

        streamJob = viewModelScope.launch {
            try {
                val tokens = model.countTokens(prompt).totalTokens
                _uiState.update { it.copy(tokenCount = tokens) }

                // Clock starts after countTokens so TTFT measures only the generation request.
                val start = TimeSource.Monotonic.markNow()
                model.generateContentStream(prompt).collect { chunk ->
                    val text = chunk.text.orEmpty()
                    _uiState.update {
                        it.copy(
                            reply = (it.reply ?: "") + text,
                            timeToFirstToken = it.timeToFirstToken ?: start.elapsedNow(),
                        )
                    }
                }
                _uiState.update {
                    it.copy(
                        reply = it.reply ?: "(empty reply)",
                        totalTime = start.elapsedNow(),
                        isLoading = false,
                    )
                }
            } catch (e: CancellationException) {
                // Keep whatever streamed in so far; just stop the loading state.
                _uiState.update { it.copy(isLoading = false) }
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: e.toString(), isLoading = false) }
            }
        }
    }

    fun cancel() {
        streamJob?.cancel()
    }
}
