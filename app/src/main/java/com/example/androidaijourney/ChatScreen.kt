package com.example.androidaijourney

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidaijourney.ui.theme.AndroidAIJourneyTheme
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@Composable
fun ChatRoot(
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ChatScreen(
        state = state,
        onPromptChange = viewModel::onPromptChange,
        onSend = viewModel::send,
        onCancel = viewModel::cancel,
        modifier = modifier,
    )
}

@Composable
fun ChatScreen(
    state: ChatUiState,
    onPromptChange: (String) -> Unit,
    onSend: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = state.prompt,
            onValueChange = onPromptChange,
            label = { Text("Prompt") },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.align(Alignment.End),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = onCancel, enabled = state.isLoading) {
                Text("Stop")
            }
            Button(
                onClick = onSend,
                enabled = !state.isLoading && state.prompt.isNotBlank(),
            ) {
                Text("Send")
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.isLoading) CircularProgressIndicator()
            state.tokenCount?.let {
                Text("Prompt tokens: $it", style = MaterialTheme.typography.labelMedium)
            }
        }

        state.error?.let {
            Text("Error: $it", color = MaterialTheme.colorScheme.error)
        }
        state.reply?.let {
            // weight(fill = false) keeps a long reply from pushing the timing line off screen.
            Text(it, modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()))
        }
        state.timeToFirstToken?.let { ttft ->
            val total = state.totalTime?.let { " · Total: ${"%.2f".format(it.inWholeMilliseconds / 1000.0)} s" }.orEmpty()
            Text("TTFT: ${ttft.inWholeMilliseconds} ms$total", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatScreenPreview() {
    AndroidAIJourneyTheme {
        ChatScreen(
            state = ChatUiState(
                prompt = "Hello",
                reply = "Hi! How can I help?",
                tokenCount = 2,
                timeToFirstToken = 420.milliseconds,
                totalTime = 1.35.seconds,
            ),
            onPromptChange = {},
            onSend = {},
            onCancel = {},
        )
    }
}
