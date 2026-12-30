package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.InterlockCheckItem
import com.example.data.model.InterlockStatus
import com.example.data.model.WorkflowMode
import com.example.ui.components.CocoflowAnimatedSection
import com.example.ui.components.CocoflowBannerHeader
import com.example.ui.components.CocoflowCard
import com.example.ui.components.CocoflowInsetBox
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CocoflowThemeTokens
import com.example.ui.theme.MonoReadingStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.CocoflowUiState
import com.example.ui.viewmodel.PendingControlAction

@Composable
fun MachineControlScreen(
    uiState: CocoflowUiState,
    onSelectMode: (WorkflowMode) -> Unit,
    onRequestAction: (PendingControlAction) -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    val telemetry = uiState.telemetry
    var showSchema by rememberSaveable { mutableStateOf(false) }

    val motorStateText = when (telemetry?.actuators?.motorRelayOn) {
        true -> "ON"
        false -> "OFF"
        null -> "N/A"
    }
    val pumpStateText = when (telemetry?.actuators?.waterPumpActive) {
        true -> "ON"
        false -> "OFF"
        null -> "N/A"
    }
    val doorStateText = when {
        telemetry?.actuators?.stepperDoorPositionKnown == true && telemetry.actuators.stepperDoorOpen == true -> "OPEN (est.)"
        telemetry?.actuators?.stepperDoorPositionKnown == true && telemetry.actuators.stepperDoorOpen == false -> "CLOSED (est.)"
        telemetry?.actuators?.stepperDoorPositionKnown == false -> "POSITION UNKNOWN"
        else -> "N/A"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("control_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Dark Forest Banner Header matching MachineControlPage.tsx
        item {
            CocoflowAnimatedSection(delayMillis = 0) {
                CocoflowBannerHeader(
                    eyebrow = "WORKFLOW CONTROL",
                    title = "Coconut milk dispenser",
                    subtitle = "Firebase: ${if (uiState.firebaseConnected) "Online" else "Offline"} · Machine: ${uiState.configInfo.machineId} · Remote actuation: USB Serial only",
                    eyebrowIcon = Icons.Rounded.Tune,
                    trailing = {
                        StatusPillBadge(
                            text = "MONITOR ONLY",
                            tone = PillTone.WARN,
                        )
                    },
                )
            }
        }

        // Critical Hardware / Firmware Honesty Banner
        item {
            CocoflowAnimatedSection(delayMillis = 50) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.warnBg,
                    border = BorderStroke(1.dp, colors.warnBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = colors.warnText,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Remote Controls Unavailable Until ESP32 Firmware Update",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.warnText,
                            )
                        }
                        Text(
                            text = "Inspected ESP32 firmware (member1.ino–member4.ino) only accepts commands over USB Serial at 115200 baud and does not yet include a Wi-Fi/Firebase command listener. Cocoflow Mobile never simulates actuator success or bypasses ESP32 interlocks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.heading,
                        )
                    }
                }
            }
        }

        // Dedicated 6-Point ESP32 Safety Interlock Checklist
        item {
            CocoflowAnimatedSection(delayMillis = 75) {
                val checklist = uiState.interlockChecklist
                val passCount = checklist.count { it.status == InterlockStatus.PASS }
                val failCount = checklist.count { it.status == InterlockStatus.FAIL }
                val badgeTone = when {
                    failCount > 0 -> PillTone.FAULT
                    checklist.isNotEmpty() && passCount == checklist.size -> PillTone.OK
                    else -> PillTone.WARN
                }
                val badgeLabel = when {
                    failCount > 0 -> "$failCount BLOCKED"
                    checklist.isNotEmpty() && passCount == checklist.size -> "ALL PASS"
                    else -> "$passCount/${checklist.size} VERIFIED"
                }

                CocoflowCard(modifier = Modifier.testTag("control_interlock_checklist")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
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
                                text = "ESP32 safety interlocks",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.heading,
                            )
                        }
                        StatusPillBadge(text = badgeLabel, tone = badgeTone)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Hardware prerequisites enforced on-board by the ESP32 before motor or pump activation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        checklist.forEachIndexed { idx, item ->
                            InterlockChecklistRow(item = item)
                            if (idx < checklist.lastIndex) {
                                HorizontalDivider(color = colors.border)
                            }
                        }
                    }
                }
            }
        }

        // Cycle Progress & Timers Card
        item {
            CocoflowAnimatedSection(delayMillis = 95) {
                val progressPct = telemetry?.progressPct?.coerceIn(0, 100) ?: 0
                val milkTargetG = telemetry?.milkTargetWeightG ?: 200.0
                val collectedG = telemetry?.sensors?.hx711WeightG

                CocoflowCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Current cycle progress",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.heading,
                        )
                        Text(
                            text = if (telemetry?.progressPct != null) "$progressPct%" else "N/A",
                            style = MonoReadingStyle,
                            color = colors.accentTeal,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progressPct / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = colors.accentTeal,
                        trackColor = colors.recessed,
                        strokeCap = StrokeCap.Round,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TimerStatBox(
                            label = "Motor left",
                            value = telemetry?.motorRemainingSec?.let { "${it} s" } ?: "N/A",
                            modifier = Modifier.weight(1f),
                        )
                        TimerStatBox(
                            label = "Pump left",
                            value = telemetry?.pumpRemainingSec?.let { "${it} s" } ?: "N/A",
                            modifier = Modifier.weight(1f),
                        )
                        TimerStatBox(
                            label = "Milk target",
                            value = "${milkTargetG.toInt()} g",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Collected milk: ${collectedG?.let { String.format("%.1f g", it) } ?: "N/A"} / ${milkTargetG.toInt()} g · Stage: ${telemetry?.workflowStage ?: telemetry?.state ?: "Waiting for ESP32"}",
                        style = MonoSmallStyle,
                        color = colors.muted,
                    )
                }
            }
        }

        // Mode Selection Card (LOW / HIGH matching MachineControlPage.tsx)
        item {
            CocoflowAnimatedSection(delayMillis = 115) {
                CocoflowCard {
                    Text(
                        text = "Extraction mode selection",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.heading,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Motor and pump start together. The dispensing stepper opens after 10 s and closes at the 200 g lower-scale target.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        WorkflowMode.entries.forEach { mode ->
                            val isSelected = uiState.selectedMode == mode
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) {
                                    if (mode == WorkflowMode.LOW) colors.lowButtonBg else colors.highButtonBg
                                } else {
                                    colors.recessed
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) colors.bannerBg else colors.border,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectMode(mode) }
                                    .testTag("mode_select_${mode.code.lowercase()}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "${mode.code} MODE",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) colors.buttonDarkText else colors.heading,
                                    )
                                    Text(
                                        text = mode.summary,
                                        style = MonoSmallStyle,
                                        color = if (isSelected) colors.buttonDarkText else colors.muted,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Actuator Status Card
        item {
            CocoflowCard {
                Text(
                    text = "Actuator states",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.heading,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ActuatorStatePill(
                        label = "775 Motor",
                        value = motorStateText,
                        active = telemetry?.actuators?.motorRelayOn == true,
                        modifier = Modifier.weight(1f),
                    )
                    ActuatorStatePill(
                        label = "Water Pump",
                        value = pumpStateText,
                        active = telemetry?.actuators?.waterPumpActive == true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                CocoflowInsetBox {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dispensing stepper door",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.muted,
                            )
                            Text(
                                text = doorStateText,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.heading,
                            )
                        }
                        Text(
                            text = "No limit switch",
                            style = MonoSmallStyle,
                            color = colors.warnText,
                        )
                    }
                }
            }
        }

        // Machine Actions (Protected by Confirmation Dialogs + Safety & Firmware Validation)
        item {
            CocoflowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Machine actions",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.heading,
                    )
                    StatusPillBadge(text = "FIRMWARE LOCKED", tone = PillTone.WARN)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Every operation requires confirmation and ESP32-side safety verification (water, ≥50 g scrap, load cells, safety lid). Tapping a button checks live interlocks and reports current firmware readiness.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Spacer(modifier = Modifier.height(14.dp))

                // START and STOP ALL primary buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { onRequestAction(PendingControlAction.START_CYCLE) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.lowButtonBg,
                            contentColor = colors.buttonDarkText,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("control_start_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("START ${uiState.selectedMode.code}", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onRequestAction(PendingControlAction.STOP_ALL) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.stopBg,
                            contentColor = colors.stopText,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("control_stop_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.StopCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("STOP ALL", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Dispensing Door OPEN / CLOSE controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { onRequestAction(PendingControlAction.DOOR_OPEN) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("control_door_open_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoorFront,
                            contentDescription = null,
                            tint = colors.heading,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Door OPEN", color = colors.heading, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = { onRequestAction(PendingControlAction.DOOR_CLOSE) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("control_door_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoorFront,
                            contentDescription = null,
                            tint = colors.heading,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Door CLOSE", color = colors.heading, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Active Feedback / Safety Rejection Notice
                uiState.controlFeedback?.let { feedback ->
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (feedback.isError) colors.faultBg else colors.okBg,
                        border = BorderStroke(
                            1.dp,
                            if (feedback.isError) colors.faultBorder else colors.border,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("control_feedback_banner"),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = if (feedback.isError) colors.faultText else colors.okText,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = feedback.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (feedback.isError) colors.faultText else colors.okText,
                                )
                            }
                            Text(
                                text = feedback.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.heading,
                            )
                            OutlinedButton(
                                onClick = onClearFeedback,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.align(Alignment.End),
                            ) {
                                Text("Dismiss", style = MaterialTheme.typography.labelMedium, color = colors.heading)
                            }
                        }
                    }
                }
            }
        }

        // Proposed Secure ESP32 Firebase Command Structure (Expandable Reference)
        item {
            CocoflowCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showSchema = !showSchema }
                        .padding(vertical = 4.dp)
                        .testTag("toggle_firebase_command_schema"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = null,
                            tint = colors.accentTeal,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = "Proposed secure ESP32 command structure",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.heading,
                            )
                            Text(
                                text = "Required firmware & RTDB rule changes for safe remote control",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted,
                            )
                        }
                    }
                    Icon(
                        imageVector = if (showSchema) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = colors.muted,
                    )
                }

                AnimatedVisibility(visible = showSchema) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.terminalBg)
                                .padding(12.dp),
                        ) {
                            Text(
                                text = """
Path: /machines/cocoflow-01/commands/{cmdId}
{
  "command": "START_LOW | START_HIGH | STOP",
  "priority": "emergency | normal",
  "requestedByUid": "<verified_operator_uid>",
  "status": "pending | accepted | rejected | expired",
  "createdAt": 1735564800000,
  "expiresAt": 1735564815000
}
                                """.trimIndent(),
                                style = MonoSmallStyle,
                                color = colors.terminalText,
                            )
                        }
                        Text(
                            text = "• Restrict /commands writes in database.rules.json to authenticated operator UIDs (never anonymous).\n" +
                                "• Add Wi-Fi + Firebase RTDB stream listener to ESP32 firmware with immediate priority handling for STOP.\n" +
                                "• Keep ESP32 hardware interlocks (water float, ≥50 g scrap, HX711 ready, safety lid closed) enforced locally on the board.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.body,
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(84.dp)) }
    }
}

@Composable
private fun InterlockChecklistRow(item: InterlockCheckItem) {
    val colors = CocoflowThemeTokens.colors
    val (icon, tint, tone, statusLabel) = when (item.status) {
        InterlockStatus.PASS -> Quad(Icons.Rounded.CheckCircle, colors.okText, PillTone.OK, "PASS")
        InterlockStatus.FAIL -> Quad(Icons.Rounded.Cancel, colors.faultText, PillTone.FAULT, "FAIL")
        InterlockStatus.UNKNOWN -> Quad(Icons.AutoMirrored.Rounded.HelpOutline, colors.muted, PillTone.NEUTRAL, "UNCONFIRMED")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = statusLabel,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.heading,
                )
                Text(
                    text = item.detail,
                    style = MonoSmallStyle,
                    color = colors.muted,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        StatusPillBadge(text = statusLabel, tone = tone)
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun TimerStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    CocoflowInsetBox(modifier = modifier) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.muted,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MonoReadingStyle,
            color = colors.heading,
        )
    }
}

@Composable
private fun ActuatorStatePill(
    label: String,
    value: String,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (active) colors.okBg else colors.recessed,
        border = BorderStroke(1.dp, if (active) colors.accentTeal else colors.border),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.muted,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MonoReadingStyle,
                color = if (active) colors.okText else colors.heading,
            )
        }
    }
}
