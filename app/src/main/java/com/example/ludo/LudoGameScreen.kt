package com.example.ludo

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.RoyalBackground
import com.example.ui.theme.ChessGreenBright
import com.example.ui.theme.CinzelDisplay
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.GoldInk
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun LudoLoadingScreen(
    percent: Int,
    subtitle: String
) {
    val transition = rememberInfiniteTransition(label = "ludo_spin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Restart),
        label = "ludo_spin_angle"
    )
    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(16.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(RoyalGoldBright, Color(0xFFB38319))))
                        .rotate(angle * 0.12f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = "Ludo Loading Dice",
                        tint = Color(0xFF1A1303),
                        modifier = Modifier.size(54.dp)
                    )
                }
                Text(
                    text = "ROYAL LUDO",
                    fontFamily = CinzelDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    letterSpacing = 3.5.sp,
                    color = IvoryText
                )
                Text(
                    text = "ONLINE & GRAND ARENA",
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    color = RoyalGoldBright
                )
            }
            Column(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(subtitle, color = ParchmentMuted, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "${percent.coerceIn(1, 100)}%",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        color = RoyalGoldBright
                    )
                }
                Spacer(Modifier.height(8.dp))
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
                            .fillMaxWidth((percent.coerceIn(1, 100)) / 100f)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(RoyalGold, RoyalGoldBright)))
                    )
                }
            }
        }
    }
}

@Composable
fun LudoGameScreen(
    ludoViewModel: LudoViewModel,
    onExitToHub: () -> Unit
) {
    val state by ludoViewModel.gameState.collectAsStateWithLifecycle()
    val st = state ?: return

    BackHandler { ludoViewModel.setExitConfirm(true) }

    val pulseTransition = rememberInfiniteTransition(label = "ludo_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_val"
    )
    val rollAngle by pulseTransition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(110, easing = LinearEasing), RepeatMode.Reverse),
        label = "roll_shake"
    )

    val topPlayers = st.players.filter { it.color == LudoColor.RED || it.color == LudoColor.GREEN }
    val bottomPlayers = st.players.filter { it.color == LudoColor.BLUE || it.color == LudoColor.YELLOW }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { ludoViewModel.setExitConfirm(true) },
                    modifier = Modifier.testTag("ludo_game_back")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Leave Ludo", tint = IvoryText)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (st.onlineMatchId != null) "ROOM ${st.onlineMatchId}" else "ROYAL LUDO",
                        fontFamily = if (st.onlineMatchId != null) JetBrainsMono else CinzelDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.4.sp,
                        color = RoyalGoldBright
                    )
                    Text(
                        text = st.statusBanner,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = ParchmentMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { ludoViewModel.toggleSound() },
                    modifier = Modifier.testTag("ludo_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (st.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = "Toggle Sound",
                        tint = if (st.soundEnabled) RoyalGoldBright else ParchmentMuted
                    )
                }
            }

            // Top player corners (each player has their own 3D die right beside their name!)
            Row(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val redSlot = topPlayers.firstOrNull { it.color == LudoColor.RED }
                val greenSlot = topPlayers.firstOrNull { it.color == LudoColor.GREEN }
                if (redSlot != null) {
                    val isActive = st.activePlayer.color == redSlot.color && st.phase != LudoPhase.GAME_OVER
                    LudoPlayerPod(
                        slot = redSlot,
                        homeCount = st.positions[redSlot.color].orEmpty().count { it == LudoEngine.HOME_STEP },
                        isActive = isActive,
                        diceFace = if (isActive) st.displayDiceFace else 6,
                        isRolling = isActive && st.isRolling,
                        canRoll = isActive && st.canRollNow,
                        diceOnRight = true,
                        onRollDice = { ludoViewModel.rollDice() },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (greenSlot != null) {
                    val isActive = st.activePlayer.color == greenSlot.color && st.phase != LudoPhase.GAME_OVER
                    LudoPlayerPod(
                        slot = greenSlot,
                        homeCount = st.positions[greenSlot.color].orEmpty().count { it == LudoEngine.HOME_STEP },
                        isActive = isActive,
                        diceFace = if (isActive) st.displayDiceFace else 6,
                        isRolling = isActive && st.isRolling,
                        canRoll = isActive && st.canRollNow,
                        diceOnRight = false,
                        onRollDice = { ludoViewModel.rollDice() },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
            }

            // Crisp 15x15 Ludo Board Canvas
            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF141312))
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(listOf(RoyalGoldBright, Color(0xFF8C6715), RoyalGoldBright)),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(3.dp)
                    .testTag("ludo_board_canvas")
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(11.dp))
                        .pointerInput(st.positions, st.movableTokenIds, st.activePlayer.color, st.phase) {
                            detectTapGestures { tap ->
                                if (st.phase != LudoPhase.MOVE || st.movableTokenIds.isEmpty()) return@detectTapGestures
                                val cell = size.width / 15f
                                val activeColor = st.activePlayer.color
                                val steps = st.positions[activeColor].orEmpty()
                                var bestId: Int? = null
                                var bestDist = cell * 1.15f
                                for (tid in st.movableTokenIds) {
                                    val (cx, cy) = LudoBoardPaths.tokenCoords(activeColor, tid, steps[tid])
                                    val dx = tap.x - cx * cell
                                    val dy = tap.y - cy * cell
                                    val d = hypot(dx, dy)
                                    if (d < bestDist) {
                                        bestDist = d
                                        bestId = tid
                                    }
                                }
                                if (bestId != null) {
                                    ludoViewModel.onTokenTapped(activeColor, bestId)
                                }
                            }
                        }
                ) {
                    val cell = size.width / 15f
                    drawLudoBoardBackground(cell)
                    drawLudoTokens(st, cell, pulse)
                    st.captureBurst?.let { (bx, by) ->
                        drawCircle(
                            color = Color(0xFFFFD84D).copy(alpha = 0.72f),
                            radius = cell * 0.95f,
                            center = Offset(bx * cell, by * cell),
                            style = Stroke(width = 6f)
                        )
                    }
                }
            }

            // Bottom player corners (each player has their own 3D die right beside their name!)
            Row(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val blueSlot = bottomPlayers.firstOrNull { it.color == LudoColor.BLUE }
                val yellowSlot = bottomPlayers.firstOrNull { it.color == LudoColor.YELLOW }
                if (blueSlot != null) {
                    val isActive = st.activePlayer.color == blueSlot.color && st.phase != LudoPhase.GAME_OVER
                    LudoPlayerPod(
                        slot = blueSlot,
                        homeCount = st.positions[blueSlot.color].orEmpty().count { it == LudoEngine.HOME_STEP },
                        isActive = isActive,
                        diceFace = if (isActive) st.displayDiceFace else 6,
                        isRolling = isActive && st.isRolling,
                        canRoll = isActive && st.canRollNow,
                        diceOnRight = true,
                        onRollDice = { ludoViewModel.rollDice() },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (yellowSlot != null) {
                    val isActive = st.activePlayer.color == yellowSlot.color && st.phase != LudoPhase.GAME_OVER
                    LudoPlayerPod(
                        slot = yellowSlot,
                        homeCount = st.positions[yellowSlot.color].orEmpty().count { it == LudoEngine.HOME_STEP },
                        isActive = isActive,
                        diceFace = if (isActive) st.displayDiceFace else 6,
                        isRolling = isActive && st.isRolling,
                        canRoll = isActive && st.canRollNow,
                        diceOnRight = false,
                        onRollDice = { ludoViewModel.rollDice() },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
            }

            // Sleek Compact Status Pill (single shared dice dock removed — every player now rolls their own corner die!)
            Row(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurface.copy(alpha = 0.88f))
                    .border(
                        width = 1.dp,
                        color = if (st.canRollNow) st.activePlayer.color.lightColor.copy(alpha = 0.7f) else ObsidianBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(st.activePlayer.color.primaryColor)
                        .border(1.5.dp, Color.White, CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        st.phase == LudoPhase.GAME_OVER -> "Match complete!"
                        st.isRolling -> "${st.activePlayer.name} is rolling..."
                        st.isAnimatingMove -> "${st.activePlayer.name} is moving..."
                        st.phase == LudoPhase.MOVE && st.isMyOnlineTurn && !st.activePlayer.isBot -> "${st.activePlayer.name}: tap a glowing token!"
                        st.canRollNow -> "${st.activePlayer.name}: tap your die to roll!"
                        else -> st.statusBanner
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (st.canRollNow) ChessGreenBright else IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    if (st.showExitConfirm) {
        AlertDialog(
            onDismissRequest = { ludoViewModel.setExitConfirm(false) },
            containerColor = ObsidianDeep,
            title = { Text("Leave Ludo Match?", color = IvoryText, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (st.isOnline) "Leaving will end this online table for all players."
                    else "Your current board progress will be closed.",
                    color = ParchmentMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        ludoViewModel.setExitConfirm(false)
                        ludoViewModel.cancelOnlineMatch()
                        onExitToHub()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRuby, contentColor = Color.White)
                ) { Text("Leave") }
            },
            dismissButton = {
                TextButton(onClick = { ludoViewModel.setExitConfirm(false) }) {
                    Text("Stay", color = RoyalGoldBright)
                }
            }
        )
    }

    if (st.phase == LudoPhase.GAME_OVER && st.rankings.isNotEmpty()) {
        val winnerColor = st.rankings.first()
        val winnerSlot = st.players.firstOrNull { it.color == winnerColor }
        Dialog(onDismissRequest = {}) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF201A10), ObsidianDeep)))
                    .border(1.5.dp, RoyalGoldBright, RoundedCornerShape(22.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(Color(0x33D4AF37))
                ) {
                    Icon(Icons.Rounded.EmojiEvents, "Winner Trophy", tint = RoyalGoldBright, modifier = Modifier.size(40.dp))
                }
                Text(
                    text = "${winnerSlot?.name ?: winnerColor.displayName} Wins!",
                    fontFamily = CinzelDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = IvoryText,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RewardBadge("+${st.rewardCoinsEarned} Coins", RoyalGoldBright)
                    RewardBadge("+${st.rewardXpEarned} XP", ChessGreenBright)
                }
                st.rankings.forEachIndexed { idx, color ->
                    val slot = st.players.firstOrNull { it.color == color }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianSurfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "#${idx + 1}",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (idx == 0) RoyalGoldBright else ParchmentMuted
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(color.primaryColor)
                        )
                        Text(
                            text = slot?.name ?: color.displayName,
                            color = IvoryText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (idx == 0) Icon(Icons.Rounded.Star, null, tint = RoyalGoldBright, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                GoldPrimaryButton(
                    text = "Back to Ludo Hub",
                    onClick = onExitToHub,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ludo_result_done"
                )
            }
        }
    }
}

@Composable
private fun RewardBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(text, color = color, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 11.sp)
    }
}

@Composable
private fun LudoPlayerPod(
    slot: LudoPlayerSlot,
    homeCount: Int,
    isActive: Boolean,
    diceFace: Int,
    isRolling: Boolean,
    canRoll: Boolean,
    diceOnRight: Boolean,
    onRollDice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spinTransition = rememberInfiniteTransition(label = "pod_dice_${slot.color.name}")
    val shake by spinTransition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(95, easing = LinearEasing), RepeatMode.Reverse),
        label = "shake"
    )
    val glow by spinTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )

    val infoBlock: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        Column(
            modifier = Modifier.weight(1f, fill = true),
            horizontalAlignment = if (diceOnRight) Alignment.Start else Alignment.End
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (!diceOnRight) {
                    Text(
                        text = slot.name,
                        color = if (isActive) IvoryText else ParchmentMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    FramedAvatar(avatarId = slot.avatarId, frameId = "fr_classic", size = 26.dp)
                } else {
                    FramedAvatar(avatarId = slot.avatarId, frameId = "fr_classic", size = 26.dp)
                    Text(
                        text = slot.name,
                        color = if (isActive) IvoryText else ParchmentMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (canRoll) "ROLL NOW" else "$homeCount/4 Home",
                fontFamily = JetBrainsMono,
                fontWeight = if (canRoll) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 9.sp,
                color = if (canRoll) ChessGreenBright else slot.color.lightColor.copy(alpha = if (isActive) 1f else 0.72f)
            )
        }
    }

    val diceBlock: @Composable () -> Unit = {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .rotate(if (isRolling) shake else 0f)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    if (isActive) {
                        Brush.linearGradient(
                            if (canRoll) listOf(Color(0xFFFFF8E1), Color(0xFFF3D272))
                            else listOf(Color(0xFFFAF6EE), Color(0xFFE0DACD))
                        )
                    } else {
                        Brush.linearGradient(listOf(Color(0xFF1F2430), Color(0xFF171B24)))
                    }
                )
                .border(
                    width = if (isActive) 2.2.dp else 1.dp,
                    color = when {
                        canRoll -> slot.color.lightColor.copy(alpha = glow)
                        isActive -> slot.color.primaryColor
                        else -> Color(0xFF333947)
                    },
                    shape = RoundedCornerShape(11.dp)
                )
                .clickable(enabled = canRoll) { onRollDice() }
                .testTag(if (isActive) "ludo_dice_button" else "ludo_dice_idle_${slot.color.name.lowercase()}")
        ) {
            if (isActive) {
                Canvas(modifier = Modifier.size(34.dp)) {
                    drawDicePips(diceFace, if (diceFace == 6) Color(0xFFC62828) else Color(0xFF181614))
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.Casino,
                    contentDescription = "Waiting",
                    tint = ParchmentMuted.copy(alpha = 0.28f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isActive) slot.color.primaryColor.copy(alpha = 0.24f) else ObsidianSurface.copy(alpha = 0.85f)
            )
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) slot.color.lightColor else ObsidianBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 7.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (diceOnRight) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) { infoBlock() }
            diceBlock()
        } else {
            diceBlock()
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) { infoBlock() }
        }
    }
}

private fun DrawScope.drawLudoBoardBackground(cell: Float) {
    val cream = Color(0xFFFAF6EE)
    val gridStroke = Color(0xFF3A3228)

    // Base warm cream board
    drawRect(color = cream, topLeft = Offset.Zero, size = size)

    // 4 colored yards (6x6)
    drawYard(LudoColor.RED, 0f, 0f, cell)
    drawYard(LudoColor.GREEN, 9f * cell, 0f, cell)
    drawYard(LudoColor.YELLOW, 9f * cell, 9f * cell, cell)
    drawYard(LudoColor.BLUE, 0f, 9f * cell, cell)

    // Outer loop cells
    LudoBoardPaths.OUTER_LOOP.forEachIndexed { idx, c ->
        val topLeft = Offset(c.col * cell, c.row * cell)
        val fill = when (idx) {
            0 -> LudoColor.RED.primaryColor.copy(alpha = 0.88f)
            13 -> LudoColor.GREEN.primaryColor.copy(alpha = 0.88f)
            26 -> LudoColor.YELLOW.primaryColor.copy(alpha = 0.92f)
            39 -> LudoColor.BLUE.primaryColor.copy(alpha = 0.88f)
            in LudoBoardPaths.STAR_ONLY_INDICES -> Color(0xFFEDE4D2)
            else -> cream
        }
        drawRect(color = fill, topLeft = topLeft, size = Size(cell, cell))
        drawRect(color = gridStroke, topLeft = topLeft, size = Size(cell, cell), style = Stroke(width = 1.2f))

        if (idx in LudoBoardPaths.STAR_ONLY_INDICES) {
            drawStarSymbol(Offset((c.col + 0.5f) * cell, (c.row + 0.5f) * cell), cell * 0.34f, Color(0xFF8C734B))
        } else if (idx in setOf(0, 13, 26, 39)) {
            drawStarSymbol(Offset((c.col + 0.5f) * cell, (c.row + 0.5f) * cell), cell * 0.3f, Color.White.copy(alpha = 0.9f))
        }
    }

    // Home stretch colored lanes
    LudoColor.entries.forEach { color ->
        for (i in 0..4) {
            val hc = LudoBoardPaths.homeStretchCell(color, i)
            val topLeft = Offset(hc.col * cell, hc.row * cell)
            drawRect(color = color.primaryColor.copy(alpha = 0.86f), topLeft = topLeft, size = Size(cell, cell))
            drawRect(color = gridStroke, topLeft = topLeft, size = Size(cell, cell), style = Stroke(width = 1.2f))
        }
    }

    // Center 3x3 royal home triangles
    val cx = 7.5f * cell
    val cy = 7.5f * cell
    val l = 6f * cell
    val r = 9f * cell
    val t = 6f * cell
    val b = 9f * cell

    drawTriangle(Offset(l, t), Offset(l, b), Offset(cx, cy), LudoColor.RED.primaryColor)
    drawTriangle(Offset(l, t), Offset(r, t), Offset(cx, cy), LudoColor.GREEN.primaryColor)
    drawTriangle(Offset(r, t), Offset(r, b), Offset(cx, cy), LudoColor.YELLOW.primaryColor)
    drawTriangle(Offset(l, b), Offset(r, b), Offset(cx, cy), LudoColor.BLUE.primaryColor)

    drawRect(color = gridStroke, topLeft = Offset(l, t), size = Size(3f * cell, 3f * cell), style = Stroke(width = 2.2f))
    drawCircle(color = Color(0xFFFDF3D0), radius = cell * 0.42f, center = Offset(cx, cy))
    drawCircle(color = RoyalGold, radius = cell * 0.42f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
    drawStarSymbol(Offset(cx, cy), cell * 0.28f, Color(0xFFB38319))
}

private fun DrawScope.drawYard(color: LudoColor, x: Float, y: Float, cell: Float) {
    val yardSize = 6f * cell
    drawRect(
        brush = Brush.linearGradient(listOf(color.primaryColor, color.darkColor)),
        topLeft = Offset(x, y),
        size = Size(yardSize, yardSize)
    )
    val pad = 0.78f * cell
    val innerSize = yardSize - pad * 2f
    drawRoundRect(
        color = Color(0xFFFAF6EE),
        topLeft = Offset(x + pad, y + pad),
        size = Size(innerSize, innerSize),
        cornerRadius = CornerRadius(cell * 0.55f, cell * 0.55f)
    )
    drawRoundRect(
        color = color.darkColor.copy(alpha = 0.5f),
        topLeft = Offset(x + pad, y + pad),
        size = Size(innerSize, innerSize),
        cornerRadius = CornerRadius(cell * 0.55f, cell * 0.55f),
        style = Stroke(width = 2.2f)
    )
    // 4 circular pawn sockets
    val spots = listOf(1.9f to 1.9f, 4.1f to 1.9f, 1.9f to 4.1f, 4.1f to 4.1f)
    spots.forEach { (sx, sy) ->
        val center = Offset(x + sx * cell, y + sy * cell)
        drawCircle(color = color.cellTint, radius = cell * 0.6f, center = center)
        drawCircle(color = color.primaryColor.copy(alpha = 0.65f), radius = cell * 0.6f, center = center, style = Stroke(width = 2.2f))
    }
    drawRect(color = Color(0xFF28221A), topLeft = Offset(x, y), size = Size(yardSize, yardSize), style = Stroke(width = 2f))
}

private fun DrawScope.drawTriangle(p1: Offset, p2: Offset, p3: Offset, color: Color) {
    val path = Path().apply {
        moveTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(path, color = color)
    drawPath(path, color = Color(0xFF2E271E), style = Stroke(width = 1.6f))
}

private fun DrawScope.drawStarSymbol(center: Offset, outerR: Float, color: Color) {
    val innerR = outerR * 0.45f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = -PI / 2.0 + i * (PI / 5.0)
        val px = center.x + (cos(angle) * r).toFloat()
        val py = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawLudoTokens(st: LudoGameUiState, cell: Float, pulse: Float) {
    val activeColor = st.activePlayer.color
    val activeIds = st.movableTokenIds.toSet()

    // Group tokens sharing the same board spot so overlapping pawns fan out neatly!
    data class RenderToken(val color: LudoColor, val id: Int, val step: Int, val x: Float, val y: Float, val movable: Boolean)

    val all = mutableListOf<RenderToken>()
    st.players.forEach { slot ->
        val steps = st.positions[slot.color].orEmpty()
        steps.forEachIndexed { tid, step ->
            val (cx, cy) = LudoBoardPaths.tokenCoords(slot.color, tid, step)
            val isMovable = st.phase == LudoPhase.MOVE && slot.color == activeColor && tid in activeIds
            all.add(RenderToken(slot.color, tid, step, cx, cy, isMovable))
        }
    }

    val grouped = all.groupBy { "${(it.x * 10).toInt()}_${(it.y * 10).toInt()}" }
    grouped.values.forEach { group ->
        val spread = if (group.size > 1) cell * 0.16f else 0f
        group.forEachIndexed { idx, tok ->
            val offsetX = if (group.size == 1) 0f else cos(idx * 2 * PI / group.size).toFloat() * spread
            val offsetY = if (group.size == 1) 0f else sin(idx * 2 * PI / group.size).toFloat() * spread
            val center = Offset(tok.x * cell + offsetX, tok.y * cell + offsetY)
            val r = (if (tok.step == LudoEngine.HOME_STEP) cell * 0.25f else if (group.size > 1) cell * 0.30f else cell * 0.37f)

            // Pulsing royal beacon ring on movable tokens
            if (tok.movable) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f + 0.45f * pulse),
                    radius = r * (1.28f + 0.26f * pulse),
                    center = center,
                    style = Stroke(width = 3.5f)
                )
            }

            // Soft drop shadow
            drawCircle(
                color = Color.Black.copy(alpha = 0.34f),
                radius = r * 1.02f,
                center = Offset(center.x, center.y + r * 0.18f)
            )
            // Dark rim outline for crisp 2D/3D separation
            drawCircle(color = Color(0xFF181410), radius = r * 1.04f, center = center)
            // Glossy shaded pawn body
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tok.color.lightColor, tok.color.primaryColor, tok.color.darkColor),
                    center = Offset(center.x - r * 0.28f, center.y - r * 0.28f),
                    radius = r * 1.35f
                ),
                radius = r * 0.94f,
                center = center
            )
            // Inner ivory ring medallion
            drawCircle(
                color = Color.White.copy(alpha = 0.86f),
                radius = r * 0.46f,
                center = center,
                style = Stroke(width = r * 0.16f)
            )
            // Specular highlight dot
            drawCircle(
                color = Color.White.copy(alpha = 0.72f),
                radius = r * 0.18f,
                center = Offset(center.x - r * 0.28f, center.y - r * 0.3f)
            )
        }
    }
}

private fun DrawScope.drawDicePips(value: Int, color: Color) {
    val w = size.width
    val h = size.height
    val l = w * 0.22f
    val m = w * 0.50f
    val r = w * 0.78f
    val t = h * 0.22f
    val c = h * 0.50f
    val b = h * 0.78f
    val rad = w * 0.105f

    val pts = when (value) {
        1 -> listOf(Offset(m, c))
        2 -> listOf(Offset(l, t), Offset(r, b))
        3 -> listOf(Offset(l, t), Offset(m, c), Offset(r, b))
        4 -> listOf(Offset(l, t), Offset(r, t), Offset(l, b), Offset(r, b))
        5 -> listOf(Offset(l, t), Offset(r, t), Offset(m, c), Offset(l, b), Offset(r, b))
        else -> listOf(Offset(l, t), Offset(r, t), Offset(l, c), Offset(r, c), Offset(l, b), Offset(r, b))
    }
    pts.forEach { drawCircle(color = color, radius = rad, center = it) }
}
