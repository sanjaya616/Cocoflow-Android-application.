package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Exact Cocoflow website color tokens (from src/index.css, Layout.tsx, DashboardPage.tsx, MachineControlPage.tsx)
val ForestDeep = Color(0xFF102D27)
val ForestBanner = Color(0xFF12382D)
val ForestElevated = Color(0xFF183F35)
val ForestHeading = Color(0xFF17382F)
val ForestDarkest = Color(0xFF081411)
val ForestNightCanvas = Color(0xFF0B1915)
val ForestNightSurface = Color(0xFF11241E)
val ForestNightCard = Color(0xFF10241E)
val ForestNightRecessed = Color(0xFF172D26)
val ForestNightBorder = Color(0xFF263B34)
val ForestIntroStart = Color(0xFF0B1F1A)
val ForestIntroEnd = Color(0xFF173D33)

val CanvasLight = Color(0xFFF5F7F6)
val SurfaceWhite = Color(0xFFFFFFFF)
val RecessedLight = Color(0xFFEEF2EF)
val RecessedSoft = Color(0xFFF1F6F2)
val BorderLight = Color(0xFFDDE7E1)

val MintSoft = Color(0xFFDDEBE1)
val MintPill = Color(0xFFDCEDE2)
val MintButtonLow = Color(0xFFA9D9B9)
val MintButtonHigh = Color(0xFF8FC7B2)
val MintBannerText = Color(0xFFB9DCCB)
val MintBannerSub = Color(0xFFD2E6DB)

val AccentTealLight = Color(0xFF4E9B85)
val AccentTealDark = Color(0xFF5CB89E)
val AccentFreshLight = Color(0xFF5BB344)
val AccentFreshDark = Color(0xFF6FD158)
val AccentSageLight = Color(0xFFA8BFA8)
val AccentSageDark = Color(0xFF8BA88B)

val TextMutedLight = Color(0xFF73827B)
val TextMutedDark = Color(0xFFA3B3AC)
val TextBodyLight = Color(0xFF5F7169)
val TextBodyDark = Color(0xFFC0CEC7)
val TextPrimaryDark = Color(0xFFF2F5F3)

// Semantic status tokens matching website badges and alerts
val StatusOkTextLight = Color(0xFF047857)
val StatusOkBgLight = Color(0xFFECFDF5)
val StatusOkTextDark = Color(0xFF6EE7B7)
val StatusOkBgDark = Color(0xFF0D2E23)

val StatusWarnTextLight = Color(0xFFB45309)
val StatusWarnBgLight = Color(0xFFFFFBEB)
val StatusWarnBorderLight = Color(0xFFFCD34D)
val StatusWarnTextDark = Color(0xFFFCD34D)
val StatusWarnBgDark = Color(0xFF2B210B)
val StatusWarnBorderDark = Color(0xFF78350F)

val StatusFaultTextLight = Color(0xFF9E3B3B)
val StatusFaultBgLight = Color(0xFFFEF2F2)
val StatusFaultBorderLight = Color(0xFFFECACA)
val StatusFaultTextDark = Color(0xFFFFB4A9)
val StatusFaultBgDark = Color(0xFF331414)
val StatusFaultBorderDark = Color(0xFF7F1D1D)

val StopButtonBg = Color(0xFFF2C5C2)
val StopButtonText = Color(0xFF6B1E1E)
val TerminalBg = Color(0xFF111D19)
val TerminalText = Color(0xFFDDE8E2)

@Immutable
data class CocoflowColors(
    val canvas: Color,
    val surface: Color,
    val recessed: Color,
    val border: Color,
    val bannerBg: Color,
    val bannerSubtle: Color,
    val bannerBody: Color,
    val dockBg: Color,
    val dockActiveBg: Color,
    val dockPrimaryBg: Color,
    val dockInactiveText: Color,
    val heading: Color,
    val body: Color,
    val muted: Color,
    val accentTeal: Color,
    val accentFresh: Color,
    val accentSage: Color,
    val mintSurface: Color,
    val lowButtonBg: Color,
    val highButtonBg: Color,
    val buttonDarkText: Color,
    val okText: Color,
    val okBg: Color,
    val warnText: Color,
    val warnBg: Color,
    val warnBorder: Color,
    val faultText: Color,
    val faultBg: Color,
    val faultBorder: Color,
    val stopBg: Color,
    val stopText: Color,
    val terminalBg: Color,
    val terminalText: Color,
)

val LightCocoflowColors = CocoflowColors(
    canvas = CanvasLight,
    surface = SurfaceWhite,
    recessed = RecessedSoft,
    border = BorderLight,
    bannerBg = ForestBanner,
    bannerSubtle = MintBannerText,
    bannerBody = MintBannerSub,
    dockBg = ForestDeep,
    dockActiveBg = ForestElevated,
    dockPrimaryBg = AccentTealLight,
    dockInactiveText = AccentSageLight,
    heading = ForestHeading,
    body = TextBodyLight,
    muted = TextMutedLight,
    accentTeal = AccentTealLight,
    accentFresh = AccentFreshLight,
    accentSage = AccentSageLight,
    mintSurface = MintSoft,
    lowButtonBg = MintButtonLow,
    highButtonBg = MintButtonHigh,
    buttonDarkText = ForestBanner,
    okText = StatusOkTextLight,
    okBg = StatusOkBgLight,
    warnText = StatusWarnTextLight,
    warnBg = StatusWarnBgLight,
    warnBorder = StatusWarnBorderLight,
    faultText = StatusFaultTextLight,
    faultBg = StatusFaultBgLight,
    faultBorder = StatusFaultBorderLight,
    stopBg = StopButtonBg,
    stopText = StopButtonText,
    terminalBg = TerminalBg,
    terminalText = TerminalText,
)

val DarkCocoflowColors = CocoflowColors(
    canvas = ForestNightCanvas,
    surface = ForestNightCard,
    recessed = ForestNightRecessed,
    border = ForestNightBorder,
    bannerBg = ForestBanner,
    bannerSubtle = MintBannerText,
    bannerBody = MintBannerSub,
    dockBg = ForestDarkest,
    dockActiveBg = ForestElevated,
    dockPrimaryBg = AccentTealLight,
    dockInactiveText = AccentSageDark,
    heading = TextPrimaryDark,
    body = TextBodyDark,
    muted = TextMutedDark,
    accentTeal = AccentTealDark,
    accentFresh = AccentFreshDark,
    accentSage = AccentSageDark,
    mintSurface = ForestElevated,
    lowButtonBg = MintButtonLow,
    highButtonBg = MintButtonHigh,
    buttonDarkText = ForestBanner,
    okText = StatusOkTextDark,
    okBg = StatusOkBgDark,
    warnText = StatusWarnTextDark,
    warnBg = StatusWarnBgDark,
    warnBorder = StatusWarnBorderDark,
    faultText = StatusFaultTextDark,
    faultBg = StatusFaultBgDark,
    faultBorder = StatusFaultBorderDark,
    stopBg = StopButtonBg,
    stopText = StopButtonText,
    terminalBg = TerminalBg,
    terminalText = TerminalText,
)

val LocalCocoflowColors = staticCompositionLocalOf { LightCocoflowColors }
