package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerState
import com.example.ui.components.FramedAvatar
import com.example.ui.components.RoyalBackground
import com.example.ui.components.RoyalCrestLogo
import com.example.ui.theme.CinzelDisplay
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldDark
import com.example.viewmodel.MatchConfig

@Composable
fun AppLaunchLoadingScreen(
    percent: Int,
    subtitle: String
) {
    RoyalBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp)
                .testTag("launch_loading_screen"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 500.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Center Emblem + Game Title
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RoyalCrestLogo(size = 138.dp)
                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        text = "ROYAL CHESS",
                        fontFamily = CinzelDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        letterSpacing = 3.5.sp,
                        color = RoyalGoldBright,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Classic Strategy & Tactics",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Master the board. Claim the crown.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentMuted
                    )
                }

                // Bottom Section: Rotating Loader ON TOP + 1% to 100% Loading Bar BELOW
                LoadingFooter(percent = percent, subtitle = subtitle)
            }
        }
    }
}

@Composable
fun MatchLoadingScreen(
    config: MatchConfig,
    playerState: PlayerState,
    percent: Int,
    subtitle: String
) {
    RoyalBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp)
                .testTag("match_loading_screen"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 500.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Mode Pill at top
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x33D9AE57))
                        .border(1.dp, Color(0x66D9AE57), RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = config.puzzle?.titleBn ?: config.mode.bnTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalGoldBright
                    )
                }

                // Center Versus Showcase
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            FramedAvatar(
                                avatarId = playerState.selectedAvatarId,
                                frameId = playerState.selectedFrameId,
                                size = 76.dp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = playerState.playerName,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText,
                                maxLines = 1
                            )
                        }

                        Text(
                            text = "VS",
                            fontFamily = CinzelDisplay,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = RoyalGold,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            FramedAvatar(
                                avatarId = config.opponentAvatarId,
                                frameId = config.opponentFrameId,
                                size = 76.dp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = config.opponentName,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText,
                                maxLines = 1
                            )
                        }
                    }

                    if (config.mode == com.example.chess.GameMode.COMPUTER) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Level: ${config.difficulty.bnName} (${config.difficulty.rating})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentMuted
                        )
                    } else if (config.puzzle != null) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = config.puzzle.objectiveBn,
                            style = MaterialTheme.typography.bodyLarge,
                            color = RoyalGoldBright
                        )
                    }
                }

                // Bottom Section: Rotating Loader + 1%-100% Progress Bar
                LoadingFooter(percent = percent, subtitle = subtitle)
            }
        }
    }
}

@Composable
private fun LoadingFooter(percent: Int, subtitle: String) {
    val transition = rememberInfiniteTransition(label = "royal_spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinner_angle"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        // Rotating Loading Animation above bar
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp)) {
            Canvas(modifier = Modifier.size(46.dp)) {
                drawCircle(
                    color = Color(0x33D9AE57),
                    style = Stroke(width = 4.dp.toPx())
                )
                rotate(degrees = angle) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color.Transparent, RoyalGold, RoyalGoldBright)
                        ),
                        startAngle = 0f,
                        sweepAngle = 250f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
            Text(
                text = "♚",
                color = RoyalGoldBright,
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Progress Bar + Percentage (left to right)
        val fraction = (percent.coerceIn(1, 100)) / 100f
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ParchmentMuted
            )
            Text(
                text = "${percent.coerceIn(1, 100)}%",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = RoyalGoldBright,
                modifier = Modifier.testTag("loading_percent_text")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF1A2232))
                .border(1.dp, Color(0x55D9AE57), RoundedCornerShape(50))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(RoyalGoldDark, RoyalGold, RoyalGoldBright)
                        )
                    )
            )
        }
    }
}
