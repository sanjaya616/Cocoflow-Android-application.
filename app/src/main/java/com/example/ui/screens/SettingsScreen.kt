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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.CocoflowBannerHeader
import com.example.ui.components.CocoflowCard
import com.example.ui.components.CocoflowInsetBox
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CocoflowThemeTokens
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.CocoflowUiState

@Composable
fun SettingsScreen(
    uiState: CocoflowUiState,
    onSetDarkTheme: (Boolean) -> Unit,
    onSignInWithEmail: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onReconnect: () -> Unit,
    onUpdateNotificationPrefs: (Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            CocoflowBannerHeader(
                eyebrow = "CONFIGURATION",
                title = "Settings & Firebase link",
                subtitle = "Project ${uiState.configInfo.projectId} · Machine ${uiState.configInfo.machineId}",
                eyebrowIcon = Icons.Rounded.Settings,
            )
        }

        // Application Theme Selector matching SettingsPage.tsx (Warm Cream Light / Deep Forest Dark)
        item {
            CocoflowCard {
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.heading,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Switch between the official Cocoflow Warm Cream and Deep Forest palettes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val isDark = uiState.preferences.darkTheme
                    Button(
                        onClick = { onSetDarkTheme(false) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isDark) colors.bannerBg else colors.recessed,
                            contentColor = if (!isDark) Color.White else colors.heading,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("theme_light_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LightMode,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Warm Cream", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { onSetDarkTheme(true) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) colors.accentTeal else colors.recessed,
                            contentColor = if (isDark) Color.White else colors.heading,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("theme_dark_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DarkMode,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Deep Forest", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Firebase Connection & Machine Info
        item {
            CocoflowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Firebase & machine details",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.heading,
                    )
                    StatusPillBadge(
                        text = if (uiState.firebaseConnected) "CONNECTED" else "DISCONNECTED",
                        tone = if (uiState.firebaseConnected) PillTone.OK else PillTone.FAULT,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                CocoflowInsetBox {
                    InfoRow("Machine Name", uiState.telemetry?.machineName ?: "Cocoflow")
                    InfoRow("Machine ID", uiState.configInfo.machineId)
                    InfoRow("Firebase Project", uiState.configInfo.projectId)
                    InfoRow("Telemetry Path", uiState.configInfo.telemetryPath)
                    InfoRow("Database URL", uiState.configInfo.databaseUrl)
                    InfoRow("Last Heartbeat", uiState.telemetry?.timestampIso ?: "None received yet")
                    InfoRow(
                        "Secrets Status",
                        if (uiState.configInfo.isConfigured) {
                            "Configured via BuildConfig"
                        } else {
                            "Missing: ${uiState.configInfo.missingKeys.joinToString(", ")}"
                        },
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onReconnect,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_reconnect_firebase_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = colors.heading,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reconnect Firebase Listener", color = colors.heading, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Firebase Operator Authentication (Email & Password — never anonymous for controls)
        item {
            CocoflowCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = colors.accentTeal,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Firebase operator authentication",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.heading,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sign in with a Cocoflow Firebase Email/Password account registered on ${uiState.configInfo.projectId}. Anonymous access is never used for actuator authorization.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (uiState.authSummary.isSignedIn) {
                    CocoflowInsetBox {
                        InfoRow("Status", "Authenticated")
                        InfoRow("Email", uiState.authSummary.email ?: "Authenticated user")
                        InfoRow("UID", uiState.authSummary.uid ?: "N/A")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.faultBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_signout_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = colors.faultText,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out", color = colors.faultText, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Operator Email") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accentTeal,
                                unfocusedBorderColor = colors.border,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_email_input"),
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accentTeal,
                                unfocusedBorderColor = colors.border,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_password_input"),
                        )
                        Button(
                            onClick = { onSignInWithEmail(email, password) },
                            enabled = uiState.configInfo.isConfigured && !uiState.isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.bannerBg,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_signin_button"),
                        ) {
                            Text("Sign In to Cocoflow Firebase", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Notification Preferences matching SettingsPage.tsx
        item {
            CocoflowCard {
                Text(
                    text = "Notification preferences",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.heading,
                )
                Spacer(modifier = Modifier.height(8.dp))
                PreferenceToggleRow(
                    title = "Cycle completion alerts",
                    desc = "Alert when milk cutoff reaches target mass.",
                    checked = uiState.preferences.notifyCycleComplete,
                    onCheckedChange = { onUpdateNotificationPrefs(it, null, null, null) },
                    testTag = "pref_cycle_complete",
                )
                HorizontalDivider(color = colors.border)
                PreferenceToggleRow(
                    title = "Reservoir low-water warnings",
                    desc = "Alert when float switch reports LOW / EMPTY.",
                    checked = uiState.preferences.notifyLowWater,
                    onCheckedChange = { onUpdateNotificationPrefs(null, it, null, null) },
                    testTag = "pref_low_water",
                )
                HorizontalDivider(color = colors.border)
                PreferenceToggleRow(
                    title = "Mesh filter reminders",
                    desc = "Track extraction cycles between filter washes.",
                    checked = uiState.preferences.notifyFilterReminder,
                    onCheckedChange = { onUpdateNotificationPrefs(null, null, it, null) },
                    testTag = "pref_filter_reminder",
                )
                HorizontalDivider(color = colors.border)
                PreferenceToggleRow(
                    title = "Critical safety interlock alerts",
                    desc = "Highlight open safety lid, missing scrap, or E-Stop.",
                    checked = uiState.preferences.notifySafetyFault,
                    onCheckedChange = { onUpdateNotificationPrefs(null, null, null, it) },
                    testTag = "pref_safety_fault",
                )
            }
        }

        // Honest Implementation Status Card
        item {
            CocoflowCard {
                Text(
                    text = "System capability & firmware status",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.heading,
                )
                Spacer(modifier = Modifier.height(10.dp))
                CapabilityRow(
                    ready = true,
                    title = "Working now",
                    detail = "Native Android Compose app, exact Cocoflow theme/logo/fonts, real-time Firebase RTDB telemetry listener (/machines/cocoflow-01/telemetry), freshness monitor, Email/Password Firebase Auth, safety interlock verification.",
                )
                Spacer(modifier = Modifier.height(10.dp))
                CapabilityRow(
                    ready = false,
                    title = "Needs ESP32 firmware & Firebase updates",
                    detail = "Remote START/STOP/Motor/Pump/Door actuation (current ESP32 code is USB Serial 115200 baud only; requires Wi-Fi + RTDB command stream + authenticated operator rules), and server-side cycle history logging to /machines/cocoflow-01/history.",
                )
            }
        }

        item { Spacer(modifier = Modifier.height(84.dp)) }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val colors = CocoflowThemeTokens.colors
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.muted,
        )
        Text(
            text = value,
            style = MonoSmallStyle,
            color = colors.heading,
        )
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val colors = CocoflowThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.heading,
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.accentTeal,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun CapabilityRow(
    ready: Boolean,
    title: String,
    detail: String,
) {
    val colors = CocoflowThemeTokens.colors
    CocoflowInsetBox {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.PendingActions,
                contentDescription = null,
                tint = if (ready) colors.okText else colors.warnText,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (ready) colors.okText else colors.warnText,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = colors.body,
        )
    }
}
