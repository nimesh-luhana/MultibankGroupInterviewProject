package com.example.multibankgroupinterviewproject.ui.feed

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multibankgroupinterviewproject.data.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val stockRepository: StockRepository
) : ViewModel() {

    init {
        Log.d("FeedViewModel", "init: $this")
    }

    private val stocksWithDirection = stockRepository.stocks
        .onStart { Log.d("FeedViewModel", "stocksWithDirection: onStart") }
        .onCompletion { Log.d("FeedViewModel", "stocksWithDirection: onCompletion") }
        .scan(emptyList<FeedStock>()) { previousUiStocks, currentStocks ->
            Log.d("FeedViewModel", "stocksWithDirection: scan - processing ${currentStocks.size} stocks")
            // Build a lookup of previous prices by symbol
            val previousBySymbol = previousUiStocks.associateBy { it.symbol }

            currentStocks.map { stock ->
                val previous = previousBySymbol[stock.symbol]
                val direction = when {
                    previous == null -> PriceDirection.SAME
                    stock.price > previous.price -> PriceDirection.UP
                    stock.price < previous.price -> PriceDirection.DOWN
                    else -> PriceDirection.SAME
                }

                FeedStock(
                    symbol = stock.symbol,
                    price = stock.price,
                    direction = direction
                )
            }
                // Sort by price descending so highest is always at the top
                .sortedByDescending { it.price }
        }

    val uiState = combine(
        stocksWithDirection,
        stockRepository.connectionStatus
    ) { stocks, isConnected ->
        Log.d("FeedViewModel", "uiState: combine - stocks: ${stocks.size}, isConnected: $isConnected")
        FeedUiState(
            stocks = stocks,
            isConnected = isConnected
        )
    }
        .onStart { Log.d("FeedViewModel", "uiState: onStart") }
        .onCompletion { Log.d("FeedViewModel", "uiState: onCompletion") }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FeedUiState()
        )

    fun toggleFeed() {
        val currentlyConnected = stockRepository.connectionStatus.value
        Log.d("FeedViewModel", "toggleFeed: currentlyConnected=$currentlyConnected")
        if (currentlyConnected) {
            stockRepository.stop()
        } else {
            stockRepository.start()
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("FeedViewModel", "onCleared: $this")
    }
}
