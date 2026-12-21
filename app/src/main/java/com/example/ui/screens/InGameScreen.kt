package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.chess.GameMode
import com.example.chess.GameStatus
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
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.viewmodel.InGameUiState
import com.example.viewmodel.RoyalChessViewModel
import kotlin.math.abs

@Composable
fun InGameScreen(
    playerState: PlayerState,
    game: InGameUiState,
    viewModel: RoyalChessViewModel
) {
    val haptics = LocalHapticFeedback.current
    val boardTheme = GameCatalog.boardById(playerState.selectedBoardId)
    val pieceSet = GameCatalog.pieceSetById(playerState.selectedPieceSetId)
    val flipped = game.config.playerColor == PieceColor.BLACK && game.config.mode == GameMode.COMPUTER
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
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Opponent / Player 2 Panel (NO shop/rewards/XP bar!)
                PlayerHudCard(
                    name = game.config.opponentName,
                    avatarId = game.config.opponentAvatarId,
                    frameId = game.config.opponentFrameId,
                    captured = topCaptured,
                    capturedColor = topColor.opposite(),
                    materialLead = topAdv,
                    timeSeconds = topTime,
                    showClock = game.config.timeControlSeconds > 0 && game.config.mode != GameMode.PUZZLE,
                    isActiveTurn = isMatchActive && game.boardState.turn == topColor,
                    isThinking = game.isAiThinking && game.boardState.turn == topColor,
                    emoji = game.opponentEmoji,
                    pieceSet = pieceSet
                )

                // Puzzle Objective & Feedback Strip OR Check Status Banner
                StatusBannerRow(game = game, onHintClick = viewModel::requestHint, hintsCount = playerState.hintsCount)

                // Center 8×8 Interactive Chess Board — scales cleanly on compact phones & landscape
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
                        onSquareTap = { sq ->
                            if (playerState.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            viewModel.onSquareTapped(sq)
                        },
                        modifier = Modifier.aspectRatio(1f)
                    )
                }

                // Bottom Self / Player 1 Panel
                PlayerHudCard(
                    name = if (game.config.mode == GameMode.TWO_PLAYER) "প্লেয়ার ১ (${playerState.playerName})" else playerState.playerName,
                    avatarId = playerState.selectedAvatarId,
                    frameId = playerState.selectedFrameId,
                    captured = bottomCaptured,
                    capturedColor = bottomColor.opposite(),
                    materialLead = bottomAdv,
                    timeSeconds = bottomTime,
                    showClock = game.config.timeControlSeconds > 0 && game.config.mode != GameMode.PUZZLE,
                    isActiveTurn = isMatchActive && game.boardState.turn == bottomColor,
                    isThinking = false,
                    emoji = game.playerEmoji,
                    pieceSet = pieceSet
                )

                // Emoji Picker Strip (appears cleanly above bottom action bar)
                AnimatedVisibility(
                    visible = game.showEmojiPicker,
                    enter = fadeIn() + scaleIn(initialScale = 0.92f),
                    exit = fadeOut() + scaleOut(targetScale = 0.92f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xEE182030))
                            .border(1.dp, Color(0x66D9AE57), RoundedCornerShape(16.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 6.dp),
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

                // Bottom In-Game Action & Settings Bar: Settings | Emoji | Undo | Play Again | Resign | Leave
                InGameActionBar(
                    canUndo = game.history.isNotEmpty() && isMatchActive,
                    canResign = isMatchActive,
                    onSettings = { viewModel.setInGameSettingsOpen(true) },
                    onEmoji = viewModel::toggleEmojiPicker,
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

    // In-Game Settings Popup (Sound with diagonal slash, Resume, Board Theme, Move Hints)
    if (game.showSettingsDialog) {
        InGameSettingsDialog(
            playerState = playerState,
            game = game,
            viewModel = viewModel
        )
    }

    // Pawn Promotion Picker
    if (game.pendingPromotion != null) {
        PromotionPickerDialog(
            color = game.boardState.turn,
            pieceSet = pieceSet,
            onSelect = viewModel::onPromotionSelected,
            onDismiss = viewModel::dismissPromotion
        )
    }

    // Resign Confirmation Popup
    if (game.showResignConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.setResignConfirm(false) },
            containerColor = ObsidianSurface,
            title = { Text("হার মেনে নেবেন?", color = IvoryText) },
            text = { Text("আপনি কি নিশ্চিত যে এই ম্যাচটি ছেড়ে হার মেনে নিতে চান?", color = ParchmentMuted) },
            confirmButton = {
                TextButton(onClick = viewModel::confirmResign, modifier = Modifier.testTag("confirm_resign_button")) {
                    Text("হ্যাঁ, হার মানুন", color = CrimsonRuby)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setResignConfirm(false) }) {
                    Text("চালিয়ে যান", color = RoyalGoldBright)
                }
            }
        )
    }

    // Leave Confirmation Popup
    if (game.showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.setLeaveConfirm(false) },
            containerColor = ObsidianSurface,
            title = { Text("ম্যাচ ছেড়ে বের হবেন?", color = IvoryText) },
            text = { Text("চলমান ম্যাচটি বন্ধ করে সরাসরি হোম স্ক্রিনে ফিরে যাবেন?", color = ParchmentMuted) },
            confirmButton = {
                TextButton(onClick = viewModel::leaveToLobby, modifier = Modifier.testTag("confirm_leave_button")) {
                    Text("বের হন", color = CrimsonRuby)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setLeaveConfirm(false) }) {
                    Text("ফিরে আসুন", color = RoyalGoldBright)
                }
            }
        )
    }

    // Play Again Confirmation Popup
    if (game.showPlayAgainConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.setPlayAgainConfirm(false) },
            containerColor = ObsidianSurface,
            title = { Text("নতুন করে খেলবেন?", color = IvoryText) },
            text = { Text("বর্তমান বোর্ড রিসেট করে নতুন রাউন্ড শুরু করবেন?", color = ParchmentMuted) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setPlayAgainConfirm(false)
                    viewModel.restartCurrentMatch()
                }) {
                    Text("হ্যাঁ, শুরু করুন", color = RoyalGoldBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setPlayAgainConfirm(false) }) {
                    Text("বাতিল", color = ParchmentMuted)
                }
            }
        )
    }

    // Match Result Popup (Win/Loss/Draw + Coins + XP + Level Up + Play Again / Home)
    if (!isMatchActive && game.resultOutcome != null) {
        MatchEndResultDialog(
            game = game,
            onPlayAgain = viewModel::restartCurrentMatch,
            onHome = viewModel::leaveToLobby
        )
    }
}

@Composable
private fun PlayerHudCard(
    name: String,
    avatarId: String,
    frameId: String,
    captured: List<PieceType>,
    capturedColor: PieceColor,
    materialLead: Int,
    timeSeconds: Int,
    showClock: Boolean,
    isActiveTurn: Boolean,
    isThinking: Boolean,
    emoji: String?,
    pieceSet: PieceSetItem
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isActiveTurn) Color(0xDD1E273A) else Color(0xBB141A26))
            .border(
                width = if (isActiveTurn) 1.5.dp else 1.dp,
                color = if (isActiveTurn) RoyalGoldBright else ObsidianBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        FramedAvatar(avatarId = avatarId, frameId = frameId, size = 46.dp)
        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isThinking) {
                    Spacer(Modifier.width(6.dp))
                    CircularProgressIndicator(
                        color = RoyalGoldBright,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            // Captured pieces row + material lead
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(20.dp)
            ) {
                val sorted = captured.sortedByDescending { it.value }.take(9)
                sorted.forEach { pt ->
                    ChessPieceIcon(pt, capturedColor, pieceSet, size = 16.dp)
                }
                if (materialLead > 0) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "+$materialLead",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalGoldBright
                    )
                }
            }
        }

        // Floating Emoji Bubble right next to player
        AnimatedVisibility(
            visible = emoji != null,
            enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
            exit = fadeOut() + scaleOut()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xEE2B3447))
                    .border(1.dp, RoyalGold, CircleShape)
            ) {
                Text(emoji ?: "", fontSize = 20.sp)
            }
        }

        // Chess Clock
        if (showClock) {
            val lowTime = timeSeconds <= 30
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (lowTime) Color(0x44D94B57) else Color(0xFF0E131D))
                    .border(
                        1.dp,
                        if (lowTime) CrimsonRuby else if (isActiveTurn) RoyalGold else ObsidianBorder,
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = "ঘড়ি",
                    tint = if (lowTime) CrimsonRuby else RoyalGoldBright,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = formatClock(timeSeconds),
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (lowTime) CrimsonRuby else IvoryText
                )
            }
        }
    }
}

@Composable
private fun StatusBannerRow(
    game: InGameUiState,
    hintsCount: Int,
    onHintClick: () -> Unit
) {
    val puzzle = game.config.puzzle
    val inCheck = game.boardState.status is GameStatus.Check

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val text = when {
            game.puzzleFeedback != null -> game.puzzleFeedback
            puzzle != null -> puzzle.objectiveBn
            inCheck -> "সতর্কতা! রাজা চেকের মধ্যে আছেন!"
            game.isAiThinking -> "${game.config.opponentName} চাল ভাবছে..."
            else -> if (game.boardState.turn == PieceColor.WHITE) "সাদা গুটির চাল" else "কালো গুটির চাল"
        }
        val color = when {
            inCheck -> CrimsonRuby
            game.puzzleFeedback != null -> RoyalGoldBright
            else -> ParchmentMuted
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0x33D9AE57))
                .border(1.dp, Color(0x66D9AE57), RoundedCornerShape(50))
                .clickable(onClick = onHintClick)
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .testTag("in_game_hint_button")
        ) {
            Icon(Icons.Rounded.AutoAwesome, "হিন্ট", tint = RoyalGoldBright, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text("হিন্ট ($hintsCount)", style = MaterialTheme.typography.labelMedium, color = RoyalGoldBright, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ChessBoardCanvas(
    game: InGameUiState,
    boardTheme: BoardThemeItem,
    pieceSet: PieceSetItem,
    flipped: Boolean,
    onSquareTap: (Square) -> Unit,
    modifier: Modifier = Modifier
) {
    val state = game.boardState
    val checkKingSq = (state.status as? GameStatus.Check)?.let {
        ChessEngine.findKing(state.board, it.color)
    } ?: (state.status as? GameStatus.Checkmate)?.let {
        ChessEngine.findKing(state.board, it.winner.opposite())
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(boardTheme.borderColor)
            .border(2.5.dp, Color(0x99D9AE57), RoundedCornerShape(14.dp))
            .padding(5.dp)
            .testTag("chess_board")
    ) {
        val boardPx = maxWidth
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(9.dp))
                .pointerInput(flipped, game.selectedSquare, state.board) {
                    detectTapGestures { offset ->
                        val cell = size.width / 8f
                        val cDisp = (offset.x / cell).toInt().coerceIn(0, 7)
                        val rDisp = (offset.y / cell).toInt().coerceIn(0, 7)
                        val r = if (flipped) 7 - rDisp else rDisp
                        val c = if (flipped) 7 - cDisp else cDisp
                        onSquareTap(Square(r, c))
                    }
                }
        ) {
            val cell = size.width / 8f

            // Draw 8x8 Squares & Highlights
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

                    // Last move highlight
                    val last = state.lastMove
                    if (last != null && (last.from == sq || last.to == sq)) {
                        drawRect(
                            color = boardTheme.highlightLastMove,
                            topLeft = topLeft,
                            size = Size(cell, cell)
                        )
                    }

                    // Selected square highlight
                    if (game.selectedSquare == sq) {
                        drawRect(
                            color = RoyalEmerald.copy(alpha = 0.42f),
                            topLeft = topLeft,
                            size = Size(cell, cell)
                        )
                        drawRect(
                            color = RoyalEmerald,
                            topLeft = topLeft + Offset(2f, 2f),
                            size = Size(cell - 4f, cell - 4f),
                            style = Stroke(width = 4f)
                        )
                    }

                    // King in check crimson alert pulse
                    if (checkKingSq == sq) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xD9E53945), Color(0x55D94B57), Color.Transparent),
                                center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f),
                                radius = cell * 0.65f
                            ),
                            topLeft = topLeft,
                            size = Size(cell, cell)
                        )
                    }

                    // Draw chess piece
                    val piece = state.board[r][c]
                    if (piece != null) {
                        drawChessPiece(
                            type = piece.type,
                            color = piece.color,
                            pieceSet = pieceSet,
                            topLeft = topLeft,
                            cellSize = cell
                        )
                    }

                    // Legal move dots / capture rings
                    if (game.showMoveHints) {
                        val legal = game.legalTargets.firstOrNull { it.to == sq }
                        if (legal != null) {
                            val center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f)
                            if (legal.isCapture || state.pieceAt(sq) != null) {
                                drawCircle(
                                    color = Color(0xCC2D9D78),
                                    radius = cell * 0.42f,
                                    center = center,
                                    style = Stroke(width = cell * 0.085f)
                                )
                            } else {
                                drawCircle(
                                    color = Color(0xAA2D9D78),
                                    radius = cell * 0.16f,
                                    center = center
                                )
                            }
                        }
                    }
                }
            }

            // Hint Move Golden Arrow Overlay
            val hint = game.hintMove
            if (hint != null) {
                val fR = if (flipped) 7 - hint.from.row else hint.from.row
                val fC = if (flipped) 7 - hint.from.col else hint.from.col
                val tR = if (flipped) 7 - hint.to.row else hint.to.row
                val tC = if (flipped) 7 - hint.to.col else hint.to.col
                val start = Offset((fC + 0.5f) * cell, (fR + 0.5f) * cell)
                val end = Offset((tC + 0.5f) * cell, (tR + 0.5f) * cell)

                drawRect(
                    color = RoyalGoldBright,
                    topLeft = Offset(fC * cell, fR * cell),
                    size = Size(cell, cell),
                    style = Stroke(width = 5f)
                )
                drawRect(
                    color = RoyalGoldBright,
                    topLeft = Offset(tC * cell, tR * cell),
                    size = Size(cell, cell),
                    style = Stroke(width = 5f)
                )
                drawLine(
                    color = RoyalGoldBright.copy(alpha = 0.85f),
                    start = start,
                    end = end,
                    strokeWidth = cell * 0.12f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = RoyalGoldBright,
                    radius = cell * 0.13f,
                    center = end
                )
            }
        }

        // Optional lightweight coordinates overlay along edges
        if (game.showCoords && boardPx > 120.dp) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 7.dp, top = 4.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val ranks = if (flipped) (1..8) else (8 downTo 1)
                ranks.forEach { rk ->
                    Text(
                        text = "$rk",
                        fontFamily = JetBrainsMono,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xAA000000)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val files = if (flipped) ('h' downTo 'a') else ('a'..'h')
                files.forEach { f ->
                    Text(
                        text = "$f",
                        fontFamily = JetBrainsMono,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xAA000000)
                    )
                }
            }
        }
    }
}

@Composable
private fun InGameActionBar(
    canUndo: Boolean,
    canResign: Boolean,
    onSettings: () -> Unit,
    onEmoji: () -> Unit,
    onUndo: () -> Unit,
    onPlayAgain: () -> Unit,
    onResign: () -> Unit,
    onLeave: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xEE141B29))
            .border(1.dp, Color(0x55D9AE57), RoundedCornerShape(18.dp))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        GameActionIcon(Icons.Rounded.Settings, "সেটিংস", RoyalGoldBright, true, onSettings, "game_settings_button", Modifier.weight(1f))
        GameActionIcon(Icons.Rounded.Mood, "ইমোজি", RoyalGold, true, onEmoji, "game_emoji_button", Modifier.weight(1f))
        GameActionIcon(Icons.AutoMirrored.Rounded.Undo, "আনডু", RoyalEmerald, canUndo, onUndo, "game_undo_button", Modifier.weight(1f))
        GameActionIcon(Icons.Rounded.Refresh, "আবার", IvoryText, true, onPlayAgain, "game_play_again_button", Modifier.weight(1f))
        GameActionIcon(Icons.Rounded.Flag, "হার", CrimsonRuby, canResign, onResign, "game_resign_button", Modifier.weight(1f))
        GameActionIcon(Icons.AutoMirrored.Rounded.ExitToApp, "বের", ParchmentMuted, true, onLeave, "game_leave_button", Modifier.weight(1f))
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
            .clip(RoundedCornerShape(12.dp))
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
            color = if (enabled) IvoryText else ParchmentMuted.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun InGameSettingsDialog(
    playerState: PlayerState,
    game: InGameUiState,
    viewModel: RoyalChessViewModel
) {
    Dialog(
        onDismissRequest = { viewModel.setInGameSettingsOpen(false) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .border(1.2.dp, Color(0x66D9AE57), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("খেলার সেটিংস (পজ)", style = MaterialTheme.typography.headlineSmall, color = RoyalGoldBright)

                // Sound Toggle with explicit diagonal slash logo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated)
                        .clickable(onClick = viewModel::toggleSound)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("in_game_sound_toggle")
                ) {
                    SoundToggleLogo(soundEnabled = playerState.soundEnabled, size = 32.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("সাউন্ড", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text(
                            text = if (playerState.soundEnabled) "চালু — বন্ধ করতে ট্যাপ করুন" else "বন্ধ — চালু করতে ট্যাপ করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentMuted
                        )
                    }
                }

                // Quick toggles
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("বৈধ চালের হাইলাইট", style = MaterialTheme.typography.titleSmall, color = IvoryText, modifier = Modifier.weight(1f))
                    Switch(
                        checked = game.showMoveHints,
                        onCheckedChange = { viewModel.toggleInGameMoveHints() },
                        colors = SwitchDefaults.colors(checkedTrackColor = RoyalGold)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("কো-অর্ডিনেট (a-h, 1-8)", style = MaterialTheme.typography.titleSmall, color = IvoryText, modifier = Modifier.weight(1f))
                    Switch(
                        checked = game.showCoords,
                        onCheckedChange = { viewModel.toggleInGameCoords() },
                        colors = SwitchDefaults.colors(checkedTrackColor = RoyalGold)
                    )
                }

                // Board theme quick switch (owned themes only)
                Text("বোর্ড থিম বদলান", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameCatalog.boards.filter { it.id in playerState.ownedBoards }.forEach { bd ->
                        val active = playerState.selectedBoardId == bd.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .border(if (active) 2.dp else 1.dp, if (active) RoyalGoldBright else ObsidianBorder, RoundedCornerShape(12.dp))
                                .clickable { viewModel.equipBoard(bd.id) }
                                .padding(6.dp)
                        ) {
                            BoardSwatchPreview(bd.lightSquare, bd.darkSquare, bd.borderColor)
                            Text(bd.nameBn, style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, color = if (active) RoyalGoldBright else ParchmentMuted)
                        }
                    }
                }

                // Resume Button (returns to exact same board state & unpauses clocks!)
                GoldPrimaryButton(
                    text = "Resume — খেলায় ফিরে যান",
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
            color = ObsidianSurface,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.border(1.5.dp, RoyalGold, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("সৈন্য প্রমোশন বেছে নিন", style = MaterialTheme.typography.titleLarge, color = RoyalGoldBright)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChessEngine.PROMOTION_TYPES.forEach { pt ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianSurfaceElevated)
                                .border(1.dp, Color(0x66D9AE57), RoundedCornerShape(14.dp))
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
        is GameStatus.PuzzleSolved -> Triple("পাজল সম্পন্ন!", "দারুণ কৌশল! বোনাস কয়েন অর্জিত হয়েছে।", RoyalEmerald)
        is GameStatus.Checkmate -> {
            if (status.winner == playerColor || game.config.mode == GameMode.TWO_PLAYER) {
                val winnerText = if (status.winner == PieceColor.WHITE) "সাদা পক্ষ জয়ী!" else "কালো পক্ষ জয়ী!"
                Triple("অভিনন্দন! জয়!", "চেকমেট — $winnerText", RoyalGoldBright)
            } else {
                Triple("পরাজয়", "চেকমেট — পরের ম্যাচে আবার চেষ্টা করুন!", CrimsonRuby)
            }
        }
        is GameStatus.Timeout -> {
            if (status.winner == playerColor) Triple("সময় শেষ — জয়!", "প্রতিপক্ষের সময় শেষ হয়ে গেছে।", RoyalGoldBright)
            else Triple("সময় শেষ — হার", "আপনার ঘড়ির সময় শেষ হয়ে গেছে।", CrimsonRuby)
        }
        is GameStatus.Resigned -> {
            if (status.winner == playerColor) Triple("জয়!", "প্রতিপক্ষ হার মেনে নিয়েছেন।", RoyalGoldBright)
            else Triple("হার মেনেছেন", "পরের বার আরও শক্তিশালী হয়ে ফিরুন!", CrimsonRuby)
        }
        else -> Triple("ম্যাচ ড্র", "সমান সমান লড়াই হয়েছে!", ParchmentMuted)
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
            color = ObsidianSurface,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .scale(scaleAnim)
                .border(1.5.dp, accent, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f))
                        .border(2.dp, accent, CircleShape)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, "ফলাফল", tint = accent, modifier = Modifier.size(38.dp))
                }

                Text(title, style = MaterialTheme.typography.headlineLarge, color = accent, textAlign = TextAlign.Center)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted, textAlign = TextAlign.Center)

                // Rewards row: Coins + XP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianSurfaceElevated)
                            .padding(vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MonetizationOn, null, tint = RoyalGoldBright, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+${outcome.coinsEarned}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = RoyalGoldBright, fontSize = 18.sp)
                        }
                        Text("কয়েন অর্জিত", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianSurfaceElevated)
                            .padding(vertical = 10.dp)
                    ) {
                        Text("+${outcome.xpEarned} XP", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = RoyalEmerald, fontSize = 18.sp)
                        Text("অভিজ্ঞতা", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                    }
                }

                // Level Up celebration banner
                if (outcome.leveledUp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(RoyalEmerald, RoyalGold)))
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🎉 লেভেল আপ! LV.${outcome.oldLevel} → LV.${outcome.newLevel}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF141106)
                        )
                    }
                }

                GoldPrimaryButton(
                    text = "আবার খেলুন (Play Again)",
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
                    Text("হোম স্ক্রিনে ফিরে যান", color = IvoryText)
                }
            }
        }
    }
}
