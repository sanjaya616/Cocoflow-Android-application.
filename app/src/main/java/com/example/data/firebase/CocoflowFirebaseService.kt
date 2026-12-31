package com.example.data.firebase

import android.content.Context
import com.example.BuildConfig
import com.example.data.model.ActivityEvent
import com.example.data.model.ActuatorState
import com.example.data.model.EventSeverity
import com.example.data.model.EventSource
import com.example.data.model.FirebaseAuthSummary
import com.example.data.model.FirebaseConfigInfo
import com.example.data.model.MachineTelemetry
import com.example.data.model.SensorHealth
import com.example.data.model.SensorTelemetry
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Connects directly to the existing Cocoflow Firebase project (`cocoflow-d6d46`)
 * and Realtime Database (`/machines/cocoflow-01/telemetry`) using BuildConfig
 * values injected from `.env` / AI Studio Secrets.
 *
 * Strictly read-only for telemetry: ESP32 firmware (`member1.ino`..`member4.ino`)
 * currently communicates exclusively over USB Serial at 115200 baud and does NOT
 * have a Wi-Fi / Firebase command listener. Actuator commands are never written
 * from unverified or anonymous sessions.
 */
class CocoflowFirebaseService(context: Context) {

    companion object {
        private const val APP_NAME = "cocoflow-rtdb"
    }

    private val apiKey: String = FirebaseSecretSanitizer.clean(BuildConfig.VITE_FIREBASE_API_KEY)
    private val appId: String = FirebaseSecretSanitizer.clean(BuildConfig.VITE_FIREBASE_APP_ID)
    private val storageBucket: String = FirebaseSecretSanitizer.clean(BuildConfig.VITE_FIREBASE_STORAGE_BUCKET)
    private val senderId: String = FirebaseSecretSanitizer.clean(BuildConfig.VITE_FIREBASE_MESSAGING_SENDER_ID)

    val configInfo: FirebaseConfigInfo = FirebaseSecretSanitizer.buildConfigInfo(
        rawApiKey = BuildConfig.VITE_FIREBASE_API_KEY,
        rawAppId = BuildConfig.VITE_FIREBASE_APP_ID,
        rawProjectId = BuildConfig.VITE_FIREBASE_PROJECT_ID,
        rawDatabaseUrl = BuildConfig.VITE_FIREBASE_DATABASE_URL,
        rawMachineId = BuildConfig.VITE_FIREBASE_MACHINE_ID,
    )

    private var firebaseApp: FirebaseApp? = null
    private var firebaseAuth: FirebaseAuth? = null
    private var firebaseDatabase: FirebaseDatabase? = null

    private var connectedRef: DatabaseReference? = null
    private var connectedListener: ValueEventListener? = null
    private var telemetryRef: DatabaseReference? = null
    private var telemetryListener: ValueEventListener? = null
    private var historyQuery: Query? = null
    private var historyListener: ValueEventListener? = null
    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    private val _realtimeConnected = MutableStateFlow(false)
    val realtimeConnected: StateFlow<Boolean> = _realtimeConnected.asStateFlow()

    private val _authSummary = MutableStateFlow(FirebaseAuthSummary())
    val authSummary: StateFlow<FirebaseAuthSummary> = _authSummary.asStateFlow()

    private val _telemetry = MutableStateFlow<MachineTelemetry?>(null)
    val telemetry: StateFlow<MachineTelemetry?> = _telemetry.asStateFlow()

    private val _remoteHistory = MutableStateFlow<List<ActivityEvent>>(emptyList())
    val remoteHistory: StateFlow<List<ActivityEvent>> = _remoteHistory.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var listenersActive = false

    init {
        if (configInfo.isConfigured) {
            try {
                val existing = FirebaseApp.getApps(context).firstOrNull { it.name == APP_NAME }
                firebaseApp = existing ?: FirebaseApp.initializeApp(
                    context.applicationContext,
                    FirebaseOptions.Builder()
                        .setApiKey(apiKey)
                        .setApplicationId(appId)
                        .setProjectId(configInfo.projectId)
                        .setDatabaseUrl(configInfo.databaseUrl)
                        .apply {
                            if (storageBucket.isNotEmpty()) setStorageBucket(storageBucket)
                            if (senderId.isNotEmpty()) setGcmSenderId(senderId)
                        }
                        .build(),
                    APP_NAME,
                )
                firebaseApp?.let { app ->
                    firebaseAuth = FirebaseAuth.getInstance(app)
                    firebaseDatabase = FirebaseDatabase.getInstance(app, configInfo.databaseUrl)
                    attachAuthListener()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Firebase init failed: ${e.localizedMessage ?: "Check Firebase credentials"}"
            }
        } else {
            val suffix = if (configInfo.placeholderKeysDetected.isNotEmpty()) {
                " Replace template placeholders in AI Studio Secrets with real ${configInfo.projectId} values."
            } else {
                " Add them in AI Studio Secrets."
            }
            _errorMessage.value = "Firebase Secrets not configured (${configInfo.missingKeys.joinToString(", ")}).$suffix"
        }
    }

    private fun attachAuthListener() {
        val auth = firebaseAuth ?: return
        val listener = FirebaseAuth.AuthStateListener { fa ->
            val user = fa.currentUser
            val isVerifiedOperatorSession = user != null && !user.isAnonymous
            _authSummary.value = FirebaseAuthSummary(
                isSignedIn = isVerifiedOperatorSession,
                uid = if (isVerifiedOperatorSession) user?.uid else null,
                email = if (isVerifiedOperatorSession) user?.email else null,
                isAnonymous = user?.isAnonymous ?: false,
            )
            if (isVerifiedOperatorSession) {
                _errorMessage.value = null
                startListening()
            } else {
                stopListening()
            }
        }
        authStateListener = listener
        auth.addAuthStateListener(listener)
    }

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> {
        val auth = firebaseAuth
            ?: return Result.failure(
                IllegalStateException(
                    "Firebase is not configured. Replace placeholder Secrets (${configInfo.missingKeys.joinToString(", ")}) with real ${configInfo.projectId} credentials in AI Studio Secrets.",
                ),
            )
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter both email and password."))
        }
        _isLoading.value = true
        return try {
            auth.signInWithEmailAndPassword(email.trim(), password).await()
            _errorMessage.value = null
            Result.success(Unit)
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Sign-in failed."
            _errorMessage.value = msg
            Result.failure(Exception(msg))
        } finally {
            _isLoading.value = false
        }
    }

    fun signOut() {
        stopListening()
        firebaseAuth?.signOut()
        _telemetry.value = null
        _remoteHistory.value = emptyList()
    }

    fun startListening() {
        if (!configInfo.isConfigured || listenersActive) return
        val db = firebaseDatabase ?: return
        val user = firebaseAuth?.currentUser
        if (user == null || user.isAnonymous) {
            _realtimeConnected.value = false
            return
        }
        listenersActive = true
        _isLoading.value = true

        val cRef = db.getReference(".info/connected")
        val cListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isConnected = snapshot.getValue(Boolean::class.java) == true
                _realtimeConnected.value = isConnected
                if (isConnected) _errorMessage.value = null
            }

            override fun onCancelled(error: DatabaseError) {
                _realtimeConnected.value = false
                _errorMessage.value = error.message
            }
        }
        connectedRef = cRef
        connectedListener = cListener
        cRef.addValueEventListener(cListener)

        val tRef = db.getReference("machines/${configInfo.machineId}/telemetry")
        val tListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _isLoading.value = false
                if (!snapshot.exists()) {
                    _telemetry.value = null
                    return
                }
                _telemetry.value = parseTelemetrySnapshot(snapshot, configInfo.machineId)
                _errorMessage.value = null
            }

            override fun onCancelled(error: DatabaseError) {
                _isLoading.value = false
                _errorMessage.value = when (error.code) {
                    DatabaseError.PERMISSION_DENIED ->
                        "Firebase permission denied on /machines/${configInfo.machineId}/telemetry. Sign in with an authorized account."
                    else -> error.message
                }
            }
        }
        telemetryRef = tRef
        telemetryListener = tListener
        tRef.addValueEventListener(tListener)

        val hQuery = db.getReference("machines/${configInfo.machineId}/history").limitToLast(50)
        val hListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    _remoteHistory.value = emptyList()
                    return
                }
                val parsed = snapshot.children.mapNotNull { child ->
                    parseHistorySnapshot(child)
                }.sortedByDescending { it.timestampMs }
                _remoteHistory.value = parsed
            }

            override fun onCancelled(error: DatabaseError) {
                // History node is optional; do not override primary telemetry errors
            }
        }
        historyQuery = hQuery
        historyListener = hListener
        hQuery.addValueEventListener(hListener)
    }

    fun stopListening() {
        if (!listenersActive) return
        connectedListener?.let { connectedRef?.removeEventListener(it) }
        telemetryListener?.let { telemetryRef?.removeEventListener(it) }
        historyListener?.let { historyQuery?.removeEventListener(it) }
        connectedListener = null
        telemetryListener = null
        historyListener = null
        historyQuery = null
        listenersActive = false
        _realtimeConnected.value = false
        _isLoading.value = false
    }

    fun dispose() {
        stopListening()
        authStateListener?.let { firebaseAuth?.removeAuthStateListener(it) }
        authStateListener = null
    }

    private fun parseTelemetrySnapshot(snapshot: DataSnapshot, defaultMachineId: String): MachineTelemetry {
        val sensorsNode = snapshot.child("sensors")
        val actuatorsNode = snapshot.child("actuators")
        val timestampIso = snapshot.stringAt("timestamp")
        val parsedMs = timestampIso?.let {
            runCatching { Instant.parse(it).toEpochMilli() }.getOrNull()
        } ?: snapshot.longAt("timestampMs")

        val faults = snapshot.child("activeFaults").children.mapNotNull {
            it.getValue(String::class.java)?.takeIf { s -> s.isNotBlank() }
        }

        val sensors = SensorTelemetry(
            tcrt5000Rpm = sensorsNode.doubleAt("tcrt5000Rpm") ?: snapshot.doubleAt("rpm"),
            tcrt5000Connected = sensorsNode.boolAt("tcrt5000Connected"),
            tcrt5000Status = SensorHealth.fromString(sensorsNode.stringAt("tcrt5000Status")),
            upperHx711WeightG = sensorsNode.doubleAt("upperHx711WeightG") ?: snapshot.doubleAt("upper_g"),
            upperHx711Ready = sensorsNode.boolAt("upperHx711Ready") ?: snapshot.boolAt("upper_ok"),
            upperHx711Calibrated = sensorsNode.boolAt("upperHx711Calibrated") ?: snapshot.boolAt("upper_cal"),
            upperHx711Status = SensorHealth.fromString(sensorsNode.stringAt("upperHx711Status")),
            hx711WeightG = sensorsNode.doubleAt("hx711WeightG") ?: snapshot.doubleAt("milk_g") ?: snapshot.doubleAt("lower_g"),
            hx711Ready = sensorsNode.boolAt("hx711Ready") ?: snapshot.boolAt("lower_ok"),
            lowerHx711Calibrated = sensorsNode.boolAt("lowerHx711Calibrated") ?: snapshot.boolAt("lower_cal"),
            hx711Status = SensorHealth.fromString(sensorsNode.stringAt("hx711Status")),
            scrapDetected = sensorsNode.boolAt("scrapDetected")
                ?: sensorsNode.boolAt("containerIrDetected")
                ?: snapshot.boolAt("coconut"),
            scrapIrRaw = sensorsNode.intAt("scrapIrRaw") ?: snapshot.intAt("coconut_raw"),
            containerIrStatus = SensorHealth.fromString(sensorsNode.stringAt("containerIrStatus")),
            reservoirFloatOk = sensorsNode.boolAt("reservoirFloatOk") ?: snapshot.boolAt("water"),
            floatRaw = sensorsNode.intAt("floatRaw") ?: snapshot.intAt("float_raw"),
            reservoirStatus = SensorHealth.fromString(sensorsNode.stringAt("reservoirStatus")),
            safetyLidClosed = sensorsNode.boolAt("safetyLidClosed")
                ?: sensorsNode.boolAt("doorInterlockClosed"),
            safetyLidDistanceCm = sensorsNode.doubleAt("safetyLidDistanceCm")
                ?: sensorsNode.doubleAt("doorDistanceCm")
                ?: snapshot.doubleAt("dist_cm"),
            doorInterlockStatus = SensorHealth.fromString(sensorsNode.stringAt("doorInterlockStatus")),
            temperatureC = sensorsNode.doubleAt("temperatureC") ?: snapshot.doubleAt("temp_c"),
            temperatureStatus = SensorHealth.fromString(sensorsNode.stringAt("temperatureStatus")),
            vibrationHigh = sensorsNode.boolAt("vibrationHigh") ?: snapshot.boolAt("vibration"),
            vibrationRaw = sensorsNode.intAt("vibrationRaw") ?: snapshot.intAt("vib_raw"),
            vibrationStatus = SensorHealth.fromString(sensorsNode.stringAt("vibrationStatus")),
            estopOkHigh = sensorsNode.boolAt("estopOkHigh"),
            safetyMonitorHigh = sensorsNode.boolAt("safetyMonitorHigh"),
            coconutFillPct = sensorsNode.intAt("coconutFillPct"),
        )

        val actuators = ActuatorState(
            motorRelayOn = actuatorsNode.boolAt("motorRelayOn") ?: snapshot.boolAt("motor"),
            motorPwmPct = actuatorsNode.intAt("motorPwmPct"),
            waterPumpActive = actuatorsNode.boolAt("waterPumpActive") ?: snapshot.boolAt("pump"),
            dispensingServoAngle = actuatorsNode.intAt("dispensingServoAngle"),
            emergencyStopLatched = actuatorsNode.boolAt("emergencyStopLatched"),
            stepperDoorOpen = actuatorsNode.boolAt("stepperDoorOpen"),
            stepperDoorPositionKnown = actuatorsNode.boolAt("stepperDoorPositionKnown"),
        )

        return MachineTelemetry(
            mode = snapshot.stringAt("mode") ?: "HARDWARE",
            connected = snapshot.boolAt("connected") ?: true,
            machineName = snapshot.stringAt("machineName") ?: "Cocoflow",
            machineId = defaultMachineId,
            firmwareVersion = snapshot.stringAt("firmwareVersion"),
            state = snapshot.stringAt("state"),
            workflowStage = snapshot.stringAt("workflowStage") ?: snapshot.stringAt("phase"),
            workflowMode = snapshot.stringAt("workflowMode") ?: snapshot.stringAt("mode")?.takeIf { it == "LOW" || it == "HIGH" },
            stepDescription = snapshot.stringAt("stepDescription") ?: snapshot.stringAt("msg"),
            targetDurationSec = snapshot.intAt("targetDurationSec"),
            elapsedSec = snapshot.intAt("elapsedSec"),
            remainingSec = snapshot.intAt("remainingSec"),
            motorRemainingSec = snapshot.intAt("motorRemainingSec"),
            pumpRemainingSec = snapshot.intAt("pumpRemainingSec"),
            doorOpenCountdownSec = snapshot.intAt("doorOpenCountdownSec"),
            milkTargetWeightG = snapshot.doubleAt("milkTargetWeightG") ?: snapshot.doubleAt("targetWeightG"),
            dispensedWeightG = snapshot.doubleAt("dispensedWeightG") ?: sensors.hx711WeightG,
            progressPct = snapshot.intAt("progressPct"),
            safetyOk = snapshot.boolAt("safetyOk"),
            activeFaults = faults,
            sensors = sensors,
            actuators = actuators,
            totalCycles = snapshot.intAt("totalCycles"),
            todayCompletedCount = snapshot.intAt("todayCompletedCount"),
            timestampIso = timestampIso,
            parsedTimestampMs = parsedMs,
            receivedAtMs = System.currentTimeMillis(),
        )
    }

    private fun parseHistorySnapshot(child: DataSnapshot): ActivityEvent? {
        val key = child.key ?: return null
        val status = child.stringAt("status") ?: child.stringAt("state") ?: return null
        val tsIso = child.stringAt("timestamp")
        val tsMs = tsIso?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
            ?: child.longAt("timestampMs")
            ?: return null
        val severity = when (status.lowercase()) {
            "error", "fault" -> EventSeverity.CRITICAL
            "stopped" -> EventSeverity.WARNING
            else -> EventSeverity.INFO
        }
        return ActivityEvent(
            id = key,
            timestampMs = tsMs,
            title = child.stringAt("recipeName") ?: "Extraction Cycle ($status)",
            detail = child.stringAt("notes") ?: "Status: $status",
            category = status,
            severity = severity,
            source = EventSource.FIREBASE_HISTORY,
            milkWeightG = child.doubleAt("actualWeightG") ?: child.doubleAt("milkWeightG"),
            durationSec = child.intAt("durationSec"),
            mode = child.stringAt("workflowMode") ?: child.stringAt("mode"),
        )
    }
}

private fun DataSnapshot.stringAt(key: String): String? {
    val raw = child(key).value ?: return null
    return raw.toString().takeIf { it.isNotBlank() && it != "null" }
}

private fun DataSnapshot.boolAt(key: String): Boolean? {
    return when (val raw = child(key).value) {
        is Boolean -> raw
        is Number -> raw.toInt() != 0
        is String -> when (raw.lowercase()) {
            "true", "1" -> true
            "false", "0" -> false
            else -> null
        }
        else -> null
    }
}

private fun DataSnapshot.doubleAt(key: String): Double? {
    return when (val raw = child(key).value) {
        is Number -> raw.toDouble().takeIf { it.isFinite() }
        is String -> raw.toDoubleOrNull()?.takeIf { it.isFinite() }
        else -> null
    }
}

private fun DataSnapshot.intAt(key: String): Int? = doubleAt(key)?.toInt()

private fun DataSnapshot.longAt(key: String): Long? {
    return when (val raw = child(key).value) {
        is Number -> raw.toLong()
        is String -> raw.toLongOrNull()
        else -> null
    }
}
