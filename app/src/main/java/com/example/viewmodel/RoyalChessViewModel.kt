package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffects
import com.example.chess.BoardState
import com.example.chess.ChessAi
import com.example.chess.ChessDifficulty
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.GameMode
import com.example.chess.GameStatus
import com.example.chess.HintResult
import com.example.chess.MoveQuality
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.PuzzleBank
import com.example.chess.PuzzleDefinition
import com.example.chess.Square
import com.example.data.AvatarItem
import com.example.data.BoardThemeItem
import com.example.data.DailyRewardDay
import com.example.data.FrameItem
import com.example.data.FriendEntity
import com.example.data.GameCatalog
import com.example.data.MatchRewardOutcome
import com.example.data.MissionItem
import com.example.data.PieceSetItem
import com.example.data.PlayerRepository
import com.example.data.PlayerState
import com.example.data.RoyalChessDatabase
import com.example.online.GoogleAuthHelper
import com.example.online.OnlineHubState
import com.example.online.OnlineMatch
import com.example.online.OnlineMatchRepository
import com.example.online.OnlineUserInfo
import com.example.update.AppUpdateChecker
import com.example.update.AppUpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

enum class LobbyTab { HOME, SHOP, FRIENDS }

sealed class AppScreen {
    data object AppLaunchLoading : AppScreen()
    data object ArenaHome : AppScreen()
    data object Lobby : AppScreen()
    data class MatchLoading(val config: MatchConfig) : AppScreen()
    data class InGame(val config: MatchConfig) : AppScreen()
    data object LudoHub : AppScreen()
    data object LudoLoading : AppScreen()
    data object LudoGame : AppScreen()
}

data class MatchConfig(
    val mode: GameMode,
    val difficulty: ChessDifficulty = ChessDifficulty.MEDIUM,
    val playerColor: PieceColor = PieceColor.WHITE,
    val timeControlSeconds: Int = 600,
    val opponentName: String = "Royal Bot",
    val opponentAvatarId: String = "av_rook",
    val opponentFrameId: String = "fr_royal_gold",
    val puzzle: PuzzleDefinition? = null,
    val onlineMatchId: String? = null,
    val onlineOpponentUid: String? = null
)

sealed class LobbyDialog {
    data object None : LobbyDialog()
    data object Profile : LobbyDialog()
    data object Settings : LobbyDialog()
    data object FreeReward : LobbyDialog()
    data object Missions : LobbyDialog()
    data object Inventory : LobbyDialog()
    data object ComputerSetup : LobbyDialog()
    data object PuzzlePicker : LobbyDialog()
    data object OnlineStatus : LobbyDialog()
}

data class InGameUiState(
    val config: MatchConfig,
    val boardState: BoardState,
    val history: List<BoardState> = emptyList(),
    val selectedSquare: Square? = null,
    val legalTargets: List<ChessMove> = emptyList(),
    val hintMove: ChessMove? = null,
    val hintInfo: HintResult? = null,
    val isHintThinking: Boolean = false,
    val lastMoveWasDrag: Boolean = false,
    val lastMoveBadge: Pair<Square, MoveQuality>? = null,
    val pendingPromotion: Pair<Square, Square>? = null,
    val whiteTimeSeconds: Int = 600,
    val blackTimeSeconds: Int = 600,
    val isAiThinking: Boolean = false,
    val isPaused: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val showEmojiPicker: Boolean = false,
    val showResignConfirm: Boolean = false,
    val showLeaveConfirm: Boolean = false,
    val showPlayAgainConfirm: Boolean = false,
    val playerEmoji: String? = null,
    val opponentEmoji: String? = null,
    val puzzleStepIndex: Int = 0,
    val puzzleFeedback: String? = null,
    val showMoveHints: Boolean = true,
    val showCoords: Boolean = true,
    val resultOutcome: MatchRewardOutcome? = null,
    val resultRecorded: Boolean = false
)

class RoyalChessViewModel(application: Application) : AndroidViewModel(application) {

    private val db = RoyalChessDatabase.getInstance(application)
    private val repository = PlayerRepository(db)
    val sound = SoundEffects()

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.AppLaunchLoading)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _lobbyTab = MutableStateFlow(LobbyTab.HOME)
    val lobbyTab: StateFlow<LobbyTab> = _lobbyTab.asStateFlow()

    private val _lobbyDialog = MutableStateFlow<LobbyDialog>(LobbyDialog.None)
    val lobbyDialog: StateFlow<LobbyDialog> = _lobbyDialog.asStateFlow()

    private val _loadingPercent = MutableStateFlow(1)
    val loadingPercent: StateFlow<Int> = _loadingPercent.asStateFlow()

    private val _loadingSubtitle = MutableStateFlow("Preparing Royal Board...")
    val loadingSubtitle: StateFlow<String> = _loadingSubtitle.asStateFlow()

    private val _inGameState = MutableStateFlow<InGameUiState?>(null)
    val inGameState: StateFlow<InGameUiState?> = _inGameState.asStateFlow()

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    private val _availableUpdate = MutableStateFlow<AppUpdateInfo?>(null)
    val availableUpdate: StateFlow<AppUpdateInfo?> = _availableUpdate.asStateFlow()

    private val onlineRepository = OnlineMatchRepository(application)
    private val _onlineHubState = MutableStateFlow(OnlineHubState())
    val onlineHubState: StateFlow<OnlineHubState> = _onlineHubState.asStateFlow()

    private var clockJob: Job? = null
    private var aiJob: Job? = null
    private var loadingJob: Job? = null
    private var playerEmojiJob: Job? = null
    private var opponentEmojiJob: Job? = null
    private var openRoomsJob: Job? = null
    private var onlineMatchJob: Job? = null
    private var lastSyncedMoveCount: Int = 0
    private var activeOnlineMatch: OnlineMatch? = null

    init {
        sound.warmUp()
        viewModelScope.launch {
            repository.ensureInitialized()
            repository.playerStateFlow.collect { state ->
                _playerState.value = state
                sound.enabled = state.soundEnabled
            }
        }
        checkForUpdate()
        startAppLaunchLoading()
    }

    fun checkForUpdate() {
        viewModelScope.launch {
            val latest = AppUpdateChecker.checkForUpdate()
            if (latest != null) {
                _availableUpdate.value = latest
            }
        }
    }

    fun dismissUpdateDialog() {
        _availableUpdate.value = null
    }

    private fun startAppLaunchLoading() {
        loadingJob?.cancel()
        _screen.value = AppScreen.AppLaunchLoading
        _loadingPercent.value = 1
        loadingJob = viewModelScope.launch {
            for (p in 1..100) {
                _loadingPercent.value = p
                _loadingSubtitle.value = when {
                    p < 30 -> "Loading Royal Ludo & Royal Chess..."
                    p < 65 -> "Verifying Security Shield & HTTPS..."
                    p < 92 -> "Syncing your profile and coins..."
                    else -> "Ready! Welcome to Royal Arena"
                }
                delay(if (p in 40..75) 14L else 18L)
            }
            delay(180L)
            if (_screen.value == AppScreen.AppLaunchLoading) {
                _screen.value = AppScreen.ArenaHome
            }
        }
    }

    fun selectLobbyTab(tab: LobbyTab) {
        _lobbyTab.value = tab
    }

    fun openDialog(dialog: LobbyDialog) {
        _lobbyDialog.value = dialog
    }

    fun closeDialog() {
        _lobbyDialog.value = LobbyDialog.None
    }

    fun openArenaHome() {
        _lobbyDialog.value = LobbyDialog.None
        _screen.value = AppScreen.ArenaHome
    }

    fun showMessage(message: String) {
        _toast.tryEmit(message)
    }

    fun openChessLobby() {
        _lobbyDialog.value = LobbyDialog.None
        _screen.value = AppScreen.Lobby
    }

    fun openLudoHub() {
        _lobbyDialog.value = LobbyDialog.None
        _screen.value = AppScreen.LudoHub
    }

    fun openLudoLoading() {
        _screen.value = AppScreen.LudoLoading
    }

    fun openLudoGame() {
        _screen.value = AppScreen.LudoGame
    }

    fun backToLobbyFromLudo() {
        _screen.value = AppScreen.ArenaHome
    }

    // ---- Match Launching with 1% - 100% Loading Screen ----

    fun startComputerMatch(difficulty: ChessDifficulty, playerColor: PieceColor, timeSeconds: Int) {
        closeDialog()
        val config = MatchConfig(
            mode = GameMode.COMPUTER,
            difficulty = difficulty,
            playerColor = playerColor,
            timeControlSeconds = timeSeconds,
            opponentName = difficulty.botName,
            opponentAvatarId = when (difficulty) {
                ChessDifficulty.EASY -> "av_knight"
                ChessDifficulty.MEDIUM -> "av_rook"
                ChessDifficulty.HARD -> "av_crown"
            },
            opponentFrameId = when (difficulty) {
                ChessDifficulty.EASY -> "fr_jade"
                ChessDifficulty.MEDIUM -> "fr_silver"
                ChessDifficulty.HARD -> "fr_crown"
            }
        )
        launchMatchWithLoading(config)
    }

    fun startTwoPlayerMatch(timeSeconds: Int = 600) {
        closeDialog()
        val config = MatchConfig(
            mode = GameMode.TWO_PLAYER,
            playerColor = PieceColor.WHITE,
            timeControlSeconds = timeSeconds,
            opponentName = "Player 2",
            opponentAvatarId = "av_queen",
            opponentFrameId = "fr_amethyst"
        )
        launchMatchWithLoading(config)
    }

    fun startFriendLocalChallenge(friend: FriendEntity) {
        closeDialog()
        val config = MatchConfig(
            mode = GameMode.FRIEND_LOCAL,
            playerColor = PieceColor.WHITE,
            timeControlSeconds = 600,
            opponentName = friend.displayName,
            opponentAvatarId = friend.avatarId,
            opponentFrameId = friend.frameId
        )
        launchMatchWithLoading(config)
    }

    fun startPuzzle(puzzle: PuzzleDefinition) {
        closeDialog()
        val config = MatchConfig(
            mode = GameMode.PUZZLE,
            playerColor = PieceColor.WHITE,
            timeControlSeconds = 0,
            opponentName = "Puzzle Challenge",
            opponentAvatarId = "av_bishop",
            opponentFrameId = "fr_royal_gold",
            puzzle = puzzle
        )
        launchMatchWithLoading(config)
    }

    fun restartCurrentMatch() {
        val current = _inGameState.value ?: return
        if (current.config.mode == GameMode.ONLINE) {
            leaveToLobby()
            openDialog(LobbyDialog.OnlineStatus)
            return
        }
        launchMatchWithLoading(current.config)
    }

    // ---- Real-Time Online Multiplayer (Firebase Auth + Firestore) ----

    fun onOnlineHubOpened(context: Context) {
        val existing = GoogleAuthHelper.currentUser()
        if (existing != null) {
            attachSignedInUser(existing)
            return
        }
        viewModelScope.launch {
            _onlineHubState.update { it.copy(isBusy = true, errorMessage = null) }
            val result = GoogleAuthHelper.attemptAutoSignIn(context)
            val user = result.getOrNull()
            if (user != null) {
                attachSignedInUser(user)
            } else {
                _onlineHubState.update { it.copy(isBusy = false, user = null) }
            }
        }
    }

    fun signInOnlineWithGoogle(context: Context) {
        viewModelScope.launch {
            _onlineHubState.update { it.copy(isBusy = true, errorMessage = null) }
            GoogleAuthHelper.signInWithGoogle(context)
                .onSuccess { user ->
                    attachSignedInUser(user)
                    emitToast("Signed in as ${user.displayName ?: "Player"}!")
                }
                .onFailure { err ->
                    _onlineHubState.update { it.copy(isBusy = false, errorMessage = err.message) }
                }
        }
    }

    fun signOutOnline(context: Context) {
        viewModelScope.launch {
            val waitingId = _onlineHubState.value.waitingRoom?.id
            if (waitingId != null) {
                onlineRepository.cancelWaitingRoom(waitingId)
            }
            openRoomsJob?.cancel()
            onlineMatchJob?.cancel()
            activeOnlineMatch = null
            GoogleAuthHelper.signOut(context)
            _onlineHubState.value = OnlineHubState()
            emitToast("Signed out of Online Arena.")
        }
    }

    fun closeOnlineHub() {
        openRoomsJob?.cancel()
        if (activeOnlineMatch?.isWaiting == true) {
            cancelWaitingRoom()
        }
        _onlineHubState.update { it.copy(errorMessage = null) }
        closeDialog()
    }

    private fun attachSignedInUser(user: com.google.firebase.auth.FirebaseUser) {
        val info = OnlineUserInfo(
            uid = user.uid,
            displayName = user.displayName?.takeIf { it.isNotBlank() } ?: _playerState.value.playerName,
            email = user.email.orEmpty()
        )
        _onlineHubState.update { it.copy(user = info, isBusy = false, errorMessage = null) }
        startOpenRoomsListener()
    }

    private fun startOpenRoomsListener() {
        openRoomsJob?.cancel()
        openRoomsJob = viewModelScope.launch {
            onlineRepository.observeOpenRooms().collect { rooms ->
                _onlineHubState.update { it.copy(openRooms = rooms) }
            }
        }
    }

    fun createOnlineRoom(timeSeconds: Int) {
        val user = _onlineHubState.value.user ?: return
        val prefs = _playerState.value
        val displayName = prefs.playerName.ifBlank { user.displayName }
        viewModelScope.launch {
            _onlineHubState.update { it.copy(isBusy = true, errorMessage = null) }
            onlineRepository.createRoom(displayName, prefs.selectedAvatarId, timeSeconds)
                .onSuccess { room ->
                    activeOnlineMatch = room
                    _onlineHubState.update { it.copy(isBusy = false, waitingRoom = room) }
                    watchRoomForMatchStart(room.id, user.uid)
                }
                .onFailure { err ->
                    _onlineHubState.update { it.copy(isBusy = false, errorMessage = err.message) }
                }
        }
    }

    fun joinOnlineRoom(roomCode: String) {
        val user = _onlineHubState.value.user ?: return
        val prefs = _playerState.value
        val displayName = prefs.playerName.ifBlank { user.displayName }
        viewModelScope.launch {
            _onlineHubState.update { it.copy(isBusy = true, errorMessage = null) }
            onlineRepository.joinRoomByCode(roomCode, displayName, prefs.selectedAvatarId)
                .onSuccess { match ->
                    _onlineHubState.update { it.copy(isBusy = false, waitingRoom = null) }
                    startOnlineMatch(match, user.uid)
                }
                .onFailure { err ->
                    _onlineHubState.update { it.copy(isBusy = false, errorMessage = err.message) }
                }
        }
    }

    fun cancelWaitingRoom() {
        val room = _onlineHubState.value.waitingRoom ?: return
        onlineMatchJob?.cancel()
        activeOnlineMatch = null
        _onlineHubState.update { it.copy(waitingRoom = null, isBusy = true) }
        viewModelScope.launch {
            onlineRepository.cancelWaitingRoom(room.id)
            _onlineHubState.update { it.copy(isBusy = false) }
        }
    }

    private fun watchRoomForMatchStart(matchId: String, myUid: String) {
        onlineMatchJob?.cancel()
        onlineMatchJob = viewModelScope.launch {
            onlineRepository.observeMatch(matchId).collect { match ->
                if (match == null) {
                    _onlineHubState.update { it.copy(waitingRoom = null) }
                    return@collect
                }
                activeOnlineMatch = match
                if (match.isActive && match.guestUid.isNotBlank()) {
                    _onlineHubState.update { it.copy(waitingRoom = null) }
                    startOnlineMatch(match, myUid)
                }
            }
        }
    }

    private fun startOnlineMatch(match: OnlineMatch, myUid: String) {
        openRoomsJob?.cancel()
        closeDialog()
        activeOnlineMatch = match
        lastSyncedMoveCount = match.moveCount
        val myColor = match.playerColorFor(myUid)
        val opponentUid = if (myUid == match.hostUid) match.guestUid else match.hostUid
        val config = MatchConfig(
            mode = GameMode.ONLINE,
            playerColor = myColor,
            timeControlSeconds = match.timeControlSeconds,
            opponentName = match.opponentNameFor(myUid),
            opponentAvatarId = match.opponentAvatarFor(myUid),
            opponentFrameId = "fr_royal_gold",
            onlineMatchId = match.id,
            onlineOpponentUid = opponentUid
        )
        launchMatchWithLoading(config)
        observeActiveOnlineMatch(match.id, myUid)
    }

    private fun observeActiveOnlineMatch(matchId: String, myUid: String) {
        onlineMatchJob?.cancel()
        onlineMatchJob = viewModelScope.launch {
            onlineRepository.observeMatch(matchId).collect { match ->
                if (match == null) return@collect
                activeOnlineMatch = match
                val game = _inGameState.value ?: return@collect
                if (game.config.onlineMatchId != matchId) return@collect

                if (match.status == OnlineMatch.STATUS_RESIGNED) {
                    val winnerColor = if (match.winnerUid == myUid) game.config.playerColor else game.config.playerColor.opposite()
                    val status = GameStatus.Resigned(winnerColor)
                    _inGameState.update { it?.copy(boardState = it.boardState.copy(status = status)) }
                    finalizeGameOutcome(status)
                    return@collect
                }

                if (match.moveCount > lastSyncedMoveCount) {
                    lastSyncedMoveCount = match.moveCount
                    val nextBoard = applyOnlineUciOrFen(game.boardState, match)
                    if (nextBoard.lastMove != null) {
                        playMoveSound(nextBoard.lastMove, nextBoard.status)
                    } else {
                        sound.playMove()
                    }
                    _inGameState.update {
                        it?.copy(
                            boardState = nextBoard,
                            history = it.history + game.boardState,
                            selectedSquare = null,
                            legalTargets = emptyList(),
                            hintMove = null,
                            hintInfo = null,
                            isHintThinking = false,
                            lastMoveWasDrag = false
                        )
                    }
                    if (!isBoardActive(nextBoard.status)) {
                        finalizeGameOutcome(nextBoard.status)
                    }
                }
            }
        }
    }

    private fun applyOnlineUciOrFen(current: BoardState, match: OnlineMatch): BoardState {
        val uci = match.lastMoveUci
        if (uci.length >= 4) {
            val from = runCatching { Square.fromAlgebraic(uci.substring(0, 2)) }.getOrNull()
            val to = runCatching { Square.fromAlgebraic(uci.substring(2, 4)) }.getOrNull()
            val promo = uci.getOrNull(4)?.lowercaseChar()
            if (from != null && to != null) {
                val move = ChessEngine.legalMovesFrom(current, from).firstOrNull { candidate ->
                    candidate.to == to && (promo == null || candidate.promotion?.symbol == promo)
                }
                if (move != null) {
                    return ChessEngine.applyMove(current, move)
                }
            }
        }
        return ChessEngine.fromFen(match.fen)
    }

    fun notifyMessage(msg: String) {
        emitToast(msg)
    }

    private fun launchMatchWithLoading(config: MatchConfig) {
        clockJob?.cancel()
        aiJob?.cancel()
        loadingJob?.cancel()
        _screen.value = AppScreen.MatchLoading(config)
        _loadingPercent.value = 1
        loadingJob = viewModelScope.launch {
            for (p in 1..100) {
                _loadingPercent.value = p
                _loadingSubtitle.value = when {
                    p < 35 -> "Preparing ${config.mode.bnTitle} match..."
                    p < 70 -> "Setting up board and clocks..."
                    else -> "Starting match!"
                }
                delay(12L)
            }
            delay(140L)
            enterGame(config)
        }
    }

    private fun enterGame(config: MatchConfig) {
        val initialBoard = if (config.mode == GameMode.PUZZLE && config.puzzle != null) {
            ChessEngine.fromFen(config.puzzle.fen)
        } else {
            ChessEngine.initialState()
        }
        val prefs = _playerState.value
        _inGameState.value = InGameUiState(
            config = config,
            boardState = initialBoard,
            whiteTimeSeconds = config.timeControlSeconds,
            blackTimeSeconds = config.timeControlSeconds,
            showMoveHints = prefs.showHintsDefault,
            showCoords = prefs.showCoordsDefault
        )
        _screen.value = AppScreen.InGame(config)
        if (config.timeControlSeconds > 0 && config.mode != GameMode.PUZZLE) {
            startClockTicker()
        }
        if (config.mode == GameMode.COMPUTER && config.playerColor == PieceColor.BLACK) {
            triggerAiMove()
        }
    }

    fun leaveToLobby() {
        clockJob?.cancel()
        aiJob?.cancel()
        val current = _inGameState.value
        val onlineId = current?.config?.onlineMatchId
        val oppUid = current?.config?.onlineOpponentUid
        if (current?.config?.mode == GameMode.ONLINE &&
            onlineId != null && !oppUid.isNullOrBlank() &&
            isBoardActive(current.boardState.status)
        ) {
            viewModelScope.launch {
                onlineRepository.resignMatch(onlineId, oppUid)
            }
        }
        onlineMatchJob?.cancel()
        activeOnlineMatch = null
        _inGameState.value = null
        _screen.value = AppScreen.Lobby
    }

    // ---- Board Interaction ----

    fun onSquareTapped(square: Square) {
        val game = _inGameState.value ?: return
        if (game.isPaused || game.isAiThinking || game.pendingPromotion != null) return
        if (!isBoardActive(game.boardState.status)) return

        // In Computer, Online, or Puzzle mode, only allow moves on player's side
        if ((game.config.mode == GameMode.COMPUTER || game.config.mode == GameMode.ONLINE) &&
            game.boardState.turn != game.config.playerColor
        ) return
        if (game.config.mode == GameMode.PUZZLE && game.boardState.turn != PieceColor.WHITE) return

        val selected = game.selectedSquare
        val matchingMove = game.legalTargets.firstOrNull { it.to == square }

        if (selected != null && matchingMove != null) {
            if (ChessEngine.isPromotionMove(game.boardState, selected, square)) {
                _inGameState.update { it?.copy(pendingPromotion = selected to square) }
            } else {
                executePlayerMove(matchingMove)
            }
            return
        }

        val tappedPiece = game.boardState.pieceAt(square)
        if (tappedPiece != null && tappedPiece.color == game.boardState.turn) {
            val moves = ChessEngine.legalMovesFrom(game.boardState, square)
            sound.playSelect()
            _inGameState.update {
                it?.copy(
                    selectedSquare = square,
                    legalTargets = moves,
                    puzzleFeedback = null
                )
            }
        } else {
            _inGameState.update {
                it?.copy(selectedSquare = null, legalTargets = emptyList())
            }
        }
    }

    /**
     * Selects a piece immediately on pointer down (for drag-and-drop), returning legal moves.
     */
    fun beginDragPiece(square: Square): List<ChessMove> {
        val game = _inGameState.value ?: return emptyList()
        if (game.isPaused || game.isAiThinking || game.pendingPromotion != null) return emptyList()
        if (!isBoardActive(game.boardState.status)) return emptyList()
        if ((game.config.mode == GameMode.COMPUTER || game.config.mode == GameMode.ONLINE) &&
            game.boardState.turn != game.config.playerColor
        ) return emptyList()
        if (game.config.mode == GameMode.PUZZLE && game.boardState.turn != PieceColor.WHITE) return emptyList()

        val piece = game.boardState.pieceAt(square) ?: return emptyList()
        if (piece.color != game.boardState.turn) return emptyList()

        val moves = ChessEngine.legalMovesFrom(game.boardState, square)
        if (game.selectedSquare != square) {
            sound.playSelect()
        }
        _inGameState.update {
            it?.copy(
                selectedSquare = square,
                legalTargets = moves,
                puzzleFeedback = null
            )
        }
        return moves
    }

    /**
     * Attempts to commit a dragged move from [from] to [to].
     * Returns true if the move was executed (or opened promotion picker).
     */
    fun tryDragMove(from: Square, to: Square): Boolean {
        val game = _inGameState.value ?: return false
        if (from == to) return false
        if (game.isPaused || game.isAiThinking || game.pendingPromotion != null) return false
        if (!isBoardActive(game.boardState.status)) return false
        if ((game.config.mode == GameMode.COMPUTER || game.config.mode == GameMode.ONLINE) &&
            game.boardState.turn != game.config.playerColor
        ) return false
        if (game.config.mode == GameMode.PUZZLE && game.boardState.turn != PieceColor.WHITE) return false

        val moves = ChessEngine.legalMovesFrom(game.boardState, from)
        val match = moves.firstOrNull { it.to == to } ?: return false
        if (ChessEngine.isPromotionMove(game.boardState, from, to)) {
            _inGameState.update { it?.copy(pendingPromotion = from to to) }
        } else {
            executePlayerMove(match, wasDrag = true)
        }
        return true
    }

    fun onPromotionSelected(type: PieceType) {
        val game = _inGameState.value ?: return
        val (from, to) = game.pendingPromotion ?: return
        val move = ChessEngine.legalMovesFrom(game.boardState, from)
            .firstOrNull { it.to == to && it.promotion == type } ?: return
        _inGameState.update { it?.copy(pendingPromotion = null) }
        executePlayerMove(move)
    }

    fun dismissPromotion() {
        _inGameState.update { it?.copy(pendingPromotion = null) }
    }

    private fun executePlayerMove(move: ChessMove, wasDrag: Boolean = false) {
        val game = _inGameState.value ?: return

        if (game.config.mode == GameMode.PUZZLE && game.config.puzzle != null) {
            handlePuzzleMove(game, move, game.config.puzzle, wasDrag)
            return
        }

        val beforeBoard = game.boardState
        val nextBoard = ChessEngine.applyMove(beforeBoard, move)
        playMoveSound(move, nextBoard.status)

        val immediateBadge: Pair<Square, MoveQuality>? =
            if (nextBoard.status is GameStatus.Checkmate) move.to to MoveQuality.BRILLIANT else null

        _inGameState.update {
            it?.copy(
                boardState = nextBoard,
                history = it.history + beforeBoard,
                selectedSquare = null,
                legalTargets = emptyList(),
                hintMove = null,
                hintInfo = null,
                isHintThinking = false,
                lastMoveWasDrag = wasDrag,
                lastMoveBadge = immediateBadge
            )
        }
        if (nextBoard.status !is GameStatus.Checkmate) {
            scheduleMoveClassification(beforeBoard, move, nextBoard)
        }

        if (game.config.mode == GameMode.ONLINE && game.config.onlineMatchId != null) {
            val matchId = game.config.onlineMatchId
            val nextMoveCount = lastSyncedMoveCount + 1
            val prevBoard = game.boardState
            val prevCount = lastSyncedMoveCount
            val myUid = GoogleAuthHelper.currentUser()?.uid.orEmpty()
            val statusStr = when (nextBoard.status) {
                is GameStatus.Checkmate -> OnlineMatch.STATUS_CHECKMATE
                is GameStatus.Stalemate -> OnlineMatch.STATUS_STALEMATE
                is GameStatus.DrawInsufficientMaterial,
                is GameStatus.DrawFiftyMove,
                is GameStatus.DrawRepetition -> OnlineMatch.STATUS_DRAW
                else -> OnlineMatch.STATUS_ACTIVE
            }
            val winnerUid = if (nextBoard.status is GameStatus.Checkmate) myUid else ""
            lastSyncedMoveCount = nextMoveCount
            viewModelScope.launch {
                val res = onlineRepository.submitMove(
                    matchId = matchId,
                    newFen = ChessEngine.toFen(nextBoard),
                    nextTurn = nextBoard.turn.name,
                    status = statusStr,
                    winnerUid = winnerUid,
                    lastMoveUci = move.uci(),
                    newMoveCount = nextMoveCount
                )
                if (res.isFailure) {
                    lastSyncedMoveCount = prevCount
                    _inGameState.update { it?.copy(boardState = prevBoard) }
                    emitToast(res.exceptionOrNull()?.message ?: "Move could not sync. Check connection.")
                }
            }
        }

        if (!isBoardActive(nextBoard.status)) {
            finalizeGameOutcome(nextBoard.status)
        } else if (game.config.mode == GameMode.COMPUTER && nextBoard.turn != game.config.playerColor) {
            triggerAiMove()
        }
    }

    private fun handlePuzzleMove(game: InGameUiState, move: ChessMove, puzzle: PuzzleDefinition, wasDrag: Boolean = false) {
        val expected = puzzle.solutionMoves.getOrNull(game.puzzleStepIndex)
        if (expected == null || move.uci().lowercase() != expected.lowercase()) {
            sound.playCheck()
            _inGameState.update {
                it?.copy(
                    selectedSquare = null,
                    legalTargets = emptyList(),
                    puzzleFeedback = "Not the best move — try again or use a Hint!"
                )
            }
            return
        }

        val nextBoard = ChessEngine.applyMove(game.boardState, move)
        val nextStep = game.puzzleStepIndex + 1
        playMoveSound(move, nextBoard.status)

        _inGameState.update {
            it?.copy(
                boardState = nextBoard,
                history = it.history + game.boardState,
                selectedSquare = null,
                legalTargets = emptyList(),
                hintMove = null,
                hintInfo = null,
                isHintThinking = false,
                lastMoveWasDrag = wasDrag,
                lastMoveBadge = move.to to MoveQuality.BEST,
                puzzleStepIndex = nextStep,
                puzzleFeedback = "Great move!"
            )
        }

        if (nextStep >= puzzle.solutionMoves.size || nextBoard.status is GameStatus.Checkmate) {
            val solvedBoard = nextBoard.copy(status = GameStatus.PuzzleSolved(puzzle.coinReward, puzzle.xpReward))
            _inGameState.update { it?.copy(boardState = solvedBoard) }
            sound.playVictory()
            viewModelScope.launch {
                val outcome = repository.recordPuzzleSolved(puzzle.id, puzzle.coinReward, puzzle.xpReward)
                sound.playCoin()
                _inGameState.update { it?.copy(resultOutcome = outcome, resultRecorded = true) }
            }
            return
        }

        // Apply forced opponent reply in multi-move puzzles
        val replyUci = puzzle.solutionMoves[nextStep]
        viewModelScope.launch {
            delay(480L)
            val current = _inGameState.value ?: return@launch
            val from = Square.fromAlgebraic(replyUci.substring(0, 2))
            val to = Square.fromAlgebraic(replyUci.substring(2, 4))
            val replyMove = ChessEngine.legalMovesFrom(current.boardState, from)
                .firstOrNull { it.to == to } ?: return@launch
            val afterReply = ChessEngine.applyMove(current.boardState, replyMove)
            playMoveSound(replyMove, afterReply.status)
            _inGameState.update {
                it?.copy(
                    boardState = afterReply,
                    history = it.history + current.boardState,
                    puzzleStepIndex = nextStep + 1,
                    puzzleFeedback = "Now deliver the final move!"
                )
            }
        }
    }

    private fun triggerAiMove() {
        val game = _inGameState.value ?: return
        aiJob?.cancel()
        _inGameState.update { it?.copy(isAiThinking = true) }
        aiJob = viewModelScope.launch {
            val thinkDelay = when (game.config.difficulty) {
                ChessDifficulty.EASY -> 480L
                ChessDifficulty.MEDIUM -> 520L
                ChessDifficulty.HARD -> 450L
            }
            val start = System.currentTimeMillis()
            val chosen = withContext(Dispatchers.Default) {
                ChessAi.chooseBestMove(game.boardState, game.config.difficulty)
            }
            val elapsed = System.currentTimeMillis() - start
            if (elapsed < thinkDelay) delay(thinkDelay - elapsed)

            val latest = _inGameState.value ?: return@launch
            if (latest.isPaused || !isBoardActive(latest.boardState.status) || chosen == null) {
                _inGameState.update { it?.copy(isAiThinking = false) }
                return@launch
            }
            val beforeAi = latest.boardState
            val nextBoard = ChessEngine.applyMove(beforeAi, chosen)
            playMoveSound(chosen, nextBoard.status)
            val immediateBadge: Pair<Square, MoveQuality>? =
                if (nextBoard.status is GameStatus.Checkmate) chosen.to to MoveQuality.BRILLIANT else null
            _inGameState.update {
                it?.copy(
                    boardState = nextBoard,
                    history = it.history + beforeAi,
                    isAiThinking = false,
                    hintMove = null,
                    hintInfo = null,
                    isHintThinking = false,
                    lastMoveWasDrag = false,
                    lastMoveBadge = immediateBadge
                )
            }
            if (nextBoard.status !is GameStatus.Checkmate) {
                scheduleMoveClassification(beforeAi, chosen, nextBoard)
            }
            if (chosen.isCapture && Random.nextFloat() < 0.35f) {
                showOpponentEmoji(listOf("😎", "🔥", "🤔", "👏").random())
            }
            if (!isBoardActive(nextBoard.status)) {
                finalizeGameOutcome(nextBoard.status)
            }
        }
    }

    private fun startClockTicker() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val g = _inGameState.value ?: break
                if (g.isPaused || !isBoardActive(g.boardState.status)) continue
                if (g.boardState.turn == PieceColor.WHITE) {
                    val nw = (g.whiteTimeSeconds - 1).coerceAtLeast(0)
                    _inGameState.update { it?.copy(whiteTimeSeconds = nw) }
                    if (nw == 0) {
                        val timeoutStatus = GameStatus.Timeout(PieceColor.BLACK)
                        _inGameState.update { it?.copy(boardState = it.boardState.copy(status = timeoutStatus)) }
                        finalizeGameOutcome(timeoutStatus)
                    }
                } else {
                    val nb = (g.blackTimeSeconds - 1).coerceAtLeast(0)
                    _inGameState.update { it?.copy(blackTimeSeconds = nb) }
                    if (nb == 0) {
                        val timeoutStatus = GameStatus.Timeout(PieceColor.WHITE)
                        _inGameState.update { it?.copy(boardState = it.boardState.copy(status = timeoutStatus)) }
                        finalizeGameOutcome(timeoutStatus)
                    }
                }
            }
        }
    }

    private fun finalizeGameOutcome(status: GameStatus) {
        val g = _inGameState.value ?: return
        if (g.resultRecorded) return
        clockJob?.cancel()
        aiJob?.cancel()

        val playerColor = g.config.playerColor
        val isWin = when (status) {
            is GameStatus.Checkmate -> status.winner == playerColor
            is GameStatus.Resigned -> status.winner == playerColor
            is GameStatus.Timeout -> status.winner == playerColor
            else -> false
        }
        val isDraw = status is GameStatus.Stalemate ||
            status is GameStatus.DrawInsufficientMaterial ||
            status is GameStatus.DrawFiftyMove ||
            status is GameStatus.DrawRepetition

        val (coins, xp) = when {
            g.config.mode == GameMode.COMPUTER && isWin ->
                g.config.difficulty.coinReward to g.config.difficulty.xpReward
            g.config.mode == GameMode.COMPUTER && isDraw ->
                (g.config.difficulty.coinReward / 2) to (g.config.difficulty.xpReward / 2)
            g.config.mode == GameMode.COMPUTER -> 15 to 20
            isWin -> 75 to 55
            isDraw -> 35 to 30
            else -> 15 to 20
        }

        if (isWin) sound.playVictory() else sound.playDefeat()

        viewModelScope.launch {
            if (status is GameStatus.Checkmate || isDraw) {
                delay(1150L)
            }
            val latest = _inGameState.value ?: return@launch
            if (latest.resultRecorded) return@launch
            val outcome = repository.recordMatchResult(
                isWin = isWin,
                isDraw = isDraw,
                isBotMatch = g.config.mode == GameMode.COMPUTER,
                coinsEarned = coins,
                xpEarned = xp
            )
            _inGameState.update { it?.copy(resultOutcome = outcome, resultRecorded = true) }
        }
    }

    private fun scheduleMoveClassification(before: BoardState, move: ChessMove, after: BoardState) {
        val targetKey = after.positionKey()
        viewModelScope.launch {
            val badge = withContext(Dispatchers.Default) {
                ChessAi.classifyMove(before, move, after)
            } ?: return@launch
            val latest = _inGameState.value ?: return@launch
            if (latest.boardState.positionKey() == targetKey) {
                _inGameState.update { it?.copy(lastMoveBadge = move.to to badge) }
            }
        }
    }

    // ---- In-Game Action Bar & Popups ----

    fun setInGameSettingsOpen(open: Boolean) {
        _inGameState.update { it?.copy(showSettingsDialog = open, isPaused = open) }
        if (!open) {
            val g = _inGameState.value
            if (g != null && g.config.mode == GameMode.COMPUTER &&
                isBoardActive(g.boardState.status) &&
                g.boardState.turn != g.config.playerColor && !g.isAiThinking
            ) {
                triggerAiMove()
            }
        }
    }

    fun toggleEmojiPicker() {
        _inGameState.update { it?.copy(showEmojiPicker = !it.showEmojiPicker) }
    }

    fun sendPlayerEmoji(emoji: String) {
        _inGameState.update { it?.copy(showEmojiPicker = false, playerEmoji = emoji) }
        sound.playCoin()
        playerEmojiJob?.cancel()
        playerEmojiJob = viewModelScope.launch {
            delay(2600L)
            _inGameState.update { it?.copy(playerEmoji = null) }
        }
        val g = _inGameState.value
        if (g != null && g.config.mode == GameMode.COMPUTER) {
            viewModelScope.launch {
                delay(900L)
                showOpponentEmoji(GameCatalog.chatEmojis.random())
            }
        }
    }

    private fun showOpponentEmoji(emoji: String) {
        _inGameState.update { it?.copy(opponentEmoji = emoji) }
        opponentEmojiJob?.cancel()
        opponentEmojiJob = viewModelScope.launch {
            delay(2600L)
            _inGameState.update { it?.copy(opponentEmoji = null) }
        }
    }

    fun requestHint() {
        val g = _inGameState.value ?: return
        if (!isBoardActive(g.boardState.status) || g.isAiThinking || g.isHintThinking) return

        // Close settings drawer cleanly if hint triggered while paused
        if (g.config.mode == GameMode.PUZZLE && g.config.puzzle != null) {
            val uci = g.config.puzzle.solutionMoves.getOrNull(g.puzzleStepIndex)
            if (uci != null) {
                val from = Square.fromAlgebraic(uci.substring(0, 2))
                val to = Square.fromAlgebraic(uci.substring(2, 4))
                val promoChar = uci.getOrNull(4)?.lowercaseChar()
                val move = ChessEngine.legalMovesFrom(g.boardState, from).firstOrNull { candidate ->
                    candidate.to == to && (
                        promoChar == null || candidate.promotion?.symbol?.lowercaseChar() == promoChar
                    )
                }
                if (move != null) {
                    _inGameState.update {
                        it?.copy(
                            hintMove = move,
                            hintInfo = HintResult(move, "Solution", "Puzzle"),
                            isHintThinking = false,
                            puzzleFeedback = g.config.puzzle.hintBn,
                            showSettingsDialog = false,
                            isPaused = false
                        )
                    }
                    sound.playMove()
                }
            }
            return
        }

        val requestKey = g.boardState.positionKey()
        _inGameState.update {
            it?.copy(
                isHintThinking = true,
                showSettingsDialog = false,
                isPaused = false
            )
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                ChessAi.analyzeBestMove(g.boardState)
            }
            val latest = _inGameState.value ?: return@launch
            if (latest.boardState.positionKey() != requestKey || !isBoardActive(latest.boardState.status)) {
                _inGameState.update { it?.copy(isHintThinking = false) }
                return@launch
            }
            if (result != null) {
                _inGameState.update {
                    it?.copy(
                        hintMove = result.move,
                        hintInfo = result,
                        isHintThinking = false
                    )
                }
                sound.playMove()
            } else {
                _inGameState.update { it?.copy(isHintThinking = false) }
            }
        }
    }

    fun undoLastMove() {
        val g = _inGameState.value ?: return
        if (g.config.mode == GameMode.ONLINE) {
            emitToast("Undo is disabled in live Online matches.")
            return
        }
        if (g.history.isEmpty() || g.isAiThinking || !isBoardActive(g.boardState.status)) {
            emitToast("No moves to undo.")
            return
        }
        viewModelScope.launch {
            val stepsBack = if (g.config.mode == GameMode.COMPUTER && g.history.size >= 2) 2 else 1
            val newHistory = g.history.dropLast(stepsBack)
            val restored = g.history[g.history.size - stepsBack]
            sound.playMove()
            _inGameState.update {
                it?.copy(
                    boardState = restored,
                    history = newHistory,
                    selectedSquare = null,
                    legalTargets = emptyList(),
                    hintMove = null,
                    hintInfo = null,
                    isHintThinking = false,
                    lastMoveBadge = null,
                    puzzleStepIndex = (it.puzzleStepIndex - stepsBack).coerceAtLeast(0),
                    puzzleFeedback = null
                )
            }
        }
    }

    fun setResignConfirm(show: Boolean) {
        _inGameState.update { it?.copy(showResignConfirm = show, isPaused = show || it.showSettingsDialog || it.showLeaveConfirm) }
    }

    fun confirmResign() {
        val g = _inGameState.value ?: return
        val winner = when (g.config.mode) {
            GameMode.COMPUTER, GameMode.ONLINE -> g.config.playerColor.opposite()
            else -> g.boardState.turn.opposite()
        }
        val status = GameStatus.Resigned(winner)
        if (g.config.mode == GameMode.ONLINE &&
            g.config.onlineMatchId != null &&
            !g.config.onlineOpponentUid.isNullOrBlank()
        ) {
            viewModelScope.launch {
                onlineRepository.resignMatch(g.config.onlineMatchId, g.config.onlineOpponentUid)
            }
        }
        _inGameState.update {
            it?.copy(
                showResignConfirm = false,
                isPaused = false,
                boardState = it.boardState.copy(status = status)
            )
        }
        finalizeGameOutcome(status)
    }

    fun setLeaveConfirm(show: Boolean) {
        _inGameState.update { it?.copy(showLeaveConfirm = show, isPaused = show || it.showSettingsDialog || it.showResignConfirm) }
    }

    fun setPlayAgainConfirm(show: Boolean) {
        _inGameState.update { it?.copy(showPlayAgainConfirm = show, isPaused = show || it.showSettingsDialog) }
    }

    fun toggleInGameMoveHints() {
        val g = _inGameState.value ?: return
        _inGameState.update { it?.copy(showMoveHints = !g.showMoveHints) }
    }

    fun toggleInGameCoords() {
        val g = _inGameState.value ?: return
        _inGameState.update { it?.copy(showCoords = !g.showCoords) }
    }

    // ---- Profile, Cosmetics, Shop, Rewards, Missions, Friends, Settings ----

    fun updatePlayerName(name: String) {
        viewModelScope.launch {
            when (val result = repository.updateName(name)) {
                is PlayerRepository.NameChangeResult.Success -> {
                    sound.playCoin()
                    closeDialog()
                    emitToast("Name saved! (-${result.coinsSpent} coins)")
                }
                PlayerRepository.NameChangeResult.Unchanged -> {
                    closeDialog()
                }
                PlayerRepository.NameChangeResult.Empty -> {
                    emitToast("Please enter a valid name.")
                }
                is PlayerRepository.NameChangeResult.NotEnoughCoins -> {
                    emitToast("Need ${result.requiredCoins} coins to change name.")
                }
            }
        }
    }

    fun toggleSound() {
        val next = !_playerState.value.soundEnabled
        sound.enabled = next
        viewModelScope.launch {
            repository.setSoundEnabled(next)
            if (next) sound.playCoin()
        }
    }

    fun toggleHaptics() {
        viewModelScope.launch { repository.setHapticsEnabled(!_playerState.value.hapticsEnabled) }
    }

    fun toggleHintsDefault() {
        viewModelScope.launch { repository.setShowHintsDefault(!_playerState.value.showHintsDefault) }
    }

    fun toggleCoordsDefault() {
        viewModelScope.launch { repository.setShowCoordsDefault(!_playerState.value.showCoordsDefault) }
    }

    fun equipAvatar(id: String) = viewModelScope.launch { repository.equipAvatar(id) }
    fun equipFrame(id: String) = viewModelScope.launch { repository.equipFrame(id) }
    fun equipBoard(id: String) = viewModelScope.launch { repository.equipBoard(id) }
    fun equipPieceSet(id: String) = viewModelScope.launch { repository.equipPieceSet(id) }

    fun buyAvatar(item: AvatarItem) = viewModelScope.launch {
        if (repository.buyAvatar(item)) {
            sound.playCoin()
            emitToast("${item.nameBn} unlocked and equipped!")
        } else emitToast("Not enough coins.")
    }

    fun buyFrame(item: FrameItem) = viewModelScope.launch {
        if (repository.buyFrame(item)) {
            sound.playCoin()
            emitToast("${item.nameBn} unlocked and equipped!")
        } else emitToast("Not enough coins.")
    }

    fun buyBoard(item: BoardThemeItem) = viewModelScope.launch {
        if (repository.buyBoard(item)) {
            sound.playCoin()
            emitToast("${item.nameBn} unlocked and equipped!")
        } else emitToast("Not enough coins.")
    }

    fun buyPieceSet(item: PieceSetItem) = viewModelScope.launch {
        if (repository.buyPieceSet(item)) {
            sound.playCoin()
            emitToast("${item.nameBn} unlocked and equipped!")
        } else emitToast("Not enough coins.")
    }

    fun buyHintPack() = viewModelScope.launch {
        if (repository.buyHintPack()) {
            sound.playCoin()
            emitToast("+${GameCatalog.HINT_PACK_QTY} Hints added!")
        } else emitToast("Not enough coins.")
    }

    fun buyUndoPack() = viewModelScope.launch {
        if (repository.buyUndoPack()) {
            sound.playCoin()
            emitToast("+${GameCatalog.UNDO_PACK_QTY} Undos added!")
        } else emitToast("Not enough coins.")
    }

    fun claimDailyReward(onClaimed: (DailyRewardDay) -> Unit = {}) = viewModelScope.launch {
        val reward = repository.claimDailyReward()
        if (reward != null) {
            sound.playVictory()
            onClaimed(reward)
            emitToast("+${reward.coins} Coins claimed!")
        } else {
            emitToast("Today's free reward has already been claimed.")
        }
    }

    fun claimMission(mission: MissionItem) = viewModelScope.launch {
        val outcome = repository.claimMission(mission)
        if (outcome != null) {
            sound.playVictory()
            val extra = if (outcome.leveledUp) " — Level Up!" else ""
            emitToast("+${outcome.coinsEarned} Coins & +${outcome.xpEarned} XP$extra")
        }
    }

    fun addFriend(playerId: String, name: String) = viewModelScope.launch {
        if (repository.addFriend(playerId, name)) {
            sound.playCoin()
            emitToast("Friend added to your list!")
        } else {
            emitToast("Enter a valid Player ID (at least 4 characters).")
        }
    }

    fun removeFriend(playerId: String) = viewModelScope.launch {
        repository.removeFriend(playerId)
        emitToast("Removed from friends list.")
    }

    fun resetAllData() = viewModelScope.launch {
        repository.resetAllData()
        closeDialog()
        emitToast("All local data has been reset.")
    }

    fun getPuzzles(): List<PuzzleDefinition> = PuzzleBank.dailyPuzzles()
    fun getDailyPuzzleDateLabel(): String = PuzzleBank.todayLabel()

    private fun isBoardActive(status: GameStatus): Boolean =
        status is GameStatus.Active || status is GameStatus.Check

    private fun playMoveSound(move: ChessMove, status: GameStatus) {
        when {
            status is GameStatus.Check || status is GameStatus.Checkmate -> sound.playCheck()
            move.isCastleKingSide || move.isCastleQueenSide -> sound.playCastle()
            move.isCapture -> sound.playCapture()
            else -> sound.playMove()
        }
    }

    private fun emitToast(msg: String) {
        _toast.tryEmit(msg)
    }

    override fun onCleared() {
        super.onCleared()
        clockJob?.cancel()
        aiJob?.cancel()
        loadingJob?.cancel()
        openRoomsJob?.cancel()
        onlineMatchJob?.cancel()
    }
}
