package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MachineTelemetry
import com.example.data.model.SensorHealth
import com.example.data.model.TelemetryFreshness
import com.example.ui.components.CocoflowAnimatedSection
import com.example.ui.components.CocoflowBannerHeader
import com.example.ui.components.CocoflowCard
import com.example.ui.components.CocoflowInsetBox
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TelemetryFreshnessBanner
import com.example.ui.components.TelemetryMetricTile
import com.example.ui.theme.CocoflowThemeTokens
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.CocoflowUiState

private data class ReadingCardData(
    val label: String,
    val value: String,
    val detail: String,
    val health: SensorHealth,
)

@Composable
fun DashboardScreen(
    uiState: CocoflowUiState,
    onOpenControl: () -> Unit,
    onOpenSettings: () -> Unit,
    onRetryConnection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    val telemetry = uiState.telemetry
    val isOnline = uiState.firebaseConnected && uiState.freshness == TelemetryFreshness.LIVE

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Dark Forest Hero Header matching DashboardPage.tsx
        item {
            CocoflowAnimatedSection(delayMillis = 0) {
                CocoflowBannerHeader(
                    eyebrow = "COCONUT MILK DISPENSER",
                    title = "Workflow dashboard",
                    subtitle = "${telemetry?.machineName ?: "Cocoflow"} · ID: ${uiState.configInfo.machineId} · Stage: ${telemetry?.workflowStage ?: telemetry?.state ?: "Waiting for data"}",
                    eyebrowIcon = Icons.Rounded.Bolt,
                    trailing = {
                        StatusPillBadge(
                            text = if (isOnline) "ONLINE" else "OFFLINE",
                            tone = if (isOnline) PillTone.OK else PillTone.FAULT,
                            pulse = isOnline,
                        )
                    },
                )
            }
        }

        // Quick Action + Selected Mode Row
        item {
            CocoflowAnimatedSection(delayMillis = 50) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "SELECTED MODE",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.muted,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = telemetry?.workflowMode ?: "N/A",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.heading,
                            )
                        }
                    }
                    Button(
                        onClick = onOpenControl,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.bannerBg,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier
                            .height(58.dp)
                            .testTag("dashboard_open_control_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Control", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        // Dedicated Red Firebase Error Card with Retry Action
        if (uiState.firebaseError != null) {
            item {
                CocoflowAnimatedSection(delayMillis = 70) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.faultBg,
                        border = BorderStroke(1.dp, colors.faultBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_firebase_error_banner"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = colors.faultText,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Firebase Realtime Connection Error",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.faultText,
                                )
                            }
                            Text(
                                text = uiState.firebaseError,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.heading,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onRetryConnection,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.bannerBg,
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier.testTag("dashboard_retry_connection_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retry", style = MaterialTheme.typography.labelLarge)
                                }
                                OutlinedButton(
                                    onClick = onOpenSettings,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colors.faultBorder),
                                ) {
                                    Text("Settings", color = colors.faultText, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Amber Missing / Placeholder Secrets or Auth Notice
        if (!uiState.configInfo.isConfigured || !uiState.authSummary.isSignedIn) {
            item {
                CocoflowAnimatedSection(delayMillis = 80) {
                    val hasPlaceholders = uiState.configInfo.placeholderKeysDetected.isNotEmpty()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.warnBg,
                        border = BorderStroke(1.dp, colors.warnBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_secrets_auth_banner"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    tint = colors.warnText,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = when {
                                        !uiState.configInfo.isConfigured && hasPlaceholders ->
                                            "Replace Placeholder Firebase Secrets"
                                        !uiState.configInfo.isConfigured ->
                                            "Firebase Secrets Needed"
                                        else ->
                                            "Sign In Required for Live Telemetry"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.warnText,
                                )
                            }
                            Text(
                                text = when {
                                    !uiState.configInfo.isConfigured && hasPlaceholders ->
                                        "Detected placeholder values for ${uiState.configInfo.placeholderKeysDetected.joinToString(", ")}. Update these in AI Studio Secrets with your real ${uiState.configInfo.projectId} Firebase keys. No synthetic readings are shown."
                                    !uiState.configInfo.isConfigured ->
                                        "Add ${uiState.configInfo.missingKeys.joinToString(", ")} in AI Studio Secrets to connect to project ${uiState.configInfo.projectId}. No synthetic readings are shown."
                                    else ->
                                        "Database rules on ${uiState.configInfo.projectId} require authentication (auth != null). Sign in with Email & Password in Settings to stream ${uiState.configInfo.telemetryPath}."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.heading,
                            )
                            Button(
                                onClick = onOpenSettings,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.bannerBg,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier.testTag("dashboard_open_settings_auth_button"),
                            ) {
                                Text("Open Firebase Settings", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Loading Indicator while connecting
        if (uiState.isLoading) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = colors.accentTeal,
                    )
                    Text(
                        text = "Subscribing to ${uiState.configInfo.telemetryPath}…",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                    )
                }
            }
        }

        // Mode & Cutoff Summary Cards (exact match to DashboardPage.tsx)
        item {
            CocoflowAnimatedSection(delayMillis = 100) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ModeSummaryChip(
                        title = "LOW mode",
                        detail = "Motor 30 s\nPump 15 s",
                        modifier = Modifier.weight(1f),
                    )
                    ModeSummaryChip(
                        title = "HIGH mode",
                        detail = "Motor 60 s\nPump 20 s",
                        modifier = Modifier.weight(1f),
                    )
                    ModeSummaryChip(
                        title = "Cutoff",
                        detail = "${telemetry?.milkTargetWeightG?.toInt() ?: 200} g target\nDoor 10 s",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Live Machine Readings Header + Freshness Banner
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = colors.accentTeal,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Live machine readings",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.heading,
                )
            }
        }

        item {
            TelemetryFreshnessBanner(
                freshness = uiState.freshness,
                sampleAgeSec = uiState.sampleAgeSec,
                lastTimestamp = telemetry?.timestampIso,
            )
        }

        // 12 Telemetry Tiles in clean 2-column rows (never faking readings)
        val readings = buildDashboardReadings(telemetry)
        items(readings.chunked(2).size) { rowIndex ->
            val pair = readings.chunked(2)[rowIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { card ->
                    TelemetryMetricTile(
                        label = card.label,
                        value = card.value,
                        detail = card.detail,
                        health = card.health,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Start Conditions / Active Interlocks Card (matching WorkflowTelemetry.tsx)
        item {
            CocoflowAnimatedSection(delayMillis = 120) {
                CocoflowCard {
                    Text(
                        text = "Start conditions",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.heading,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    when {
                        telemetry == null -> {
                            Text(
                                text = "Waiting for a live ESP32 telemetry snapshot from Firebase.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.muted,
                            )
                        }
                        telemetry.activeFaults.isNotEmpty() -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                telemetry.activeFaults.forEach { fault ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.faultBg)
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = "• $fault",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.faultText,
                                        )
                                    }
                                }
                            }
                        }
                        telemetry.safetyOk == true -> {
                            Text(
                                text = "All reported ESP32 safety interlocks pass.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.okText,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        else -> {
                            Text(
                                text = "Safety interlock status unconfirmed by ESP32.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.warnText,
                            )
                        }
                    }
                }
            }
        }

        // Automatic Cycle 3-Step Card (matching DashboardPage.tsx)
        item {
            CocoflowAnimatedSection(delayMillis = 150) {
                CocoflowCard {
                    Text(
                        text = "Automatic cycle",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.heading,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "1. Check safety lid, water, coconut IR, ≥50 g scrap, load cells, and closed dispensing door.",
                            "2. Start motor and pump together. Pump stops at its mode timer; motor stops at its mode timer.",
                            "3. Stepper opens after 10 s and closes the milk door at 200 g; cycle ends only when all outputs are off and door is closed.",
                        ).forEach { step ->
                            CocoflowInsetBox {
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.body,
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ModeSummaryChip(
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.heading,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = detail,
                style = MonoSmallStyle,
                color = colors.muted,
            )
        }
    }
}

private fun buildDashboardReadings(telemetry: MachineTelemetry?): List<ReadingCardData> {
    val s = telemetry?.sensors
    val a = telemetry?.actuators

    val upperWeight = when {
        s == null -> "N/A"
        s.upperHx711Ready == false -> "NOT READY"
        s.upperHx711WeightG != null -> String.format("%.1f g", s.upperHx711WeightG)
        else -> "N/A"
    }
    val upperDetail = when {
        s == null -> "No Firebase reading"
        s.upperHx711Ready == false -> "HX711 not ready"
        s.upperHx711Calibrated == false -> "Calibration needed"
        s.upperHx711Ready == true -> "HX711 ready"
        else -> "Status unknown"
    }

    val lowerWeight = when {
        s == null -> "N/A"
        s.hx711Ready == false -> "NOT READY"
        s.hx711WeightG != null -> String.format("%.1f g", s.hx711WeightG)
        else -> "N/A"
    }
    val lowerDetail = when {
        s == null -> "No Firebase reading"
        s.hx711Ready == false -> "HX711 not ready"
        s.lowerHx711Calibrated == false -> "Calibration needed"
        s.hx711Ready == true -> "HX711 ready"
        else -> "Status unknown"
    }

    val scrapValue = when (s?.scrapDetected) {
        true -> "DETECTED"
        false -> "No object"
        null -> "N/A"
    }
    val rpmValue = s?.tcrt5000Rpm?.let { "${it.toInt()} RPM" } ?: "N/A"
    val waterValue = when (s?.reservoirFloatOk) {
        true -> "AVAILABLE"
        false -> "LOW / EMPTY"
        null -> "N/A"
    }
    val lidValue = when (s?.safetyLidClosed) {
        true -> "CLOSED"
        false -> "OPEN"
        null -> "N/A"
    }
    val tempValue = s?.temperatureC?.let { String.format("%.1f °C", it) } ?: "N/A"
    val vibValue = when (s?.vibrationHigh) {
        true -> "VIBRATION"
        false -> "Normal"
        null -> "N/A"
    }
    val motorValue = when (a?.motorRelayOn) {
        true -> "ON"
        false -> "OFF"
        null -> "N/A"
    }
    val pumpValue = when (a?.waterPumpActive) {
        true -> "ON"
        false -> "OFF"
        null -> "N/A"
    }
    val doorValue = when {
        a == null -> "N/A"
        a.stepperDoorPositionKnown == true && a.stepperDoorOpen == true -> "OPEN (est.)"
        a.stepperDoorPositionKnown == true && a.stepperDoorOpen == false -> "CLOSED (est.)"
        a.stepperDoorPositionKnown == false -> "UNKNOWN"
        else -> "N/A"
    }

    return listOf(
        ReadingCardData(
            label = "Coconut scrap",
            value = upperWeight,
            detail = upperDetail,
            health = if (s?.upperHx711Ready == false) SensorHealth.FAULT else s?.upperHx711Status ?: SensorHealth.UNKNOWN,
        ),
        ReadingCardData(
            label = "Collected milk",
            value = lowerWeight,
            detail = lowerDetail,
            health = if (s?.hx711Ready == false) SensorHealth.FAULT else s?.hx711Status ?: SensorHealth.UNKNOWN,
        ),
        ReadingCardData(
            label = "Motor RPM",
            value = rpmValue,
            detail = when (s?.tcrt5000Connected) {
                true -> "TCRT5000 connected"
                false -> "Sensor disconnected"
                null -> "No signal"
            },
            health = s?.tcrt5000Status ?: SensorHealth.UNKNOWN,
        ),
        ReadingCardData(
            label = "Temperature",
            value = tempValue,
            detail = if (s?.temperatureC == null) "Not emitted / N/A" else "DS18B20 sensor",
            health = if (s?.temperatureC != null) SensorHealth.NORMAL else SensorHealth.UNKNOWN,
        ),
        ReadingCardData(
            label = "Scrap IR sensor",
            value = scrapValue,
            detail = "Raw: ${s?.scrapIrRaw?.toString() ?: "N/A"}",
            health = when (s?.scrapDetected) {
                true -> SensorHealth.NORMAL
                false -> SensorHealth.WARNING
                null -> SensorHealth.UNKNOWN
            },
        ),
        ReadingCardData(
            label = "Water tank",
            value = waterValue,
            detail = "Float raw: ${s?.floatRaw?.toString() ?: "N/A"}",
            health = when (s?.reservoirFloatOk) {
                true -> SensorHealth.NORMAL
                false -> SensorHealth.FAULT
                null -> SensorHealth.UNKNOWN
            },
        ),
        ReadingCardData(
            label = "Safety lid",
            value = lidValue,
            detail = "Ultrasonic: ${s?.safetyLidDistanceCm?.let { String.format("%.1f cm", it) } ?: "N/A"}",
            health = when (s?.safetyLidClosed) {
                true -> SensorHealth.NORMAL
                false -> SensorHealth.FAULT
                null -> SensorHealth.UNKNOWN
            },
        ),
        ReadingCardData(
            label = "Vibration",
            value = vibValue,
            detail = "Raw: ${s?.vibrationRaw?.toString() ?: "N/A"}",
            health = when (s?.vibrationHigh) {
                true -> SensorHealth.WARNING
                false -> SensorHealth.NORMAL
                null -> SensorHealth.UNKNOWN
            },
        ),
        ReadingCardData(
            label = "775 motor",
            value = motorValue,
            detail = "Remaining: ${telemetry?.motorRemainingSec?.let { "${it} s" } ?: "N/A"}",
            health = if (a?.motorRelayOn == true) SensorHealth.NORMAL else SensorHealth.UNKNOWN,
        ),
        ReadingCardData(
            label = "Water pump",
            value = pumpValue,
            detail = "Remaining: ${telemetry?.pumpRemainingSec?.let { "${it} s" } ?: "N/A"}",
            health = if (a?.waterPumpActive == true) SensorHealth.NORMAL else SensorHealth.UNKNOWN,
        ),
        ReadingCardData(
            label = "Dispensing door",
            value = doorValue,
            detail = "Opens in: ${telemetry?.doorOpenCountdownSec?.let { "${it} s" } ?: "N/A"}",
            health = if (a?.stepperDoorPositionKnown == false) SensorHealth.WARNING else SensorHealth.UNKNOWN,
        ),
        ReadingCardData(
            label = "Operating state",
            value = telemetry?.workflowStage ?: telemetry?.state ?: "N/A",
            detail = "Cutoff: ${telemetry?.milkTargetWeightG?.toInt() ?: 200} g",
            health = when {
                telemetry?.activeFaults?.isNotEmpty() == true -> SensorHealth.FAULT
                telemetry?.safetyOk == true -> SensorHealth.NORMAL
                else -> SensorHealth.UNKNOWN
            },
        ),
    )
}
