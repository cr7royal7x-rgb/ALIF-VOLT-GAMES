package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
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
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.ChessGreenBright
import com.example.ui.theme.ChessGreenDark
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright

/**
 * Clean, modern matte charcoal background inspired by professional chess platforms.
 * Zero distracting checkerboards or flashy neon spotlights.
 */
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
                    colors = listOf(Color(0xFF2B2926), ObsidianDeep, ObsidianBg)
                )
            )
    ) {
        content()
    }
}

/**
 * Crisp modern geometric brand mark (clean green rounded crest with minimalist crowned pawn).
 */
@Composable
fun RoyalCrestLogo(modifier: Modifier = Modifier, size: Dp = 84.dp) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension
        val corner = s * 0.24f

        // Tactile bottom shadow lip
        drawRoundRect(
            color = ChessGreenDark,
            topLeft = Offset(s * 0.06f, s * 0.11f),
            size = Size(s * 0.88f, s * 0.85f),
            cornerRadius = CornerRadius(corner, corner)
        )
        // Main clean green emblem tile
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(ChessGreenBright, ChessGreen)),
            topLeft = Offset(s * 0.06f, s * 0.06f),
            size = Size(s * 0.88f, s * 0.83f),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Subtle inner highlight
        drawRoundRect(
            color = Color(0x28FFFFFF),
            topLeft = Offset(s * 0.10f, s * 0.10f),
            size = Size(s * 0.80f, s * 0.75f),
            cornerRadius = CornerRadius(corner * 0.82f, corner * 0.82f),
            style = Stroke(width = s * 0.025f)
        )

        // Crisp white minimalist Chess King-Pawn icon
        val white = Color.White
        val shadow = Color(0x28000000)

        fun buildBody(dy: Float): Path = Path().apply {
            moveTo(s * 0.28f, s * (0.76f + dy))
            cubicTo(s * 0.28f, s * (0.65f + dy), s * 0.36f, s * (0.58f + dy), s * 0.41f, s * (0.53f + dy))
            lineTo(s * 0.43f, s * (0.43f + dy))
            lineTo(s * 0.57f, s * (0.43f + dy))
            lineTo(s * 0.59f, s * (0.53f + dy))
            cubicTo(s * 0.64f, s * (0.58f + dy), s * 0.72f, s * (0.65f + dy), s * 0.72f, s * (0.76f + dy))
            close()
        }

        // Subtle shadow behind icon
        drawPath(buildBody(0.025f), color = shadow, style = Fill)
        drawCircle(color = shadow, radius = s * 0.125f, center = Offset(s * 0.50f, s * 0.335f))

        // Solid crisp white piece
        drawPath(buildBody(0f), color = white, style = Fill)
        drawRoundRect(
            color = white,
            topLeft = Offset(s * 0.36f, s * 0.39f),
            size = Size(s * 0.28f, s * 0.055f),
            cornerRadius = CornerRadius(s * 0.03f, s * 0.03f)
        )
        drawCircle(color = white, radius = s * 0.125f, center = Offset(s * 0.50f, s * 0.31f))
    }
}

@Composable
fun FramedAvatar(
    avatarId: String,
    frameId: String,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    val avatar = GameCatalog.avatarById(avatarId)
    val frame = GameCatalog.frameById(frameId)
    val shape = RoundedCornerShape((size.value * 0.24f).dp)
    val stroke = if (frame.id == "fr_classic") 1.5.dp else frame.strokeWidthDp.coerceAtMost(3f).dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(frame.primaryColor.copy(alpha = if (frame.id == "fr_classic") 0.35f else 0.9f))
            .padding(stroke)
            .clip(RoundedCornerShape((size.value * 0.18f).dp))
            .background(Brush.verticalGradient(listOf(avatar.bgStart, avatar.bgEnd)))
    ) {
        Text(
            text = avatar.glyph,
            color = Color(0xFFF5F5F2),
            fontSize = (size.value * 0.50f).sp,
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
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
            .then(
                if (onAddClick != null) Modifier.clickable(onClick = onAddClick) else Modifier
            )
            .padding(start = 10.dp, end = if (onAddClick != null) 6.dp else 10.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.MonetizationOn,
            contentDescription = "Coins",
            tint = RoyalGoldBright,
            modifier = Modifier.size(18.dp)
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
                    .size(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ChessGreen)
                    .testTag("coin_plus_shop_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Open Shop",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
fun SoundToggleLogo(
    soundEnabled: Boolean,
    size: Dp = 26.dp,
    tint: Color = IvoryText,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Icon(
            imageVector = Icons.Rounded.VolumeUp,
            contentDescription = if (soundEnabled) "Sound On" else "Sound Off",
            tint = if (soundEnabled) tint else ParchmentMuted,
            modifier = Modifier.size(size)
        )
        if (!soundEnabled) {
            Canvas(modifier = Modifier.size(size)) {
                val pad = size.toPx() * 0.14f
                drawLine(
                    color = CrimsonRuby,
                    start = Offset(pad, pad),
                    end = Offset(this.size.width - pad, this.size.height - pad),
                    strokeWidth = 2.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Tactile 3D tournament-green primary button inspired by Chess.com's iconic Play button.
 * Keeps the function name GoldPrimaryButton for seamless compatibility across screens.
 */
@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lipHeight = if (pressed && enabled) 1.dp else 4.dp
    val faceColor = if (enabled) ChessGreen else ObsidianSurfaceElevated
    val lipColor = if (enabled) ChessGreenDark else ObsidianBorder
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(shape)
            .background(lipColor)
            .padding(bottom = lipHeight)
            .clip(shape)
            .background(faceColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .offset(y = if (pressed && enabled) 1.dp else 0.dp)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) Color.White else ParchmentMuted.copy(alpha = 0.6f),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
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
            .border(1.5.dp, ObsidianDeep, CircleShape)
    )
}

fun formatNumber(value: Int): String = "%,d".format(value)

fun formatClock(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return "%02d:%02d".format(m, s)
}
