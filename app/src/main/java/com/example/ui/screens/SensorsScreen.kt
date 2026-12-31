package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SensorHealth
import com.example.ui.components.CocoflowAnimatedSection
import com.example.ui.components.CocoflowBannerHeader
import com.example.ui.components.CocoflowCard
import com.example.ui.components.CocoflowInsetBox
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TelemetryFreshnessBanner
import com.example.ui.components.TelemetrySparklineChart
import com.example.ui.theme.CocoflowThemeTokens
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.CocoflowUiState

private data class SensorChannelDetail(
    val name: String,
    val gpio: String,
    val reading: String,
    val secondary: String,
    val health: SensorHealth,
)

@Composable
fun SensorsScreen(
    uiState: CocoflowUiState,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    val telemetry = uiState.telemetry
    val s = telemetry?.sensors

    val milkPoints = uiState.sampleHistory.mapNotNull { pt ->
        pt.milkWeightG?.let { pt.timeLabel to it }
    }
    val rpmPoints = uiState.sampleHistory.mapNotNull { pt ->
        pt.rpm?.let { pt.timeLabel to it }
    }
    val progressPoints = uiState.sampleHistory.mapNotNull { pt ->
        pt.progressPct?.let { pt.timeLabel to it.toDouble() }
    }

    val channels = listOf(
        SensorChannelDetail(
            name = "Upper HX711 Load Cell (Scrap)",
            gpio = "GPIO 16 / 17",
            reading = when {
                s == null -> "N/A"
                s.upperHx711Ready == false -> "NOT READY"
                s.upperHx711WeightG != null -> String.format("%.1f g", s.upperHx711WeightG)
                else -> "N/A"
            },
            secondary = "Ready: ${s?.upperHx711Ready?.toString() ?: "N/A"} · Calibrated: ${s?.upperHx711Calibrated?.toString() ?: "N/A"}",
            health = if (s?.upperHx711Ready == false) SensorHealth.FAULT else s?.upperHx711Status ?: SensorHealth.UNKNOWN,
        ),
        SensorChannelDetail(
            name = "Lower HX711 Load Cell (Milk)",
            gpio = "GPIO 21 / 22",
            reading = when {
                s == null -> "N/A"
                s.hx711Ready == false -> "NOT READY"
                s.hx711WeightG != null -> String.format("%.1f g", s.hx711WeightG)
                else -> "N/A"
            },
            secondary = "Ready: ${s?.hx711Ready?.toString() ?: "N/A"} · Calibrated: ${s?.lowerHx711Calibrated?.toString() ?: "N/A"}",
            health = if (s?.hx711Ready == false) SensorHealth.FAULT else s?.hx711Status ?: SensorHealth.UNKNOWN,
        ),
        SensorChannelDetail(
            name = "TCRT5000 Motor RPM IR",
            gpio = "GPIO 39",
            reading = s?.tcrt5000Rpm?.let { "${it.toInt()} RPM" } ?: "N/A",
            secondary = "Connected: ${s?.tcrt5000Connected?.toString() ?: "N/A"}",
            health = s?.tcrt5000Status ?: SensorHealth.UNKNOWN,
        ),
        SensorChannelDetail(
            name = "DS18B20 Temperature",
            gpio = "GPIO 13",
            reading = s?.temperatureC?.let { String.format("%.1f °C", it) } ?: "N/A",
            secondary = if (s?.temperatureC == null) "Firmware status output may omit temp" else "1-Wire sensor active",
            health = if (s?.temperatureC != null) SensorHealth.NORMAL else SensorHealth.UNKNOWN,
        ),
        SensorChannelDetail(
            name = "HW-201 Coconut Scrap IR",
            gpio = "GPIO 34",
            reading = when (s?.scrapDetected) {
                true -> "OBJECT DETECTED"
                false -> "No object"
                null -> "N/A"
            },
            secondary = "Digital raw: ${s?.scrapIrRaw?.toString() ?: "N/A"}",
            health = when (s?.scrapDetected) {
                true -> SensorHealth.NORMAL
                false -> SensorHealth.WARNING
                null -> SensorHealth.UNKNOWN
            },
        ),
        SensorChannelDetail(
            name = "Reservoir Float Switch",
            gpio = "GPIO 27",
            reading = when (s?.reservoirFloatOk) {
                true -> "WATER AVAILABLE"
                false -> "LOW / EMPTY"
                null -> "N/A"
            },
            secondary = "Float raw: ${s?.floatRaw?.toString() ?: "N/A"}",
            health = when (s?.reservoirFloatOk) {
                true -> SensorHealth.NORMAL
                false -> SensorHealth.FAULT
                null -> SensorHealth.UNKNOWN
            },
        ),
        SensorChannelDetail(
            name = "HC-SR04 Safety Lid Ultrasonic",
            gpio = "GPIO 25 / 23",
            reading = when (s?.safetyLidClosed) {
                true -> "LID CLOSED"
                false -> "LID OPEN"
                null -> "N/A"
            },
            secondary = "Distance: ${s?.safetyLidDistanceCm?.let { String.format("%.1f cm", it) } ?: "N/A"}",
            health = when (s?.safetyLidClosed) {
                true -> SensorHealth.NORMAL
                false -> SensorHealth.FAULT
                null -> SensorHealth.UNKNOWN
            },
        ),
        SensorChannelDetail(
            name = "SW-420 Vibration Sensor",
            gpio = "GPIO 36",
            reading = when (s?.vibrationHigh) {
                true -> "VIBRATION DETECTED"
                false -> "Normal"
                null -> "N/A"
            },
            secondary = "Raw: ${s?.vibrationRaw?.toString() ?: "N/A"}",
            health = when (s?.vibrationHigh) {
                true -> SensorHealth.WARNING
                false -> SensorHealth.NORMAL
                null -> SensorHealth.UNKNOWN
            },
        ),
        SensorChannelDetail(
            name = "E-Stop & Safety Monitor",
            gpio = "GPIO 32 / 35",
            reading = when {
                s?.estopOkHigh == false -> "E-STOP TRIGGERED"
                s?.safetyMonitorHigh == false -> "MONITOR FAULT"
                s?.estopOkHigh == true -> "OK"
                else -> "N/A"
            },
            secondary = "E-Stop OK: ${s?.estopOkHigh?.toString() ?: "N/A"} · Monitor: ${s?.safetyMonitorHigh?.toString() ?: "N/A"}",
            health = when {
                s?.estopOkHigh == false || s?.safetyMonitorHigh == false -> SensorHealth.FAULT
                s?.estopOkHigh == true -> SensorHealth.NORMAL
                else -> SensorHealth.UNKNOWN
            },
        ),
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("sensors_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            CocoflowAnimatedSection(delayMillis = 0) {
                CocoflowBannerHeader(
                    eyebrow = "LIVE MONITORING",
                    title = "Detailed sensor telemetry",
                    subtitle = "Live ESP32 hardware channels streamed from ${uiState.configInfo.telemetryPath}",
                    eyebrowIcon = Icons.Rounded.Sensors,
                )
            }
        }

        item {
            CocoflowAnimatedSection(delayMillis = 50) {
                TelemetryFreshnessBanner(
                    freshness = uiState.freshness,
                    sampleAgeSec = uiState.sampleAgeSec,
                    lastTimestamp = telemetry?.timestampIso,
                )
            }
        }

        // 3 Real-Sample Telemetry Charts matching TelemetryCharts.tsx (never synthetic)
        item {
            CocoflowAnimatedSection(delayMillis = 80) {
                TelemetrySparklineChart(
                    title = "Collected Milk Weight (Lower HX711)",
                    subtitle = "Touch or drag along the curve to inspect captured samples",
                    unit = "g",
                    points = milkPoints,
                    lineColor = colors.accentTeal,
                    targetValue = telemetry?.milkTargetWeightG ?: 200.0,
                    targetLabel = "Cutoff",
                    minCeiling = 240.0,
                )
            }
        }

        item {
            CocoflowAnimatedSection(delayMillis = 110) {
                TelemetrySparklineChart(
                    title = "Motor Speed (TCRT5000)",
                    subtitle = "775 extraction motor optical tachometer",
                    unit = "RPM",
                    points = rpmPoints,
                    lineColor = colors.accentFresh,
                    minCeiling = 1200.0,
                )
            }
        }

        item {
            CocoflowAnimatedSection(delayMillis = 140) {
                TelemetrySparklineChart(
                    title = "Cycle Progress",
                    subtitle = "Overall extraction workflow completion",
                    unit = "%",
                    points = progressPoints,
                    lineColor = colors.bannerBg,
                    targetValue = 100.0,
                    targetLabel = "Complete",
                    minCeiling = 100.0,
                )
            }
        }

        // Detailed Hardware Sensor Channel List
        item {
            CocoflowCard {
                Text(
                    text = "ESP32 sensor channels",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.heading,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    channels.forEachIndexed { idx, channel ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = channel.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.heading,
                                )
                                Text(
                                    text = "${channel.gpio} · ${channel.secondary}",
                                    style = MonoSmallStyle,
                                    color = colors.muted,
                                )
                            }
                            StatusPillBadge(
                                text = channel.reading,
                                tone = when (channel.health) {
                                    SensorHealth.NORMAL -> PillTone.OK
                                    SensorHealth.WARNING -> PillTone.WARN
                                    SensorHealth.FAULT -> PillTone.FAULT
                                    SensorHealth.UNKNOWN -> PillTone.NEUTRAL
                                },
                            )
                        }
                        if (idx < channels.lastIndex) {
                            HorizontalDivider(color = colors.border)
                        }
                    }
                }
            }
        }

        // Recent Samples Table matching LiveMonitoringPage.tsx
        item {
            CocoflowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Recent samples",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.heading,
                    )
                    Text(
                        text = "${uiState.sampleHistory.size} samples",
                        style = MonoSmallStyle,
                        color = colors.muted,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                if (uiState.sampleHistory.isEmpty()) {
                    CocoflowInsetBox {
                        Text(
                            text = "No live telemetry frames captured in this session yet. Samples appear automatically when Firebase receives ESP32 updates.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                    ) {
                        Text("TIME", style = MonoSmallStyle, color = colors.muted, modifier = Modifier.weight(1.2f))
                        Text("SCRAP", style = MonoSmallStyle, color = colors.muted, modifier = Modifier.weight(1f))
                        Text("MILK", style = MonoSmallStyle, color = colors.muted, modifier = Modifier.weight(1f))
                        Text("RPM", style = MonoSmallStyle, color = colors.muted, modifier = Modifier.weight(0.9f))
                        Text("CYCLE", style = MonoSmallStyle, color = colors.muted, modifier = Modifier.weight(0.9f))
                    }
                    HorizontalDivider(color = colors.border)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        uiState.sampleHistory.asReversed().take(15).forEach { pt ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(pt.timeLabel, style = MonoSmallStyle, color = colors.heading, modifier = Modifier.weight(1.2f))
                                Text(
                                    pt.scrapWeightG?.let { String.format("%.1fg", it) } ?: "N/A",
                                    style = MonoSmallStyle,
                                    color = colors.body,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    pt.milkWeightG?.let { String.format("%.1fg", it) } ?: "N/A",
                                    style = MonoSmallStyle.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.accentTeal,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    pt.rpm?.toInt()?.toString() ?: "N/A",
                                    style = MonoSmallStyle,
                                    color = colors.body,
                                    modifier = Modifier.weight(0.9f),
                                )
                                Text(
                                    pt.progressPct?.let { "$it%" } ?: "N/A",
                                    style = MonoSmallStyle,
                                    color = colors.body,
                                    modifier = Modifier.weight(0.9f),
                                )
                            }
                            HorizontalDivider(color = colors.border.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
