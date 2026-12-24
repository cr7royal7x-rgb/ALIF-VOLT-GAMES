package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PlayerState
import com.example.ui.components.FramedAvatar
import com.example.ui.components.RoyalBackground
import com.example.ui.components.RoyalCrestLogo
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.ChessGreenBright
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalGoldBright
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
                    .widthIn(max = 480.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_royal_ludo_icon_1798133168508),
                            contentDescription = "Royal Ludo Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .border(1.6.dp, RoyalGoldBright.copy(alpha = 0.78f), RoundedCornerShape(24.dp))
                        )
                        Image(
                            painter = painterResource(R.drawable.img_royal_chess_emblem_1798135269224),
                            contentDescription = "Royal Chess Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .border(1.6.dp, Color(0xFF60A5FA).copy(alpha = 0.78f), RoundedCornerShape(24.dp))
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "ROYAL ARENA",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 30.sp,
                            letterSpacing = 4.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = RoyalGoldBright,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ROYAL LUDO  ·  ROYAL CHESS  ·  ALIFVOLT",
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        color = ChessGreenBright.copy(alpha = 0.9f)
                    )
                }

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
                    .widthIn(max = 480.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ObsidianSurface)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(50))
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = config.puzzle?.titleBn ?: config.mode.bnTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = ChessGreenBright
                    )
                }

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
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText,
                                maxLines = 1
                            )
                        }

                        Text(
                            text = "VS",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = ParchmentMuted,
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
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText,
                                maxLines = 1
                            )
                        }
                    }

                    if (config.mode == com.example.chess.GameMode.COMPUTER) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "${config.difficulty.bnName} · Rating ${config.difficulty.rating}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentMuted
                        )
                    } else if (config.puzzle != null) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = config.puzzle.objectiveBn,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ChessGreenBright
                        )
                    }
                }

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
            animation = tween(durationMillis = 1000, easing = LinearEasing),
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
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
            Canvas(modifier = Modifier.size(38.dp)) {
                drawCircle(
                    color = ObsidianSurfaceElevated,
                    style = Stroke(width = 3.5.dp.toPx())
                )
                rotate(degrees = angle) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color.Transparent, ChessGreen, ChessGreenBright)
                        ),
                        startAngle = 0f,
                        sweepAngle = 240f,
                        useCenter = false,
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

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
                fontSize = 13.sp,
                color = ChessGreenBright,
                modifier = Modifier.testTag("loading_percent_text")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(ObsidianSurfaceElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .clip(RoundedCornerShape(50))
                    .background(ChessGreen)
            )
        }
    }
}
