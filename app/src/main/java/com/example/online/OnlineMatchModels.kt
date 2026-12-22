package com.example.online

import androidx.annotation.Keep
import com.example.chess.ChessEngine
import com.example.chess.PieceColor
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class OnlineMatch(
    @DocumentId
    val id: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val hostAvatarId: String = "av_crown",
    val guestUid: String = "",
    val guestName: String = "",
    val guestAvatarId: String = "av_knight",
    val playerUids: List<String> = emptyList(),
    val fen: String = ChessEngine.STARTING_FEN,
    val turn: String = "WHITE",
    val status: String = STATUS_WAITING,
    val winnerUid: String = "",
    val lastMoveUci: String = "",
    val moveCount: Int = 0,
    val timeControlSeconds: Int = 600,
    val updatedAtMillis: Long = 0L
) {
    val isWaiting: Boolean get() = status == STATUS_WAITING
    val isActive: Boolean get() = status == STATUS_ACTIVE
    val isTerminal: Boolean get() = status in TERMINAL_STATUSES

    fun playerColorFor(uid: String): PieceColor =
        if (uid == hostUid) PieceColor.WHITE else PieceColor.BLACK

    fun opponentNameFor(uid: String): String =
        if (uid == hostUid) guestName.ifBlank { "Opponent" } else hostName.ifBlank { "Host" }

    fun opponentAvatarFor(uid: String): String =
        if (uid == hostUid) guestAvatarId.ifBlank { "av_knight" } else hostAvatarId.ifBlank { "av_crown" }

    companion object {
        const val STATUS_WAITING = "waiting"
        const val STATUS_ACTIVE = "active"
        const val STATUS_CHECKMATE = "checkmate"
        const val STATUS_STALEMATE = "stalemate"
        const val STATUS_DRAW = "draw"
        const val STATUS_RESIGNED = "resigned"
        const val STATUS_ABANDONED = "abandoned"

        val TERMINAL_STATUSES = setOf(
            STATUS_CHECKMATE,
            STATUS_STALEMATE,
            STATUS_DRAW,
            STATUS_RESIGNED,
            STATUS_ABANDONED
        )

        fun fromSnapshot(doc: DocumentSnapshot): OnlineMatch? {
            if (!doc.exists()) return null
            val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
            @Suppress("UNCHECKED_CAST")
            val uids = (data["playerUids"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val updatedTs = data["updatedAt"] as? com.google.firebase.Timestamp
            return OnlineMatch(
                id = doc.id,
                hostUid = (data["hostUid"] as? String).orEmpty(),
                hostName = (data["hostName"] as? String).orEmpty(),
                hostAvatarId = (data["hostAvatarId"] as? String).orEmpty().ifBlank { "av_crown" },
                guestUid = (data["guestUid"] as? String).orEmpty(),
                guestName = (data["guestName"] as? String).orEmpty(),
                guestAvatarId = (data["guestAvatarId"] as? String).orEmpty(),
                playerUids = uids,
                fen = (data["fen"] as? String).orEmpty().ifBlank { ChessEngine.STARTING_FEN },
                turn = (data["turn"] as? String).orEmpty().ifBlank { "WHITE" },
                status = (data["status"] as? String).orEmpty().ifBlank { STATUS_WAITING },
                winnerUid = (data["winnerUid"] as? String).orEmpty(),
                lastMoveUci = (data["lastMoveUci"] as? String).orEmpty(),
                moveCount = (data["moveCount"] as? Number)?.toInt() ?: 0,
                timeControlSeconds = (data["timeControlSeconds"] as? Number)?.toInt() ?: 600,
                updatedAtMillis = updatedTs?.toDate()?.time ?: 0L
            )
        }
    }
}

data class OnlineUserInfo(
    val uid: String,
    val displayName: String,
    val email: String
)

data class OnlineHubState(
    val user: OnlineUserInfo? = null,
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val waitingRoom: OnlineMatch? = null,
    val openRooms: List<OnlineMatch> = emptyList()
)
