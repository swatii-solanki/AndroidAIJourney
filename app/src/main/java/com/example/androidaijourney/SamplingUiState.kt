package com.example.androidaijourney

data class SamplingUiState(
    val temperature: Float = 1f,
    val topK: Int = 6,
    val topP: Float = 1f,
    val bars: List<WordBar> = emptyList(),
    val pickCounts: List<Pair<String, Int>> = emptyList(),
)

data class WordBar(
    val word: String,
    val probability: Double,
    val kept: Boolean,
)
