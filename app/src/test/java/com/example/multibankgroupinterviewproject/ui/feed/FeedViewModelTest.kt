package com.example.multibankgroupinterviewproject.ui.feed

import com.example.multibankgroupinterviewproject.data.Stock
import com.example.multibankgroupinterviewproject.data.StockRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import kotlinx.coroutines.test.runCurrent
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `uiState sorts stocks by price descending`() = runTest {
        val stocksFlow = MutableSharedFlow<List<Stock>>(replay = 1)
        val connectionFlow = MutableStateFlow(false)

        val repository = mockk<StockRepository>()
        every { repository.stocks } returns stocksFlow
        every { repository.connectionStatus } returns connectionFlow

        val viewModel = FeedViewModel(repository)

        // 1. Start collecting the state in the background to 'wake up' the StateFlow
        val collectJob = launch(UnconfinedTestDispatcher()) {
            viewModel.uiState.collect {}
        }

        val unsorted = listOf(
            Stock(symbol = "AAA", price = 100.0),
            Stock(symbol = "BBB", price = 150.0),
            Stock(symbol = "CCC", price = 120.0)
        )

        // 2. Emit the data
        stocksFlow.emit(unsorted)

        // 3. Force the dispatcher to execute the sorting logic
        runCurrent()

        // 4. Sample the state
        val state = viewModel.uiState.value
        val prices = state.stocks.map { it.price }

        // 5. Clean up the collection job
        collectJob.cancel()

        assertEquals(listOf(150.0, 120.0, 100.0), prices)
    }

    @Test
    fun `toggleFeed starts and stops repository`() = runTest {
        val stocksFlow = MutableSharedFlow<List<Stock>>(replay = 1)
        val connectionFlow = MutableStateFlow(false)

        val repository = mockk<StockRepository>(relaxed = true)
        every { repository.stocks } returns stocksFlow
        every { repository.connectionStatus } returns connectionFlow

        val viewModel = FeedViewModel(repository)

        // Initially disconnected; toggle should start the feed
        viewModel.toggleFeed()
        verify(exactly = 1) { repository.start() }

        // Simulate now-connected state
        connectionFlow.value = true

        // Now connected; toggle should stop the feed
        viewModel.toggleFeed()
        verify(exactly = 1) { repository.stop() }
    }
}

