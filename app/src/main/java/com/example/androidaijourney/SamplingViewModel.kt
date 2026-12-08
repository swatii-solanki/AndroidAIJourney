package com.example.androidaijourney

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Runs the sampler locally on made-up scores; no AI model is called.
class SamplingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(withBars(SamplingUiState()))
    val uiState: StateFlow<SamplingUiState> = _uiState.asStateFlow()

    fun onTemperatureChange(value: Float) = _uiState.update { withBars(it.copy(temperature = value)) }

    fun onTopKChange(value: Int) = _uiState.update { withBars(it.copy(topK = value)) }

    fun onTopPChange(value: Float) = _uiState.update { withBars(it.copy(topP = value)) }

    fun pick20() {
        val state = _uiState.value
        val words = shortlist(probabilities(scores, state.temperature.toDouble()), state.topK, state.topP.toDouble())
        val counts = List(20) { pick(words) }
            .groupingBy { it }.eachCount()
            .toList()
            .sortedByDescending { it.second }
        _uiState.update { it.copy(pickCounts = counts) }
    }

    // Bars show each word's chance after temperature; words cut by Top-K/Top-P are marked not kept.
    private fun withBars(state: SamplingUiState): SamplingUiState {
        val all = probabilities(scores, state.temperature.toDouble())
        val kept = shortlist(all, state.topK, state.topP.toDouble()).map { it.first }.toSet()
        return state.copy(bars = all.map { (word, p) -> WordBar(word, p, word in kept) })
    }
}
