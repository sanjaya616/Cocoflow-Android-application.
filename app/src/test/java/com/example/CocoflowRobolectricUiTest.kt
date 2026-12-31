package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.data.firebase.FirebaseSecretSanitizer
import com.example.data.model.ActivityEvent
import com.example.data.model.ActuatorState
import com.example.data.model.EventSeverity
import com.example.data.model.EventSource
import com.example.data.model.MachineTelemetry
import com.example.data.model.SensorTelemetry
import com.example.data.model.TelemetryEvaluator
import com.example.data.model.TelemetryFreshness
import com.example.data.model.TelemetrySamplePoint
import com.example.data.model.WorkflowMode
import com.example.ui.CocoflowAppContent
import com.example.ui.viewmodel.CocoflowUiState
import com.example.ui.viewmodel.ControlFeedback
import com.example.ui.viewmodel.PendingControlAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-port")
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

    private fun configuredLiveUiState(): CocoflowUiState {
        val config = FirebaseSecretSanitizer.buildConfigInfo(
            rawApiKey = "AIzaSyConfiguredSampleKeyForUnitTest",
            rawAppId = "1:1234567890:web:abcdef123456",
            rawProjectId = "cocoflow-d6d46",
            rawDatabaseUrl = FirebaseSecretSanitizer.DEFAULT_DATABASE_URL,
            rawMachineId = "cocoflow-01",
        )
        val telemetry = MachineTelemetry(
            connected = true,
            machineName = "Cocoflow",
            machineId = "cocoflow-01",
            workflowStage = "IDLE",
            workflowMode = "LOW",
            milkTargetWeightG = 200.0,
            progressPct = 42,
            safetyOk = true,
            totalCycles = 12,
            todayCompletedCount = 3,
            timestampIso = "2026-12-30T07:50:00Z",
            sensors = SensorTelemetry(
                tcrt5000Rpm = 840.0,
                tcrt5000Connected = true,
                upperHx711WeightG = 92.5,
                upperHx711Ready = true,
                upperHx711Calibrated = true,
                hx711WeightG = 115.0,
                hx711Ready = true,
                lowerHx711Calibrated = true,
                scrapDetected = true,
                reservoirFloatOk = true,
                safetyLidClosed = true,
                safetyLidDistanceCm = 2.1,
                vibrationHigh = false,
                estopOkHigh = true,
                safetyMonitorHigh = true,
            ),
            actuators = ActuatorState(
                motorRelayOn = false,
                waterPumpActive = false,
                stepperDoorOpen = false,
                stepperDoorPositionKnown = true,
            ),
        )
        return CocoflowUiState(
            configInfo = config,
            firebaseConnected = true,
            telemetry = telemetry,
            freshness = TelemetryFreshness.LIVE,
            sampleAgeSec = 1L,
            interlockChecklist = TelemetryEvaluator.buildSafetyInterlockChecklist(telemetry),
            sampleHistory = listOf(
                TelemetrySamplePoint("07:49:50", 95.0, 60.0, 780.0, 25),
                TelemetrySamplePoint("07:49:55", 93.8, 88.0, 820.0, 34),
                TelemetrySamplePoint("07:50:00", 92.5, 115.0, 840.0, 42),
            ),
            activityEvents = listOf(
                ActivityEvent(
                    id = "hist-1",
                    timestampMs = 1_767_081_000_000L,
                    title = "LOW Extraction Cycle",
                    detail = "Completed at 200.0 g target",
                    category = "Completed",
                    severity = EventSeverity.INFO,
                    source = EventSource.FIREBASE_HISTORY,
                    milkWeightG = 200.0,
                    durationSec = 42,
                    mode = "LOW",
                ),
                ActivityEvent(
                    id = "live-2",
                    timestampMs = 1_767_081_100_000L,
                    title = "Safety Interlock Active",
                    detail = "Safety lid opened during standby",
                    category = "Fault",
                    severity = EventSeverity.CRITICAL,
                    source = EventSource.LIVE_SESSION,
                ),
            ),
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
    fun dashboardDisplaysLoadingErrorAndRetryAction() {
        var retryCount = 0
        val state = unconfiguredUiState().copy(
            isLoading = true,
            firebaseError = "Permission denied on /machines/cocoflow-01/telemetry",
        )

        composeRule.setContent {
            CocoflowAppContent(
                uiState = state,
                initialIntroDismissed = true,
                onReconnect = { retryCount++ },
            )
        }

        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasTestTag("dashboard_firebase_error_banner"))
        composeRule.onNodeWithTag("dashboard_firebase_error_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_retry_connection_button").performClick()
        assertEquals(1, retryCount)

        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasText("Subscribing to /machines/cocoflow-01/telemetry…"))
        composeRule.onNodeWithText("Subscribing to /machines/cocoflow-01/telemetry…").assertIsDisplayed()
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

        // Verify STOP ALL confirmation dialog can be opened and cancelled
        composeRule.onNodeWithTag("control_screen")
            .performScrollToNode(hasTestTag("control_stop_button"))
        composeRule.onNodeWithTag("control_stop_button").performClick()
        composeRule.onNodeWithText("Confirm Emergency STOP ALL").assertIsDisplayed()
        composeRule.onNodeWithTag("cancel_control_dialog_button").performClick()
        assertEquals(null, state.pendingAction)

        // Verify START confirmation leads to honest firmware lock feedback (never fake success)
        composeRule.onNodeWithTag("control_start_button").performClick()
        composeRule.onNodeWithTag("confirm_control_dialog_button").assertIsDisplayed().performClick()

        composeRule.onNodeWithTag("control_screen")
            .performScrollToNode(hasTestTag("control_feedback_banner"))
        composeRule.onNodeWithTag("control_feedback_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Remote Command Unavailable — ESP32 Firmware Update Required")
            .assertIsDisplayed()

        // Verify proposed secure ESP32 command schema expands with STOP priority
        composeRule.onNodeWithTag("control_screen")
            .performScrollToNode(hasTestTag("toggle_firebase_command_schema"))
        composeRule.onNodeWithTag("toggle_firebase_command_schema").performClick()
        composeRule.onNodeWithTag("control_screen")
            .performScrollToNode(hasText("Path: /machines/cocoflow-01/commands/{cmdId}", substring = true))
        composeRule.onNodeWithText("Path: /machines/cocoflow-01/commands/{cmdId}", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun sensorsScreenShowsHonestEmptyStateAndRendersLiveSamplesWhenPresent() {
        var state by mutableStateOf(unconfiguredUiState())

        composeRule.setContent {
            CocoflowAppContent(
                uiState = state,
                initialIntroDismissed = true,
            )
        }

        composeRule.onNodeWithTag("nav_tab_sensors").performClick()
        composeRule.onNodeWithTag("sensors_screen")
            .performScrollToNode(hasText("Waiting for live Firebase samples (no synthetic data)"))
        assertTrue(
            composeRule.onAllNodesWithText("Waiting for live Firebase samples (no synthetic data)")
                .fetchSemanticsNodes().isNotEmpty(),
        )

        // Now populate real telemetry samples and verify channels + samples table update
        state = configuredLiveUiState()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sensors_screen")
            .performScrollToNode(hasText("Upper HX711 Load Cell (Scrap)"))
        composeRule.onNodeWithText("Upper HX711 Load Cell (Scrap)").assertIsDisplayed()
        composeRule.onNodeWithTag("sensors_screen")
            .performScrollToNode(hasText("3 samples"))
        composeRule.onNodeWithText("3 samples").assertIsDisplayed()
    }

    @Test
    fun activityScreenShowsEmptyStateAndFiltersRealEventsByQueryAndCategory() {
        var state by mutableStateOf(unconfiguredUiState())

        composeRule.setContent {
            CocoflowAppContent(
                uiState = state,
                initialIntroDismissed = true,
            )
        }

        composeRule.onNodeWithTag("nav_tab_activity").performClick()
        composeRule.onNodeWithTag("activity_screen")
            .performScrollToNode(hasText("No recorded machine events yet"))
        composeRule.onNodeWithText("No recorded machine events yet").assertIsDisplayed()

        // Populate Firebase History + Live Session events
        state = configuredLiveUiState()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("activity_screen")
            .performScrollToNode(hasText("Firebase History"))
        composeRule.onNodeWithText("Firebase History").assertIsDisplayed()
        composeRule.onNodeWithTag("activity_screen")
            .performScrollToNode(hasText("Live Session"))
        composeRule.onNodeWithText("Live Session").assertIsDisplayed()

        // Filter to Faults only
        composeRule.onNodeWithTag("activity_screen")
            .performScrollToNode(hasTestTag("activity_filter_faults"))
        composeRule.onNodeWithTag("activity_filter_faults").performClick()
        composeRule.onNodeWithTag("activity_screen")
            .performScrollToNode(hasText("Safety Interlock Active"))
        composeRule.onNodeWithText("Safety Interlock Active").assertIsDisplayed()

        // Search narrows results
        composeRule.onNodeWithTag("activity_screen")
            .performScrollToNode(hasTestTag("activity_search_input"))
        composeRule.onNodeWithTag("activity_search_input").performTextInput("lid opened")
        composeRule.onNodeWithTag("activity_screen")
            .performScrollToNode(hasText("Safety Interlock Active"))
        composeRule.onNodeWithText("Safety Interlock Active").assertIsDisplayed()
    }

    @Test
    fun settingsScreenExposesIdentityControlsAndIntroReplay() {
        var darkSelected: Boolean? = null
        var pauseBgSelected: Boolean? = null
        var state by mutableStateOf(unconfiguredUiState())

        composeRule.setContent {
            CocoflowAppContent(
                uiState = state,
                initialIntroDismissed = true,
                onSetDarkTheme = { darkSelected = it },
                onSetPauseInBackground = { pauseBgSelected = it },
            )
        }

        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.onNodeWithTag("settings_screen")
            .performScrollToNode(hasTestTag("theme_dark_button"))
        composeRule.onNodeWithTag("theme_dark_button").performClick()
        assertEquals(true, darkSelected)

        composeRule.onNodeWithTag("settings_screen")
            .performScrollToNode(hasTestTag("settings_email_input"))
        composeRule.onNodeWithTag("pref_pause_in_background").assertIsDisplayed().performClick()
        assertEquals(false, pauseBgSelected)

        // Password visibility toggle & sign-in button state
        composeRule.onNodeWithTag("settings_screen")
            .performScrollToNode(hasTestTag("settings_signin_button"))
        composeRule.onNodeWithTag("settings_toggle_password_visibility").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("settings_signin_button").assertIsNotEnabled()

        // Enable real config -> Sign-in button becomes enabled
        state = configuredLiveUiState()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_signin_button").assertIsEnabled()

        // Verify permanent applicationId and version are displayed in Application Information
        composeRule.onNodeWithTag("settings_screen")
            .performScrollToNode(hasText("com.aistudio.cocoflow.mrxvkp"))
        composeRule.onNodeWithText("com.aistudio.cocoflow.mrxvkp").assertIsDisplayed()
        composeRule.onNodeWithText("1.0.0 (1)").assertIsDisplayed()

        // Replay intro curtain re-opens official intro overlay
        composeRule.onNodeWithTag("settings_screen")
            .performScrollToNode(hasTestTag("settings_replay_intro_button"))
        composeRule.onNodeWithTag("settings_replay_intro_button").performClick()
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("enter_cocoflow_button").assertIsDisplayed()
    }
}
