package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import com.example.data.firebase.FirebaseSecretSanitizer
import com.example.data.model.TelemetryEvaluator
import com.example.data.model.WorkflowMode
import com.example.ui.CocoflowAppContent
import com.example.ui.viewmodel.CocoflowUiState
import com.example.ui.viewmodel.ControlFeedback
import com.example.ui.viewmodel.PendingControlAction
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CocoflowRobolectricUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun unconfiguredUiState(): CocoflowUiState {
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
    fun introCurtainDisplaysBrandingAndDismissesIntoDashboard() {
        composeRule.setContent {
            CocoflowAppContent(
                uiState = unconfiguredUiState(),
                initialIntroDismissed = false,
            )
        }

        composeRule.onNodeWithText("Smart Coconut Milk").assertIsDisplayed()
        composeRule.onNodeWithText("Extraction System").assertIsDisplayed()
        composeRule.onNodeWithTag("enter_cocoflow_button").assertIsDisplayed().performClick()

        composeRule.mainClock.advanceTimeBy(1200L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasTestTag("dashboard_secrets_auth_banner"))
        composeRule.onNodeWithTag("dashboard_secrets_auth_banner").assertIsDisplayed()
    }

    @Test
    fun bottomNavigationSwitchesAcrossAllFiveScreens() {
        composeRule.setContent {
            CocoflowAppContent(
                uiState = unconfiguredUiState(),
                initialIntroDismissed = true,
            )
        }

        composeRule.onNodeWithTag("dashboard_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_control").performClick()
        composeRule.onNodeWithTag("control_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_sensors").performClick()
        composeRule.onNodeWithTag("sensors_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_activity").performClick()
        composeRule.onNodeWithTag("activity_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
    }

    @Test
    fun machineControlRequiresConfirmationAndReportsHonestFirmwareLock() {
        var state by mutableStateOf(unconfiguredUiState())

        composeRule.setContent {
            CocoflowAppContent(
                uiState = state,
                initialIntroDismissed = true,
                onSelectMode = { mode -> state = state.copy(selectedMode = mode) },
                onRequestAction = { action -> state = state.copy(pendingAction = action) },
                onDismissPendingAction = { state = state.copy(pendingAction = null) },
                onConfirmPendingAction = {
                    state = state.copy(
                        pendingAction = null,
                        controlFeedback = ControlFeedback(
                            title = "Remote Command Unavailable — ESP32 Firmware Update Required",
                            message = "USB Serial 115200 baud only; remote actuation stays locked.",
                            isError = true,
                        ),
                    )
                },
            )
        }

        composeRule.onNodeWithTag("nav_tab_control").performClick()
        composeRule.onNodeWithTag("control_screen")
            .performScrollToNode(hasTestTag("control_interlock_checklist"))
        composeRule.onNodeWithTag("control_interlock_checklist").assertIsDisplayed()

        composeRule.onNodeWithTag("control_screen")
            .performScrollToNode(hasTestTag("mode_select_high"))
        composeRule.onNodeWithTag("mode_select_high").performClick()
        assertEquals(WorkflowMode.HIGH, state.selectedMode)

        composeRule.onNodeWithTag("control_screen")
            .performScrollToNode(hasTestTag("control_start_button"))
        composeRule.onNodeWithTag("control_start_button").performClick()

        composeRule.onNodeWithTag("confirm_control_dialog_button").assertIsDisplayed().performClick()

        composeRule.onNodeWithTag("control_screen")
            .performScrollToNode(hasTestTag("control_feedback_banner"))
        composeRule.onNodeWithTag("control_feedback_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Remote Command Unavailable — ESP32 Firmware Update Required")
            .assertIsDisplayed()
    }
}
