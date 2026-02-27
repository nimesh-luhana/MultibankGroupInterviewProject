package com.example.multibankgroupinterviewproject.data

import kotlinx.serialization.Serializable

@Serializable
data class Stock(
    val symbol: String,
    val price: Double,
    val lastPrice: Double = price, // Defaults to current price for first run
    val description: String = "Live data for $symbol"
) {
    val priceChange: PriceChange
        get() = when {
            price > lastPrice -> PriceChange.UP
            price < lastPrice -> PriceChange.DOWN
            else -> PriceChange.STABLE
        }
}

enum class PriceChange { UP, DOWN, STABLE }
