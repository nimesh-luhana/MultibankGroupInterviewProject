package com.example.multibankgroupinterviewproject.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.multibankgroupinterviewproject.ui.feed.FeedScreen
import androidx.navigation.NavHostController
import androidx.compose.foundation.layout.fillMaxSize
import com.example.multibankgroupinterviewproject.ui.detail.DetailScreen

const val FEED_ROUTE = "feed"
const val DETAILS_ROUTE = "details/{symbol}"
const val DETAILS_SYMBOL_ARG = "symbol"

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = FEED_ROUTE,
        modifier = modifier.fillMaxSize()
    ) {
        composable(route = FEED_ROUTE) {
            FeedScreen(
                onStockSelected = { symbol ->
                    navController.navigate("details/$symbol")
                }
            )
        }

        composable(
            route = DETAILS_ROUTE,
            arguments = listOf(
                navArgument(DETAILS_SYMBOL_ARG) {
                    type = NavType.StringType
                }
            ),
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "stocks://symbol/{$DETAILS_SYMBOL_ARG}"
                }
            )
        ) {
            DetailScreen()
        }
    }
}

