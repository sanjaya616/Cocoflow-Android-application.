package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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

/**
 * Recreates the website's LandingIntroCurtain.tsx brand welcome stage with
 * official Cocoflow logo medallion, palm fronds, and Deep Forest gradient.
 */
@Composable
fun IntroCurtainOverlay(
    onEnter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(ForestIntroStart, ForestDeep, ForestIntroEnd),
                ),
            )
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle atmospheric coconut backdrop matching LandingIntroCurtain.tsx
        Image(
            painter = painterResource(id = R.drawable.coconut_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.14f),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Frosted pearl centerpiece card
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(34.dp),
                    color = SurfaceWhite.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                    shadowElevation = 24.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box {
                        // Decorative palm fronds at top-left & bottom-right
                        Image(
                            painter = painterResource(id = R.drawable.palm_frond),
                            contentDescription = null,
                            modifier = Modifier
                                .size(86.dp)
                                .align(Alignment.TopStart)
                                .rotate(-18f)
                                .alpha(0.85f),
                        )
                        Image(
                            painter = painterResource(id = R.drawable.palm_frond),
                            contentDescription = null,
                            modifier = Modifier
                                .size(78.dp)
                                .align(Alignment.BottomEnd)
                                .rotate(155f)
                                .alpha(0.8f),
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp, vertical = 38.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            // Double-ringed porcelain logo medallion
                            Box(
                                modifier = Modifier
                                    .size(164.dp)
                                    .border(1.dp, AccentTealLight.copy(alpha = 0.3f), CircleShape)
                                    .padding(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF2F7F6)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.cocoflow_logo),
                                    contentDescription = stringResource(R.string.cd_brand_logo),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(134.dp)
                                        .clip(CircleShape),
                                )
                            }

                            Spacer(modifier = Modifier.height(22.dp))

                            // Hairline botanical divider
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(38.dp)
                                        .height(1.dp)
                                        .background(AccentTealLight.copy(alpha = 0.5f)),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(AccentFreshLight),
                                )
                                Box(
                                    modifier = Modifier
                                        .width(38.dp)
                                        .height(1.dp)
                                        .background(AccentTealLight.copy(alpha = 0.5f)),
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = "Smart Coconut Milk",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ForestDeep,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Extraction System",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = AccentTealLight,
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

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onEnter,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentTealLight,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("enter_cocoflow_button"),
            ) {
                Text(
                    text = "OPEN DASHBOARD",
                    style = MaterialTheme.typography.labelLarge,
                    letterSpacing = 1.4.sp,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MintSoft,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Real-time Firebase Telemetry · cocoflow-d6d46",
                style = MaterialTheme.typography.bodySmall,
                color = AccentTealDark.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
        }
    }
}
