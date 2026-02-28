package com.example.multibankgroupinterviewproject.di

import com.example.multibankgroupinterviewproject.data.Stock
import com.example.multibankgroupinterviewproject.data.StockRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.testing.TestInstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [AppModule::class]
)
object TestStockModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder().build()

    @Provides
    @Singleton
    fun provideStockRepository(): StockRepository = FakeStockRepositoryForTest()
}

/**
 * Fake StockRepository that emits a fixed list of stocks (including AAPL) when start() is called.
 */
private class FakeStockRepositoryForTest : StockRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _stocks = MutableSharedFlow<List<Stock>>(replay = 1)
    override val stocks: SharedFlow<List<Stock>> = _stocks

    private val _connectionStatus = MutableStateFlow(false)
    override val connectionStatus: StateFlow<Boolean> = _connectionStatus

    private val testStocks = listOf(
        Stock("AAPL", 175.50),
        Stock("NVDA", 450.25),
        Stock("TSLA", 242.80)
    )

    override fun start() {
        _connectionStatus.value = true
        scope.launch {
            _stocks.emit(testStocks)
        }
    }

    override fun stop() {
        _connectionStatus.value = false
    }
}
