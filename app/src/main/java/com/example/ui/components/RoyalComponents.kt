package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameCatalog
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.GoldInk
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
import com.example.ui.theme.RoyalGoldDark

/**
 * Refined deep obsidian & warm radial atmosphere matching AlifVolt Games' luxury aesthetic.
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
                    colors = listOf(Color(0xFF151821), ObsidianDeep, ObsidianBg)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x18D4AF37), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.08f),
                    radius = size.maxDimension * 0.58f
                ),
                radius = size.maxDimension * 0.58f,
                center = Offset(size.width * 0.5f, size.height * 0.08f)
            )
        }
        content()
    }
}

/**
 * Sculpted brushed champagne-gold Staunton knight-crown emblem matching the launcher icon.
 */
@Composable
fun RoyalCrestLogo(modifier: Modifier = Modifier, size: Dp = 84.dp) {
    val shape = RoundedCornerShape((size.value * 0.24f).dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(ObsidianBg)
            .border(
                width = 1.25.dp,
                brush = Brush.linearGradient(listOf(RoyalGoldBright.copy(alpha = 0.72f), RoyalGoldDark.copy(alpha = 0.35f))),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.royal_chess_logo_1797956256099),
            contentDescription = "Royal Chess Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
        )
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
    val stroke = if (frame.id == "fr_classic") 1.2.dp else frame.strokeWidthDp.coerceAtMost(2.5f).dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(frame.primaryColor.copy(alpha = if (frame.id == "fr_classic") 0.32f else 0.9f))
            .padding(stroke)
            .clip(RoundedCornerShape((size.value * 0.18f).dp))
            .background(Brush.verticalGradient(listOf(avatar.bgStart, avatar.bgEnd)))
    ) {
        Text(
            text = avatar.glyph,
            color = Color(0xFFF6F2E9),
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
                    .background(RoyalGold)
                    .testTag("coin_plus_shop_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Open Shop",
                    tint = GoldInk,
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
 * Refined brushed champagne-gold primary button with beveled base lip and obsidian ink.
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
    val lipHeight = if (pressed && enabled) 1.dp else 3.dp
    val faceBrush = if (enabled) {
        Brush.verticalGradient(listOf(RoyalGoldBright, RoyalGold))
    } else {
        Brush.verticalGradient(listOf(ObsidianSurfaceElevated, ObsidianSurfaceElevated))
    }
    val lipColor = if (enabled) RoyalGoldDark else ObsidianBorder
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(shape)
            .background(lipColor)
            .padding(bottom = lipHeight)
            .clip(shape)
            .background(faceBrush)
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
            color = if (enabled) GoldInk else ParchmentMuted.copy(alpha = 0.6f),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.3.sp
            )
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
