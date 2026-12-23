package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlin.random.Random

data class PlayerState(
    val playerName: String = "Royal Player",
    val playerId: String = "RC-100001",
    val coins: Int = 350,
    val xp: Int = 0,
    val level: Int = 1,
    val totalGames: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val hintsCount: Int = 3,
    val undosCount: Int = 3,
    val selectedAvatarId: String = "av_king",
    val selectedFrameId: String = "fr_classic",
    val selectedBoardId: String = "bd_walnut",
    val selectedPieceSetId: String = "ps_classic",
    val ownedAvatars: Set<String> = setOf("av_king", "av_queen"),
    val ownedFrames: Set<String> = setOf("fr_classic"),
    val ownedBoards: Set<String> = setOf("bd_walnut"),
    val ownedPieceSets: Set<String> = setOf("ps_classic"),
    val solvedPuzzles: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val showHintsDefault: Boolean = true,
    val showCoordsDefault: Boolean = true,
    val dailyClaimDay: Int = 0,
    val lastDailyClaimEpochDay: Long = -1L,
    val shopPurchasesCount: Int = 0,
    val botWinsCount: Int = 0,
    val puzzlesSolvedCount: Int = 0,
    val claimedMissions: Set<String> = emptySet(),
    val friends: List<FriendEntity> = emptyList()
) {
    val winRatePercent: Int
        get() = if (totalGames == 0) 0 else (wins * 100) / totalGames

    val xpNeeded: Int
        get() = GameCatalog.xpNeededForLevel(level)

    val xpProgress: Float
        get() = (xp.toFloat() / xpNeeded.coerceAtLeast(1)).coerceIn(0f, 1f)

    val canClaimDailyReward: Boolean
        get() = currentEpochDay() > lastDailyClaimEpochDay

    val nextDailyRewardDay: Int
        get() = if (dailyClaimDay >= 7) 1 else dailyClaimDay + 1

    fun missionProgress(metric: MissionMetric): Int = when (metric) {
        MissionMetric.TOTAL_GAMES -> totalGames
        MissionMetric.TOTAL_WINS -> wins
        MissionMetric.BOT_WINS -> botWinsCount
        MissionMetric.PUZZLES_SOLVED -> puzzlesSolvedCount
        MissionMetric.SHOP_PURCHASES -> shopPurchasesCount
    }

    val hasClaimableMission: Boolean
        get() = GameCatalog.missions.any { mission ->
            mission.id !in claimedMissions && missionProgress(mission.metric) >= mission.target
        }
}

fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

data class MatchRewardOutcome(
    val coinsEarned: Int,
    val xpEarned: Int,
    val oldLevel: Int,
    val newLevel: Int
) {
    val leveledUp: Boolean get() = newLevel > oldLevel
}

class PlayerRepository(
    private val db: RoyalChessDatabase
) {
    private val profileDao = db.profileDao()
    private val friendDao = db.friendDao()
    private val missionDao = db.missionClaimDao()

    val playerStateFlow: Flow<PlayerState> = combine(
        profileDao.observeProfile(),
        friendDao.observeFriends(),
        missionDao.observeClaims().map { list -> list.map { it.missionId }.toSet() }
    ) { profile, friends, claimed ->
        if (profile == null) {
            PlayerState(friends = friends, claimedMissions = claimed)
        } else {
            profile.toState(friends = friends, claimedMissions = claimed)
        }
    }

    suspend fun ensureInitialized() {
        if (profileDao.getProfileOnce() == null) {
            profileDao.upsertProfile(createDefaultProfile())
        }
    }

    sealed class NameChangeResult {
        data class Success(val newName: String, val coinsSpent: Int) : NameChangeResult()
        data object Unchanged : NameChangeResult()
        data object Empty : NameChangeResult()
        data class NotEnoughCoins(val requiredCoins: Int) : NameChangeResult()
    }

    suspend fun updateName(newName: String): NameChangeResult {
        val clean = newName.trim().take(20)
        if (clean.isEmpty()) return NameChangeResult.Empty
        val current = getOrCreate()
        if (clean == current.playerName) return NameChangeResult.Unchanged
        val cost = GameCatalog.NAME_CHANGE_COST
        if (current.coins < cost) return NameChangeResult.NotEnoughCoins(cost)
        profileDao.upsertProfile(
            current.copy(
                playerName = clean,
                coins = current.coins - cost
            )
        )
        return NameChangeResult.Success(newName = clean, coinsSpent = cost)
    }

    suspend fun equipAvatar(id: String) {
        val current = getOrCreate()
        if (id in parseCsv(current.ownedAvatarsCsv)) {
            profileDao.upsertProfile(current.copy(selectedAvatarId = id))
        }
    }

    suspend fun equipFrame(id: String) {
        val current = getOrCreate()
        if (id in parseCsv(current.ownedFramesCsv)) {
            profileDao.upsertProfile(current.copy(selectedFrameId = id))
        }
    }

    suspend fun equipBoard(id: String) {
        val current = getOrCreate()
        if (id in parseCsv(current.ownedBoardsCsv)) {
            profileDao.upsertProfile(current.copy(selectedBoardId = id))
        }
    }

    suspend fun equipPieceSet(id: String) {
        val current = getOrCreate()
        if (id in parseCsv(current.ownedPieceSetsCsv)) {
            profileDao.upsertProfile(current.copy(selectedPieceSetId = id))
        }
    }

    suspend fun buyAvatar(item: AvatarItem): Boolean {
        val current = getOrCreate()
        val owned = parseCsv(current.ownedAvatarsCsv)
        if (item.id in owned || current.coins < item.priceCoins) return false
        profileDao.upsertProfile(
            current.copy(
                coins = current.coins - item.priceCoins,
                ownedAvatarsCsv = (owned + item.id).joinToString(","),
                selectedAvatarId = item.id,
                shopPurchasesCount = current.shopPurchasesCount + 1
            )
        )
        return true
    }

    suspend fun buyFrame(item: FrameItem): Boolean {
        val current = getOrCreate()
        val owned = parseCsv(current.ownedFramesCsv)
        if (item.id in owned || current.coins < item.priceCoins) return false
        profileDao.upsertProfile(
            current.copy(
                coins = current.coins - item.priceCoins,
                ownedFramesCsv = (owned + item.id).joinToString(","),
                selectedFrameId = item.id,
                shopPurchasesCount = current.shopPurchasesCount + 1
            )
        )
        return true
    }

    suspend fun buyBoard(item: BoardThemeItem): Boolean {
        val current = getOrCreate()
        val owned = parseCsv(current.ownedBoardsCsv)
        if (item.id in owned || current.coins < item.priceCoins) return false
        profileDao.upsertProfile(
            current.copy(
                coins = current.coins - item.priceCoins,
                ownedBoardsCsv = (owned + item.id).joinToString(","),
                selectedBoardId = item.id,
                shopPurchasesCount = current.shopPurchasesCount + 1
            )
        )
        return true
    }

    suspend fun buyPieceSet(item: PieceSetItem): Boolean {
        val current = getOrCreate()
        val owned = parseCsv(current.ownedPieceSetsCsv)
        if (item.id in owned || current.coins < item.priceCoins) return false
        profileDao.upsertProfile(
            current.copy(
                coins = current.coins - item.priceCoins,
                ownedPieceSetsCsv = (owned + item.id).joinToString(","),
                selectedPieceSetId = item.id,
                shopPurchasesCount = current.shopPurchasesCount + 1
            )
        )
        return true
    }

    suspend fun buyHintPack(): Boolean {
        val current = getOrCreate()
        if (current.coins < GameCatalog.HINT_PACK_PRICE) return false
        profileDao.upsertProfile(
            current.copy(
                coins = current.coins - GameCatalog.HINT_PACK_PRICE,
                hintsCount = current.hintsCount + GameCatalog.HINT_PACK_QTY,
                shopPurchasesCount = current.shopPurchasesCount + 1
            )
        )
        return true
    }

    suspend fun buyUndoPack(): Boolean {
        val current = getOrCreate()
        if (current.coins < GameCatalog.UNDO_PACK_PRICE) return false
        profileDao.upsertProfile(
            current.copy(
                coins = current.coins - GameCatalog.UNDO_PACK_PRICE,
                undosCount = current.undosCount + GameCatalog.UNDO_PACK_QTY,
                shopPurchasesCount = current.shopPurchasesCount + 1
            )
        )
        return true
    }

    suspend fun consumeHint(): Boolean {
        val current = getOrCreate()
        if (current.hintsCount <= 0) return false
        profileDao.upsertProfile(current.copy(hintsCount = current.hintsCount - 1))
        return true
    }

    suspend fun consumeUndo(): Boolean {
        val current = getOrCreate()
        if (current.undosCount <= 0) return false
        profileDao.upsertProfile(current.copy(undosCount = current.undosCount - 1))
        return true
    }

    suspend fun claimDailyReward(): DailyRewardDay? {
        val current = getOrCreate()
        val today = currentEpochDay()
        if (today <= current.lastDailyClaimEpochDay) return null
        val nextDay = if (current.dailyClaimDay >= 7) 1 else current.dailyClaimDay + 1
        val reward = GameCatalog.dailyRewards.first { it.day == nextDay }
        profileDao.upsertProfile(
            current.copy(
                coins = current.coins + reward.coins,
                hintsCount = current.hintsCount + reward.bonusHint,
                undosCount = current.undosCount + reward.bonusUndo,
                dailyClaimDay = nextDay,
                lastDailyClaimEpochDay = today
            )
        )
        return reward
    }

    suspend fun claimMission(mission: MissionItem): MatchRewardOutcome? {
        val current = getOrCreate()
        val (newLevel, newXp) = addXp(current.level, current.xp, mission.xpReward)
        profileDao.upsertProfile(
            current.copy(
                coins = current.coins + mission.coinReward,
                level = newLevel,
                xp = newXp
            )
        )
        missionDao.upsertClaim(MissionClaimEntity(mission.id, System.currentTimeMillis()))
        return MatchRewardOutcome(mission.coinReward, mission.xpReward, current.level, newLevel)
    }

    suspend fun recordMatchResult(
        isWin: Boolean,
        isDraw: Boolean,
        isBotMatch: Boolean,
        coinsEarned: Int,
        xpEarned: Int
    ): MatchRewardOutcome {
        val current = getOrCreate()
        val (newLevel, newXp) = addXp(current.level, current.xp, xpEarned)
        profileDao.upsertProfile(
            current.copy(
                coins = current.coins + coinsEarned,
                level = newLevel,
                xp = newXp,
                totalGames = current.totalGames + 1,
                wins = current.wins + if (isWin) 1 else 0,
                losses = current.losses + if (!isWin && !isDraw) 1 else 0,
                draws = current.draws + if (isDraw) 1 else 0,
                botWinsCount = current.botWinsCount + if (isWin && isBotMatch) 1 else 0
            )
        )
        return MatchRewardOutcome(coinsEarned, xpEarned, current.level, newLevel)
    }

    suspend fun recordPuzzleSolved(
        puzzleId: String,
        coinReward: Int,
        xpReward: Int
    ): MatchRewardOutcome {
        val current = getOrCreate()
        val solved = parseCsv(current.solvedPuzzlesCsv)
        val firstSolve = puzzleId !in solved
        val finalCoins = if (firstSolve) coinReward else coinReward / 3
        val finalXp = if (firstSolve) xpReward else xpReward / 3
        val (newLevel, newXp) = addXp(current.level, current.xp, finalXp)
        profileDao.upsertProfile(
            current.copy(
                coins = current.coins + finalCoins,
                level = newLevel,
                xp = newXp,
                solvedPuzzlesCsv = (solved + puzzleId).joinToString(","),
                puzzlesSolvedCount = if (firstSolve) current.puzzlesSolvedCount + 1 else current.puzzlesSolvedCount
            )
        )
        return MatchRewardOutcome(finalCoins, finalXp, current.level, newLevel)
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        val current = getOrCreate()
        profileDao.upsertProfile(current.copy(soundEnabled = enabled))
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        val current = getOrCreate()
        profileDao.upsertProfile(current.copy(hapticsEnabled = enabled))
    }

    suspend fun setShowHintsDefault(enabled: Boolean) {
        val current = getOrCreate()
        profileDao.upsertProfile(current.copy(showHintsDefault = enabled))
    }

    suspend fun setShowCoordsDefault(enabled: Boolean) {
        val current = getOrCreate()
        profileDao.upsertProfile(current.copy(showCoordsDefault = enabled))
    }

    suspend fun addFriend(playerId: String, name: String): Boolean {
        val cleanId = playerId.trim().uppercase()
        val cleanName = name.trim().take(18).ifEmpty { "Friend $cleanId" }
        if (cleanId.length < 4) return false
        val av = GameCatalog.avatars[Random.nextInt(GameCatalog.avatars.size)].id
        val fr = GameCatalog.frames[Random.nextInt(GameCatalog.frames.size)].id
        friendDao.upsertFriend(
            FriendEntity(
                playerId = cleanId,
                displayName = cleanName,
                avatarId = av,
                frameId = fr,
                rating = Random.nextInt(950, 1550),
                addedAtMs = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun removeFriend(playerId: String) {
        friendDao.deleteFriend(playerId)
    }

    suspend fun resetAllData() {
        profileDao.clearAll()
        friendDao.clearAll()
        missionDao.clearAll()
        profileDao.upsertProfile(createDefaultProfile())
    }

    private suspend fun getOrCreate(): PlayerProfileEntity {
        return profileDao.getProfileOnce() ?: createDefaultProfile().also {
            profileDao.upsertProfile(it)
        }
    }

    private fun createDefaultProfile(): PlayerProfileEntity {
        val randomNum = Random.nextInt(100000, 999999)
        return PlayerProfileEntity(
            id = 1,
            playerName = "Royal Player",
            playerId = "RC-$randomNum",
            coins = 350,
            xp = 0,
            level = 1,
            totalGames = 0,
            wins = 0,
            losses = 0,
            draws = 0,
            hintsCount = 3,
            undosCount = 3,
            selectedAvatarId = "av_king",
            selectedFrameId = "fr_classic",
            selectedBoardId = "bd_walnut",
            selectedPieceSetId = "ps_classic",
            ownedAvatarsCsv = "av_king,av_queen",
            ownedFramesCsv = "fr_classic",
            ownedBoardsCsv = "bd_walnut",
            ownedPieceSetsCsv = "ps_classic",
            solvedPuzzlesCsv = "",
            soundEnabled = true,
            hapticsEnabled = true,
            showHintsDefault = true,
            showCoordsDefault = true,
            dailyClaimDay = 0,
            lastDailyClaimEpochDay = -1L,
            shopPurchasesCount = 0,
            botWinsCount = 0,
            puzzlesSolvedCount = 0
        )
    }

    private fun addXp(currentLevel: Int, currentXp: Int, added: Int): Pair<Int, Int> {
        var lvl = currentLevel
        var xp = currentXp + added
        while (xp >= GameCatalog.xpNeededForLevel(lvl)) {
            xp -= GameCatalog.xpNeededForLevel(lvl)
            lvl++
        }
        return lvl to xp
    }

    private fun parseCsv(csv: String): Set<String> =
        csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    private fun PlayerProfileEntity.toState(
        friends: List<FriendEntity>,
        claimedMissions: Set<String>
    ): PlayerState = PlayerState(
        playerName = playerName,
        playerId = playerId,
        coins = coins,
        xp = xp,
        level = level,
        totalGames = totalGames,
        wins = wins,
        losses = losses,
        draws = draws,
        hintsCount = hintsCount,
        undosCount = undosCount,
        selectedAvatarId = selectedAvatarId,
        selectedFrameId = selectedFrameId,
        selectedBoardId = selectedBoardId,
        selectedPieceSetId = selectedPieceSetId,
        ownedAvatars = parseCsv(ownedAvatarsCsv),
        ownedFrames = parseCsv(ownedFramesCsv),
        ownedBoards = parseCsv(ownedBoardsCsv),
        ownedPieceSets = parseCsv(ownedPieceSetsCsv),
        solvedPuzzles = parseCsv(solvedPuzzlesCsv),
        soundEnabled = soundEnabled,
        hapticsEnabled = hapticsEnabled,
        showHintsDefault = showHintsDefault,
        showCoordsDefault = showCoordsDefault,
        dailyClaimDay = dailyClaimDay,
        lastDailyClaimEpochDay = lastDailyClaimEpochDay,
        shopPurchasesCount = shopPurchasesCount,
        botWinsCount = botWinsCount,
        puzzlesSolvedCount = puzzlesSolvedCount,
        claimedMissions = claimedMissions,
        friends = friends
    )
}
