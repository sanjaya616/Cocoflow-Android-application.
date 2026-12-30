package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SensorHealth
import com.example.data.model.TelemetryFreshness
import com.example.ui.theme.CocoflowThemeTokens
import com.example.ui.theme.MonoReadingStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.PendingControlAction

enum class PillTone {
    OK,
    WARN,
    FAULT,
    NEUTRAL,
}

@Composable
fun CocoflowCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CocoflowThemeTokens.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun CocoflowInsetBox(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CocoflowThemeTokens.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.recessed)
            .padding(12.dp),
        content = content,
    )
}

@Composable
fun CocoflowBannerHeader(
    eyebrow: String,
    title: String,
    subtitle: String,
    eyebrowIcon: ImageVector,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = CocoflowThemeTokens.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(colors.bannerBg, colors.dockBg),
                ),
            )
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = eyebrowIcon,
                        contentDescription = null,
                        tint = colors.bannerSubtle,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = eyebrow,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.bannerSubtle,
                        letterSpacing = 0.8.sp,
                    )
                }
                if (trailing != null) {
                    trailing()
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.bannerBody,
            )
        }
    }
}

@Composable
fun StatusPillBadge(
    text: String,
    tone: PillTone,
    pulse: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    val (bg, fg) = when (tone) {
        PillTone.OK -> colors.okBg to colors.okText
        PillTone.WARN -> colors.warnBg to colors.warnText
        PillTone.FAULT -> colors.faultBg to colors.faultText
        PillTone.NEUTRAL -> colors.recessed to colors.muted
    }

    val pulseAlpha = if (pulse) {
        val transition = rememberInfiniteTransition(label = "live_pulse")
        val anim by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "dot_alpha",
        )
        anim
    } else {
        1f
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .alpha(pulseAlpha)
                .clip(CircleShape)
                .background(fg),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TelemetryFreshnessBanner(
    freshness: TelemetryFreshness,
    sampleAgeSec: Long?,
    lastTimestamp: String?,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    val (label, tone, pulse) = when (freshness) {
        TelemetryFreshness.LIVE -> Triple("LIVE", PillTone.OK, true)
        TelemetryFreshness.STALE -> Triple(
            "STALE · ${sampleAgeSec ?: 0}s ago",
            PillTone.WARN,
            false,
        )
        TelemetryFreshness.OFFLINE -> Triple("OFFLINE", PillTone.FAULT, false)
        TelemetryFreshness.WAITING -> Triple("WAITING FOR DATA", PillTone.WARN, false)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Live ESP32 telemetry",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.heading,
                )
                Text(
                    text = lastTimestamp?.let { "Updated: $it" } ?: "Path: /machines/cocoflow-01/telemetry",
                    style = MonoSmallStyle,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPillBadge(text = label, tone = tone, pulse = pulse)
        }
    }
}

@Composable
fun TelemetryMetricTile(
    label: String,
    value: String,
    detail: String,
    health: SensorHealth = SensorHealth.UNKNOWN,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    val valueColor = when (health) {
        SensorHealth.NORMAL -> colors.heading
        SensorHealth.WARNING -> colors.warnText
        SensorHealth.FAULT -> colors.faultText
        SensorHealth.UNKNOWN -> colors.heading
    }
    val dotColor = when (health) {
        SensorHealth.NORMAL -> colors.accentTeal
        SensorHealth.WARNING -> colors.warnText
        SensorHealth.FAULT -> colors.faultText
        SensorHealth.UNKNOWN -> colors.muted
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Text(
                text = value,
                style = MonoReadingStyle,
                color = valueColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TelemetrySparklineChart(
    title: String,
    unit: String,
    values: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    CocoflowCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.heading,
            )
            Text(
                text = values.lastOrNull()?.let { String.format("%.1f %s", it, unit) } ?: "N/A",
                style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                color = lineColor,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (values.size < 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.recessed),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Waiting for live Firebase samples…",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }
        } else {
            val gridColor = colors.border
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.recessed)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
            ) {
                val minVal = values.minOrNull() ?: 0.0
                val maxVal = values.maxOrNull() ?: 1.0
                val range = (maxVal - minVal).takeIf { it > 0.001 } ?: 1.0

                // Subtle horizontal reference grid
                for (i in 0..2) {
                    val y = size.height * (i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                val path = Path()
                val stepX = size.width / (values.size - 1).coerceAtLeast(1)
                values.forEachIndexed { index, v ->
                    val x = index * stepX
                    val normalized = ((v - minVal) / range).toFloat()
                    val y = size.height - (normalized * size.height)
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }
    }
}

@Composable
fun ControlConfirmationDialog(
    action: PendingControlAction,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = CocoflowThemeTokens.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.heading,
        textContentColor = colors.body,
        title = {
            Text(
                text = action.title,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = action.description,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (action.isDestructive) colors.stopBg else colors.lowButtonBg,
                    contentColor = if (action.isDestructive) colors.stopText else colors.buttonDarkText,
                ),
                modifier = Modifier.testTag("confirm_control_dialog_button"),
            ) {
                Text(action.confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.testTag("cancel_control_dialog_button"),
            ) {
                Text("Cancel", color = colors.heading)
            }
        },
    )
}
