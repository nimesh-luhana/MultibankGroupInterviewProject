package com.example.multibankgroupinterviewproject

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI test for FeedScreen.
 * Uses createAndroidComposeRule<MainActivity>() because FeedScreen relies on hiltViewModel(),
 * which requires an Activity with Hilt. MainActivity hosts the NavHost with FeedScreen as
 * the start destination.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class FeedScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun startButton_isDisplayedInitially() {
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Start")
            .assertIsDisplayed()
    }

    @Test
    fun clickStart_changesButtonToStop() {
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Start")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Stop")
            .assertIsDisplayed()
    }

    @Test
    fun afterStart_stockSymbolIsDisplayed() {
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Start")
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("AAPL").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("AAPL")
            .assertIsDisplayed()
    }
}
