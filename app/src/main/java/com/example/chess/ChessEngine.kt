package com.example.chess

import kotlin.math.abs

object ChessEngine {

    const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    fun initialState(): BoardState = fromFen(STARTING_FEN)

    fun fromFen(fen: String): BoardState {
        val parts = fen.trim().split(" ")
        val boardRows = parts[0].split("/")
        val board = MutableList(8) { MutableList<Piece?>(8) { null } }

        for (r in 0..7) {
            var c = 0
            for (ch in boardRows[r]) {
                if (ch.isDigit()) {
                    c += ch - '0'
                } else {
                    val color = if (ch.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
                    val type = when (ch.lowercaseChar()) {
                        'p' -> PieceType.PAWN
                        'n' -> PieceType.KNIGHT
                        'b' -> PieceType.BISHOP
                        'r' -> PieceType.ROOK
                        'q' -> PieceType.QUEEN
                        else -> PieceType.KING
                    }
                    board[r][c] = Piece(color, type)
                    c++
                }
            }
        }

        val turn = if (parts.getOrNull(1) == "b") PieceColor.BLACK else PieceColor.WHITE
        val castleStr = parts.getOrNull(2) ?: "-"
        val castling = CastlingRights(
            whiteKingSide = 'K' in castleStr,
            whiteQueenSide = 'Q' in castleStr,
            blackKingSide = 'k' in castleStr,
            blackQueenSide = 'q' in castleStr
        )
        val epStr = parts.getOrNull(3) ?: "-"
        val enPassant = if (epStr != "-" && epStr.length == 2) Square.fromAlgebraic(epStr) else null
        val halfMove = parts.getOrNull(4)?.toIntOrNull() ?: 0
        val fullMove = parts.getOrNull(5)?.toIntOrNull() ?: 1

        val base = BoardState(
            board = board.map { it.toList() },
            turn = turn,
            castling = castling,
            enPassantTarget = enPassant,
            halfMoveClock = halfMove,
            fullMoveNumber = fullMove
        )
        val key = base.positionKey()
        val withCounts = base.copy(positionCounts = mapOf(key to 1))
        return withCounts.copy(status = evaluateStatus(withCounts))
    }

    fun toFen(state: BoardState): String =
        "${state.positionKey()} ${state.halfMoveClock} ${state.fullMoveNumber}"

    fun legalMovesFrom(state: BoardState, from: Square): List<ChessMove> {
        val piece = state.pieceAt(from) ?: return emptyList()
        if (piece.color != state.turn) return emptyList()
        return pseudoLegalMovesFrom(state, from, piece).filter { move ->
            val next = applyMoveRaw(state, move)
            !isKingInCheck(next.board, piece.color)
        }
    }

    fun allLegalMoves(state: BoardState, color: PieceColor = state.turn): List<ChessMove> {
        val moves = mutableListOf<ChessMove>()
        for (r in 0..7) {
            for (c in 0..7) {
                val sq = Square(r, c)
                val p = state.board[r][c] ?: continue
                if (p.color != color) continue
                for (move in pseudoLegalMovesFrom(state, sq, p)) {
                    val next = applyMoveRaw(state, move)
                    if (!isKingInCheck(next.board, color)) {
                        moves.add(move)
                    }
                }
            }
        }
        return moves
    }

    fun applyMove(state: BoardState, move: ChessMove): BoardState {
        val raw = applyMoveRaw(state, move)
        val movedPiece = state.pieceAt(move.from) ?: return state
        val capturedPiece = when {
            move.isEnPassant -> Piece(movedPiece.color.opposite(), PieceType.PAWN)
            else -> state.pieceAt(move.to)
        }

        val capWhite = if (movedPiece.color == PieceColor.WHITE && capturedPiece != null) {
            state.capturedByWhite + capturedPiece.type
        } else {
            state.capturedByWhite
        }
        val capBlack = if (movedPiece.color == PieceColor.BLACK && capturedPiece != null) {
            state.capturedByBlack + capturedPiece.type
        } else {
            state.capturedByBlack
        }

        val halfClock = if (movedPiece.type == PieceType.PAWN || capturedPiece != null) {
            0
        } else {
            state.halfMoveClock + 1
        }
        val fullNum = if (state.turn == PieceColor.BLACK) state.fullMoveNumber + 1 else state.fullMoveNumber

        val partial = raw.copy(
            lastMove = move,
            capturedByWhite = capWhite,
            capturedByBlack = capBlack,
            halfMoveClock = halfClock,
            fullMoveNumber = fullNum
        )
        val key = partial.positionKey()
        val newCounts = state.positionCounts.toMutableMap()
        newCounts[key] = (newCounts[key] ?: 0) + 1
        val withCounts = partial.copy(positionCounts = newCounts)
        return withCounts.copy(status = evaluateStatus(withCounts))
    }

    fun isPromotionMove(state: BoardState, from: Square, to: Square): Boolean {
        val p = state.pieceAt(from) ?: return false
        return p.type == PieceType.PAWN && ((p.color == PieceColor.WHITE && to.row == 0) ||
            (p.color == PieceColor.BLACK && to.row == 7))
    }

    fun findKing(board: List<List<Piece?>>, color: PieceColor): Square? {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c]
                if (p != null && p.color == color && p.type == PieceType.KING) {
                    return Square(r, c)
                }
            }
        }
        return null
    }

    fun isKingInCheck(board: List<List<Piece?>>, color: PieceColor): Boolean {
        val kingSq = findKing(board, color) ?: return false
        return isSquareAttacked(board, kingSq, color.opposite())
    }

    fun isSquareAttacked(board: List<List<Piece?>>, target: Square, byColor: PieceColor): Boolean {
        // Pawn attacks
        val pawnRow = if (byColor == PieceColor.WHITE) target.row + 1 else target.row - 1
        if (pawnRow in 0..7) {
            for (dc in listOf(-1, 1)) {
                val pc = target.col + dc
                if (pc in 0..7) {
                    val p = board[pawnRow][pc]
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
                }
            }
        }

        // Knight attacks
        for ((dr, dc) in KNIGHT_OFFSETS) {
            val r = target.row + dr
            val c = target.col + dc
            if (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }

        // King attacks
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = target.row + dr
                val c = target.col + dc
                if (r in 0..7 && c in 0..7) {
                    val p = board[r][c]
                    if (p != null && p.color == byColor && p.type == PieceType.KING) return true
                }
            }
        }

        // Diagonal sliding (Bishop, Queen)
        for ((dr, dc) in DIAGONAL_DIRS) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        // Orthogonal sliding (Rook, Queen)
        for ((dr, dc) in ORTHOGONAL_DIRS) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        return false
    }

    fun materialAdvantage(capturedByWhite: List<PieceType>, capturedByBlack: List<PieceType>): Int {
        return capturedByWhite.sumOf { it.value } - capturedByBlack.sumOf { it.value }
    }

    private fun evaluateStatus(state: BoardState): GameStatus {
        val inCheck = isKingInCheck(state.board, state.turn)
        val legal = allLegalMoves(state, state.turn)

        if (legal.isEmpty()) {
            return if (inCheck) GameStatus.Checkmate(state.turn.opposite()) else GameStatus.Stalemate
        }
        if (isInsufficientMaterial(state.board)) {
            return GameStatus.DrawInsufficientMaterial
        }
        if (state.halfMoveClock >= 100) {
            return GameStatus.DrawFiftyMove
        }
        val key = state.positionKey()
        if ((state.positionCounts[key] ?: 0) >= 3) {
            return GameStatus.DrawRepetition
        }
        return if (inCheck) GameStatus.Check(state.turn) else GameStatus.Active
    }

    private fun isInsufficientMaterial(board: List<List<Piece?>>): Boolean {
        val minorWhite = mutableListOf<Pair<PieceType, Int>>()
        val minorBlack = mutableListOf<Pair<PieceType, Int>>()
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c] ?: continue
                when (p.type) {
                    PieceType.PAWN, PieceType.ROOK, PieceType.QUEEN -> return false
                    PieceType.KING -> Unit
                    PieceType.BISHOP, PieceType.KNIGHT -> {
                        val sqColor = (r + c) % 2
                        if (p.color == PieceColor.WHITE) minorWhite.add(p.type to sqColor)
                        else minorBlack.add(p.type to sqColor)
                    }
                }
            }
        }
        if (minorWhite.isEmpty() && minorBlack.isEmpty()) return true
        if (minorWhite.size == 1 && minorBlack.isEmpty()) return true
        if (minorBlack.size == 1 && minorWhite.isEmpty()) return true
        if (minorWhite.size == 1 && minorBlack.size == 1 &&
            minorWhite[0].first == PieceType.BISHOP &&
            minorBlack[0].first == PieceType.BISHOP &&
            minorWhite[0].second == minorBlack[0].second
        ) return true
        return false
    }

    private fun applyMoveRaw(state: BoardState, move: ChessMove): BoardState {
        val grid = state.board.map { it.toMutableList() }
        val piece = grid[move.from.row][move.from.col] ?: return state

        grid[move.from.row][move.from.col] = null
        if (move.isEnPassant) {
            val capturedRow = if (piece.color == PieceColor.WHITE) move.to.row + 1 else move.to.row - 1
            grid[capturedRow][move.to.col] = null
        }

        val placedPiece = if (move.promotion != null) Piece(piece.color, move.promotion) else piece
        grid[move.to.row][move.to.col] = placedPiece

        if (move.isCastleKingSide) {
            val r = move.from.row
            grid[r][5] = grid[r][7]
            grid[r][7] = null
        } else if (move.isCastleQueenSide) {
            val r = move.from.row
            grid[r][3] = grid[r][0]
            grid[r][0] = null
        }

        var c = state.castling
        if (piece.type == PieceType.KING) {
            c = if (piece.color == PieceColor.WHITE) {
                c.copy(whiteKingSide = false, whiteQueenSide = false)
            } else {
                c.copy(blackKingSide = false, blackQueenSide = false)
            }
        }
        if (move.from == Square(7, 0) || move.to == Square(7, 0)) c = c.copy(whiteQueenSide = false)
        if (move.from == Square(7, 7) || move.to == Square(7, 7)) c = c.copy(whiteKingSide = false)
        if (move.from == Square(0, 0) || move.to == Square(0, 0)) c = c.copy(blackQueenSide = false)
        if (move.from == Square(0, 7) || move.to == Square(0, 7)) c = c.copy(blackKingSide = false)

        val newEp = if (piece.type == PieceType.PAWN && abs(move.to.row - move.from.row) == 2) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else null

        return state.copy(
            board = grid.map { it.toList() },
            turn = piece.color.opposite(),
            castling = c,
            enPassantTarget = newEp
        )
    }

    private fun pseudoLegalMovesFrom(state: BoardState, from: Square, piece: Piece): List<ChessMove> {
        val result = mutableListOf<ChessMove>()
        val color = piece.color
        val enemy = color.opposite()

        when (piece.type) {
            PieceType.PAWN -> {
                val dir = if (color == PieceColor.WHITE) -1 else 1
                val startRow = if (color == PieceColor.WHITE) 6 else 1
                val promoRow = if (color == PieceColor.WHITE) 0 else 7

                val oneStep = Square(from.row + dir, from.col)
                if (oneStep.isValid() && state.pieceAt(oneStep) == null) {
                    if (oneStep.row == promoRow) {
                        for (pt in PROMOTION_TYPES) {
                            result.add(ChessMove(from, oneStep, promotion = pt))
                        }
                    } else {
                        result.add(ChessMove(from, oneStep))
                    }
                    val twoStep = Square(from.row + dir * 2, from.col)
                    if (from.row == startRow && twoStep.isValid() && state.pieceAt(twoStep) == null) {
                        result.add(ChessMove(from, twoStep))
                    }
                }

                for (dc in listOf(-1, 1)) {
                    val diag = Square(from.row + dir, from.col + dc)
                    if (!diag.isValid()) continue
                    val target = state.pieceAt(diag)
                    if (target != null && target.color == enemy) {
                        if (diag.row == promoRow) {
                            for (pt in PROMOTION_TYPES) {
                                result.add(ChessMove(from, diag, promotion = pt, isCapture = true))
                            }
                        } else {
                            result.add(ChessMove(from, diag, isCapture = true))
                        }
                    } else if (state.enPassantTarget == diag) {
                        result.add(ChessMove(from, diag, isCapture = true, isEnPassant = true))
                    }
                }
            }

            PieceType.KNIGHT -> {
                for ((dr, dc) in KNIGHT_OFFSETS) {
                    val to = Square(from.row + dr, from.col + dc)
                    if (!to.isValid()) continue
                    val target = state.pieceAt(to)
                    if (target == null) {
                        result.add(ChessMove(from, to))
                    } else if (target.color == enemy) {
                        result.add(ChessMove(from, to, isCapture = true))
                    }
                }
            }

            PieceType.BISHOP -> addSlidingMoves(state, from, color, DIAGONAL_DIRS, result)
            PieceType.ROOK -> addSlidingMoves(state, from, color, ORTHOGONAL_DIRS, result)
            PieceType.QUEEN -> addSlidingMoves(state, from, color, ALL_DIRS, result)

            PieceType.KING -> {
                for ((dr, dc) in ALL_DIRS) {
                    val to = Square(from.row + dr, from.col + dc)
                    if (!to.isValid()) continue
                    val target = state.pieceAt(to)
                    if (target == null) {
                        result.add(ChessMove(from, to))
                    } else if (target.color == enemy) {
                        result.add(ChessMove(from, to, isCapture = true))
                    }
                }

                // Castling
                if (!isKingInCheck(state.board, color)) {
                    val row = if (color == PieceColor.WHITE) 7 else 0
                    val canKing = if (color == PieceColor.WHITE) state.castling.whiteKingSide else state.castling.blackKingSide
                    val canQueen = if (color == PieceColor.WHITE) state.castling.whiteQueenSide else state.castling.blackQueenSide

                    if (canKing && from == Square(row, 4) &&
                        state.board[row][5] == null && state.board[row][6] == null &&
                        state.board[row][7]?.type == PieceType.ROOK &&
                        state.board[row][7]?.color == color &&
                        !isSquareAttacked(state.board, Square(row, 5), enemy) &&
                        !isSquareAttacked(state.board, Square(row, 6), enemy)
                    ) {
                        result.add(ChessMove(from, Square(row, 6), isCastleKingSide = true))
                    }

                    if (canQueen && from == Square(row, 4) &&
                        state.board[row][3] == null && state.board[row][2] == null && state.board[row][1] == null &&
                        state.board[row][0]?.type == PieceType.ROOK &&
                        state.board[row][0]?.color == color &&
                        !isSquareAttacked(state.board, Square(row, 3), enemy) &&
                        !isSquareAttacked(state.board, Square(row, 2), enemy)
                    ) {
                        result.add(ChessMove(from, Square(row, 2), isCastleQueenSide = true))
                    }
                }
            }
        }
        return result
    }

    private fun addSlidingMoves(
        state: BoardState,
        from: Square,
        color: PieceColor,
        dirs: List<Pair<Int, Int>>,
        out: MutableList<ChessMove>
    ) {
        val enemy = color.opposite()
        for ((dr, dc) in dirs) {
            var r = from.row + dr
            var c = from.col + dc
            while (r in 0..7 && c in 0..7) {
                val target = state.board[r][c]
                val to = Square(r, c)
                if (target == null) {
                    out.add(ChessMove(from, to))
                } else {
                    if (target.color == enemy) {
                        out.add(ChessMove(from, to, isCapture = true))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
    }

    val PROMOTION_TYPES = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)

    private val KNIGHT_OFFSETS = listOf(
        -2 to -1, -2 to 1, -1 to -2, -1 to 2,
        1 to -2, 1 to 2, 2 to -1, 2 to 1
    )
    private val DIAGONAL_DIRS = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
    private val ORTHOGONAL_DIRS = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val ALL_DIRS = DIAGONAL_DIRS + ORTHOGONAL_DIRS
}
