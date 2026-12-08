package com.example.androidaijourney

data class ChatUiState(
    val prompt: String = "",
    val reply: String? = null,
    val tokenCount: Int? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)