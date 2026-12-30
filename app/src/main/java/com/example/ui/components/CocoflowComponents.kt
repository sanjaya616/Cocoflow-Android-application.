package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.roundToInt

enum class PillTone {
    OK,
    WARN,
    FAULT,
    NEUTRAL,
}

/**
 * Lightweight one-shot section entrance animation matching the website's
 * 240ms cubic-bezier lift. Automatically snaps when Android reduced motion is enabled.
 */
@Composable
fun CocoflowAnimatedSection(
    delayMillis: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val progress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
        } else {
            if (delayMillis > 0) delay(delayMillis.toLong())
            progress.animateTo(1f, tween(340, easing = CocoflowEaseOutExpo))
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p
            translationY = (1f - p) * 14.dp.toPx()
        },
    ) {
        content()
    }
}

@Composable
fun CocoflowCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CocoflowThemeTokens.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = 2.dp,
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
            .clip(RoundedCornerShape(16.dp))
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
    val reducedMotion = rememberReducedMotionEnabled()
    val (bg, fg) = when (tone) {
        PillTone.OK -> colors.okBg to colors.okText
        PillTone.WARN -> colors.warnBg to colors.warnText
        PillTone.FAULT -> colors.faultBg to colors.faultText
        PillTone.NEUTRAL -> colors.recessed to colors.muted
    }

    val pulseAlpha = if (pulse && !reducedMotion) {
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

/**
 * Interactive real-data chart matching TelemetryCharts.tsx:
 * - Soft area fill under curve
 * - Optional dashed amber target reference line (e.g., 200 g milk cutoff)
 * - Touch-drag crosshair inspection probe
 * - Strictly renders an honest empty state when fewer than 2 real Firebase samples exist
 */
@Composable
fun TelemetrySparklineChart(
    title: String,
    subtitle: String,
    unit: String,
    points: List<Pair<String, Double>>,
    lineColor: Color,
    targetValue: Double? = null,
    targetLabel: String? = null,
    minCeiling: Double = 100.0,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    var inspectedIndex by remember(points.size) { mutableStateOf<Int?>(null) }
    val activePoint = inspectedIndex?.let { points.getOrNull(it) } ?: points.lastOrNull()

    CocoflowCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.heading,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = activePoint?.let {
                        val fmt = if (unit == "g") "%.1f %s" else "%.0f %s"
                        String.format(fmt, it.second, unit)
                    } ?: "N/A",
                    style = MonoReadingStyle,
                    color = lineColor,
                )
                Text(
                    text = buildString {
                        append(activePoint?.first ?: "--:--:--")
                        if (targetValue != null && targetLabel != null) {
                            append(" · $targetLabel: ${targetValue.toInt()} $unit")
                        }
                    },
                    style = MonoSmallStyle,
                    color = colors.muted,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (points.size < 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.recessed),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Waiting for live Firebase samples (no synthetic data)",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }
        } else {
            val gridColor = colors.border
            val targetColor = colors.warnText
            val values = points.map { it.second }
            val yCeiling = max(minCeiling, max(values.maxOrNull() ?: 0.0, targetValue ?: 0.0)).coerceAtLeast(1.0)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.recessed)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            val ratio = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            inspectedIndex = (ratio * (points.size - 1)).roundToInt()
                        }
                    }
                    .pointerInput(points) {
                        detectHorizontalDragGestures(
                            onDragEnd = { inspectedIndex = null },
                            onDragCancel = { inspectedIndex = null },
                            onHorizontalDrag = { change, _ ->
                                val ratio = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                inspectedIndex = (ratio * (points.size - 1)).roundToInt()
                            },
                        )
                    }
                    .padding(horizontal = 10.dp, vertical = 12.dp),
            ) {
                for (i in 0..3) {
                    val y = size.height * (i / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                val stepX = size.width / (values.size - 1).coerceAtLeast(1)
                fun yFor(v: Double): Float {
                    val norm = (v.coerceAtLeast(0.0) / yCeiling).toFloat().coerceIn(0f, 1f)
                    return size.height - (norm * size.height)
                }

                // Target dashed line matching TelemetryCharts.tsx
                if (targetValue != null) {
                    val ty = yFor(targetValue)
                    drawLine(
                        color = targetColor,
                        start = Offset(0f, ty),
                        end = Offset(size.width, ty),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                    )
                }

                val linePath = Path()
                val areaPath = Path()
                values.forEachIndexed { index, v ->
                    val x = index * stepX
                    val y = yFor(v)
                    if (index == 0) {
                        linePath.moveTo(x, y)
                        areaPath.moveTo(x, size.height)
                        areaPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        areaPath.lineTo(x, y)
                    }
                }
                areaPath.lineTo((values.size - 1) * stepX, size.height)
                areaPath.close()

                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.20f), Color.Transparent),
                    ),
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )

                // Interactive crosshair probe
                val probeIdx = inspectedIndex
                if (probeIdx != null && probeIdx in values.indices) {
                    val px = probeIdx * stepX
                    val py = yFor(values[probeIdx])
                    drawLine(
                        color = lineColor.copy(alpha = 0.7f),
                        start = Offset(px, 0f),
                        end = Offset(px, size.height),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
                    )
                    drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = Offset(px, py))
                    drawCircle(color = lineColor, radius = 3.8.dp.toPx(), center = Offset(px, py))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(points.first().first, style = MonoSmallStyle, color = colors.muted)
                Text("0 – ${yCeiling.toInt()} $unit", style = MonoSmallStyle, color = colors.muted)
                Text(points.last().first, style = MonoSmallStyle, color = colors.muted)
            }
        }
    }
}

/**
 * Confirmation dialog styled after src/components/ConfirmDialog.tsx with
 * status icon badge and structured details summary table.
 */
@Composable
fun ControlConfirmationDialog(
    action: PendingControlAction,
    details: List<Pair<String, String>> = emptyList(),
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (action.isDestructive) colors.faultBg else colors.mintSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (action.isDestructive) Icons.Rounded.WarningAmber else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (action.isDestructive) colors.faultText else colors.bannerBg,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = action.title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = action.description,
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (details.isNotEmpty()) {
                    CocoflowInsetBox {
                        details.forEachIndexed { index, (k, v) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(text = k, style = MaterialTheme.typography.bodySmall, color = colors.muted)
                                Text(
                                    text = v,
                                    style = MonoSmallStyle.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.heading,
                                )
                            }
                            if (index < details.lastIndex) {
                                HorizontalDivider(color = colors.border)
                            }
                        }
                    }
                }
            }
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
