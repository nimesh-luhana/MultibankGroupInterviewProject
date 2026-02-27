package com.example.multibankgroupinterviewproject.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import kotlin.random.Random

class StockRepositoryImpl(
    private val okHttpClient: OkHttpClient
) : StockRepository {

    private val json = Json { ignoreUnknownKeys = true }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _stocks = MutableSharedFlow<List<Stock>>(replay = 1)
    override val stocks: SharedFlow<List<Stock>> = _stocks.asSharedFlow()

    private val _connectionStatus = MutableStateFlow(false)
    override val connectionStatus: StateFlow<Boolean> = _connectionStatus

    private val symbols: List<String> = listOf(
        "AAPL",
        "NVDA",
        "TSLA",
        "MSFT",
        "GOOG",
        "AMZN",
        "META",
        "NFLX",
        "INTC",
        "AMD",
        "ADBE",
        "ORCL",
        "IBM",
        "UBER",
        "LYFT",
        "SHOP",
        "SQ",
        "PYPL",
        "CRM",
        "SNOW",
        "PLTR",
        "BABA",
        "NIO",
        "SPOT",
        "DIS"
    )

    private var webSocket: WebSocket? = null
    private var tickerJob: Job? = null

    override fun start() {
        if (webSocket != null) return

        val request = Request.Builder()
            .url("wss://ws.postman-echo.com/raw")
            .build()

        webSocket = okHttpClient.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: okhttp3.Response) {
                    _connectionStatus.value = true
                    startTickerLoop(webSocket)
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    scope.launch {
                        runCatching {
                            json.decodeFromString(ListSerializer(Stock.serializer()), text)
                        }.onSuccess { list ->
                            _stocks.emit(list)
                        }
                    }
                }

                override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                    onMessage(webSocket, bytes.utf8())
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    _connectionStatus.value = false
                    stopTickerLoop()
                }

                override fun onFailure(
                    webSocket: WebSocket,
                    t: Throwable,
                    response: okhttp3.Response?
                ) {
                    _connectionStatus.value = false
                    stopTickerLoop()
                }
            }
        )
    }

    override fun stop() {
        webSocket?.close(1000, "Normal closure")
        webSocket = null
        stopTickerLoop()
        _connectionStatus.value = false
    }

    private fun startTickerLoop(socket: WebSocket) {
        if (tickerJob != null) return

        var currentStocks: List<Stock> = symbols.map { symbol ->
            Stock(
                symbol = symbol,
                price = initialPriceFor(symbol)
            )
        }

        tickerJob = scope.launch {
            _stocks.emit(currentStocks)

            while (isActive && _connectionStatus.value) {
                delay(2_000L)

                currentStocks = currentStocks.map { stock ->
                    val changeFactor = 1 + Random.nextDouble(from = -0.02, until = 0.02)
                    val newPrice = (stock.price * changeFactor).coerceAtLeast(0.01)
                    stock.copy(price = newPrice)
                }

                val payload = json.encodeToString(
                    ListSerializer(Stock.serializer()),
                    currentStocks
                )

                socket.send(payload)
            }
        }
    }

    private fun stopTickerLoop() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun initialPriceFor(symbol: String): Double {
        // Simple deterministic seed by symbol hashcode for reproducible prices
        val base = (symbol.hashCode().toLong() and 0x7FFFFFFF).toDouble()
        return 50.0 + (base % 2500) / 10.0 // 50 - 300 range
    }
}

