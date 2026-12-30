package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AccentFreshLight
import com.example.ui.theme.AccentTealDark
import com.example.ui.theme.AccentTealLight
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.ForestIntroEnd
import com.example.ui.theme.ForestIntroStart
import com.example.ui.theme.MintSoft
import com.example.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Exact Cocoflow website cubic-bezier easing: [0.16, 1, 0.3, 1].
 */
val CocoflowEaseOutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

@Composable
fun rememberReducedMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * High-fidelity native Jetpack Compose recreation of LandingIntroCurtain.tsx:
 * - Atmospheric coconut backdrop zoom-in + Deep Forest radial vignette
 * - Breathing ambient emerald & teal radial light halos
 * - Frosted pearl stage card entrance with top specular hairline
 * - Gently swaying foreground palm fronds
 * - Double-ringed porcelain logo medallion with 24s clockwise orbital emerald ring
 *   and 38s counter-rotating dashed precision ring
 * - ScaleX botanical divider reveal & gradient-brushed two-tone Poppins heading
 * - Luminous ivory scroll/swipe-to-enter capsule with animated indicator dot
 *   and native vertical swipe-up gesture + tap dismissal
 * - Respects Android system reduced-motion setting
 */
@Composable
fun IntroCurtainOverlay(
    onEnter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotionEnabled()

    // Staggered entrance animatables reproducing LandingIntroCurtain.tsx choreography
    val backdropAlpha = remember { Animatable(if (reducedMotion) 0.24f else 0f) }
    val backdropScale = remember { Animatable(if (reducedMotion) 1.02f else 1.08f) }
    val cardProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val medallionProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val frondProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val dividerProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val titleProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val ctaProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        launch {
            backdropAlpha.animateTo(0.24f, tween(1400, easing = CocoflowEaseOutExpo))
        }
        launch {
            backdropScale.animateTo(1.02f, tween(1400, easing = CocoflowEaseOutExpo))
        }
        launch {
            cardProgress.animateTo(1f, tween(780, easing = CocoflowEaseOutExpo))
        }
        launch {
            delay(80)
            medallionProgress.animateTo(1f, tween(780, easing = CocoflowEaseOutExpo))
        }
        launch {
            delay(240)
            titleProgress.animateTo(1f, tween(720, easing = CocoflowEaseOutExpo))
        }
        launch {
            delay(260)
            frondProgress.animateTo(1f, tween(650, easing = CocoflowEaseOutExpo))
        }
        launch {
            delay(280)
            dividerProgress.animateTo(1f, tween(650, easing = CocoflowEaseOutExpo))
        }
        launch {
            delay(450)
            ctaProgress.animateTo(1f, tween(600, easing = CocoflowEaseOutExpo))
        }
    }

    // Continuous ambient motion (paused automatically when reducedMotion is active)
    val infinite = rememberInfiniteTransition(label = "cocoflow_intro_ambient")

    val emeraldHaloScale by if (reducedMotion) remember { mutableFloatStateOf(1.04f) } else {
        infinite.animateFloat(
            initialValue = 1f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(8000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "emerald_halo_scale",
        )
    }
    val emeraldHaloAlpha by if (reducedMotion) remember { mutableFloatStateOf(0.42f) } else {
        infinite.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.50f,
            animationSpec = infiniteRepeatable(tween(8000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "emerald_halo_alpha",
        )
    }
    val tealHaloScale by if (reducedMotion) remember { mutableFloatStateOf(1.05f) } else {
        infinite.animateFloat(
            initialValue = 1f,
            targetValue = 1.10f,
            animationSpec = infiniteRepeatable(tween(9500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "teal_halo_scale",
        )
    }
    val tealHaloAlpha by if (reducedMotion) remember { mutableFloatStateOf(0.36f) } else {
        infinite.animateFloat(
            initialValue = 0.28f,
            targetValue = 0.45f,
            animationSpec = infiniteRepeatable(tween(9500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "teal_halo_alpha",
        )
    }

    val outerRingDeg by if (reducedMotion) remember { mutableFloatStateOf(0f) } else {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
            label = "outer_orbital_ring",
        )
    }
    val innerRingDeg by if (reducedMotion) remember { mutableFloatStateOf(0f) } else {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = -360f,
            animationSpec = infiniteRepeatable(tween(38000, easing = LinearEasing), RepeatMode.Restart),
            label = "inner_dashed_ring",
        )
    }

    val topFrondRot by if (reducedMotion) remember { mutableFloatStateOf(-12f) } else {
        infinite.animateFloat(
            initialValue = -14f,
            targetValue = -7f,
            animationSpec = infiniteRepeatable(tween(6500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "top_frond_rot",
        )
    }
    val topFrondOffsetY by if (reducedMotion) remember { mutableFloatStateOf(0f) } else {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = -4f,
            animationSpec = infiniteRepeatable(tween(5500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "top_frond_y",
        )
    }
    val bottomFrondRot by if (reducedMotion) remember { mutableFloatStateOf(155f) } else {
        infinite.animateFloat(
            initialValue = 152f,
            targetValue = 160f,
            animationSpec = infiniteRepeatable(tween(7200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "bottom_frond_rot",
        )
    }
    val bottomFrondOffsetY by if (reducedMotion) remember { mutableFloatStateOf(0f) } else {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(tween(6000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "bottom_frond_y",
        )
    }

    val scrollDotY by if (reducedMotion) remember { mutableFloatStateOf(4f) } else {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 11f,
            animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "scroll_dot_y",
        )
    }
    val scrollDotAlpha by if (reducedMotion) remember { mutableFloatStateOf(0.85f) } else {
        infinite.animateFloat(
            initialValue = 1f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "scroll_dot_alpha",
        )
    }

    var accumulatedSwipeUp by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(ForestIntroStart, ForestDeep, ForestIntroEnd),
                ),
            )
            .pointerInput(onEnter) {
                detectVerticalDragGestures(
                    onDragStart = { accumulatedSwipeUp = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        if (dragAmount < 0f) {
                            accumulatedSwipeUp += -dragAmount
                            if (accumulatedSwipeUp > 48f) {
                                onEnter()
                            }
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // Atmospheric real coconut & palm backdrop with slow reveal & radial Deep Forest vignette
        Image(
            painter = painterResource(id = R.drawable.coconut_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = backdropAlpha.value
                    scaleX = backdropScale.value
                    scaleY = backdropScale.value
                }
                .blur(18.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ForestDeep.copy(alpha = 0.35f),
                            ForestIntroStart.copy(alpha = 0.88f),
                            Color(0xFF091A16),
                        ),
                    ),
                ),
        )

        // Ambient breathing emerald (top-left) and teal (bottom-right) radial halos
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AccentFreshLight.copy(alpha = 0.24f * emeraldHaloAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.1f, size.height * 0.12f),
                    radius = size.minDimension * 0.65f * emeraldHaloScale,
                ),
                center = Offset(size.width * 0.1f, size.height * 0.12f),
                radius = size.minDimension * 0.65f * emeraldHaloScale,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AccentTealLight.copy(alpha = 0.28f * tealHaloAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.9f, size.height * 0.88f),
                    radius = size.minDimension * 0.68f * tealHaloScale,
                ),
                center = Offset(size.width * 0.9f, size.height * 0.88f),
                radius = size.minDimension * 0.68f * tealHaloScale,
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center,
        ) {
            val isCompactHeight = maxHeight < 640.dp
            val medallionBoxSize = if (isCompactHeight) 142.dp else 196.dp
            val outerRingSize = if (isCompactHeight) 138.dp else 190.dp
            val innerRingSize = if (isCompactHeight) 124.dp else 170.dp
            val logoDiscSize = if (isCompactHeight) 108.dp else 148.dp
            val cardVertPad = if (isCompactHeight) 20.dp else 36.dp
            val ctaSpacer = if (isCompactHeight) 14.dp else 26.dp

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = if (isCompactHeight) 12.dp else 20.dp)
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Luminous Frosted-Pearl Stage Card matching LandingIntroCurtain.tsx
            Surface(
                shape = RoundedCornerShape(34.dp),
                color = SurfaceWhite.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                shadowElevation = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val p = cardProgress.value
                        alpha = p
                        scaleX = 0.94f + (0.06f * p)
                        scaleY = 0.94f + (0.06f * p)
                        translationY = (1f - p) * 20.dp.toPx()
                    },
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(
                                SurfaceWhite.copy(alpha = 0.96f),
                                Color(0xFFF7FAF8).copy(alpha = 0.94f),
                                Color(0xFFE8F1EC).copy(alpha = 0.90f),
                            ),
                        ),
                    ),
                ) {
                    // Subtle top glass specular highlight
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth(0.75f)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color.White, Color.Transparent),
                                ),
                            ),
                    )

                    // Gently swaying foreground palm fronds
                    Image(
                        painter = painterResource(id = R.drawable.palm_frond),
                        contentDescription = null,
                        modifier = Modifier
                            .size(92.dp)
                            .align(Alignment.TopStart)
                            .offset(x = (-8).dp, y = (4 + topFrondOffsetY).dp)
                            .graphicsLayer {
                                val p = frondProgress.value
                                alpha = p * 0.9f
                                scaleX = 0.65f + (0.35f * p)
                                scaleY = 0.65f + (0.35f * p)
                                rotationZ = topFrondRot
                            },
                    )
                    Image(
                        painter = painterResource(id = R.drawable.palm_frond),
                        contentDescription = null,
                        modifier = Modifier
                            .size(84.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = 8.dp, y = (-4 + bottomFrondOffsetY).dp)
                            .graphicsLayer {
                                val p = frondProgress.value
                                alpha = p * 0.85f
                                scaleX = 0.65f + (0.35f * p)
                                scaleY = 0.65f + (0.35f * p)
                                rotationZ = bottomFrondRot
                            },
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = cardVertPad),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Precision Double-Ringed Porcelain Logo Medallion
                        Box(
                            modifier = Modifier.size(medallionBoxSize),
                            contentAlignment = Alignment.Center,
                        ) {
                            // Warm mint glow under medallion
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            AccentTealLight.copy(alpha = 0.22f),
                                            Color.Transparent,
                                        ),
                                    ),
                                    radius = size.minDimension * 0.52f,
                                )
                            }

                            // Outer orbital emerald ring with glowing satellite dot (24s CW)
                            Canvas(
                                modifier = Modifier
                                    .size(outerRingSize)
                                    .graphicsLayer {
                                        alpha = medallionProgress.value
                                        rotationZ = outerRingDeg
                                    },
                            ) {
                                val radius = size.minDimension / 2f - 6.dp.toPx()
                                drawCircle(
                                    color = AccentTealLight.copy(alpha = 0.28f),
                                    radius = radius,
                                    style = Stroke(width = 1.2.dp.toPx()),
                                )
                                val dotCenter = Offset(size.width / 2f, size.height / 2f - radius)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(AccentFreshLight.copy(alpha = 0.55f), Color.Transparent),
                                        center = dotCenter,
                                        radius = 12.dp.toPx(),
                                    ),
                                    center = dotCenter,
                                    radius = 12.dp.toPx(),
                                )
                                drawCircle(
                                    brush = Brush.linearGradient(
                                        colors = listOf(AccentFreshLight, AccentTealLight),
                                    ),
                                    center = dotCenter,
                                    radius = 4.5.dp.toPx(),
                                )
                            }

                            // Inner counter-rotating dashed precision ring (38s CCW)
                            Canvas(
                                modifier = Modifier
                                    .size(innerRingSize)
                                    .graphicsLayer {
                                        alpha = medallionProgress.value * 0.45f
                                        rotationZ = innerRingDeg
                                    },
                            ) {
                                drawCircle(
                                    color = ForestElevated.copy(alpha = 0.45f),
                                    radius = size.minDimension / 2f - 2.dp.toPx(),
                                    style = Stroke(
                                        width = 1.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                                    ),
                                )
                            }

                            // Porcelain medallion housing official COCOFLOW Logo
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFF5F9F7),
                                border = BorderStroke(1.dp, ForestDeep.copy(alpha = 0.06f)),
                                shadowElevation = 14.dp,
                                modifier = Modifier
                                    .size(logoDiscSize)
                                    .graphicsLayer {
                                        val p = medallionProgress.value
                                        alpha = p
                                        scaleX = 0.86f + (0.14f * p)
                                        scaleY = 0.86f + (0.14f * p)
                                        translationY = (1f - p) * 10.dp.toPx()
                                    },
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.cocoflow_logo),
                                    contentDescription = stringResource(R.string.cd_brand_logo),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp)
                                        .clip(CircleShape),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Hairline Botanical Divider animating scaleX 0 -> 1
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.graphicsLayer {
                                alpha = dividerProgress.value
                                scaleX = dividerProgress.value.coerceAtLeast(0.01f)
                            },
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color.Transparent, AccentTealLight.copy(alpha = 0.65f)),
                                        ),
                                    ),
                            )
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(AccentFreshLight),
                            )
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(AccentTealLight.copy(alpha = 0.65f), Color.Transparent),
                                        ),
                                    ),
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Editorial Two-Tone Poppins Title Lockup with gradient-brushed italic line
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.graphicsLayer {
                                val p = titleProgress.value
                                alpha = p
                                translationY = (1f - p) * 16.dp.toPx()
                            },
                        ) {
                            Text(
                                text = "Smart Coconut Milk",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ForestDeep,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Extraction System",
                                style = MaterialTheme.typography.headlineMedium.merge(
                                    TextStyle(
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Medium,
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(ForestElevated, AccentTealLight, AccentFreshLight),
                                        ),
                                    ),
                                ),
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "COCOFLOW MOBILE · MACHINE cocoflow-01",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestElevated.copy(alpha = 0.72f),
                                letterSpacing = 1.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(ctaSpacer))

            // Luminous Ivory Scroll / Swipe-to-Enter Indicator matching LandingIntroCurtain.tsx
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Enter Cocoflow dashboard",
                        onClick = onEnter,
                    )
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .graphicsLayer {
                        val p = ctaProgress.value
                        alpha = p
                        translationY = (1f - p) * 8.dp.toPx()
                    }
                    .testTag("enter_cocoflow_button"),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, MintSoft.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .width(22.dp)
                        .height(36.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 5.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(y = scrollDotY.dp)
                                .alpha(scrollDotAlpha)
                                .width(4.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(AccentTealDark),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "SWIPE UP OR TAP TO ENTER",
                        style = MaterialTheme.typography.labelMedium,
                        color = MintSoft.copy(alpha = 0.92f),
                        letterSpacing = 2.sp,
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = AccentTealDark,
                        modifier = Modifier.size(16.dp),
                    )
                }

                Text(
                    text = "Real-time Firebase Telemetry · cocoflow-d6d46",
                    style = MaterialTheme.typography.bodySmall,
                    color = AccentTealDark.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center,
                )
            }
            }
        }
    }
}
