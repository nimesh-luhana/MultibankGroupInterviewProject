package com.example.multibankgroupinterviewproject.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multibankgroupinterviewproject.data.StockRepository
import com.example.multibankgroupinterviewproject.ui.navigation.DETAILS_SYMBOL_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val stockRepository: StockRepository
) : ViewModel() {

    private val symbol: String =
        checkNotNull(savedStateHandle[DETAILS_SYMBOL_ARG]) {
            "Symbol argument is required for DetailViewModel"
        }

    private val baseDescription: String =
        "Live price feed and details for $symbol."

    private val selectedStockFlow = stockRepository.stocks
        .map { stocks -> stocks.firstOrNull { it.symbol == symbol } }
        .filterNotNull()

    val uiState = selectedStockFlow
        .scan(
            DetailUiState(
                symbol = symbol,
                price = 0.0,
                isUp = null,
                description = baseDescription
            )
        ) { previous, current ->
            val isUp = when {
                previous.price == 0.0 -> null
                current.price > previous.price -> true
                current.price < previous.price -> false
                else -> previous.isUp
            }

            previous.copy(
                price = current.price,
                isUp = isUp
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState(
                symbol = symbol,
                price = 0.0,
                isUp = null,
                description = baseDescription
            )
        )
}

