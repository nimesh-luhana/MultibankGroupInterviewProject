package com.example.multibankgroupinterviewproject.ui.detail

data class DetailUiState(
    val symbol: String = "",
    val price: Double = 0.0,
    /**
     * null = no movement / initial, true = up, false = down
     */
    val isUp: Boolean? = null,
    val description: String = ""
)

