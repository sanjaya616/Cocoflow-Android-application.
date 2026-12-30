package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityEvent
import com.example.data.model.EventSeverity
import com.example.data.model.EventSource
import com.example.ui.components.CocoflowAnimatedSection
import com.example.ui.components.CocoflowBannerHeader
import com.example.ui.components.CocoflowCard
import com.example.ui.components.CocoflowInsetBox
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CocoflowThemeTokens
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.CocoflowUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ActivityFilter(val label: String) {
    ALL("All"),
    FAULTS("Faults"),
    INFO("Events"),
}

@Composable
fun ActivityScreen(
    uiState: CocoflowUiState,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(ActivityFilter.ALL) }
    val dateFmt = remember { SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault()) }

    val filteredEvents = remember(uiState.activityEvents, query, filter) {
        uiState.activityEvents.filter { event ->
            val matchesFilter = when (filter) {
                ActivityFilter.ALL -> true
                ActivityFilter.FAULTS -> event.severity == EventSeverity.CRITICAL || event.severity == EventSeverity.WARNING
                ActivityFilter.INFO -> event.severity == EventSeverity.INFO
            }
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                event.title.contains(q, ignoreCase = true) ||
                event.detail.contains(q, ignoreCase = true) ||
                event.category.contains(q, ignoreCase = true) ||
                event.source.badgeLabel.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("activity_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            CocoflowAnimatedSection(delayMillis = 0) {
                CocoflowBannerHeader(
                    eyebrow = "ACTIVITY & HISTORY",
                    title = "Extraction & event log",
                    subtitle = "Real-time machine transitions and available Firebase records for ${uiState.configInfo.machineId}",
                    eyebrowIcon = Icons.Rounded.History,
                )
            }
        }

        // Search & Filter Toolbar matching HistoryPage.tsx
        item {
            CocoflowAnimatedSection(delayMillis = 50) {
                CocoflowCard {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                "Search events, faults, or stages…",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = colors.muted,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentTeal,
                            unfocusedBorderColor = colors.border,
                            focusedContainerColor = colors.recessed,
                            unfocusedContainerColor = colors.recessed,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("activity_search_input"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ActivityFilter.entries.forEach { itemFilter ->
                            val selected = filter == itemFilter
                            FilterChip(
                                selected = selected,
                                onClick = { filter = itemFilter },
                                label = {
                                    Text(
                                        text = itemFilter.label,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.bannerBg,
                                    selectedLabelColor = Color.White,
                                    containerColor = colors.recessed,
                                    labelColor = colors.heading,
                                ),
                                modifier = Modifier.testTag("activity_filter_${itemFilter.name.lowercase()}"),
                            )
                        }
                    }
                }
            }
        }

        // Session Summary Counters (Real backend values only, N/A if unavailable)
        item {
            CocoflowAnimatedSection(delayMillis = 80) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("TODAY CYCLES", style = MaterialTheme.typography.labelMedium, color = colors.muted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uiState.telemetry?.todayCompletedCount?.toString() ?: "N/A",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.heading,
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("TOTAL CYCLES", style = MaterialTheme.typography.labelMedium, color = colors.muted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uiState.telemetry?.totalCycles?.toString() ?: "N/A",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.heading,
                            )
                        }
                    }
                }
            }
        }

        if (filteredEvents.isEmpty()) {
            item {
                CocoflowAnimatedSection(delayMillis = 100) {
                    CocoflowCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = colors.muted,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = "No recorded machine events yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.heading,
                            )
                            Text(
                                text = "Cocoflow Mobile never fabricates historical cycles. Live connection changes, safety faults, and stage updates appear here automatically, along with any records stored under /machines/${uiState.configInfo.machineId}/history.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted,
                            )
                        }
                    }
                }
            }
        } else {
            items(filteredEvents, key = { it.id }) { event ->
                ActivityEventCard(
                    event = event,
                    formattedTime = dateFmt.format(Date(event.timestampMs)),
                )
            }
        }

        item { Spacer(modifier = Modifier.height(84.dp)) }
    }
}

@Composable
private fun ActivityEventCard(
    event: ActivityEvent,
    formattedTime: String,
) {
    val colors = CocoflowThemeTokens.colors
    val tone = when (event.severity) {
        EventSeverity.INFO -> PillTone.OK
        EventSeverity.WARNING -> PillTone.WARN
        EventSeverity.CRITICAL -> PillTone.FAULT
    }
    val sourceTone = if (event.source == EventSource.FIREBASE_HISTORY) PillTone.OK else PillTone.NEUTRAL

    CocoflowCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.heading,
                modifier = Modifier.weight(1f),
            )
            StatusPillBadge(text = event.category.uppercase(), tone = tone)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = event.detail,
            style = MaterialTheme.typography.bodySmall,
            color = colors.body,
        )
        Spacer(modifier = Modifier.height(8.dp))
        CocoflowInsetBox {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formattedTime,
                    style = MonoSmallStyle,
                    color = colors.muted,
                )
                StatusPillBadge(
                    text = event.source.badgeLabel,
                    tone = sourceTone,
                )
            }
            val extras = buildList {
                event.mode?.let { add("Mode $it") }
                event.milkWeightG?.let { add(String.format("%.1f g", it)) }
                event.durationSec?.let { add("${it}s") }
            }.joinToString(" · ")
            if (extras.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = extras,
                    style = MonoSmallStyle.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.accentTeal,
                )
            }
        }
    }
}
