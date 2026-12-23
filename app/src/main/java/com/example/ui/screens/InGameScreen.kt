package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.GameMode
import com.example.chess.GameStatus
import com.example.chess.MoveQuality
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.BoardThemeItem
import com.example.data.GameCatalog
import com.example.data.PieceSetItem
import com.example.data.PlayerState
import com.example.ui.components.ChessPieceIcon
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.RoyalBackground
import com.example.ui.components.SoundToggleLogo
import com.example.ui.components.drawChessPiece
import com.example.ui.components.formatClock
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.ChessGreenBright
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHighest
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.viewmodel.InGameUiState
import com.example.viewmodel.RoyalChessViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun InGameScreen(
    playerState: PlayerState,
    game: InGameUiState,
    viewModel: RoyalChessViewModel
) {
    val haptics = LocalHapticFeedback.current
    val boardTheme = GameCatalog.boardById(playerState.selectedBoardId)
    val pieceSet = GameCatalog.pieceSetById(playerState.selectedPieceSetId)
    val autoFlipped = game.config.playerColor == PieceColor.BLACK &&
        (game.config.mode == GameMode.COMPUTER || game.config.mode == GameMode.ONLINE)
    var manualFlip by remember(game.config.mode, game.config.playerColor, game.config.onlineMatchId) {
        mutableStateOf(false)
    }
    val flipped = if (manualFlip) !autoFlipped else autoFlipped
    val isMatchActive = game.boardState.status is GameStatus.Active || game.boardState.status is GameStatus.Check

    BackHandler {
        when {
            game.showSettingsDialog -> viewModel.setInGameSettingsOpen(false)
            game.showEmojiPicker -> viewModel.toggleEmojiPicker()
            game.pendingPromotion != null -> viewModel.dismissPromotion()
            isMatchActive -> viewModel.setLeaveConfirm(true)
            else -> viewModel.leaveToLobby()
        }
    }

    val topColor = if (flipped) PieceColor.WHITE else PieceColor.BLACK
    val bottomColor = topColor.opposite()
    val adv = ChessEngine.materialAdvantage(game.boardState.capturedByWhite, game.boardState.capturedByBlack)
    val topCaptured = if (topColor == PieceColor.WHITE) game.boardState.capturedByWhite else game.boardState.capturedByBlack
    val bottomCaptured = if (bottomColor == PieceColor.WHITE) game.boardState.capturedByWhite else game.boardState.capturedByBlack
    val topAdv = if (topColor == PieceColor.WHITE) adv else -adv
    val bottomAdv = if (bottomColor == PieceColor.WHITE) adv else -adv
    val topTime = if (topColor == PieceColor.WHITE) game.whiteTimeSeconds else game.blackTimeSeconds
    val bottomTime = if (bottomColor == PieceColor.WHITE) game.whiteTimeSeconds else game.blackTimeSeconds

    RoyalBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .padding(top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Clean Chess.com-style Top Opponent Bar
                PlayerHudStrip(
                    name = game.config.opponentName,
                    subtitle = when (game.config.mode) {
                        GameMode.COMPUTER -> "${game.config.difficulty.rating}"
                        GameMode.ONLINE -> game.config.onlineMatchId?.let { "Room $it" } ?: "Online"
                        else -> null
                    },
                    avatarId = game.config.opponentAvatarId,
                    frameId = game.config.opponentFrameId,
                    captured = topCaptured,
                    capturedColor = topColor.opposite(),
                    materialLead = topAdv,
                    timeSeconds = topTime,
                    clockSide = topColor,
                    showClock = game.config.timeControlSeconds > 0 && game.config.mode != GameMode.PUZZLE,
                    isActiveTurn = isMatchActive && game.boardState.turn == topColor,
                    isThinking = game.isAiThinking && game.boardState.turn == topColor,
                    emoji = game.opponentEmoji,
                    pieceSet = pieceSet,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

                // Slim Status / Puzzle / GM Hint Eval Bar
                StatusBannerRow(
                    game = game,
                    onEmojiClick = viewModel::toggleEmojiPicker,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

                // Full edge-to-edge Crisp 8x8 Interactive Board with Drag-and-Drop & Slide Animation
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    ChessBoardCanvas(
                        game = game,
                        boardTheme = boardTheme,
                        pieceSet = pieceSet,
                        flipped = flipped,
                        hapticsEnabled = playerState.hapticsEnabled,
                        onSquareTap = { sq ->
                            if (playerState.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            viewModel.onSquareTapped(sq)
                        },
                        onBeginDrag = { sq ->
                            if (playerState.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            viewModel.beginDragPiece(sq)
                        },
                        onDropMove = { from, to ->
                            val moved = viewModel.tryDragMove(from, to)
                            if (moved && playerState.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            moved
                        },
                        modifier = Modifier.aspectRatio(1f)
                    )
                }

                // Clean Bottom Self / Player 1 Bar
                PlayerHudStrip(
                    name = if (game.config.mode == GameMode.TWO_PLAYER) "Player 1 (${playerState.playerName})" else playerState.playerName,
                    subtitle = "LV.${playerState.level}",
                    avatarId = playerState.selectedAvatarId,
                    frameId = playerState.selectedFrameId,
                    captured = bottomCaptured,
                    capturedColor = bottomColor.opposite(),
                    materialLead = bottomAdv,
                    timeSeconds = bottomTime,
                    clockSide = bottomColor,
                    showClock = game.config.timeControlSeconds > 0 && game.config.mode != GameMode.PUZZLE,
                    isActiveTurn = isMatchActive && game.boardState.turn == bottomColor,
                    isThinking = false,
                    emoji = game.playerEmoji,
                    pieceSet = pieceSet,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

                // Emoji Picker Strip
                AnimatedVisibility(
                    visible = game.showEmojiPicker,
                    enter = fadeIn() + scaleIn(initialScale = 0.94f),
                    exit = fadeOut() + scaleOut(targetScale = 0.94f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianSurface)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        GameCatalog.chatEmojis.forEach { emoji ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { viewModel.sendPlayerEmoji(emoji) }
                            ) {
                                Text(emoji, fontSize = 24.sp)
                            }
                        }
                    }
                }

                // Clean Bottom Action Bar: Undo | Hint | Resign | New | Options | Leave
                InGameActionBar(
                    canHint = isMatchActive && !game.isAiThinking && !game.isHintThinking,
                    hintThinking = game.isHintThinking,
                    canUndo = game.history.isNotEmpty() && isMatchActive && game.config.mode != GameMode.ONLINE,
                    canResign = isMatchActive,
                    onSettings = { viewModel.setInGameSettingsOpen(true) },
                    onHint = viewModel::requestHint,
                    onUndo = viewModel::undoLastMove,
                    onPlayAgain = {
                        if (isMatchActive) viewModel.setPlayAgainConfirm(true)
                        else viewModel.restartCurrentMatch()
                    },
                    onResign = { viewModel.setResignConfirm(true) },
                    onLeave = {
                        if (isMatchActive) viewModel.setLeaveConfirm(true)
                        else viewModel.leaveToLobby()
                    }
                )
            }
        }
    }

    if (game.showSettingsDialog) {
        InGameSettingsDialog(
            playerState = playerState,
            game = game,
            boardFlipped = flipped,
            onToggleFlip = { manualFlip = !manualFlip },
            viewModel = viewModel
        )
    }

    if (game.pendingPromotion != null) {
        PromotionPickerDialog(
            color = game.boardState.turn,
            pieceSet = pieceSet,
            onSelect = viewModel::onPromotionSelected,
            onDismiss = viewModel::dismissPromotion
        )
    }

    if (game.showResignConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.setResignConfirm(false) },
            containerColor = ObsidianSurface,
            title = { Text("Resign Match?", color = IvoryText) },
            text = { Text("Are you sure you want to resign and forfeit this match?", color = ParchmentMuted) },
            confirmButton = {
                TextButton(onClick = viewModel::confirmResign, modifier = Modifier.testTag("confirm_resign_button")) {
                    Text("Resign", color = CrimsonRuby)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setResignConfirm(false) }) {
                    Text("Keep Playing", color = ChessGreenBright)
                }
            }
        )
    }

    if (game.showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.setLeaveConfirm(false) },
            containerColor = ObsidianSurface,
            title = { Text("Leave Match?", color = IvoryText) },
            text = { Text("Close the current match and return to the Home Lobby?", color = ParchmentMuted) },
            confirmButton = {
                TextButton(onClick = viewModel::leaveToLobby, modifier = Modifier.testTag("confirm_leave_button")) {
                    Text("Leave", color = CrimsonRuby)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setLeaveConfirm(false) }) {
                    Text("Stay", color = ChessGreenBright)
                }
            }
        )
    }

    if (game.showPlayAgainConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.setPlayAgainConfirm(false) },
            containerColor = ObsidianSurface,
            title = { Text("Start New Round?", color = IvoryText) },
            text = { Text("Reset the current board and start a fresh match?", color = ParchmentMuted) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setPlayAgainConfirm(false)
                    viewModel.restartCurrentMatch()
                }) {
                    Text("Start", color = ChessGreenBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setPlayAgainConfirm(false) }) {
                    Text("Cancel", color = ParchmentMuted)
                }
            }
        )
    }

    if (!isMatchActive && game.resultOutcome != null) {
        MatchEndResultDialog(
            game = game,
            onPlayAgain = viewModel::restartCurrentMatch,
            onHome = viewModel::leaveToLobby
        )
    }
}

@Composable
private fun PlayerHudStrip(
    name: String,
    subtitle: String?,
    avatarId: String,
    frameId: String,
    captured: List<PieceType>,
    capturedColor: PieceColor,
    materialLead: Int,
    timeSeconds: Int,
    clockSide: PieceColor,
    showClock: Boolean,
    isActiveTurn: Boolean,
    isThinking: Boolean,
    emoji: String?,
    pieceSet: PieceSetItem,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        FramedAvatar(avatarId = avatarId, frameId = frameId, size = 40.dp)
        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        color = ParchmentMuted
                    )
                }
                if (isThinking) {
                    CircularProgressIndicator(
                        color = ChessGreenBright,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(18.dp)
            ) {
                captured.sortedByDescending { it.value }.take(9).forEach { pt ->
                    ChessPieceIcon(pt, capturedColor, pieceSet, size = 15.dp)
                }
                if (materialLead > 0) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "+$materialLead",
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ParchmentMuted
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = emoji != null,
            enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
            exit = fadeOut() + scaleOut()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ObsidianSurfaceElevated)
                    .border(1.dp, ObsidianBorder, CircleShape)
            ) {
                Text(emoji ?: "", fontSize = 19.sp)
            }
        }

        // Authentic high-contrast Chess.com clock block
        if (showClock) {
            val lowTime = timeSeconds <= 30
            val clockBg = when {
                lowTime && isActiveTurn -> CrimsonRuby
                isActiveTurn && clockSide == PieceColor.WHITE -> Color(0xFFFFFFFF)
                isActiveTurn -> ObsidianSurfaceHighest
                else -> ObsidianBg
            }
            val clockInk = when {
                lowTime && isActiveTurn -> Color.White
                isActiveTurn && clockSide == PieceColor.WHITE -> Color(0xFF211F1C)
                isActiveTurn -> IvoryText
                else -> ParchmentMuted.copy(alpha = 0.7f)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(clockBg)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = formatClock(timeSeconds),
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = clockInk
                )
            }
        }
    }
}

@Composable
private fun StatusBannerRow(
    game: InGameUiState,
    onEmojiClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val puzzle = game.config.puzzle
    val inCheck = game.boardState.status is GameStatus.Check

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val text = when {
            game.puzzleFeedback != null -> game.puzzleFeedback
            puzzle != null -> puzzle.objectiveBn
            inCheck -> "Check!"
            game.isAiThinking -> "${game.config.opponentName} thinking..."
            game.isHintThinking -> "Analyzing best move..."
            game.config.mode == GameMode.ONLINE && game.boardState.turn != game.config.playerColor -> "Waiting for ${game.config.opponentName}..."
            game.config.mode == GameMode.ONLINE -> "Your turn · Live Online"
            else -> if (game.boardState.turn == PieceColor.WHITE) "White to move" else "Black to move"
        }
        val color = when {
            inCheck -> CrimsonRuby
            game.isHintThinking -> ChessGreenBright
            game.puzzleFeedback != null -> RoyalGoldBright
            else -> ParchmentMuted
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        val info = game.hintInfo
        if (game.isHintThinking) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x2881B64C))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                CircularProgressIndicator(
                    color = ChessGreenBright,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Best...", fontFamily = JetBrainsMono, color = ChessGreenBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        } else if (info != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x3381B64C))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("hint_eval_badge")
            ) {
                Icon(Icons.Rounded.AutoAwesome, "Best Move", tint = ChessGreenBright, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${info.move.from.toAlgebraic()}→${info.move.to.toAlgebraic()} · ${info.evalText}",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD5FA89),
                    fontSize = 11.sp
                )
            }
        } else if (game.lastMoveBadge != null) {
            val quality = game.lastMoveBadge.second
            val (bgColor, fgColor) = moveQualityColors(quality)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(bgColor.copy(alpha = 0.22f))
                    .border(1.dp, bgColor.copy(alpha = 0.65f), RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
                    .testTag("move_quality_pill")
            ) {
                Text(
                    text = quality.symbol,
                    fontWeight = FontWeight.Black,
                    color = if (quality == MoveQuality.INACCURACY) Color(0xFFF6CB65) else bgColor,
                    fontSize = 11.sp
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = quality.label,
                    fontWeight = FontWeight.Bold,
                    color = IvoryText,
                    fontSize = 11.sp
                )
            }
        }

        IconButton(
            onClick = onEmojiClick,
            modifier = Modifier.testTag("game_emoji_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Mood,
                contentDescription = "Send Emoji",
                tint = ParchmentMuted,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun ChessBoardCanvas(
    game: InGameUiState,
    boardTheme: BoardThemeItem,
    pieceSet: PieceSetItem,
    flipped: Boolean,
    hapticsEnabled: Boolean,
    onSquareTap: (Square) -> Unit,
    onBeginDrag: (Square) -> List<ChessMove>,
    onDropMove: (Square, Square) -> Boolean,
    modifier: Modifier = Modifier
) {
    val state = game.boardState
    val latestGame by rememberUpdatedState(game)
    val latestFlipped by rememberUpdatedState(flipped)
    val latestOnTap by rememberUpdatedState(onSquareTap)
    val latestOnBeginDrag by rememberUpdatedState(onBeginDrag)
    val latestOnDropMove by rememberUpdatedState(onDropMove)

    val endWinnerColor: PieceColor? = when (val st = state.status) {
        is GameStatus.Checkmate -> st.winner
        is GameStatus.Resigned -> st.winner
        is GameStatus.Timeout -> st.winner
        else -> null
    }
    val winnerKingSqBoard = endWinnerColor?.let { ChessEngine.findKing(state.board, it) }
    val loserKingSqBoard = endWinnerColor?.let { ChessEngine.findKing(state.board, it.opposite()) }
    val checkKingSq = (state.status as? GameStatus.Check)?.let {
        ChessEngine.findKing(state.board, it.color)
    }

    // Active drag state (exact Chess.com drag-to-move feel)
    val scope = rememberCoroutineScope()
    var draggingPiece by remember { mutableStateOf<Piece?>(null) }
    var dragFrom by remember { mutableStateOf<Square?>(null) }
    var dragPointer by remember { mutableStateOf(Offset.Zero) }
    var hoverSquare by remember { mutableStateOf<Square?>(null) }
    var dragLegalTargets by remember { mutableStateOf<List<ChessMove>>(emptyList()) }

    // Smooth snap-back state when releasing a dragged piece on an illegal square
    var snapBackPiece by remember { mutableStateOf<Piece?>(null) }
    var snapBackFrom by remember { mutableStateOf<Square?>(null) }
    var snapBackStartTopLeft by remember { mutableStateOf(Offset.Zero) }
    val snapBackProgress = remember { Animatable(1f) }

    // Pre-index active legal moves into a Map for O(1) lookup during drag & render
    val activeLegals = if (dragLegalTargets.isNotEmpty()) dragLegalTargets else game.legalTargets
    val legalMoveMap = remember(activeLegals) {
        activeLegals.associateBy { it.to }
    }

    // Smooth piece slide animation for non-drag moves (tap, AI, puzzle reply, undo)
    val slideProgress = remember { Animatable(1f) }
    val lastMove = state.lastMove
    LaunchedEffect(lastMove, state.board.hashCode(), game.lastMoveWasDrag) {
        if (lastMove != null && !game.lastMoveWasDrag) {
            slideProgress.snapTo(0f)
            slideProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 155, easing = FastOutSlowInEasing)
            )
        } else {
            slideProgress.snapTo(1f)
        }
    }

    BoxWithConstraints(
        modifier = modifier.testTag("chess_board")
    ) {
        val boardPx = maxWidth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(4.dp))
                .background(ObsidianBg)
                .border(1.5.dp, boardTheme.borderColor, RoundedCornerShape(4.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {}
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val cell = size.width / 8f
                            fun offsetToSquare(off: Offset): Square {
                                val cDisp = (off.x / cell).toInt().coerceIn(0, 7)
                                val rDisp = (off.y / cell).toInt().coerceIn(0, 7)
                                return Square(
                                    row = if (latestFlipped) 7 - rDisp else rDisp,
                                    col = if (latestFlipped) 7 - cDisp else cDisp
                                )
                            }

                            val startSq = offsetToSquare(down.position)
                            val startPiece = latestGame.boardState.pieceAt(startSq)
                            val canDragOwn = startPiece != null &&
                                startPiece.color == latestGame.boardState.turn &&
                                ((latestGame.config.mode != GameMode.COMPUTER && latestGame.config.mode != GameMode.ONLINE) ||
                                    latestGame.boardState.turn == latestGame.config.playerColor) &&
                                (latestGame.config.mode != GameMode.PUZZLE || latestGame.boardState.turn == PieceColor.WHITE) &&
                                !latestGame.isPaused &&
                                !latestGame.isAiThinking &&
                                latestGame.pendingPromotion == null

                            var movedFar = false
                            val dragThreshold = 10f

                            if (canDragOwn) {
                                // Cancel any in-flight snap-back and show legal dots immediately
                                snapBackPiece = null
                                snapBackFrom = null
                                val legal = latestOnBeginDrag(startSq)
                                dragFrom = startSq
                                draggingPiece = startPiece
                                dragLegalTargets = legal
                                dragPointer = down.position
                                hoverSquare = startSq
                            }

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: break
                                if (!change.pressed) {
                                    // Released
                                    val endSq = offsetToSquare(change.position)
                                    if (canDragOwn && movedFar && endSq != startSq) {
                                        val moved = latestOnDropMove(startSq, endSq)
                                        if (!moved && startPiece != null) {
                                            val scaledCell = cell * 1.24f
                                            val releaseTopLeft = Offset(
                                                x = change.position.x - scaledCell / 2f,
                                                y = change.position.y - scaledCell * 0.62f
                                            )
                                            snapBackPiece = startPiece
                                            snapBackFrom = startSq
                                            snapBackStartTopLeft = releaseTopLeft
                                            scope.launch {
                                                snapBackProgress.snapTo(0f)
                                                snapBackProgress.animateTo(
                                                    targetValue = 1f,
                                                    animationSpec = tween(
                                                        durationMillis = 135,
                                                        easing = FastOutSlowInEasing
                                                    )
                                                )
                                                snapBackPiece = null
                                                snapBackFrom = null
                                            }
                                        }
                                    } else if (!canDragOwn) {
                                        latestOnTap(startSq)
                                    }
                                    draggingPiece = null
                                    dragFrom = null
                                    hoverSquare = null
                                    dragLegalTargets = emptyList()
                                    break
                                }
                                if (canDragOwn) {
                                    val dist = hypot(
                                        change.position.x - down.position.x,
                                        change.position.y - down.position.y
                                    )
                                    if (dist > dragThreshold) movedFar = true
                                    dragPointer = change.position
                                    hoverSquare = offsetToSquare(change.position)
                                    change.consume()
                                }
                            }
                        }
                    }
            ) {
                val cell = size.width / 8f
                val hint = game.hintMove
                val activeDragSq = dragFrom
                val isSliding = slideProgress.value < 1f && lastMove != null && !game.lastMoveWasDrag
                val isSnapping = snapBackPiece != null && snapBackFrom != null && snapBackProgress.value < 1f

                // 1. Squares & Highlights
                for (rDisp in 0..7) {
                    for (cDisp in 0..7) {
                        val r = if (flipped) 7 - rDisp else rDisp
                        val c = if (flipped) 7 - cDisp else cDisp
                        val sq = Square(r, c)
                        val topLeft = Offset(cDisp * cell, rDisp * cell)
                        val isLight = (r + c) % 2 == 0

                        drawRect(
                            color = if (isLight) boardTheme.lightSquare else boardTheme.darkSquare,
                            topLeft = topLeft,
                            size = Size(cell, cell)
                        )

                        // Last move highlight (warm yellow tint like Chess.com)
                        if (lastMove != null && (lastMove.from == sq || lastMove.to == sq)) {
                            drawRect(
                                color = boardTheme.highlightLastMove,
                                topLeft = topLeft,
                                size = Size(cell, cell)
                            )
                        }

                        // Selected / dragging origin square highlight
                        if (game.selectedSquare == sq || activeDragSq == sq) {
                            drawRect(
                                color = Color(0x9EF6F669),
                                topLeft = topLeft,
                                size = Size(cell, cell)
                            )
                        }

                        // Hint `from` square sky-blue fill (Chess.com style)
                        if (hint != null && hint.from == sq) {
                            drawRect(
                                color = Color(0xC26BC3F0),
                                topLeft = topLeft,
                                size = Size(cell, cell)
                            )
                        }

                        // Winner / Loser / Check square backgrounds (exact match to user's screenshots)
                        if (winnerKingSqBoard == sq) {
                            drawRect(
                                color = Color(0xFF74A64A),
                                topLeft = topLeft,
                                size = Size(cell, cell)
                            )
                        } else if (loserKingSqBoard == sq) {
                            drawRect(
                                color = Color(0xFFC86D5E),
                                topLeft = topLeft,
                                size = Size(cell, cell)
                            )
                        } else if (checkKingSq == sq) {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xE6E53945), Color(0x66D94B57), Color.Transparent),
                                    center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f),
                                    radius = cell * 0.65f
                                ),
                                topLeft = topLeft,
                                size = Size(cell, cell)
                            )
                        }

                        // Hovered target square crisp white frame border while dragging (exact Chess.com effect!)
                        if (draggingPiece != null && hoverSquare == sq && sq != activeDragSq) {
                            val strokeW = (cell * 0.075f).coerceAtLeast(3f)
                            val borderColor = if (legalMoveMap.containsKey(sq)) Color(0xE6FFFFFF) else Color(0x66FFFFFF)
                            drawRect(
                                color = borderColor,
                                topLeft = topLeft + Offset(strokeW / 2f, strokeW / 2f),
                                size = Size(cell - strokeW, cell - strokeW),
                                style = Stroke(width = strokeW)
                            )
                        }
                    }
                }

                // 2. Static Pieces (skip dragged, snapping, & actively sliding destination piece)
                for (rDisp in 0..7) {
                    for (cDisp in 0..7) {
                        val r = if (flipped) 7 - rDisp else rDisp
                        val c = if (flipped) 7 - cDisp else cDisp
                        val sq = Square(r, c)
                        if (draggingPiece != null && activeDragSq == sq) continue
                        if (isSnapping && snapBackFrom == sq) continue
                        if (isSliding && lastMove != null && lastMove.to == sq) continue

                        val piece = state.board[r][c] ?: continue
                        drawChessPiece(
                            type = piece.type,
                            color = piece.color,
                            pieceSet = pieceSet,
                            topLeft = Offset(cDisp * cell, rDisp * cell),
                            cellSize = cell
                        )
                    }
                }

                // 3. Legal Move Dots / Hollow Capture Rings (O(1) map)
                if (game.showMoveHints && legalMoveMap.isNotEmpty()) {
                    for (legal in legalMoveMap.values) {
                        val tR = if (flipped) 7 - legal.to.row else legal.to.row
                        val tC = if (flipped) 7 - legal.to.col else legal.to.col
                        val center = Offset((tC + 0.5f) * cell, (tR + 0.5f) * cell)
                        val occupied = legal.isCapture || state.pieceAt(legal.to) != null
                        if (occupied) {
                            drawCircle(
                                color = Color(0x2E000000),
                                radius = cell * 0.42f,
                                center = center,
                                style = Stroke(width = cell * 0.088f)
                            )
                        } else {
                            drawCircle(
                                color = Color(0x2B000000),
                                radius = cell * 0.165f,
                                center = center
                            )
                        }
                    }
                }

                // 4. Translucent Lime-Green GM Hint Arrow Overlay (straight or L-shaped Knight)
                if (hint != null) {
                    val fR = if (flipped) 7 - hint.from.row else hint.from.row
                    val fC = if (flipped) 7 - hint.from.col else hint.from.col
                    val tR = if (flipped) 7 - hint.to.row else hint.to.row
                    val tC = if (flipped) 7 - hint.to.col else hint.to.col
                    drawChessHintArrow(fromCol = fC, fromRow = fR, toCol = tC, toRow = tR, cell = cell)
                }

                // 5. Smoothly Sliding Piece (tap / AI / undo / puzzle reply)
                if (isSliding && lastMove != null) {
                    val piece = state.pieceAt(lastMove.to)
                    if (piece != null) {
                        val fR = if (flipped) 7 - lastMove.from.row else lastMove.from.row
                        val fC = if (flipped) 7 - lastMove.from.col else lastMove.from.col
                        val tR = if (flipped) 7 - lastMove.to.row else lastMove.to.row
                        val tC = if (flipped) 7 - lastMove.to.col else lastMove.to.col
                        val p = slideProgress.value
                        val curX = (fC + (tC - fC) * p) * cell
                        val curY = (fR + (tR - fR) * p) * cell
                        drawChessPiece(
                            type = piece.type,
                            color = piece.color,
                            pieceSet = pieceSet,
                            topLeft = Offset(curX, curY),
                            cellSize = cell
                        )
                    }
                }

                // 6. Actively Dragged Piece (lifted, scaled up 1.24x, soft shadow under finger!)
                val dPiece = draggingPiece
                if (dPiece != null) {
                    val scaledCell = cell * 1.24f
                    val drawTopLeft = Offset(
                        x = dragPointer.x - scaledCell / 2f,
                        y = dragPointer.y - scaledCell * 0.62f // lifted slightly above finger so you see clearly
                    )
                    // Soft elevated shadow
                    drawOval(
                        color = Color(0x36000000),
                        topLeft = Offset(
                            drawTopLeft.x + scaledCell * 0.22f,
                            drawTopLeft.y + scaledCell * 0.88f
                        ),
                        size = Size(scaledCell * 0.56f, scaledCell * 0.14f)
                    )
                    drawChessPiece(
                        type = dPiece.type,
                        color = dPiece.color,
                        pieceSet = pieceSet,
                        topLeft = drawTopLeft,
                        cellSize = scaledCell
                    )
                }

                // 7. Smooth Snap-Back Piece (on illegal drag release)
                val sPiece = snapBackPiece
                val sFrom = snapBackFrom
                if (isSnapping && sPiece != null && sFrom != null) {
                    val p = snapBackProgress.value
                    val origR = if (flipped) 7 - sFrom.row else sFrom.row
                    val origC = if (flipped) 7 - sFrom.col else sFrom.col
                    val targetTopLeft = Offset(origC * cell, origR * cell)
                    val curTopLeft = Offset(
                        x = snapBackStartTopLeft.x + (targetTopLeft.x - snapBackStartTopLeft.x) * p,
                        y = snapBackStartTopLeft.y + (targetTopLeft.y - snapBackStartTopLeft.y) * p
                    )
                    val curCell = cell * (1.24f - 0.24f * p)
                    drawChessPiece(
                        type = sPiece.type,
                        color = sPiece.color,
                        pieceSet = pieceSet,
                        topLeft = curTopLeft,
                        cellSize = curCell
                    )
                }
            }

            // Per-square contrasting edge coordinates (1-8 left, a-h bottom)
            if (game.showCoords && boardPx > 120.dp) {
                Column(modifier = Modifier.fillMaxSize()) {
                    for (rDisp in 0..7) {
                        val r = if (flipped) 7 - rDisp else rDisp
                        val rankLabel = 8 - r
                        val c = if (flipped) 7 else 0
                        val isLight = (r + c) % 2 == 0
                        val coordColor = if (isLight) boardTheme.darkSquare else boardTheme.lightSquare
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 3.dp, top = 1.dp),
                            contentAlignment = Alignment.TopStart
                        ) {
                            Text(
                                text = "$rankLabel",
                                fontFamily = JetBrainsMono,
                                fontSize = 9.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = coordColor
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    for (cDisp in 0..7) {
                        val c = if (flipped) 7 - cDisp else cDisp
                        val fileLabel = ('a' + c)
                        val r = if (flipped) 0 else 7
                        val isLight = (r + c) % 2 == 0
                        val coordColor = if (isLight) boardTheme.darkSquare else boardTheme.lightSquare
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 3.dp, bottom = 1.dp),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Text(
                                text = "$fileLabel",
                                fontFamily = JetBrainsMono,
                                fontSize = 9.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = coordColor
                            )
                        }
                    }
                }
            }
        }

        // 8. Unclipped Large Glossy 3D Corner Badges (Move Quality + Checkmate Fallen King / Winner Crown / Draw ½)
        BoardCornerBadgesOverlay(
            game = game,
            flipped = flipped,
            boardSize = boardPx
        )
    }
}

private data class BadgePalette(
    val highlight: Color,
    val base: Color,
    val deep: Color,
    val fg: Color
)

private fun moveQualityPalette(quality: MoveQuality): BadgePalette = when (quality) {
    MoveQuality.BRILLIANT -> BadgePalette(
        highlight = Color(0xFF4BE2C7),
        base = Color(0xFF1CB89B),
        deep = Color(0xFF108570),
        fg = Color.White
    )
    MoveQuality.GREAT -> BadgePalette(
        highlight = Color(0xFF7CB7F2),
        base = Color(0xFF498BCC),
        deep = Color(0xFF2B6098),
        fg = Color.White
    )
    MoveQuality.BEST -> BadgePalette(
        highlight = Color(0xFF9AD061),
        base = Color(0xFF73AE42),
        deep = Color(0xFF4F7E29),
        fg = Color.White
    )
    MoveQuality.INACCURACY -> BadgePalette(
        highlight = Color(0xFFFFD86A),
        base = Color(0xFFF3B830),
        deep = Color(0xFFC48B12),
        fg = Color.White
    )
    MoveQuality.BLUNDER -> BadgePalette(
        highlight = Color(0xFFFF6452),
        base = Color(0xFFE53129),
        deep = Color(0xFFA81914),
        fg = Color.White
    )
}

private fun moveQualityColors(quality: MoveQuality): Pair<Color, Color> {
    val p = moveQualityPalette(quality)
    return p.base to p.fg
}

@Composable
private fun Glossy3DBadgeCircle(
    size: androidx.compose.ui.unit.Dp,
    palette: BadgePalette,
    testTag: String,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(elevation = 6.dp, shape = CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(CircleShape)
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = 0.28f),
                shape = CircleShape
            )
            .testTag(testTag)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.highlight, palette.base, palette.deep),
                    center = Offset(this.size.width * 0.34f, this.size.height * 0.26f),
                    radius = r * 1.48f
                ),
                radius = r
            )
        }
        // Subtle top gloss sheen for 3D pill depth
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = size * 0.08f)
                .size(width = size * 0.54f, height = size * 0.20f)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.32f), Color.Transparent)
                    )
                )
        )
        content()
    }
}

@Composable
private fun BoardCornerBadgesOverlay(
    game: InGameUiState,
    flipped: Boolean,
    boardSize: androidx.compose.ui.unit.Dp
) {
    val state = game.boardState
    val cellDp = boardSize / 8f
    val badgeSize = (cellDp * 0.54f).coerceIn(24.dp, 34.dp)

    fun badgeTopLeft(sq: Square): Pair<androidx.compose.ui.unit.Dp, androidx.compose.ui.unit.Dp> {
        val rDisp = if (flipped) 7 - sq.row else sq.row
        val cDisp = if (flipped) 7 - sq.col else sq.col
        val rawX = cellDp * (cDisp + 1) - badgeSize * 0.68f
        val rawY = cellDp * rDisp - badgeSize * 0.30f
        val x = rawX.coerceIn(-4.dp, boardSize - badgeSize * 0.68f)
        val y = rawY.coerceIn(-8.dp, boardSize - badgeSize * 0.82f)
        return x to y
    }

    val status = state.status
    val endWinner: PieceColor? = when (status) {
        is GameStatus.Checkmate -> status.winner
        is GameStatus.Resigned -> status.winner
        is GameStatus.Timeout -> status.winner
        else -> null
    }
    val isDraw = status is GameStatus.Stalemate ||
        status is GameStatus.DrawInsufficientMaterial ||
        status is GameStatus.DrawFiftyMove ||
        status is GameStatus.DrawRepetition

    val winnerKingSq = endWinner?.let { ChessEngine.findKing(state.board, it) }
    val loserKingSq = endWinner?.let { ChessEngine.findKing(state.board, it.opposite()) }
    val whiteKingSq = if (isDraw) ChessEngine.findKing(state.board, PieceColor.WHITE) else null
    val blackKingSq = if (isDraw) ChessEngine.findKing(state.board, PieceColor.BLACK) else null

    val occupiedKingBadges = setOfNotNull(winnerKingSq, loserKingSq, whiteKingSq, blackKingSq)

    val moveBadge = game.lastMoveBadge
    if (moveBadge != null && moveBadge.first !in occupiedKingBadges) {
        val (sq, quality) = moveBadge
        val palette = moveQualityPalette(quality)
        val (bx, by) = badgeTopLeft(sq)
        var visible by remember(sq, quality, state.fullMoveNumber, state.turn) { mutableStateOf(false) }
        LaunchedEffect(sq, quality, state.fullMoveNumber, state.turn) { visible = true }
        AnimatedVisibility(
            visible = visible,
            enter = scaleIn(
                initialScale = 0.2f,
                animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium)
            ) + fadeIn(tween(110)),
            exit = fadeOut(tween(80)),
            modifier = Modifier.offset(x = bx, y = by)
        ) {
            Glossy3DBadgeCircle(
                size = badgeSize,
                palette = palette,
                testTag = "board_move_badge"
            ) {
                Text(
                    text = quality.symbol,
                    color = palette.fg,
                    fontSize = (badgeSize.value * 0.48f).sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = (badgeSize.value * 0.48f).sp,
                    letterSpacing = (-0.5).sp,
                    maxLines = 1
                )
            }
        }
    }

    if (winnerKingSq != null) {
        val rDisp = if (flipped) 7 - winnerKingSq.row else winnerKingSq.row
        val cDisp = if (flipped) 7 - winnerKingSq.col else winnerKingSq.col
        var visible by remember(winnerKingSq, status) { mutableStateOf(false) }
        LaunchedEffect(winnerKingSq, status) { visible = true }
        // Exact match: soft green tint over winning King + big bold white 3-point crown centered on the square
        Box(
            modifier = Modifier
                .offset(x = cellDp * cDisp, y = cellDp * rDisp)
                .size(cellDp)
                .background(Color(0x6E74A64A))
                .testTag("winner_king_badge"),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.25f,
                    animationSpec = spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(tween(140))
            ) {
                Canvas(
                    modifier = Modifier
                        .size(cellDp * 0.78f)
                        .offset(y = cellDp * 0.04f)
                ) {
                    val w = size.width
                    val h = size.height
                    val crown = Path().apply {
                        // Wide bold 3-point crown with gently curved bottom rim
                        moveTo(w * 0.14f, h * 0.76f)
                        lineTo(w * 0.06f, h * 0.26f)
                        lineTo(w * 0.30f, h * 0.44f)
                        lineTo(w * 0.50f, h * 0.08f)
                        lineTo(w * 0.70f, h * 0.44f)
                        lineTo(w * 0.94f, h * 0.26f)
                        lineTo(w * 0.86f, h * 0.76f)
                        quadraticTo(w * 0.50f, h * 0.88f, w * 0.14f, h * 0.76f)
                        close()
                    }
                    drawPath(crown, color = Color.White)
                }
            }
        }
    }

    if (loserKingSq != null) {
        val (bx, by) = badgeTopLeft(loserKingSq)
        val loseBadgeSize = (cellDp * 0.62f).coerceIn(28.dp, 40.dp)
        val rDisp = if (flipped) 7 - loserKingSq.row else loserKingSq.row
        val cDisp = if (flipped) 7 - loserKingSq.col else loserKingSq.col
        val lx = (cellDp * (cDisp + 1) - loseBadgeSize * 0.64f).coerceIn(-4.dp, boardSize - loseBadgeSize * 0.62f)
        val ly = (cellDp * rDisp - loseBadgeSize * 0.32f).coerceIn(-8.dp, boardSize - loseBadgeSize * 0.78f)
        var visible by remember(loserKingSq, status) { mutableStateOf(false) }
        LaunchedEffect(loserKingSq, status) { visible = true }
        AnimatedVisibility(
            visible = visible,
            enter = scaleIn(
                initialScale = 0.2f,
                animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(tween(140)),
            modifier = Modifier.offset(x = lx, y = ly)
        ) {
            // Exact match: solid bright red circle with sideways (-90°) fallen solid BLACK King (cross pointing left)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(loseBadgeSize)
                    .shadow(elevation = 4.dp, shape = CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFFFA3E2A))
                    .testTag("loser_king_badge")
            ) {
                Canvas(modifier = Modifier.size(loseBadgeSize * 0.66f)) {
                    val w = size.width
                    val h = size.height
                    withTransform({
                        rotate(degrees = -90f, pivot = Offset(w / 2f, h / 2f))
                    }) {
                        // Crisp solid black cross
                        drawLine(
                            color = Color.Black,
                            start = Offset(w * 0.50f, h * 0.06f),
                            end = Offset(w * 0.50f, h * 0.31f),
                            strokeWidth = w * 0.13f,
                            cap = StrokeCap.Square
                        )
                        drawLine(
                            color = Color.Black,
                            start = Offset(w * 0.36f, h * 0.17f),
                            end = Offset(w * 0.64f, h * 0.17f),
                            strokeWidth = w * 0.13f,
                            cap = StrokeCap.Square
                        )
                        // Crown center stem & side lobes
                        val king = Path().apply {
                            moveTo(w * 0.20f, h * 0.78f)
                            lineTo(w * 0.80f, h * 0.78f)
                            cubicTo(w * 0.96f, h * 0.58f, w * 0.92f, h * 0.30f, w * 0.66f, h * 0.31f)
                            cubicTo(w * 0.57f, h * 0.32f, w * 0.52f, h * 0.37f, w * 0.50f, h * 0.43f)
                            cubicTo(w * 0.48f, h * 0.37f, w * 0.43f, h * 0.32f, w * 0.34f, h * 0.31f)
                            cubicTo(w * 0.08f, h * 0.30f, w * 0.04f, h * 0.58f, w * 0.20f, h * 0.78f)
                            close()
                        }
                        drawPath(king, color = Color.Black)
                        // Bold base bar
                        drawRoundRect(
                            color = Color.Black,
                            topLeft = Offset(w * 0.16f, h * 0.82f),
                            size = Size(w * 0.68f, h * 0.13f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.05f, w * 0.05f)
                        )
                    }
                }
            }
        }
    }

    if (isDraw) {
        val drawPalette = BadgePalette(
            highlight = Color(0xFF9AA5B8),
            base = Color(0xFF6C7689),
            deep = Color(0xFF474F5E),
            fg = Color.White
        )
        listOfNotNull(whiteKingSq, blackKingSq).forEachIndexed { idx, sq ->
            val (bx, by) = badgeTopLeft(sq)
            var visible by remember(sq, status) { mutableStateOf(false) }
            LaunchedEffect(sq, status) { visible = true }
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.2f,
                    animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(tween(140)),
                modifier = Modifier.offset(x = bx, y = by)
            ) {
                Glossy3DBadgeCircle(
                    size = badgeSize,
                    palette = drawPalette,
                    testTag = "draw_king_badge_$idx"
                ) {
                    Text(
                        text = "½",
                        color = Color.White,
                        fontSize = (badgeSize.value * 0.52f).sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = (badgeSize.value * 0.52f).sp
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawChessHintArrow(
    fromCol: Int,
    fromRow: Int,
    toCol: Int,
    toRow: Int,
    cell: Float
) {
    val arrowColor = Color(0xD43EB582)
    val start = Offset((fromCol + 0.5f) * cell, (fromRow + 0.5f) * cell)
    val end = Offset((toCol + 0.5f) * cell, (toRow + 0.5f) * cell)
    val dc = toCol - fromCol
    val dr = toRow - fromRow
    val shaftWidth = cell * 0.21f
    val headLen = cell * 0.37f
    val headHalfWidth = cell * 0.235f

    val isKnight = (abs(dc) == 2 && abs(dr) == 1) || (abs(dc) == 1 && abs(dr) == 2)
    if (isKnight) {
        val elbow = if (abs(dc) == 2) {
            Offset((toCol + 0.5f) * cell, (fromRow + 0.5f) * cell)
        } else {
            Offset((fromCol + 0.5f) * cell, (toRow + 0.5f) * cell)
        }
        val segDx = end.x - elbow.x
        val segDy = end.y - elbow.y
        val segLen = hypot(segDx, segDy).coerceAtLeast(1f)
        val ux = segDx / segLen
        val uy = segDy / segLen
        val px = -uy
        val py = ux

        val fDx = elbow.x - start.x
        val fDy = elbow.y - start.y
        val fLen = hypot(fDx, fDy).coerceAtLeast(1f)
        val shaftStart = Offset(start.x + (fDx / fLen) * cell * 0.22f, start.y + (fDy / fLen) * cell * 0.22f)
        val shaftEnd = Offset(end.x - ux * headLen * 0.85f, end.y - uy * headLen * 0.85f)

        val lPath = Path().apply {
            moveTo(shaftStart.x, shaftStart.y)
            lineTo(elbow.x, elbow.y)
            lineTo(shaftEnd.x, shaftEnd.y)
        }
        drawPath(
            path = lPath,
            color = arrowColor,
            style = Stroke(width = shaftWidth, cap = StrokeCap.Butt, join = StrokeJoin.Round)
        )

        val headTip = end
        val headBase = Offset(end.x - ux * headLen, end.y - uy * headLen)
        val headPath = Path().apply {
            moveTo(headTip.x, headTip.y)
            lineTo(headBase.x + px * headHalfWidth, headBase.y + py * headHalfWidth)
            lineTo(headBase.x - px * headHalfWidth, headBase.y - py * headHalfWidth)
            close()
        }
        drawPath(headPath, color = arrowColor)
    } else {
        val dx = end.x - start.x
        val dy = end.y - start.y
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val ux = dx / len
        val uy = dy / len
        val px = -uy
        val py = ux

        val shaftStart = Offset(start.x + ux * cell * 0.24f, start.y + uy * cell * 0.24f)
        val headTip = end
        val headBase = Offset(end.x - ux * headLen, end.y - uy * headLen)

        val arrowPath = Path().apply {
            moveTo(shaftStart.x + px * (shaftWidth / 2f), shaftStart.y + py * (shaftWidth / 2f))
            lineTo(headBase.x + px * (shaftWidth / 2f), headBase.y + py * (shaftWidth / 2f))
            lineTo(headBase.x + px * headHalfWidth, headBase.y + py * headHalfWidth)
            lineTo(headTip.x, headTip.y)
            lineTo(headBase.x - px * headHalfWidth, headBase.y - py * headHalfWidth)
            lineTo(headBase.x - px * (shaftWidth / 2f), headBase.y - py * (shaftWidth / 2f))
            lineTo(shaftStart.x - px * (shaftWidth / 2f), shaftStart.y - py * (shaftWidth / 2f))
            close()
        }
        drawPath(arrowPath, color = arrowColor)
    }
}

@Composable
private fun InGameActionBar(
    canHint: Boolean,
    hintThinking: Boolean,
    canUndo: Boolean,
    canResign: Boolean,
    onSettings: () -> Unit,
    onHint: () -> Unit,
    onUndo: () -> Unit,
    onPlayAgain: () -> Unit,
    onResign: () -> Unit,
    onLeave: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianBg)
            .border(width = 0.5.dp, color = ObsidianBorder, shape = RoundedCornerShape(0.dp))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        GameActionIcon(
            icon = Icons.Rounded.Settings,
            label = "Options",
            tint = ParchmentMuted,
            enabled = true,
            onClick = onSettings,
            testTag = "game_settings_button",
            modifier = Modifier.weight(1f)
        )
        GameActionIcon(
            icon = Icons.Rounded.Lightbulb,
            label = if (hintThinking) "Wait..." else "Hint",
            tint = ChessGreenBright,
            enabled = canHint,
            onClick = onHint,
            testTag = "in_game_hint_button",
            modifier = Modifier.weight(1f)
        )
        GameActionIcon(
            icon = Icons.AutoMirrored.Rounded.Undo,
            label = "Undo",
            tint = RoyalGoldBright,
            enabled = canUndo,
            onClick = onUndo,
            testTag = "game_undo_button",
            modifier = Modifier.weight(1f)
        )
        GameActionIcon(
            icon = Icons.Rounded.Refresh,
            label = "Replay",
            tint = IvoryText,
            enabled = true,
            onClick = onPlayAgain,
            testTag = "game_play_again_button",
            modifier = Modifier.weight(1f)
        )
        GameActionIcon(
            icon = Icons.Rounded.Flag,
            label = "Resign",
            tint = CrimsonRuby,
            enabled = canResign,
            onClick = onResign,
            testTag = "game_resign_button",
            modifier = Modifier.weight(1f)
        )
        GameActionIcon(
            icon = Icons.AutoMirrored.Rounded.ExitToApp,
            label = "Leave",
            tint = ParchmentMuted,
            enabled = true,
            onClick = onLeave,
            testTag = "game_leave_button",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun GameActionIcon(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .testTag(testTag)
            .height(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (enabled) tint else tint.copy(alpha = 0.35f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 10.sp,
            color = if (enabled) IvoryText else ParchmentMuted.copy(alpha = 0.38f)
        )
    }
}

@Composable
private fun InGameSettingsDialog(
    playerState: PlayerState,
    game: InGameUiState,
    boardFlipped: Boolean,
    onToggleFlip: () -> Unit,
    viewModel: RoyalChessViewModel
) {
    Dialog(
        onDismissRequest = { viewModel.setInGameSettingsOpen(false) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ObsidianDeep,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Game Options", style = MaterialTheme.typography.headlineSmall, color = IvoryText)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurface)
                        .clickable(onClick = viewModel::toggleSound)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("in_game_sound_toggle")
                ) {
                    SoundToggleLogo(soundEnabled = playerState.soundEnabled, size = 28.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Wood Sound Effects", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text(
                            text = if (playerState.soundEnabled) "On — Tap to mute" else "Muted — Tap to unmute",
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentMuted
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurface)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Legal Move Dots", style = MaterialTheme.typography.titleSmall, color = IvoryText, modifier = Modifier.weight(1f))
                    Switch(
                        checked = game.showMoveHints,
                        onCheckedChange = { viewModel.toggleInGameMoveHints() },
                        colors = SwitchDefaults.colors(checkedTrackColor = ChessGreen)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurface)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Coordinates (a-h, 1-8)", style = MaterialTheme.typography.titleSmall, color = IvoryText, modifier = Modifier.weight(1f))
                    Switch(
                        checked = game.showCoords,
                        onCheckedChange = { viewModel.toggleInGameCoords() },
                        colors = SwitchDefaults.colors(checkedTrackColor = ChessGreen)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurface)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Flip Board", style = MaterialTheme.typography.titleSmall, color = IvoryText, modifier = Modifier.weight(1f))
                    Switch(
                        checked = boardFlipped,
                        onCheckedChange = { onToggleFlip() },
                        colors = SwitchDefaults.colors(checkedTrackColor = ChessGreen)
                    )
                }

                Text("Board Theme", style = MaterialTheme.typography.titleSmall, color = ParchmentMuted)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameCatalog.boards.filter { it.id in playerState.ownedBoards }.forEach { bd ->
                        val active = playerState.selectedBoardId == bd.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .border(if (active) 2.dp else 1.dp, if (active) ChessGreenBright else ObsidianBorder, RoundedCornerShape(10.dp))
                                .clickable { viewModel.equipBoard(bd.id) }
                                .padding(6.dp)
                        ) {
                            BoardSwatchPreview(bd.lightSquare, bd.darkSquare, bd.borderColor)
                            Spacer(Modifier.height(4.dp))
                            Text(bd.nameBn, style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, color = if (active) ChessGreenBright else ParchmentMuted)
                        }
                    }
                }

                GoldPrimaryButton(
                    text = "Resume Game",
                    onClick = { viewModel.setInGameSettingsOpen(false) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "in_game_resume_button"
                )
            }
        }
    }
}

@Composable
private fun PromotionPickerDialog(
    color: PieceColor,
    pieceSet: PieceSetItem,
    onSelect: (PieceType) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ObsidianDeep,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Promote Pawn", style = MaterialTheme.typography.titleLarge, color = IvoryText)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChessEngine.PROMOTION_TYPES.forEach { pt ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianSurface)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                                .clickable { onSelect(pt) }
                                .padding(10.dp)
                        ) {
                            ChessPieceIcon(pt, color, pieceSet, size = 42.dp)
                            Text(pt.bnName, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchEndResultDialog(
    game: InGameUiState,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit
) {
    val outcome = game.resultOutcome ?: return
    val status = game.boardState.status
    val playerColor = game.config.playerColor

    val (title, subtitle, accent) = when (status) {
        is GameStatus.PuzzleSolved -> Triple("Puzzle Solved!", "Brilliant tactic! Bonus Coins earned.", ChessGreenBright)
        is GameStatus.Checkmate -> {
            if (status.winner == playerColor || game.config.mode == GameMode.TWO_PLAYER) {
                val winnerText = if (status.winner == PieceColor.WHITE) "White wins!" else "Black wins!"
                Triple("Victory!", "Checkmate — $winnerText", ChessGreenBright)
            } else {
                Triple("Defeat", "Checkmate — try again next match!", CrimsonRuby)
            }
        }
        is GameStatus.Timeout -> {
            if (status.winner == playerColor) Triple("Time Out — Win!", "Your opponent ran out of time.", ChessGreenBright)
            else Triple("Time Out — Loss", "Your clock ran out of time.", CrimsonRuby)
        }
        is GameStatus.Resigned -> {
            if (status.winner == playerColor) Triple("Victory!", "Your opponent resigned.", ChessGreenBright)
            else Triple("Resigned", "Come back stronger next match!", CrimsonRuby)
        }
        else -> Triple("Draw", "A balanced battle!", ParchmentMuted)
    }

    val scaleAnim by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "result_scale"
    )

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ObsidianDeep,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .scale(scaleAnim)
                .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.Rounded.EmojiEvents, "Result", tint = accent, modifier = Modifier.size(34.dp))
                }

                Text(title, style = MaterialTheme.typography.headlineLarge, color = IvoryText, textAlign = TextAlign.Center)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted, textAlign = TextAlign.Center)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianSurface)
                            .padding(vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MonetizationOn, null, tint = RoyalGoldBright, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+${outcome.coinsEarned}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = RoyalGoldBright, fontSize = 18.sp)
                        }
                        Text("Coins", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianSurface)
                            .padding(vertical = 10.dp)
                    ) {
                        Text("+${outcome.xpEarned} XP", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = ChessGreenBright, fontSize = 18.sp)
                        Text("Experience", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                    }
                }

                if (outcome.leveledUp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ChessGreen.copy(alpha = 0.2f))
                            .border(1.dp, ChessGreen, RoundedCornerShape(12.dp))
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Level Up! LV.${outcome.oldLevel} → LV.${outcome.newLevel}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChessGreenBright
                        )
                    }
                }

                GoldPrimaryButton(
                    text = if (game.config.mode == GameMode.ONLINE) "Back to Online Arena" else "Play Again",
                    onClick = onPlayAgain,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "result_play_again_button"
                )
                TextButton(
                    onClick = onHome,
                    modifier = Modifier.fillMaxWidth().testTag("result_home_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = IvoryText, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Back to Home", color = IvoryText)
                }
            }
        }
    }
}
