package com.example.multibankgroupinterviewproject.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun DetailScreen(
    viewModel: DetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
        ) {
            Text(
                text = state.symbol,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            val arrow = when (state.isUp) {
                true -> "↑"
                false -> "↓"
                null -> ""
            }
            val upColor = Color(0xFF2E7D32)
            val downColor = Color(0xFFC62828)

            val arrowColor = when (state.isUp) {
                true -> upColor
                false -> downColor
                null -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Text(
                text = buildString {
                    append(String.format("$%.2f", state.price))
                    if (arrow.isNotEmpty()) {
                        append(" ")
                        append(arrow)
                    }
                },
                style = MaterialTheme.typography.headlineSmall,
                color = arrowColor,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = state.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

