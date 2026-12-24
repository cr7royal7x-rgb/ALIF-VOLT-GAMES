package com.example.ludo

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffects
import com.example.data.PlayerRepository
import com.example.data.PlayerState
import com.example.data.RoyalChessDatabase
import com.example.online.GoogleAuthHelper
import com.example.update.AppUpdateChecker
import com.example.update.AppUpdateInfo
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
import kotlin.random.Random

data class LudoGameUiState(
    val config: LudoMatchConfig,
    val players: List<LudoPlayerSlot>,
    val positions: Map<LudoColor, List<Int>> = LudoEngine.initialPositions(),
    val currentTurnIndex: Int = 0,
    val diceValue: Int = 0,
    val displayDiceFace: Int = 6,
    val isRolling: Boolean = false,
    val isAnimatingMove: Boolean = false,
    val phase: LudoPhase = LudoPhase.ROLL,
    val movableTokenIds: List<Int> = emptyList(),
    val consecutiveSixes: Int = 0,
    val statusBanner: String = "Tap the dice to roll!",
    val rankings: List<LudoColor> = emptyList(),
    val rewardCoinsEarned: Int = 0,
    val rewardXpEarned: Int = 0,
    val rewardRecorded: Boolean = false,
    val lastMoveHighlight: Pair<LudoColor, Int>? = null,
    val captureBurst: Pair<Float, Float>? = null,
    val onlineMatchId: String? = null,
    val localUid: String? = null,
    val onlineMoveCount: Int = 0,
    val soundEnabled: Boolean = true,
    val showExitConfirm: Boolean = false
) {
    val activePlayer: LudoPlayerSlot get() = players[currentTurnIndex.coerceIn(players.indices)]
    val isOnline: Boolean get() = config.mode == LudoMode.ONLINE
    val isMyOnlineTurn: Boolean get() = !isOnline || activePlayer.uid == localUid
    val canRollNow: Boolean
        get() = phase == LudoPhase.ROLL && !isRolling && !isAnimatingMove && !activePlayer.isBot && isMyOnlineTurn
}

class LudoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = RoyalChessDatabase.getInstance(application)
    private val playerRepo = PlayerRepository(db)
    private val onlineRepo = LudoOnlineRepository(application)
    val sound = SoundEffects()

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _gameState = MutableStateFlow<LudoGameUiState?>(null)
    val gameState: StateFlow<LudoGameUiState?> = _gameState.asStateFlow()

    private val _onlineState = MutableStateFlow(LudoOnlineState())
    val onlineState: StateFlow<LudoOnlineState> = _onlineState.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppUpdateInfo?>(null)
    val availableUpdate: StateFlow<AppUpdateInfo?> = _availableUpdate.asStateFlow()

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    private val _launchMatchEvent = MutableSharedFlow<LudoMatchConfig>(extraBufferCapacity = 2)
    val launchMatchEvent: SharedFlow<LudoMatchConfig> = _launchMatchEvent.asSharedFlow()

    private val _loadingPercent = MutableStateFlow(1)
    val loadingPercent: StateFlow<Int> = _loadingPercent.asStateFlow()

    private val _loadingSubtitle = MutableStateFlow("Setting up Royal Ludo board...")
    val loadingSubtitle: StateFlow<String> = _loadingSubtitle.asStateFlow()

    private var botJob: Job? = null
    private var openRoomsJob: Job? = null
    private var matchListenerJob: Job? = null
    private var currentPlayerName: String = "Royal Player"
    private var currentPlayerAvatar: String = "av_king"
    private var soundEnabled: Boolean = true

    init {
        sound.warmUp()
        viewModelScope.launch {
            playerRepo.ensureInitialized()
            playerRepo.playerStateFlow.collect { ps ->
                _playerState.value = ps
                currentPlayerName = ps.playerName
                currentPlayerAvatar = ps.selectedAvatarId
                soundEnabled = ps.soundEnabled
                sound.enabled = ps.soundEnabled
                _gameState.update { it?.copy(soundEnabled = ps.soundEnabled) }
            }
        }
        checkForUpdate()
    }

    fun checkForUpdate() {
        viewModelScope.launch {
            val latest = AppUpdateChecker.checkForUpdate()
            if (latest != null) _availableUpdate.value = latest
        }
    }

    fun dismissUpdateDialog() {
        _availableUpdate.value = null
    }

    fun claimDailyGift() {
        viewModelScope.launch {
            val reward = playerRepo.claimDailyReward()
            if (reward != null) {
                sound.playCoin()
                _toast.tryEmit("Daily Gift claimed: +${reward.coins} Coins!")
            } else {
                _toast.tryEmit("Daily Gift already claimed today!")
            }
        }
    }

    fun toggleSound() {
        val next = !soundEnabled
        soundEnabled = next
        sound.enabled = next
        viewModelScope.launch { playerRepo.setSoundEnabled(next) }
    }

    fun setExitConfirm(show: Boolean) {
        _gameState.update { it?.copy(showExitConfirm = show) }
    }

    // ---- Offline Game Starters ----

    fun startOfflineMatch(
        mode: LudoMode,
        playerCount: Int,
        playerColor: LudoColor,
        difficulty: LudoDifficulty,
        onReady: () -> Unit
    ) {
        cancelOnlineMatch()
        botJob?.cancel()
        val colors = LudoEngine.colorsForPlayerCount(playerCount, playerColor)
        val botNames = listOf("Volt AI", "Crown Bot", "Royal Ace", "Grand Bot")
        val botAvatars = listOf("av_knight", "av_rook", "av_crown", "av_bishop")

        val slots = colors.mapIndexed { idx, color ->
            if (mode == LudoMode.COMPUTER && idx > 0) {
                LudoPlayerSlot(
                    color = color,
                    name = "${botNames[(idx - 1) % botNames.size]} (${difficulty.label})",
                    avatarId = botAvatars[(idx - 1) % botAvatars.size],
                    isBot = true
                )
            } else {
                LudoPlayerSlot(
                    color = color,
                    name = if (idx == 0) currentPlayerName else "Player ${idx + 1}",
                    avatarId = if (idx == 0) currentPlayerAvatar else botAvatars[idx % botAvatars.size],
                    isBot = false
                )
            }
        }

        val config = LudoMatchConfig(
            mode = mode,
            playerCount = slots.size,
            playerColor = playerColor,
            difficulty = difficulty
        )
        _gameState.value = LudoGameUiState(
            config = config,
            players = slots,
            soundEnabled = soundEnabled,
            statusBanner = "${slots.first().name}'s turn — Roll the dice!"
        )
        onReady()
        maybeTriggerBotTurn()
    }

    // ---- Online Hub (Google Sign-In + Firestore Rooms) ----

    fun onOnlineHubOpened(context: Context) {
        val current = GoogleAuthHelper.currentUser()
        if (current != null) {
            setAuthenticatedUser(current.uid, current.displayName ?: currentPlayerName, current.email.orEmpty())
            return
        }
        viewModelScope.launch {
            val res = GoogleAuthHelper.attemptAutoSignIn(context)
            val user = res.getOrNull()
            if (user != null) {
                setAuthenticatedUser(user.uid, user.displayName ?: currentPlayerName, user.email.orEmpty())
            }
        }
    }

    fun signInWithGoogle(context: Context) {
        _onlineState.update { it.copy(isBusy = true, errorMessage = null, statusMessage = "Signing in with Google...") }
        viewModelScope.launch {
            val res = GoogleAuthHelper.signInWithGoogle(context)
            res.onSuccess { user ->
                setAuthenticatedUser(user.uid, user.displayName ?: currentPlayerName, user.email.orEmpty())
                _onlineState.update { it.copy(isBusy = false, statusMessage = "Connected to Ludo Server!") }
            }.onFailure { err ->
                _onlineState.update { it.copy(isBusy = false, statusMessage = null, errorMessage = err.message) }
            }
        }
    }

    fun signOut(context: Context) {
        openRoomsJob?.cancel()
        cancelWaitingRoom()
        viewModelScope.launch {
            GoogleAuthHelper.signOut(context)
            _onlineState.value = LudoOnlineState()
        }
    }

    private fun setAuthenticatedUser(uid: String, name: String, email: String) {
        _onlineState.update {
            it.copy(
                userUid = uid,
                userDisplayName = name,
                userEmail = email,
                errorMessage = null
            )
        }
        startObservingOpenRooms()
    }

    private fun startObservingOpenRooms() {
        openRoomsJob?.cancel()
        openRoomsJob = viewModelScope.launch {
            onlineRepo.observeOpenRooms().collect { rooms ->
                _onlineState.update { it.copy(openRooms = rooms) }
            }
        }
    }

    fun createOnlineRoom(maxPlayers: Int) {
        _onlineState.update { it.copy(isBusy = true, errorMessage = null, statusMessage = "Creating room...") }
        viewModelScope.launch {
            val res = onlineRepo.createRoom(currentPlayerName, currentPlayerAvatar, maxPlayers)
            res.onSuccess { match ->
                _onlineState.update {
                    it.copy(
                        isBusy = false,
                        waitingRoom = match,
                        statusMessage = "Share code ${match.id} with friends!"
                    )
                }
                listenToOnlineMatch(match.id)
            }.onFailure { err ->
                _onlineState.update { it.copy(isBusy = false, statusMessage = null, errorMessage = err.message) }
            }
        }
    }

    fun joinOnlineRoom(code: String) {
        _onlineState.update { it.copy(isBusy = true, errorMessage = null, statusMessage = "Joining room...") }
        viewModelScope.launch {
            val res = onlineRepo.joinRoomByCode(code, currentPlayerName, currentPlayerAvatar)
            res.onSuccess { match ->
                _onlineState.update {
                    it.copy(
                        isBusy = false,
                        waitingRoom = if (match.isWaiting) match else null,
                        statusMessage = if (match.isActive) "Match starting!" else "Joined! Waiting for host..."
                    )
                }
                listenToOnlineMatch(match.id)
                if (match.isActive) {
                    enterOnlineMatch(match)
                }
            }.onFailure { err ->
                _onlineState.update { it.copy(isBusy = false, statusMessage = null, errorMessage = err.message) }
            }
        }
    }

    fun startHostWaitingRoomNow() {
        val room = _onlineState.value.waitingRoom ?: return
        if (room.playerUids.size < 2) {
            _toast.tryEmit("Need at least 2 players to start.")
            return
        }
        viewModelScope.launch {
            val res = onlineRepo.startRoomMatch(room.id)
            res.onFailure { _toast.tryEmit(it.message ?: "Unable to start room.") }
        }
    }

    fun cancelWaitingRoom() {
        val room = _onlineState.value.waitingRoom ?: return
        matchListenerJob?.cancel()
        _onlineState.update { it.copy(waitingRoom = null, statusMessage = null) }
        val uid = GoogleAuthHelper.currentUser()?.uid
        viewModelScope.launch {
            if (room.hostUid == uid && room.isWaiting) {
                onlineRepo.deleteWaitingRoom(room.id)
            } else {
                onlineRepo.leaveMatch(room.id, currentPlayerName)
            }
        }
    }

    private fun listenToOnlineMatch(matchId: String) {
        matchListenerJob?.cancel()
        matchListenerJob = viewModelScope.launch {
            onlineRepo.observeMatch(matchId).collect { match ->
                if (match == null) {
                    if (_onlineState.value.waitingRoom?.id == matchId) {
                        _onlineState.update { it.copy(waitingRoom = null, statusMessage = null) }
                    }
                    return@collect
                }
                if (match.isWaiting) {
                    _onlineState.update { it.copy(waitingRoom = match) }
                } else if (match.isActive) {
                    if (_onlineState.value.waitingRoom?.id == matchId) {
                        _onlineState.update { it.copy(waitingRoom = null) }
                    }
                    val active = _gameState.value
                    if (active == null || active.onlineMatchId != matchId) {
                        enterOnlineMatch(match)
                    } else {
                        syncOnlineState(match)
                    }
                } else if (match.isFinished) {
                    syncOnlineState(match)
                } else if (match.isAbandoned) {
                    _onlineState.update { it.copy(waitingRoom = null) }
                    _toast.tryEmit(match.lastAction.ifBlank { "A player left the match." })
                }
            }
        }
    }

    private fun enterOnlineMatch(match: LudoOnlineMatch) {
        val uid = GoogleAuthHelper.currentUser()?.uid.orEmpty()
        val slots = match.playerUids.mapIndexed { idx, pUid ->
            LudoPlayerSlot(
                color = LudoColor.fromName(match.playerColors.getOrElse(idx) { "RED" }),
                name = match.playerNames.getOrElse(idx) { "Player ${idx + 1}" },
                avatarId = match.playerAvatars.getOrElse(idx) { "av_knight" },
                isBot = false,
                uid = pUid
            )
        }
        val myColor = slots.firstOrNull { it.uid == uid }?.color ?: LudoColor.RED
        val config = LudoMatchConfig(
            mode = LudoMode.ONLINE,
            playerCount = slots.size,
            playerColor = myColor,
            onlineMatchId = match.id
        )
        _gameState.value = LudoGameUiState(
            config = config,
            players = slots,
            positions = LudoEngine.deserializeBoard(match.boardState),
            currentTurnIndex = match.currentTurnIndex.coerceIn(slots.indices),
            diceValue = match.diceValue,
            displayDiceFace = if (match.diceValue in 1..6) match.diceValue else 6,
            phase = if (match.phase == "move") LudoPhase.MOVE else LudoPhase.ROLL,
            consecutiveSixes = match.consecutiveSixes,
            statusBanner = match.lastAction.ifBlank { "Match started! Roll the dice!" },
            onlineMatchId = match.id,
            localUid = uid,
            onlineMoveCount = match.moveCount,
            soundEnabled = soundEnabled
        )
        _launchMatchEvent.tryEmit(config)
    }

    private fun syncOnlineState(match: LudoOnlineMatch) {
        val current = _gameState.value ?: return
        if (match.moveCount < current.onlineMoveCount && !match.isFinished) return

        val positions = LudoEngine.deserializeBoard(match.boardState)
        val turnIdx = match.currentTurnIndex.coerceIn(current.players.indices)
        val isMyTurn = current.players[turnIdx].uid == current.localUid
        val activeColor = current.players[turnIdx].color

        val phase = when {
            match.isFinished -> LudoPhase.GAME_OVER
            match.phase == "move" -> LudoPhase.MOVE
            else -> LudoPhase.ROLL
        }

        val movable = if (phase == LudoPhase.MOVE && isMyTurn && match.diceValue in 1..6) {
            LudoEngine.legalTokenIds(positions, activeColor, match.diceValue)
        } else emptyList()

        val rankings = if (match.isFinished) {
            val winnerColor = current.players.firstOrNull { it.uid == match.winnerUid }?.color
            if (winnerColor != null) listOf(winnerColor) + current.players.map { it.color }.filter { it != winnerColor }
            else current.rankings
        } else current.rankings

        _gameState.update {
            it?.copy(
                positions = positions,
                currentTurnIndex = turnIdx,
                diceValue = match.diceValue,
                displayDiceFace = if (match.diceValue in 1..6) match.diceValue else it.displayDiceFace,
                phase = phase,
                movableTokenIds = movable,
                consecutiveSixes = match.consecutiveSixes,
                statusBanner = match.lastAction.ifBlank {
                    if (isMyTurn) "Your turn! Roll the dice" else "${current.players[turnIdx].name}'s turn"
                },
                rankings = rankings,
                onlineMoveCount = match.moveCount
            )
        }

        if (match.isFinished && !current.rewardRecorded) {
            val won = match.winnerUid == current.localUid
            recordLudoRewards(won = won, online = true)
        }
    }

    fun cancelOnlineMatch() {
        val current = _gameState.value
        val matchId = current?.onlineMatchId
        matchListenerJob?.cancel()
        if (matchId != null && current.phase != LudoPhase.GAME_OVER) {
            viewModelScope.launch {
                onlineRepo.leaveMatch(matchId, currentPlayerName)
            }
        }
    }

    // ---- Gameplay Loop (Roll Dice + Move Token + AI) ----

    fun rollDice() {
        val st = _gameState.value ?: return
        if (!st.canRollNow) return
        performDiceRoll()
    }

    private fun performDiceRoll() {
        val st = _gameState.value ?: return
        if (st.phase != LudoPhase.ROLL || st.isRolling || st.isAnimatingMove) return

        sound.playDiceRoll()
        _gameState.update { it?.copy(isRolling = true, movableTokenIds = emptyList()) }

        viewModelScope.launch {
            val ticks = 9
            repeat(ticks) {
                _gameState.update { cur -> cur?.copy(displayDiceFace = Random.nextInt(1, 7)) }
                delay(48L)
            }
            val rolled = Random.nextInt(1, 7)
            val afterRoll = _gameState.value ?: return@launch
            val active = afterRoll.activePlayer

            if (rolled == 6) sound.playLudoSix()

            val canSyncOnline = afterRoll.isOnline && afterRoll.isMyOnlineTurn
            val nextSixCount = if (rolled == 6) afterRoll.consecutiveSixes + 1 else 0
            if (nextSixCount >= 3) {
                sound.playError()
                val nextIdx = nextActivePlayerIndex(afterRoll)
                val msg = "${active.name} rolled three 6s! Turn skipped."
                _gameState.update {
                    it?.copy(
                        diceValue = rolled,
                        displayDiceFace = rolled,
                        isRolling = false,
                        consecutiveSixes = 0,
                        currentTurnIndex = nextIdx,
                        phase = LudoPhase.ROLL,
                        movableTokenIds = emptyList(),
                        statusBanner = msg
                    )
                }
                if (canSyncOnline) {
                    pushOnlineAction(
                        boardState = LudoEngine.serializeBoard(afterRoll.positions),
                        turnIdx = nextIdx,
                        dice = rolled,
                        phase = "roll",
                        sixes = 0,
                        action = msg,
                        verifiedMyTurn = true
                    )
                }
                delay(650L)
                maybeTriggerBotTurn()
                return@launch
            }

            val legal = LudoEngine.legalTokenIds(afterRoll.positions, active.color, rolled)
            if (legal.isEmpty()) {
                val nextIdx = nextActivePlayerIndex(afterRoll)
                val msg = "${active.name} rolled $rolled — no legal moves"
                _gameState.update {
                    it?.copy(
                        diceValue = rolled,
                        displayDiceFace = rolled,
                        isRolling = false,
                        consecutiveSixes = 0,
                        currentTurnIndex = nextIdx,
                        phase = LudoPhase.ROLL,
                        movableTokenIds = emptyList(),
                        statusBanner = msg
                    )
                }
                if (canSyncOnline) {
                    pushOnlineAction(
                        boardState = LudoEngine.serializeBoard(afterRoll.positions),
                        turnIdx = nextIdx,
                        dice = rolled,
                        phase = "roll",
                        sixes = 0,
                        action = msg,
                        verifiedMyTurn = true
                    )
                }
                delay(550L)
                maybeTriggerBotTurn()
                return@launch
            }

            _gameState.update {
                it?.copy(
                    diceValue = rolled,
                    displayDiceFace = rolled,
                    isRolling = false,
                    consecutiveSixes = nextSixCount,
                    phase = LudoPhase.MOVE,
                    movableTokenIds = if (active.isBot) emptyList() else legal,
                    statusBanner = if (active.isBot) {
                        "${active.name} rolled $rolled"
                    } else if (legal.size == 1 && !afterRoll.isOnline) {
                        "Auto-moving token..."
                    } else {
                        "Tap a glowing ${active.color.displayName} token ($rolled)"
                    }
                )
            }

            if (canSyncOnline) {
                pushOnlineAction(
                    boardState = LudoEngine.serializeBoard(afterRoll.positions),
                    turnIdx = afterRoll.currentTurnIndex,
                    dice = rolled,
                    phase = "move",
                    sixes = nextSixCount,
                    action = "${active.name} rolled $rolled",
                    verifiedMyTurn = true
                )
            }

            if (active.isBot) {
                delay(460L)
                val chosen = LudoEngine.chooseAiToken(
                    positions = afterRoll.positions,
                    color = active.color,
                    dice = rolled,
                    activeColors = afterRoll.players.map { it.color }.toSet(),
                    difficulty = afterRoll.config.difficulty
                )
                if (chosen != null) executeMove(chosen)
            } else if (legal.size == 1 && !afterRoll.isOnline) {
                delay(280L)
                executeMove(legal.first())
            }
        }
    }

    fun onTokenTapped(color: LudoColor, tokenId: Int) {
        val st = _gameState.value ?: return
        if (st.phase != LudoPhase.MOVE || st.isRolling || st.isAnimatingMove) return
        if (!st.isMyOnlineTurn || st.activePlayer.isBot) return
        if (st.activePlayer.color != color) return
        if (tokenId !in st.movableTokenIds) {
            sound.playError()
            return
        }
        executeMove(tokenId)
    }

    private fun executeMove(tokenId: Int) {
        val st = _gameState.value ?: return
        if (st.isAnimatingMove) return
        val active = st.activePlayer
        val activeColors = st.players.map { it.color }.toSet()
        val dice = st.diceValue
        val fromStep = st.positions.getValue(active.color)[tokenId]
        val outcome = LudoEngine.applyMove(st.positions, active.color, tokenId, dice, activeColors)

        _gameState.update { it?.copy(isAnimatingMove = true, movableTokenIds = emptyList()) }

        viewModelScope.launch {
            // Animate step-by-step hopping across cells!
            if (fromStep == -1) {
                val hopPos = st.positions.toMutableMap()
                val list = hopPos.getValue(active.color).toMutableList()
                list[tokenId] = 0
                hopPos[active.color] = list
                sound.playTokenHop()
                _gameState.update {
                    it?.copy(
                        positions = hopPos,
                        lastMoveHighlight = active.color to tokenId
                    )
                }
                delay(150L)
            } else {
                var step = fromStep
                while (step < outcome.movedToStep) {
                    step++
                    val cur = _gameState.value ?: return@launch
                    val hopPos = cur.positions.toMutableMap()
                    val list = hopPos.getValue(active.color).toMutableList()
                    list[tokenId] = step
                    hopPos[active.color] = list
                    sound.playTokenHop()
                    _gameState.update {
                        it?.copy(
                            positions = hopPos,
                            lastMoveHighlight = active.color to tokenId
                        )
                    }
                    delay(115L)
                }
            }

            if (outcome.capturedTokens.isNotEmpty()) {
                sound.playLudoCapture()
                val burstCoord = LudoBoardPaths.tokenCoords(active.color, tokenId, outcome.movedToStep)
                _gameState.update { it?.copy(captureBurst = burstCoord) }
                delay(240L)
                _gameState.update { it?.copy(captureBurst = null) }
            } else if (outcome.reachedHome) {
                sound.playLudoHome()
            }

            val latest = _gameState.value ?: return@launch
            val updatedRankings = if (outcome.playerFinished && active.color !in latest.rankings) {
                latest.rankings + active.color
            } else latest.rankings

            val unfinishedPlayers = latest.players.filter { p ->
                outcome.newPositions.getValue(p.color).any { it < LudoEngine.HOME_STEP }
            }
            val isGameOver = unfinishedPlayers.size <= 1 || (latest.isOnline && outcome.playerFinished)
            val finalRankings = if (isGameOver) {
                updatedRankings + latest.players.map { it.color }.filter { it !in updatedRankings }
            } else updatedRankings

            val nextIdx = if (outcome.bonusTurn && !isGameOver) {
                latest.currentTurnIndex
            } else {
                nextActivePlayerIndex(latest, outcome.newPositions)
            }
            val nextSixes = if (outcome.bonusTurn && dice == 6) latest.consecutiveSixes else 0
            val nextPhase = if (isGameOver) LudoPhase.GAME_OVER else LudoPhase.ROLL

            val canSyncMove = latest.isOnline && latest.isMyOnlineTurn
            _gameState.update {
                it?.copy(
                    positions = outcome.newPositions,
                    isAnimatingMove = false,
                    currentTurnIndex = if (isGameOver) latest.currentTurnIndex else nextIdx,
                    phase = nextPhase,
                    consecutiveSixes = nextSixes,
                    rankings = finalRankings,
                    statusBanner = outcome.summary,
                    movableTokenIds = emptyList()
                )
            }

            if (canSyncMove) {
                pushOnlineAction(
                    boardState = LudoEngine.serializeBoard(outcome.newPositions),
                    turnIdx = if (isGameOver) latest.currentTurnIndex else nextIdx,
                    dice = dice,
                    phase = "roll",
                    sixes = nextSixes,
                    action = outcome.summary,
                    status = if (isGameOver) LudoOnlineMatch.STATUS_FINISHED else LudoOnlineMatch.STATUS_ACTIVE,
                    winnerUid = if (isGameOver) active.uid else "",
                    verifiedMyTurn = true
                )
            }

            if (isGameOver && !latest.rewardRecorded) {
                val winnerColor = finalRankings.firstOrNull()
                val didIWin = if (latest.isOnline) {
                    active.uid == latest.localUid && outcome.playerFinished
                } else {
                    winnerColor == latest.players.first().color
                }
                if (didIWin) sound.playVictory() else sound.playDefeat()
                recordLudoRewards(won = didIWin, online = latest.isOnline)
            } else if (!isGameOver) {
                delay(280L)
                maybeTriggerBotTurn()
            }
        }
    }

    private fun nextActivePlayerIndex(
        state: LudoGameUiState,
        positions: Map<LudoColor, List<Int>> = state.positions
    ): Int {
        val count = state.players.size
        for (offset in 1..count) {
            val idx = (state.currentTurnIndex + offset) % count
            val color = state.players[idx].color
            val steps = positions[color].orEmpty()
            if (steps.any { it < LudoEngine.HOME_STEP }) return idx
        }
        return state.currentTurnIndex
    }

    private fun maybeTriggerBotTurn() {
        val st = _gameState.value ?: return
        if (st.phase == LudoPhase.GAME_OVER || st.isOnline) return
        if (!st.activePlayer.isBot) return
        botJob?.cancel()
        botJob = viewModelScope.launch {
            delay(520L)
            performDiceRoll()
        }
    }

    private fun pushOnlineAction(
        boardState: String,
        turnIdx: Int,
        dice: Int,
        phase: String,
        sixes: Int,
        action: String,
        status: String = LudoOnlineMatch.STATUS_ACTIVE,
        winnerUid: String = "",
        verifiedMyTurn: Boolean = false
    ) {
        val st = _gameState.value ?: return
        val matchId = st.onlineMatchId ?: return
        if (!verifiedMyTurn && !st.isMyOnlineTurn) return
        val nextMoveCount = st.onlineMoveCount + 1
        _gameState.update { it?.copy(onlineMoveCount = nextMoveCount) }
        viewModelScope.launch {
            onlineRepo.submitAction(
                matchId = matchId,
                boardState = boardState,
                currentTurnIndex = turnIdx,
                diceValue = dice,
                phase = phase,
                consecutiveSixes = sixes,
                newMoveCount = nextMoveCount,
                lastAction = action,
                status = status,
                winnerUid = winnerUid
            )
        }
    }

    private fun recordLudoRewards(won: Boolean, online: Boolean) {
        val coins = when {
            online && won -> 150
            won -> 80
            online -> 30
            else -> 20
        }
        val xp = if (won) 120 else 40
        _gameState.update {
            it?.copy(
                rewardCoinsEarned = coins,
                rewardXpEarned = xp,
                rewardRecorded = true
            )
        }
        viewModelScope.launch {
            playerRepo.recordMatchResult(
                isWin = won,
                isDraw = false,
                isBotMatch = !online,
                coinsEarned = coins,
                xpEarned = xp
            )
        }
    }

    fun runLoadingSequence(onComplete: () -> Unit) {
        viewModelScope.launch {
            for (p in 1..100 step 2) {
                _loadingPercent.value = p.coerceAtMost(100)
                _loadingSubtitle.value = when {
                    p < 35 -> "Polishing Royal Ludo board..."
                    p < 70 -> "Loading golden dice & jewel pawns..."
                    else -> "Connecting players to table..."
                }
                delay(18L)
            }
            _loadingPercent.value = 100
            delay(140L)
            onComplete()
        }
    }

    override fun onCleared() {
        super.onCleared()
        botJob?.cancel()
        openRoomsJob?.cancel()
        matchListenerJob?.cancel()
    }
}
