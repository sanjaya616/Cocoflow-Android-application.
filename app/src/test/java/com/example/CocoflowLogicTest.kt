package com.example

import com.example.data.firebase.FirebaseSecretSanitizer
import com.example.data.model.ActuatorState
import com.example.data.model.InterlockStatus
import com.example.data.model.MachineTelemetry
import com.example.data.model.SensorTelemetry
import com.example.data.model.TelemetryEvaluator
import com.example.data.model.TelemetryFreshness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CocoflowLogicTest {

    @Test
    fun sanitizerRejectsPlaceholdersAndFallsBackToCocoflowDefaults() {
        val info = FirebaseSecretSanitizer.buildConfigInfo(
            rawApiKey = "YOUR_FIREBASE_WEB_API_KEY",
            rawAppId = "YOUR_WEB_APP_ID",
            rawProjectId = "your-project",
            rawDatabaseUrl = "https://your-project-default-rtdb.asia-southeast1.firebasedatabase.app",
            rawMachineId = "cocoflow-01",
        )

        assertFalse(info.isConfigured)
        assertEquals("cocoflow-d6d46", info.projectId)
        assertEquals(FirebaseSecretSanitizer.DEFAULT_DATABASE_URL, info.databaseUrl)
        assertEquals("cocoflow-01", info.machineId)
        assertEquals("/machines/cocoflow-01/telemetry", info.telemetryPath)
        assertEquals(listOf("VITE_FIREBASE_API_KEY", "VITE_FIREBASE_APP_ID"), info.missingKeys)
        assertTrue(info.placeholderKeysDetected.contains("VITE_FIREBASE_API_KEY"))
        assertTrue(info.placeholderKeysDetected.contains("VITE_FIREBASE_PROJECT_ID"))
        assertTrue(info.placeholderKeysDetected.contains("VITE_FIREBASE_DATABASE_URL"))
    }

    @Test
    fun sanitizerAcceptsValidFirebaseCredentials() {
        val info = FirebaseSecretSanitizer.buildConfigInfo(
            rawApiKey = "AIzaSyValidTestKeyExample1234567890",
            rawAppId = "1:123456789:web:abcdef123456",
            rawProjectId = "cocoflow-d6d46",
            rawDatabaseUrl = "https://cocoflow-d6d46-default-rtdb.europe-west1.firebasedatabase.app",
            rawMachineId = "cocoflow-01",
        )

        assertTrue(info.isConfigured)
        assertTrue(info.missingKeys.isEmpty())
        assertTrue(info.placeholderKeysDetected.isEmpty())
        assertEquals("cocoflow-d6d46", info.projectId)
    }

    @Test
    fun freshnessTransitionsAcrossOfflineWaitingLiveAndStale() {
        val now = 1_750_000_000_000L

        val (offlineState, offlineAge) = TelemetryEvaluator.evaluateFreshness(
            firebaseConnected = false,
            telemetry = null,
            nowMs = now,
        )
        assertEquals(TelemetryFreshness.OFFLINE, offlineState)
        assertNull(offlineAge)

        val (waitingState, _) = TelemetryEvaluator.evaluateFreshness(
            firebaseConnected = true,
            telemetry = null,
            nowMs = now,
        )
        assertEquals(TelemetryFreshness.WAITING, waitingState)

        val livePayload = MachineTelemetry(receivedAtMs = now - 2_000L)
        val (liveState, liveAge) = TelemetryEvaluator.evaluateFreshness(
            firebaseConnected = true,
            telemetry = livePayload,
            nowMs = now,
        )
        assertEquals(TelemetryFreshness.LIVE, liveState)
        assertEquals(2L, liveAge)

        val stalePayload = MachineTelemetry(receivedAtMs = now - 12_000L)
        val (staleState, staleAge) = TelemetryEvaluator.evaluateFreshness(
            firebaseConnected = true,
            telemetry = stalePayload,
            nowMs = now,
        )
        assertEquals(TelemetryFreshness.STALE, staleState)
        assertEquals(12L, staleAge)
    }

    @Test
    fun safetyChecklistEvaluatesAllSixInterlocksAccurately() {
        val unknownChecklist = TelemetryEvaluator.buildSafetyInterlockChecklist(null)
        assertEquals(6, unknownChecklist.size)
        assertTrue(unknownChecklist.all { it.status == InterlockStatus.UNKNOWN })

        val readyTelemetry = MachineTelemetry(
            safetyOk = true,
            sensors = SensorTelemetry(
                safetyLidClosed = true,
                safetyLidDistanceCm = 2.4,
                reservoirFloatOk = true,
                scrapDetected = true,
                upperHx711Ready = true,
                upperHx711Calibrated = true,
                upperHx711WeightG = 85.0,
                hx711Ready = true,
                lowerHx711Calibrated = true,
            ),
            actuators = ActuatorState(
                stepperDoorPositionKnown = true,
                stepperDoorOpen = false,
            ),
        )
        val passChecklist = TelemetryEvaluator.buildSafetyInterlockChecklist(readyTelemetry)
        assertTrue(passChecklist.all { it.status == InterlockStatus.PASS })
        assertTrue(
            TelemetryEvaluator.collectStartRejections(
                telemetry = readyTelemetry,
                freshness = TelemetryFreshness.LIVE,
            ).isEmpty(),
        )

        val unsafeTelemetry = readyTelemetry.copy(
            safetyOk = false,
            sensors = readyTelemetry.sensors.copy(
                safetyLidClosed = false,
                reservoirFloatOk = false,
                upperHx711WeightG = 18.0,
            ),
            actuators = ActuatorState(
                stepperDoorPositionKnown = true,
                stepperDoorOpen = true,
            ),
        )
        val failChecklist = TelemetryEvaluator.buildSafetyInterlockChecklist(unsafeTelemetry)
        assertEquals(InterlockStatus.FAIL, failChecklist.first { it.id == "lid" }.status)
        assertEquals(InterlockStatus.FAIL, failChecklist.first { it.id == "water" }.status)
        assertEquals(InterlockStatus.FAIL, failChecklist.first { it.id == "scrap_weight" }.status)
        assertEquals(InterlockStatus.FAIL, failChecklist.first { it.id == "door" }.status)

        val rejections = TelemetryEvaluator.collectStartRejections(
            telemetry = unsafeTelemetry,
            freshness = TelemetryFreshness.LIVE,
        )
        assertTrue(rejections.any { it.contains("Water reservoir") })
        assertTrue(rejections.any { it.contains("Safety lid") })
        assertTrue(rejections.any { it.contains("below 50 g") })
    }
}
