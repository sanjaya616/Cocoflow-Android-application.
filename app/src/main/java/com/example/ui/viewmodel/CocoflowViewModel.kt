package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.CocoflowFirebaseService
import com.example.data.model.ActivityEvent
import com.example.data.model.AppPreferences
import com.example.data.model.EventSeverity
import com.example.data.model.FirebaseAuthSummary
import com.example.data.model.FirebaseConfigInfo
import com.example.data.model.MachineTelemetry
import com.example.data.model.TelemetryFreshness
import com.example.data.model.TelemetrySamplePoint
import com.example.data.model.WorkflowMode
import com.example.data.preferences.PreferencesRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PendingControlAction(
    val title: String,
    val description: String,
    val confirmLabel: String,
    val isDestructive: Boolean,
) {
    START_CYCLE(
        title = "Confirm Start Cycle",
        description = "Verify safety lid is closed, water is available, coconut scrap ≥ 50 g is loaded, and dispensing door is closed before starting.",
        confirmLabel = "Verify & Request Start",
        isDestructive = false,
    ),
    STOP_ALL(
        title = "Confirm Emergency STOP ALL",
        description = "STOP requests immediately halt the 775 motor, water pump, and close the dispensing door with highest priority.",
        confirmLabel = "Confirm STOP ALL",
        isDestructive = true,
    ),
    DOOR_OPEN(
        title = "Confirm Dispensing Door OPEN",
        description = "Opening the dispensing stepper moves the door open-loop without a physical limit switch.",
        confirmLabel = "Verify Door Open",
        isDestructive = false,
    ),
    DOOR_CLOSE(
        title = "Confirm Dispensing Door CLOSE",
        description = "Closing the dispensing stepper commands the door to home position (estimated by step count).",
        confirmLabel = "Verify Door Close",
        isDestructive = false,
    ),
}

data class ControlFeedback(
    val title: String,
    val message: String,
    val isError: Boolean,
)

data class CocoflowUiState(
    val configInfo: FirebaseConfigInfo,
    val authSummary: FirebaseAuthSummary = FirebaseAuthSummary(),
    val firebaseConnected: Boolean = false,
    val isLoading: Boolean = false,
    val firebaseError: String? = null,
    val telemetry: MachineTelemetry? = null,
    val freshness: TelemetryFreshness = TelemetryFreshness.WAITING,
    val sampleAgeSec: Long? = null,
    val sampleHistory: List<TelemetrySamplePoint> = emptyList(),
    val activityEvents: List<ActivityEvent> = emptyList(),
    val selectedMode: WorkflowMode = WorkflowMode.LOW,
    val pendingAction: PendingControlAction? = null,
    val controlFeedback: ControlFeedback? = null,
    val preferences: AppPreferences = AppPreferences(),
    val unreadAlertCount: Int = 0,
    val toastMessage: String? = null,
)

class CocoflowViewModel(application: Application) : AndroidViewModel(application) {

    private val firebaseService = CocoflowFirebaseService(application.applicationContext)
    private val prefsRepository = PreferencesRepository(application.applicationContext)

    private val clockMs = MutableStateFlow(System.currentTimeMillis())
    private val sampleHistory = MutableStateFlow<List<TelemetrySamplePoint>>(emptyList())
    private val sessionEvents = MutableStateFlow<List<ActivityEvent>>(emptyList())
    private val selectedMode = MutableStateFlow(WorkflowMode.LOW)
    private val pendingAction = MutableStateFlow<PendingControlAction?>(null)
    private val controlFeedback = MutableStateFlow<ControlFeedback?>(null)
    private val acknowledgedAlertsCount = MutableStateFlow(0)
    private val toastMessage = MutableStateFlow<String?>(null)

    private var lastObservedStage: String? = null
    private var lastObservedFaults: List<String> = emptyList()
    private var lastObservedConnected: Boolean? = null

    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    init {
        viewModelScope.launch {
            while (true) {
                clockMs.value = System.currentTimeMillis()
                delay(1000L)
            }
        }

        viewModelScope.launch {
            firebaseService.realtimeConnected.collect { connected ->
                if (lastObservedConnected != null && lastObservedConnected != connected) {
                    recordSessionEvent(
                        title = if (connected) "Firebase Realtime Database Connected" else "Firebase Link Disconnected",
                        detail = if (connected) {
                            "Subscribed to ${firebaseService.configInfo.telemetryPath}"
                        } else {
                            "Waiting for network or Firebase Realtime Database reconnection"
                        },
                        category = if (connected) "Connection" else "Offline",
                        severity = if (connected) EventSeverity.INFO else EventSeverity.WARNING,
                    )
                }
                lastObservedConnected = connected
            }
        }

        viewModelScope.launch {
            firebaseService.telemetry.collect { payload ->
                if (payload == null) return@collect
                val label = timeFormatter.format(Date(payload.parsedTimestampMs ?: payload.receivedAtMs))
                val nextPoint = TelemetrySamplePoint(
                    timeLabel = label,
                    scrapWeightG = payload.sensors.upperHx711WeightG,
                    milkWeightG = payload.sensors.hx711WeightG,
                    rpm = payload.sensors.tcrt5000Rpm,
                    progressPct = payload.progressPct,
                )
                sampleHistory.value = (sampleHistory.value + nextPoint).takeLast(60)

                val currentStage = payload.workflowStage ?: payload.state
                if (currentStage != null && currentStage != lastObservedStage) {
                    if (lastObservedStage != null || currentStage != "IDLE") {
                        recordSessionEvent(
                            title = "Stage: $currentStage",
                            detail = payload.stepDescription ?: "Machine entered $currentStage state",
                            category = currentStage,
                            severity = if (currentStage.equals("FAULT", ignoreCase = true) ||
                                currentStage.equals("ERROR", ignoreCase = true)
                            ) {
                                EventSeverity.CRITICAL
                            } else {
                                EventSeverity.INFO
                            },
                            milkWeightG = payload.sensors.hx711WeightG,
                            mode = payload.workflowMode,
                        )
                    }
                    lastObservedStage = currentStage
                }

                if (payload.activeFaults != lastObservedFaults && payload.activeFaults.isNotEmpty()) {
                    recordSessionEvent(
                        title = "Safety Interlock Active",
                        detail = payload.activeFaults.joinToString(" · "),
                        category = "Fault",
                        severity = EventSeverity.CRITICAL,
                    )
                }
                lastObservedFaults = payload.activeFaults
            }
        }
    }

    private data class CoreTelemetryTuple(
        val auth: FirebaseAuthSummary,
        val connected: Boolean,
        val loading: Boolean,
        val error: String?,
        val telemetry: MachineTelemetry?,
    )

    private data class UiAuxiliaryTuple(
        val clock: Long,
        val samples: List<TelemetrySamplePoint>,
        val remoteHistory: List<ActivityEvent>,
        val localEvents: List<ActivityEvent>,
        val mode: WorkflowMode,
    )

    private data class InteractionTuple(
        val pending: PendingControlAction?,
        val feedback: ControlFeedback?,
        val prefs: AppPreferences,
        val ackCount: Int,
        val toast: String?,
    )

    private val coreFlow = combine(
        firebaseService.authSummary,
        firebaseService.realtimeConnected,
        firebaseService.isLoading,
        firebaseService.errorMessage,
        firebaseService.telemetry,
    ) { auth, connected, loading, error, telemetry ->
        CoreTelemetryTuple(auth, connected, loading, error, telemetry)
    }

    private val auxFlow = combine(
        clockMs,
        sampleHistory,
        firebaseService.remoteHistory,
        sessionEvents,
        selectedMode,
    ) { clock, samples, remoteHistory, localEvents, mode ->
        UiAuxiliaryTuple(clock, samples, remoteHistory, localEvents, mode)
    }

    private val interactionFlow = combine(
        pendingAction,
        controlFeedback,
        prefsRepository.preferencesFlow,
        acknowledgedAlertsCount,
        toastMessage,
    ) { pending, feedback, prefs, ackCount, toast ->
        InteractionTuple(pending, feedback, prefs, ackCount, toast)
    }

    val uiState: StateFlow<CocoflowUiState> = combine(
        coreFlow,
        auxFlow,
        interactionFlow,
    ) { core, aux, inter ->
        val refTimeMs = core.telemetry?.parsedTimestampMs ?: core.telemetry?.receivedAtMs
        val ageMs = refTimeMs?.let { (aux.clock - it).coerceAtLeast(0L) }
        val freshness = when {
            !core.connected && core.telemetry == null -> TelemetryFreshness.OFFLINE
            core.telemetry == null -> TelemetryFreshness.WAITING
            !core.connected -> TelemetryFreshness.OFFLINE
            ageMs != null && ageMs < 5_000L -> TelemetryFreshness.LIVE
            else -> TelemetryFreshness.STALE
        }

        val combinedEvents = (aux.remoteHistory + aux.localEvents)
            .distinctBy { it.id }
            .sortedByDescending { it.timestampMs }

        val activeAlertTotal = (core.telemetry?.activeFaults?.size ?: 0) +
            combinedEvents.count { it.severity == EventSeverity.CRITICAL }
        val unread = (activeAlertTotal - inter.ackCount).coerceAtLeast(0)

        CocoflowUiState(
            configInfo = firebaseService.configInfo,
            authSummary = core.auth,
            firebaseConnected = core.connected,
            isLoading = core.loading,
            firebaseError = core.error,
            telemetry = core.telemetry,
            freshness = freshness,
            sampleAgeSec = ageMs?.div(1000L),
            sampleHistory = aux.samples,
            activityEvents = combinedEvents,
            selectedMode = aux.mode,
            pendingAction = inter.pending,
            controlFeedback = inter.feedback,
            preferences = inter.prefs,
            unreadAlertCount = unread,
            toastMessage = inter.toast,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CocoflowUiState(configInfo = firebaseService.configInfo),
    )

    private fun recordSessionEvent(
        title: String,
        detail: String,
        category: String,
        severity: EventSeverity,
        milkWeightG: Double? = null,
        mode: String? = null,
    ) {
        val now = System.currentTimeMillis()
        val entry = ActivityEvent(
            id = "local-$now-${title.hashCode()}",
            timestampMs = now,
            title = title,
            detail = detail,
            category = category,
            severity = severity,
            milkWeightG = milkWeightG,
            mode = mode,
        )
        sessionEvents.value = (listOf(entry) + sessionEvents.value).take(50)
    }

    fun onAppForeground() {
        firebaseService.startListening()
    }

    fun onAppBackground() {
        firebaseService.stopListening()
    }

    fun selectMode(mode: WorkflowMode) {
        selectedMode.value = mode
    }

    fun requestControlAction(action: PendingControlAction) {
        pendingAction.value = action
    }

    fun dismissPendingAction() {
        pendingAction.value = null
    }

    fun confirmPendingAction() {
        val action = pendingAction.value ?: return
        pendingAction.value = null
        val state = uiState.value
        val telemetry = state.telemetry

        if (action == PendingControlAction.START_CYCLE) {
            val safetyRejections = buildList {
                if (telemetry == null || state.freshness == TelemetryFreshness.OFFLINE) {
                    add("Machine is offline or no live ESP32 telemetry has been received.")
                } else {
                    if (telemetry.safetyOk != true) {
                        if (telemetry.activeFaults.isNotEmpty()) {
                            addAll(telemetry.activeFaults)
                        } else {
                            add("ESP32 start interlocks are not confirmed ready.")
                        }
                    }
                    if (telemetry.sensors.reservoirFloatOk == false) {
                        add("Water reservoir reports LOW / EMPTY.")
                    }
                    if (telemetry.sensors.safetyLidClosed == false) {
                        add("Safety lid is OPEN.")
                    }
                    if (telemetry.sensors.scrapDetected == false) {
                        add("Coconut scrap IR has not detected scrap.")
                    }
                    val upperG = telemetry.sensors.upperHx711WeightG
                    if (upperG == null || upperG < 50.0) {
                        add("Upper load cell scrap weight is below 50 g or unavailable.")
                    }
                    if (telemetry.sensors.hx711Ready != true) {
                        add("Lower HX711 milk scale is not ready.")
                    }
                }
            }.distinct()

            if (safetyRejections.isNotEmpty()) {
                controlFeedback.value = ControlFeedback(
                    title = "Start Rejected — Safety & Firmware Interlock",
                    message = safetyRejections.joinToString("\n• ", prefix = "• ") +
                        "\n\nAdditionally, remote Firebase commands are not yet supported by the ESP32 firmware (USB Serial 115200 baud only).",
                    isError = true,
                )
                showToast("Start blocked by safety interlock & firmware transport")
                return
            }
        }

        // Honest hardware status: ESP32 firmware currently has no Wi-Fi/Firebase command listener.
        controlFeedback.value = ControlFeedback(
            title = "Remote Command Unavailable — ESP32 Firmware Update Required",
            message = "The current ESP32 sketches (member1.ino–member4.ino) only accept commands over USB Serial at 115200 baud. " +
                "To keep the machine safe, Cocoflow Mobile will not simulate a successful '${action.confirmLabel}' action. " +
                "Add a Wi-Fi + authenticated Firebase RTDB listener on /machines/${state.configInfo.machineId}/commands with independent ESP32 interlock checks before enabling remote actuation.",
            isError = true,
        )
        showToast("Remote actuation locked until ESP32 Firebase listener is installed")
    }

    fun clearControlFeedback() {
        controlFeedback.value = null
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            val result = firebaseService.signInWithEmail(email, password)
            result.onSuccess {
                showToast("Signed in to Cocoflow Firebase (${firebaseService.configInfo.projectId})")
            }.onFailure { err ->
                showToast(err.message ?: "Firebase sign-in failed")
            }
        }
    }

    fun signOutFirebase() {
        firebaseService.signOut()
        showToast("Signed out of Cocoflow Firebase")
    }

    fun reconnectFirebase() {
        firebaseService.stopListening()
        firebaseService.startListening()
        showToast("Refreshing Firebase Realtime Database listener")
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setDarkTheme(enabled)
        }
    }

    fun updateNotificationPrefs(
        cycleComplete: Boolean? = null,
        lowWater: Boolean? = null,
        filterReminder: Boolean? = null,
        safetyFault: Boolean? = null,
    ) {
        viewModelScope.launch {
            prefsRepository.updateNotificationSetting(
                cycleComplete = cycleComplete,
                lowWater = lowWater,
                filterReminder = filterReminder,
                safetyFault = safetyFault,
            )
        }
    }

    fun acknowledgeAllAlerts() {
        val current = uiState.value
        val total = (current.telemetry?.activeFaults?.size ?: 0) +
            current.activityEvents.count { it.severity == EventSeverity.CRITICAL }
        acknowledgedAlertsCount.value = total
    }

    fun showToast(message: String) {
        toastMessage.value = message
        viewModelScope.launch {
            delay(3500L)
            if (toastMessage.value == message) {
                toastMessage.value = null
            }
        }
    }

    override fun onCleared() {
        firebaseService.dispose()
        super.onCleared()
    }
}
