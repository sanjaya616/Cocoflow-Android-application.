package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.TelemetryFreshness
import com.example.ui.components.ControlConfirmationDialog
import com.example.ui.components.IntroCurtainOverlay
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MachineControlScreen
import com.example.ui.screens.SensorsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CocoflowTheme
import com.example.ui.theme.CocoflowThemeTokens
import com.example.ui.viewmodel.CocoflowUiState
import com.example.ui.viewmodel.CocoflowViewModel
import kotlinx.serialization.Serializable

@Serializable
data object DashboardRoute

@Serializable
data object ControlRoute

@Serializable
data object SensorsRoute

@Serializable
data object ActivityRoute

@Serializable
data object SettingsRoute

private data class CocoflowNavDestination(
    val route: Any,
    val label: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isPrimary: Boolean = false,
    val testTag: String,
)

private val NAV_DESTINATIONS = listOf(
    CocoflowNavDestination(
        route = DashboardRoute,
        label = "Dashboard",
        title = "Dashboard",
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_tab_dashboard",
    ),
    CocoflowNavDestination(
        route = ControlRoute,
        label = "Control",
        title = "Machine Control",
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        isPrimary = true,
        testTag = "nav_tab_control",
    ),
    CocoflowNavDestination(
        route = SensorsRoute,
        label = "Sensors",
        title = "Live Sensors",
        selectedIcon = Icons.Rounded.Sensors,
        unselectedIcon = Icons.Outlined.Sensors,
        testTag = "nav_tab_sensors",
    ),
    CocoflowNavDestination(
        route = ActivityRoute,
        label = "Activity",
        title = "Activity & History",
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_tab_activity",
    ),
    CocoflowNavDestination(
        route = SettingsRoute,
        label = "Settings",
        title = "Settings",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_settings",
    ),
)

@Composable
fun CocoflowApp(
    viewModel: CocoflowViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var introDismissed by rememberSaveable { mutableStateOf(false) }
    var notificationsOpen by rememberSaveable { mutableStateOf(false) }

    CocoflowTheme(darkTheme = uiState.preferences.darkTheme) {
        val colors = CocoflowThemeTokens.colors
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = backStackEntry?.destination

        val activeNav = NAV_DESTINATIONS.firstOrNull { dest ->
            currentDestination?.hasRoute(dest.route::class) == true
        } ?: NAV_DESTINATIONS.first()

        fun navigateTo(route: Any) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.canvas),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        CocoflowSideRail(
                            activeNav = activeNav,
                            onSelect = { navigateTo(it.route) },
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.statusBars),
                        ) {
                            CocoflowTopHeader(
                                title = activeNav.title,
                                uiState = uiState,
                                onOpenNotifications = { notificationsOpen = true },
                            )

                            // Active Safety Fault Banner matching Layout.tsx
                            val activeFaults = uiState.telemetry?.activeFaults.orEmpty()
                            if (activeFaults.isNotEmpty()) {
                                Surface(
                                    color = colors.faultBg,
                                    border = BorderStroke(1.dp, colors.faultBorder),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = null,
                                                tint = colors.faultText,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = "Safety Interlock: ${activeFaults.joinToString(" · ")}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.faultText,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        TextButton(onClick = { navigateTo(ControlRoute) }) {
                                            Text(
                                                "Inspect",
                                                color = colors.faultText,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                NavHost(
                                    navController = navController,
                                    startDestination = DashboardRoute,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 840.dp),
                                ) {
                                    composable<DashboardRoute> {
                                        DashboardScreen(
                                            uiState = uiState,
                                            onOpenControl = { navigateTo(ControlRoute) },
                                            onOpenSettings = { navigateTo(SettingsRoute) },
                                        )
                                    }
                                    composable<ControlRoute> {
                                        MachineControlScreen(
                                            uiState = uiState,
                                            onSelectMode = viewModel::selectMode,
                                            onRequestAction = viewModel::requestControlAction,
                                            onClearFeedback = viewModel::clearControlFeedback,
                                        )
                                    }
                                    composable<SensorsRoute> {
                                        SensorsScreen(uiState = uiState)
                                    }
                                    composable<ActivityRoute> {
                                        ActivityScreen(uiState = uiState)
                                    }
                                    composable<SettingsRoute> {
                                        SettingsScreen(
                                            uiState = uiState,
                                            onSetDarkTheme = viewModel::setDarkTheme,
                                            onSignInWithEmail = viewModel::signInWithEmail,
                                            onSignOut = viewModel::signOutFirebase,
                                            onReconnect = viewModel::reconnectFirebase,
                                            onUpdateNotificationPrefs = viewModel::updateNotificationPrefs,
                                        )
                                    }
                                }
                            }
                        }

                        // Floating Dark Forest Mobile Navigation Dock matching Layout.tsx
                        if (!useNavigationRail) {
                            CocoflowFloatingBottomDock(
                                activeNav = activeNav,
                                onSelect = { navigateTo(it.route) },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }

                        // Transient Cocoflow Toast Banner
                        androidx.compose.animation.AnimatedVisibility(
                            visible = uiState.toastMessage != null,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    bottom = if (useNavigationRail) 16.dp else 82.dp,
                                ),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.dockBg,
                                shadowElevation = 8.dp,
                                border = BorderStroke(1.dp, colors.accentTeal.copy(alpha = 0.4f)),
                            ) {
                                Text(
                                    text = uiState.toastMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Confirmation Dialog for Machine Actions
            uiState.pendingAction?.let { pending ->
                ControlConfirmationDialog(
                    action = pending,
                    onDismiss = viewModel::dismissPendingAction,
                    onConfirm = viewModel::confirmPendingAction,
                )
            }

            // System Notifications Dialog
            if (notificationsOpen) {
                NotificationsDialog(
                    uiState = uiState,
                    onDismiss = { notificationsOpen = false },
                    onMarkAllRead = {
                        viewModel.acknowledgeAllAlerts()
                    },
                )
            }

            // Official Cocoflow Intro Curtain Overlay matching LandingIntroCurtain.tsx
            AnimatedVisibility(
                visible = !introDismissed,
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            ) {
                IntroCurtainOverlay(onEnter = { introDismissed = true })
            }
        }
    }
}

@Composable
private fun CocoflowTopHeader(
    title: String,
    uiState: CocoflowUiState,
    onOpenNotifications: () -> Unit,
) {
    val colors = CocoflowThemeTokens.colors
    val isLive = uiState.firebaseConnected && uiState.freshness == TelemetryFreshness.LIVE

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.size(36.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.cocoflow_logo),
                    contentDescription = stringResource(R.string.cd_brand_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(3.dp),
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "COCOFLOW · ${uiState.configInfo.machineId}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Compact Live / Offline status chip matching Layout.tsx header
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isLive) colors.accentTeal else colors.faultText),
                    )
                    Text(
                        text = if (isLive) "Live" else if (uiState.firebaseConnected) "Idle" else "Offline",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.heading,
                    )
                }
            }

            // Notification Bell Button (48.dp touch target)
            Box {
                Surface(
                    shape = CircleShape,
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("top_notifications_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = stringResource(R.string.cd_notifications),
                            tint = colors.heading,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                if (uiState.unreadAlertCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.accentTeal),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = uiState.unreadAlertCount.coerceAtMost(9).toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CocoflowFloatingBottomDock(
    activeNav: CocoflowNavDestination,
    onSelect: (CocoflowNavDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CocoflowThemeTokens.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp),
        shape = RoundedCornerShape(26.dp),
        color = colors.dockBg,
        shadowElevation = 12.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NAV_DESTINATIONS.forEach { dest ->
                val isSelected = activeNav.route == dest.route
                val containerBg = when {
                    dest.isPrimary && isSelected -> colors.dockPrimaryBg
                    dest.isPrimary -> colors.dockActiveBg
                    isSelected -> colors.dockActiveBg
                    else -> Color.Transparent
                }
                val contentTint = when {
                    isSelected -> Color.White
                    dest.isPrimary -> colors.mintSurface
                    else -> colors.dockInactiveText
                }

                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(containerBg)
                        .clickable { onSelect(dest) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag(dest.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                        tint = contentTint,
                        modifier = Modifier.size(21.dp),
                    )
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = contentTint,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun CocoflowSideRail(
    activeNav: CocoflowNavDestination,
    onSelect: (CocoflowNavDestination) -> Unit,
) {
    val colors = CocoflowThemeTokens.colors
    NavigationRail(
        containerColor = colors.dockBg,
        contentColor = Color.White,
        header = {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(44.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.cocoflow_logo),
                    contentDescription = stringResource(R.string.cd_brand_logo),
                    modifier = Modifier.padding(4.dp),
                )
            }
        },
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        NAV_DESTINATIONS.forEach { dest ->
            val selected = activeNav.route == dest.route
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(dest) },
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                    )
                },
                label = { Text(dest.label, maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    indicatorColor = colors.dockPrimaryBg,
                    unselectedIconColor = colors.dockInactiveText,
                    unselectedTextColor = colors.dockInactiveText,
                ),
            )
        }
    }
}

@Composable
private fun NotificationsDialog(
    uiState: CocoflowUiState,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
) {
    val colors = CocoflowThemeTokens.colors
    val faults = uiState.telemetry?.activeFaults.orEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "System Notifications",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.heading,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog),
                        tint = colors.muted,
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (faults.isEmpty() && uiState.activityEvents.isEmpty()) {
                    Text(
                        text = "No safety faults or machine notifications recorded.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted,
                    )
                } else {
                    faults.forEach { fault ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.faultBg,
                            border = BorderStroke(1.dp, colors.faultBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Safety Interlock: $fault",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.faultText,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                    uiState.activityEvents.take(5).forEach { ev ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.recessed,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = ev.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.heading,
                                )
                                Text(
                                    text = ev.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onMarkAllRead()
                    onDismiss()
                },
            ) {
                Text("Mark Read", color = colors.accentTeal, fontWeight = FontWeight.Bold)
            }
        },
    )
}
