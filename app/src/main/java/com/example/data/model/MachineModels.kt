package com.example.data.model

enum class WorkflowMode(
    val code: String,
    val motorSec: Int,
    val pumpSec: Int,
    val summary: String,
) {
    LOW("LOW", 30, 15, "Motor 30 s · Pump 15 s"),
    HIGH("HIGH", 60, 20, "Motor 60 s · Pump 20 s"),
}

enum class TelemetryFreshness {
    WAITING,
    LIVE,
    STALE,
    OFFLINE,
}

enum class SensorHealth {
    NORMAL,
    WARNING,
    FAULT,
    UNKNOWN;

    companion object {
        fun fromString(raw: String?): SensorHealth = when (raw?.trim()?.lowercase()) {
            "normal" -> NORMAL
            "warning" -> WARNING
            "fault" -> FAULT
            else -> UNKNOWN
        }
    }
}

enum class InterlockStatus {
    PASS,
    FAIL,
    UNKNOWN,
}

data class InterlockCheckItem(
    val id: String,
    val label: String,
    val status: InterlockStatus,
    val detail: String,
)

data class SensorTelemetry(
    val tcrt5000Rpm: Double? = null,
    val tcrt5000Connected: Boolean? = null,
    val tcrt5000Status: SensorHealth = SensorHealth.UNKNOWN,
    val upperHx711WeightG: Double? = null,
    val upperHx711Ready: Boolean? = null,
    val upperHx711Calibrated: Boolean? = null,
    val upperHx711Status: SensorHealth = SensorHealth.UNKNOWN,
    val hx711WeightG: Double? = null,
    val hx711Ready: Boolean? = null,
    val lowerHx711Calibrated: Boolean? = null,
    val hx711Status: SensorHealth = SensorHealth.UNKNOWN,
    val scrapDetected: Boolean? = null,
    val scrapIrRaw: Int? = null,
    val containerIrStatus: SensorHealth = SensorHealth.UNKNOWN,
    val reservoirFloatOk: Boolean? = null,
    val floatRaw: Int? = null,
    val reservoirStatus: SensorHealth = SensorHealth.UNKNOWN,
    val safetyLidClosed: Boolean? = null,
    val safetyLidDistanceCm: Double? = null,
    val doorInterlockStatus: SensorHealth = SensorHealth.UNKNOWN,
    val temperatureC: Double? = null,
    val temperatureStatus: SensorHealth = SensorHealth.UNKNOWN,
    val vibrationHigh: Boolean? = null,
    val vibrationRaw: Int? = null,
    val vibrationStatus: SensorHealth = SensorHealth.UNKNOWN,
    val estopOkHigh: Boolean? = null,
    val safetyMonitorHigh: Boolean? = null,
    val coconutFillPct: Int? = null,
)

data class ActuatorState(
    val motorRelayOn: Boolean? = null,
    val motorPwmPct: Int? = null,
    val waterPumpActive: Boolean? = null,
    val dispensingServoAngle: Int? = null,
    val emergencyStopLatched: Boolean? = null,
    val stepperDoorOpen: Boolean? = null,
    val stepperDoorPositionKnown: Boolean? = null,
)

data class MachineTelemetry(
    val mode: String = "HARDWARE",
    val connected: Boolean = false,
    val machineName: String = "Cocoflow",
    val machineId: String = "cocoflow-01",
    val firmwareVersion: String? = null,
    val state: String? = null,
    val workflowStage: String? = null,
    val workflowMode: String? = null,
    val stepDescription: String? = null,
    val targetDurationSec: Int? = null,
    val elapsedSec: Int? = null,
    val remainingSec: Int? = null,
    val motorRemainingSec: Int? = null,
    val pumpRemainingSec: Int? = null,
    val doorOpenCountdownSec: Int? = null,
    val milkTargetWeightG: Double? = null,
    val dispensedWeightG: Double? = null,
    val progressPct: Int? = null,
    val safetyOk: Boolean? = null,
    val activeFaults: List<String> = emptyList(),
    val sensors: SensorTelemetry = SensorTelemetry(),
    val actuators: ActuatorState = ActuatorState(),
    val totalCycles: Int? = null,
    val todayCompletedCount: Int? = null,
    val timestampIso: String? = null,
    val parsedTimestampMs: Long? = null,
    val receivedAtMs: Long = 0L,
)

data class TelemetrySamplePoint(
    val timeLabel: String,
    val scrapWeightG: Double?,
    val milkWeightG: Double?,
    val rpm: Double?,
    val progressPct: Int?,
)

enum class EventSeverity {
    INFO,
    WARNING,
    CRITICAL,
}

enum class EventSource(val badgeLabel: String) {
    FIREBASE_HISTORY("Firebase History"),
    LIVE_SESSION("Live Session"),
}

data class ActivityEvent(
    val id: String,
    val timestampMs: Long,
    val title: String,
    val detail: String,
    val category: String,
    val severity: EventSeverity,
    val source: EventSource = EventSource.LIVE_SESSION,
    val milkWeightG: Double? = null,
    val durationSec: Int? = null,
    val mode: String? = null,
)

data class FirebaseConfigInfo(
    val projectId: String,
    val databaseUrl: String,
    val machineId: String,
    val telemetryPath: String,
    val commandsPath: String,
    val isConfigured: Boolean,
    val missingKeys: List<String>,
    val placeholderKeysDetected: List<String> = emptyList(),
)

data class FirebaseAuthSummary(
    val isSignedIn: Boolean = false,
    val uid: String? = null,
    val email: String? = null,
    val isAnonymous: Boolean = false,
)

data class AppPreferences(
    val darkTheme: Boolean = false,
    val pauseListenerInBackground: Boolean = true,
    val notifyCycleComplete: Boolean = true,
    val notifyLowWater: Boolean = true,
    val notifyFilterReminder: Boolean = true,
    val notifySafetyFault: Boolean = true,
)
