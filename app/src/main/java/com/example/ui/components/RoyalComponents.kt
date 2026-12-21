package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldDark

@Composable
fun RoyalBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF131A28), ObsidianDeep, ObsidianBg)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle warm radial glow behind center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1FD9AE57), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.28f),
                    radius = size.maxDimension * 0.58f
                ),
                radius = size.maxDimension * 0.58f,
                center = Offset(size.width * 0.5f, size.height * 0.28f)
            )
            // Faint emerald accent bottom glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x142D9D78), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.9f),
                    radius = size.maxDimension * 0.45f
                ),
                radius = size.maxDimension * 0.45f,
                center = Offset(size.width * 0.85f, size.height * 0.9f)
            )
            // Subtle chessboard tile pattern
            val tile = 52.dp.toPx()
            val cols = (size.width / tile).toInt() + 1
            val rows = (size.height / tile).toInt() + 1
            for (r in 0..rows) {
                for (c in 0..cols) {
                    if ((r + c) % 2 == 0) {
                        drawRect(
                            color = Color(0x05D9AE57),
                            topLeft = Offset(c * tile, r * tile),
                            size = Size(tile, tile)
                        )
                    }
                }
            }
        }
        content()
    }
}

@Composable
fun RoyalCrestLogo(modifier: Modifier = Modifier, size: Dp = 104.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // Outer ambient halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x44D9AE57), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.56f
            ),
            radius = w * 0.56f,
            center = Offset(cx, cy)
        )

        // Diamond royal shield
        val diamond = Path().apply {
            moveTo(cx, h * 0.05f)
            lineTo(w * 0.95f, cy)
            lineTo(cx, h * 0.95f)
            lineTo(w * 0.05f, cy)
            close()
        }
        drawPath(
            path = diamond,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF232C40), Color(0xFF101622))
            )
        )
        drawPath(
            path = diamond,
            color = RoyalGold,
            style = Stroke(width = w * 0.032f)
        )

        val goldBrush = Brush.verticalGradient(
            colors = listOf(RoyalGoldBright, RoyalGold, RoyalGoldDark)
        )

        // Crown Cross Finial
        val cross = Path().apply {
            val cw = w * 0.055f
            moveTo(cx - cw * 0.5f, h * 0.19f)
            lineTo(cx + cw * 0.5f, h * 0.19f)
            lineTo(cx + cw * 0.5f, h * 0.24f)
            lineTo(cx + cw * 1.4f, h * 0.24f)
            lineTo(cx + cw * 1.4f, h * 0.29f)
            lineTo(cx + cw * 0.5f, h * 0.29f)
            lineTo(cx + cw * 0.5f, h * 0.36f)
            lineTo(cx - cw * 0.5f, h * 0.36f)
            lineTo(cx - cw * 0.5f, h * 0.29f)
            lineTo(cx - cw * 1.4f, h * 0.29f)
            lineTo(cx - cw * 1.4f, h * 0.24f)
            lineTo(cx - cw * 0.5f, h * 0.24f)
            close()
        }
        drawPath(cross, brush = goldBrush)

        // Crown Body
        val crown = Path().apply {
            moveTo(w * 0.26f, h * 0.42f)
            lineTo(w * 0.34f, h * 0.54f)
            lineTo(w * 0.41f, h * 0.40f)
            lineTo(cx, h * 0.51f)
            lineTo(w * 0.59f, h * 0.40f)
            lineTo(w * 0.66f, h * 0.54f)
            lineTo(w * 0.74f, h * 0.42f)
            lineTo(w * 0.70f, h * 0.62f)
            lineTo(w * 0.30f, h * 0.62f)
            close()
        }
        drawPath(crown, brush = goldBrush, style = Fill)

        // Jewels
        val jewelR = w * 0.028f
        drawCircle(RoyalGoldBright, jewelR, Offset(w * 0.26f, h * 0.40f))
        drawCircle(RoyalGoldBright, jewelR, Offset(w * 0.41f, h * 0.38f))
        drawCircle(RoyalGoldBright, jewelR, Offset(w * 0.59f, h * 0.38f))
        drawCircle(RoyalGoldBright, jewelR, Offset(w * 0.74f, h * 0.40f))

        // Emerald center gem
        val gem = Path().apply {
            moveTo(cx, h * 0.50f)
            lineTo(cx + w * 0.038f, h * 0.55f)
            lineTo(cx, h * 0.60f)
            lineTo(cx - w * 0.038f, h * 0.55f)
            close()
        }
        drawPath(gem, color = RoyalEmerald)

        // Base Pedestal
        val base = Path().apply {
            moveTo(w * 0.28f, h * 0.65f)
            lineTo(w * 0.72f, h * 0.65f)
            lineTo(w * 0.76f, h * 0.75f)
            lineTo(w * 0.24f, h * 0.75f)
            close()
        }
        drawPath(base, brush = goldBrush)
    }
}

@Composable
fun FramedAvatar(
    avatarId: String,
    frameId: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val avatar = GameCatalog.avatarById(avatarId)
    val frame = GameCatalog.frameById(frameId)
    val outerBrush = Brush.sweepGradient(
        colors = listOf(frame.primaryColor, frame.accentColor, frame.primaryColor, frame.accentColor, frame.primaryColor)
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(outerBrush)
            .padding(frame.strokeWidthDp.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(avatar.bgStart, avatar.bgEnd)))
            .border(1.dp, Color(0x33FFFFFF), CircleShape)
    ) {
        Text(
            text = avatar.glyph,
            color = RoyalGoldBright,
            fontSize = (size.value * 0.46f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CoinPill(
    coins: Int,
    onAddClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xCC181F2E))
            .border(1.dp, Color(0x66D9AE57), RoundedCornerShape(50))
            .then(
                if (onAddClick != null) {
                    Modifier.clickable(onClick = onAddClick)
                } else Modifier
            )
            .padding(start = 10.dp, end = if (onAddClick != null) 6.dp else 12.dp, top = 5.dp, bottom = 5.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.MonetizationOn,
            contentDescription = "কয়েন",
            tint = RoyalGoldBright,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = formatNumber(coins),
            color = IvoryText,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        if (onAddClick != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(RoyalGold)
                    .testTag("coin_plus_shop_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "শপ খুলুন",
                    tint = Color(0xFF1C1406),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Sound speaker icon that draws an explicit diagonal slash across itself when muted.
 */
@Composable
fun SoundToggleLogo(
    soundEnabled: Boolean,
    size: Dp = 28.dp,
    tint: Color = RoyalGoldBright,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Icon(
            imageVector = Icons.Rounded.VolumeUp,
            contentDescription = if (soundEnabled) "সাউন্ড চালু আছে" else "সাউন্ড বন্ধ আছে",
            tint = if (soundEnabled) tint else Color(0xFF9AA1B2),
            modifier = Modifier.size(size)
        )
        if (!soundEnabled) {
            Canvas(modifier = Modifier.size(size)) {
                val pad = size.toPx() * 0.14f
                drawLine(
                    color = CrimsonRuby,
                    start = Offset(pad, pad),
                    end = Offset(this.size.width - pad, this.size.height - pad),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val bg = if (enabled) {
        Brush.horizontalGradient(listOf(RoyalGold, RoyalGoldBright, RoyalGold))
    } else {
        Brush.horizontalGradient(listOf(ObsidianSurfaceElevated, ObsidianSurfaceElevated))
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            color = if (enabled) Color(0xFF1D1506) else Color(0xFF7D8496),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun RedNotificationDot(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(CrimsonRuby)
            .border(1.5.dp, Color(0xFF0E131D), CircleShape)
    )
}

fun formatNumber(value: Int): String = "%,d".format(value)

fun formatClock(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return "%02d:%02d".format(m, s)
}
