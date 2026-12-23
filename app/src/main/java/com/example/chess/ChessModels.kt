package com.example.chess

enum class PieceColor {
    WHITE, BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val value: Int, val symbol: Char, val bnName: String) {
    PAWN(1, 'p', "Pawn"),
    KNIGHT(3, 'n', "Knight"),
    BISHOP(3, 'b', "Bishop"),
    ROOK(5, 'r', "Rook"),
    QUEEN(9, 'q', "Queen"),
    KING(0, 'k', "King")
}

data class Piece(
    val color: PieceColor,
    val type: PieceType
) {
    fun fenChar(): Char = if (color == PieceColor.WHITE) type.symbol.uppercaseChar() else type.symbol
}

data class Square(val row: Int, val col: Int) {
    fun isValid(): Boolean = row in 0..7 && col in 0..7

    fun toAlgebraic(): String {
        val file = ('a' + col)
        val rank = 8 - row
        return "$file$rank"
    }

    companion object {
        fun fromAlgebraic(s: String): Square {
            val col = s[0] - 'a'
            val row = 8 - (s[1] - '0')
            return Square(row, col)
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCapture: Boolean = false,
    val isEnPassant: Boolean = false,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false
) {
    fun uci(): String = from.toAlgebraic() + to.toAlgebraic() + (promotion?.symbol ?: "")
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
)

sealed class GameStatus {
    data object Active : GameStatus()
    data class Check(val color: PieceColor) : GameStatus()
    data class Checkmate(val winner: PieceColor) : GameStatus()
    data object Stalemate : GameStatus()
    data object DrawInsufficientMaterial : GameStatus()
    data object DrawFiftyMove : GameStatus()
    data object DrawRepetition : GameStatus()
    data class Resigned(val winner: PieceColor) : GameStatus()
    data class Timeout(val winner: PieceColor) : GameStatus()
    data class PuzzleSolved(val bonusCoins: Int, val bonusXp: Int) : GameStatus()
}

data class BoardState(
    val board: List<List<Piece?>>,
    val turn: PieceColor = PieceColor.WHITE,
    val castling: CastlingRights = CastlingRights(),
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1,
    val lastMove: ChessMove? = null,
    val capturedByWhite: List<PieceType> = emptyList(),
    val capturedByBlack: List<PieceType> = emptyList(),
    val positionCounts: Map<String, Int> = emptyMap(),
    val status: GameStatus = GameStatus.Active
) {
    fun pieceAt(sq: Square): Piece? =
        if (sq.isValid()) board[sq.row][sq.col] else null

    fun positionKey(): String {
        val sb = StringBuilder(80)
        for (r in 0..7) {
            var empty = 0
            for (c in 0..7) {
                val p = board[r][c]
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    sb.append(p.fenChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (r < 7) sb.append('/')
        }
        sb.append(' ').append(if (turn == PieceColor.WHITE) 'w' else 'b').append(' ')
        if (castling.whiteKingSide) sb.append('K')
        if (castling.whiteQueenSide) sb.append('Q')
        if (castling.blackKingSide) sb.append('k')
        if (castling.blackQueenSide) sb.append('q')
        if (!castling.whiteKingSide && !castling.whiteQueenSide &&
            !castling.blackKingSide && !castling.blackQueenSide
        ) sb.append('-')
        sb.append(' ').append(enPassantTarget?.toAlgebraic() ?: "-")
        return sb.toString()
    }
}

enum class ChessDifficulty(
    val bnName: String,
    val rating: Int,
    val coinReward: Int,
    val xpReward: Int,
    val botName: String
) {
    EASY("Easy", 850, 60, 45, "Novice Bot"),
    MEDIUM("Medium", 1300, 120, 90, "Royal Bot"),
    HARD("Hard", 1750, 220, 160, "Grandmaster Bot")
}

enum class GameMode(val bnTitle: String) {
    COMPUTER("Computer"),
    TWO_PLAYER("2 Players"),
    FRIEND_LOCAL("Friend Challenge"),
    PUZZLE("Puzzles"),
    ONLINE("Online")
}

data class PuzzleDefinition(
    val id: String,
    val titleBn: String,
    val objectiveBn: String,
    val hintBn: String,
    val fen: String,
    val solutionMoves: List<String>, // alternating player, forced opponent reply, player...
    val coinReward: Int,
    val xpReward: Int,
    val difficultyBn: String
)

enum class MoveQuality(val symbol: String, val label: String) {
    BRILLIANT("!!", "Brilliant"),
    GREAT("!", "Great"),
    BEST("★", "Best"),
    INACCURACY("?!", "Inaccuracy"),
    BLUNDER("??", "Blunder")
}
