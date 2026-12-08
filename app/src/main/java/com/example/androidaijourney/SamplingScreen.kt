package com.example.androidaijourney

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidaijourney.ui.theme.AndroidAIJourneyTheme
import kotlin.math.roundToInt

@Composable
fun SamplingRoot(
    modifier: Modifier = Modifier,
    viewModel: SamplingViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SamplingScreen(
        state = state,
        onTemperatureChange = viewModel::onTemperatureChange,
        onTopKChange = viewModel::onTopKChange,
        onTopPChange = viewModel::onTopPChange,
        onPick20 = viewModel::pick20,
        modifier = modifier,
    )
}

@Composable
fun SamplingScreen(
    state: SamplingUiState,
    onTemperatureChange: (Float) -> Unit,
    onTopKChange: (Int) -> Unit,
    onTopPChange: (Float) -> Unit,
    onPick20: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("The best thing about Android is that it's ___", style = MaterialTheme.typography.titleMedium)

        Text("Temperature: ${"%.1f".format(state.temperature)}")
        Slider(value = state.temperature, onValueChange = onTemperatureChange, valueRange = 0.1f..2f)

        Text("Top-K: ${state.topK}")
        // steps = 4 gives the whole numbers 1..6.
        Slider(
            value = state.topK.toFloat(),
            onValueChange = { onTopKChange(it.roundToInt()) },
            valueRange = 1f..6f,
            steps = 4,
        )

        Text("Top-P: ${"%.2f".format(state.topP)}")
        Slider(value = state.topP, onValueChange = onTopPChange, valueRange = 0.1f..1f)

        state.bars.forEach { WordBarRow(it) }

        Button(onClick = onPick20) { Text("Pick 20 words") }
        state.pickCounts.forEach { (word, count) ->
            Text("$word × $count")
        }
    }
}

@Composable
private fun WordBarRow(bar: WordBar) {
    val color = if (bar.kept) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val textColor = if (bar.kept) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(bar.word, color = textColor, modifier = Modifier.width(96.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(bar.probability.toFloat())
                    .clip(RoundedCornerShape(4.dp))
                    .background(color),
            )
        }
        Text(
            "${"%.1f".format(bar.probability * 100)}%",
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.width(52.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SamplingScreenPreview() {
    AndroidAIJourneyTheme {
        SamplingScreen(
            state = SamplingUiState(
                topK = 3,
                bars = listOf(
                    WordBar("flexible", 0.45, true),
                    WordBar("open", 0.30, true),
                    WordBar("fun", 0.17, true),
                    WordBar("everywhere", 0.05, false),
                ),
                pickCounts = listOf("flexible" to 11, "open" to 6, "fun" to 3),
            ),
            onTemperatureChange = {},
            onTopKChange = {},
            onTopPChange = {},
            onPick20 = {},
        )
    }
}
