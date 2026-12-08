package com.example.androidaijourney

import kotlin.time.Duration

data class ChatUiState(
    val prompt: String = "",
    val reply: String? = null,
    val tokenCount: Int? = null,
    val timeToFirstToken: Duration? = null,
    val totalTime: Duration? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)