package com.example.ludo

import androidx.compose.ui.graphics.Color

enum class LudoColor(
    val shortCode: String,
    val displayName: String,
    val startIndex: Int,
    val primaryColor: Color,
    val darkColor: Color,
    val lightColor: Color,
    val cellTint: Color
) {
    RED(
        shortCode = "R",
        displayName = "Ruby Red",
        startIndex = 0,
        primaryColor = Color(0xFFE03A3E),
        darkColor = Color(0xFF961B20),
        lightColor = Color(0xFFFF7A7E),
        cellTint = Color(0xFFFAD7D7)
    ),
    GREEN(
        shortCode = "G",
        displayName = "Emerald",
        startIndex = 13,
        primaryColor = Color(0xFF1EA85B),
        darkColor = Color(0xFF0F6B38),
        lightColor = Color(0xFF6CE59E),
        cellTint = Color(0xFFD3F3DF)
    ),
    YELLOW(
        shortCode = "Y",
        displayName = "Royal Gold",
        startIndex = 26,
        primaryColor = Color(0xFFF2B705),
        darkColor = Color(0xFFA87700),
        lightColor = Color(0xFFFFE272),
        cellTint = Color(0xFFFFF2C4)
    ),
    BLUE(
        shortCode = "B",
        displayName = "Sapphire",
        startIndex = 39,
        primaryColor = Color(0xFF2374E1),
        darkColor = Color(0xFF124694),
        lightColor = Color(0xFF79B4FF),
        cellTint = Color(0xFFD2E4FD)
    );

    companion object {
        fun fromName(name: String): LudoColor =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.shortCode.equals(name, ignoreCase = true) }
                ?: RED
    }
}

enum class LudoMode(val label: String) {
    COMPUTER("VS Computer"),
    LOCAL_PASS_PLAY("Pass & Play"),
    ONLINE("Online Server")
}

enum class LudoDifficulty(val label: String, val bnLabel: String, val botTag: String) {
    EASY("Easy", "সহজ", "Apprentice"),
    MEDIUM("Medium", "মাঝারি", "Tactician"),
    HARD("Hard", "কঠিন", "Grandmaster")
}

enum class LudoPhase {
    ROLL,
    MOVE,
    GAME_OVER
}

/**
 * Relative progress step of a single Ludo token:
 * -1 = inside home yard
 * 0..50 = outer 52-cell loop (starting at color.startIndex)
 * 51..55 = private colored home stretch lane (5 cells)
 * 56 = reached center home goal!
 */
data class LudoToken(
    val id: Int,
    val color: LudoColor,
    val step: Int = -1
) {
    val isInYard: Boolean get() = step == -1
    val isHome: Boolean get() = step == 56
    val isOnBoard: Boolean get() = step in 0..55
    val isOnHomeStretch: Boolean get() = step in 51..55
}

data class LudoPlayerSlot(
    val color: LudoColor,
    val name: String,
    val avatarId: String,
    val isBot: Boolean = false,
    val uid: String = "",
    val finishRank: Int = 0
)

data class LudoMatchConfig(
    val mode: LudoMode,
    val playerCount: Int = 4,
    val playerColor: LudoColor = LudoColor.RED,
    val difficulty: LudoDifficulty = LudoDifficulty.MEDIUM,
    val onlineMatchId: String? = null
)

data class LudoMoveOutcome(
    val newPositions: Map<LudoColor, List<Int>>,
    val movedFromStep: Int,
    val movedToStep: Int,
    val capturedTokens: List<Pair<LudoColor, Int>>,
    val reachedHome: Boolean,
    val exitedYard: Boolean,
    val bonusTurn: Boolean,
    val playerFinished: Boolean,
    val summary: String
)

data class LudoOnlineState(
    val userUid: String? = null,
    val userDisplayName: String? = null,
    val userEmail: String? = null,
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val waitingRoom: LudoOnlineMatch? = null,
    val openRooms: List<LudoOnlineMatch> = emptyList()
)

data class LudoOnlineMatch(
    val id: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val maxPlayers: Int = 4,
    val playerUids: List<String> = emptyList(),
    val playerNames: List<String> = emptyList(),
    val playerAvatars: List<String> = emptyList(),
    val playerColors: List<String> = emptyList(),
    val boardState: String = LudoEngine.INITIAL_BOARD_STRING,
    val currentTurnIndex: Int = 0,
    val diceValue: Int = 0,
    val phase: String = "roll",
    val consecutiveSixes: Int = 0,
    val moveCount: Int = 0,
    val lastAction: String = "",
    val status: String = STATUS_WAITING,
    val winnerUid: String = "",
    val updatedAtMillis: Long = 0L
) {
    val isWaiting: Boolean get() = status == STATUS_WAITING
    val isActive: Boolean get() = status == STATUS_ACTIVE
    val isFinished: Boolean get() = status == STATUS_FINISHED
    val isAbandoned: Boolean get() = status == STATUS_ABANDONED

    companion object {
        const val STATUS_WAITING = "waiting"
        const val STATUS_ACTIVE = "active"
        const val STATUS_FINISHED = "finished"
        const val STATUS_ABANDONED = "abandoned"
    }
}
