package com.example.multibankgroupinterviewproject.ui.feed

data class FeedUiState(
    val stocks: List<FeedStock> = emptyList(),
    val isConnected: Boolean = false
)

data class FeedStock(
    val symbol: String,
    val price: Double,
    val direction: PriceDirection
)

enum class PriceDirection {
    UP,
    DOWN,
    SAME
}

