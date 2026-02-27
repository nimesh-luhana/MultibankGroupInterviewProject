package com.example.multibankgroupinterviewproject.data

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface StockRepository {
    val stocks: SharedFlow<List<Stock>>
    val connectionStatus: StateFlow<Boolean>

    fun start()
    fun stop()
}

