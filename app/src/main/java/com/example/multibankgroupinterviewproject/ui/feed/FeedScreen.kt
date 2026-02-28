package com.example.multibankgroupinterviewproject.ui.feed

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun FeedScreen(
    onStockSelected: (String) -> Unit,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            FeedTopBar(
                isConnected = uiState.isConnected,
                onToggleClick = { viewModel.toggleFeed() }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Top
        ) {
            items(
                items = uiState.stocks,
                key = { it.symbol }
            ) { stock ->
                StockRow(
                    stock = stock,
                    onClick = { onStockSelected(stock.symbol) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeedTopBar(
    isConnected: Boolean,
    onToggleClick: () -> Unit
) {
    TopAppBar(
        title = {
            val statusText = if (isConnected) "🟢 Connected" else "🔴 Disconnected"
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        actions = {
            val buttonLabel = if (isConnected) "Stop" else "Start"
            Button(onClick = onToggleClick) {
                Text(text = buttonLabel)
            }
        }
    )
}

@Composable
private fun StockRow(
    stock: FeedStock,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val upColor = Color(0xFF2E7D32)   // green
    val downColor = Color(0xFFC62828) // red

    val (indicatorText, indicatorColor) = when (stock.direction) {
        PriceDirection.UP -> "↑" to upColor
        PriceDirection.DOWN -> "↓" to downColor
        PriceDirection.SAME -> "→" to MaterialTheme.colorScheme.onSurfaceVariant
    }

    // Base color for the flash (no alpha yet)
    val flashBaseColor = when (stock.direction) {
        PriceDirection.UP -> upColor
        PriceDirection.DOWN -> downColor
        PriceDirection.SAME -> Color.Transparent
    }

    // Animate only the alpha from 0.25 -> 0
    val flashAlpha = remember { Animatable(0f) }

    LaunchedEffect(stock.direction) {
        if (stock.direction == PriceDirection.UP || stock.direction == PriceDirection.DOWN) {
            flashAlpha.snapTo(0.25f)
            flashAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 1_000)
            )
        }
    }

    val priceBackgroundColor = flashBaseColor.copy(alpha = flashAlpha.value)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stock.symbol,
                style = MaterialTheme.typography.titleMedium
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = String.format("$%.2f", stock.price),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(priceBackgroundColor)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Text(
                text = indicatorText,
                color = indicatorColor,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

