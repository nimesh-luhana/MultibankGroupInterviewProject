package com.example.multibankgroupinterviewproject.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multibankgroupinterviewproject.data.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val stockRepository: StockRepository
) : ViewModel() {

    private val stocksWithDirection = stockRepository.stocks
        .scan(emptyList<FeedStock>()) { previousUiStocks, currentStocks ->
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
        FeedUiState(
            stocks = stocks,
            isConnected = isConnected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FeedUiState()
    )

    fun toggleFeed() {
        val currentlyConnected = stockRepository.connectionStatus.value
        if (currentlyConnected) {
            stockRepository.stop()
        } else {
            stockRepository.start()
        }
    }
}

