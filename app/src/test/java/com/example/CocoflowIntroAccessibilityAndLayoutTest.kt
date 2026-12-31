package com.example

import android.provider.Settings
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import com.example.data.firebase.FirebaseSecretSanitizer
import com.example.data.model.TelemetryEvaluator
import com.example.ui.CocoflowAppContent
import com.example.ui.viewmodel.CocoflowUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CocoflowIntroAccessibilityAndLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleState(): CocoflowUiState {
        val config = FirebaseSecretSanitizer.buildConfigInfo(
            rawApiKey = "YOUR_FIREBASE_WEB_API_KEY",
            rawAppId = "YOUR_WEB_APP_ID",
            rawProjectId = "your-project",
            rawDatabaseUrl = "https://your-project-default-rtdb.asia-southeast1.firebasedatabase.app",
            rawMachineId = "cocoflow-01",
        )
        return CocoflowUiState(
            configInfo = config,
            interlockChecklist = TelemetryEvaluator.buildSafetyInterlockChecklist(null),
        )
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h470dp-port")
    fun compactPortraitViewportShowsIntroCtaWithoutClipping() {
        composeRule.setContent {
            CocoflowAppContent(
                uiState = sampleState(),
                initialIntroDismissed = false,
            )
        }

        composeRule.onNodeWithText("Smart Coconut Milk").assertIsDisplayed()
        composeRule.onNodeWithTag("enter_cocoflow_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(1200L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_screen").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w800dp-h360dp-land")
    fun landscapeViewportRendersIntroAndTransitionsToNavigationRailLayout() {
        composeRule.setContent {
            CocoflowAppContent(
                uiState = sampleState(),
                initialIntroDismissed = false,
            )
        }

        composeRule.onNodeWithText("Smart Coconut Milk").assertIsDisplayed()
        composeRule.onNodeWithTag("enter_cocoflow_button").performClick()
        composeRule.mainClock.advanceTimeBy(1200L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_screen").assertIsDisplayed()
    }

    @Test
    fun swipeUpDismissesIntroCurtainIntoDashboard() {
        composeRule.setContent {
            CocoflowAppContent(
                uiState = sampleState(),
                initialIntroDismissed = false,
            )
        }

        composeRule.onNodeWithText("Smart Coconut Milk").assertIsDisplayed()
        composeRule.onNodeWithTag("enter_cocoflow_button").performTouchInput {
            swipeUp()
        }
        composeRule.mainClock.advanceTimeBy(1200L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_screen").assertIsDisplayed()
    }

    @Test
    fun reducedMotionAccessibilitySnapsIntroImmediatelyAndDismissesCleanly() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        Settings.Global.putFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            0f,
        )

        composeRule.setContent {
            CocoflowAppContent(
                uiState = sampleState(),
                initialIntroDismissed = false,
            )
        }

        composeRule.onNodeWithText("Smart Coconut Milk").assertIsDisplayed()
        composeRule.onNodeWithTag("enter_cocoflow_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_screen").assertIsDisplayed()
    }
}
