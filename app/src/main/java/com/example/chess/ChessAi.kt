package com.example.chess

import kotlin.random.Random

object ChessAi {

    private const val INF = 1_000_000
    private const val MATE_SCORE = 100_000

    fun chooseBestMove(state: BoardState, difficulty: ChessDifficulty): ChessMove? {
        val legal = ChessEngine.allLegalMoves(state, state.turn)
        if (legal.isEmpty()) return null

        return when (difficulty) {
            ChessDifficulty.EASY -> chooseEasy(state, legal)
            ChessDifficulty.MEDIUM -> searchRoot(state, legal, depth = 2, jitter = 18)
            ChessDifficulty.HARD -> searchRoot(state, legal, depth = 3, jitter = 4)
        }
    }

    fun chooseHintMove(state: BoardState): ChessMove? {
        val legal = ChessEngine.allLegalMoves(state, state.turn)
        if (legal.isEmpty()) return null
        return searchRoot(state, legal, depth = 2, jitter = 0)
    }

    private fun chooseEasy(state: BoardState, legal: List<ChessMove>): ChessMove {
        val ordered = legal.sortedByDescending { move ->
            val next = ChessEngine.applyMove(state, move)
            val isMate = next.status is GameStatus.Checkmate
            val capVal = if (move.isCapture) (state.pieceAt(move.to)?.type?.value ?: 1) * 100 else 0
            (if (isMate) 5000 else 0) + capVal + Random.nextInt(0, 180)
        }
        val pickPool = ordered.take(minOf(4, ordered.size))
        return pickPool[Random.nextInt(pickPool.size)]
    }

    private fun searchRoot(
        state: BoardState,
        legal: List<ChessMove>,
        depth: Int,
        jitter: Int
    ): ChessMove {
        val maximizing = state.turn == PieceColor.WHITE
        val ordered = orderMoves(state, legal)
        var bestMove = ordered.first()
        var bestScore = if (maximizing) -INF else INF

        for (move in ordered) {
            val next = ChessEngine.applyMove(state, move)
            val score = alphaBeta(next, depth - 1, -INF, INF, !maximizing) +
                if (jitter > 0) Random.nextInt(-jitter, jitter + 1) else 0
            if (maximizing && score > bestScore) {
                bestScore = score
                bestMove = move
            } else if (!maximizing && score < bestScore) {
                bestScore = score
                bestMove = move
            }
        }
        return bestMove
    }

    private fun alphaBeta(
        state: BoardState,
        depth: Int,
        alphaInit: Int,
        betaInit: Int,
        maximizing: Boolean
    ): Int {
        when (val st = state.status) {
            is GameStatus.Checkmate -> {
                return if (st.winner == PieceColor.WHITE) MATE_SCORE + depth else -(MATE_SCORE + depth)
            }
            GameStatus.Stalemate,
            GameStatus.DrawInsufficientMaterial,
            GameStatus.DrawFiftyMove,
            GameStatus.DrawRepetition -> return 0
            else -> Unit
        }
        if (depth <= 0) return evaluate(state)

        var alpha = alphaInit
        var beta = betaInit
        val moves = orderMoves(state, ChessEngine.allLegalMoves(state, state.turn))

        if (maximizing) {
            var value = -INF
            for (move in moves) {
                val next = ChessEngine.applyMove(state, move)
                val score = alphaBeta(next, depth - 1, alpha, beta, false)
                if (score > value) value = score
                if (value > alpha) alpha = value
                if (alpha >= beta) break
            }
            return value
        } else {
            var value = INF
            for (move in moves) {
                val next = ChessEngine.applyMove(state, move)
                val score = alphaBeta(next, depth - 1, alpha, beta, true)
                if (score < value) value = score
                if (value < beta) beta = value
                if (beta <= alpha) break
            }
            return value
        }
    }

    private fun orderMoves(state: BoardState, moves: List<ChessMove>): List<ChessMove> {
        return moves.sortedByDescending { move ->
            var score = 0
            if (move.promotion != null) score += move.promotion.value * 100
            if (move.isCapture) {
                val victim = state.pieceAt(move.to)?.type?.value ?: 1
                val attacker = state.pieceAt(move.from)?.type?.value ?: 1
                score += victim * 120 - attacker * 10
            }
            if (move.isCastleKingSide || move.isCastleQueenSide) score += 60
            // Slight center push bias
            val centerDist = kotlin.math.abs(3.5 - move.to.row) + kotlin.math.abs(3.5 - move.to.col)
            score += (7 - centerDist).toInt()
            score
        }
    }

    private fun evaluate(state: BoardState): Int {
        var score = 0
        for (r in 0..7) {
            for (c in 0..7) {
                val p = state.board[r][c] ?: continue
                val rowIdx = if (p.color == PieceColor.WHITE) r else 7 - r
                val base = when (p.type) {
                    PieceType.PAWN -> 100 + PAWN_PST[rowIdx][c]
                    PieceType.KNIGHT -> 320 + KNIGHT_PST[rowIdx][c]
                    PieceType.BISHOP -> 335 + BISHOP_PST[rowIdx][c]
                    PieceType.ROOK -> 500 + ROOK_PST[rowIdx][c]
                    PieceType.QUEEN -> 900 + QUEEN_PST[rowIdx][c]
                    PieceType.KING -> KING_PST[rowIdx][c]
                }
                score += if (p.color == PieceColor.WHITE) base else -base
            }
        }
        if (state.status is GameStatus.Check) {
            score += if (state.status.color == PieceColor.WHITE) -25 else 25
        }
        return score
    }

    private val PAWN_PST = arrayOf(
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0),
        intArrayOf(50, 50, 50, 50, 50, 50, 50, 50),
        intArrayOf(10, 10, 20, 30, 30, 20, 10, 10),
        intArrayOf(5, 5, 10, 25, 25, 10, 5, 5),
        intArrayOf(0, 0, 0, 24, 24, 0, 0, 0),
        intArrayOf(5, -5, -10, 0, 0, -10, -5, 5),
        intArrayOf(5, 10, 10, -20, -20, 10, 10, 5),
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0)
    )

    private val KNIGHT_PST = arrayOf(
        intArrayOf(-50, -40, -30, -30, -30, -30, -40, -50),
        intArrayOf(-40, -20, 0, 0, 0, 0, -20, -40),
        intArrayOf(-30, 0, 12, 16, 16, 12, 0, -30),
        intArrayOf(-30, 5, 16, 22, 22, 16, 5, -30),
        intArrayOf(-30, 0, 16, 22, 22, 16, 0, -30),
        intArrayOf(-30, 5, 12, 16, 16, 12, 5, -30),
        intArrayOf(-40, -20, 0, 5, 5, 0, -20, -40),
        intArrayOf(-50, -40, -30, -30, -30, -30, -40, -50)
    )

    private val BISHOP_PST = arrayOf(
        intArrayOf(-20, -10, -10, -10, -10, -10, -10, -20),
        intArrayOf(-10, 0, 0, 0, 0, 0, 0, -10),
        intArrayOf(-10, 0, 8, 12, 12, 8, 0, -10),
        intArrayOf(-10, 5, 8, 12, 12, 8, 5, -10),
        intArrayOf(-10, 0, 12, 12, 12, 12, 0, -10),
        intArrayOf(-10, 10, 10, 10, 10, 10, 10, -10),
        intArrayOf(-10, 5, 0, 0, 0, 0, 5, -10),
        intArrayOf(-20, -10, -10, -10, -10, -10, -10, -20)
    )

    private val ROOK_PST = arrayOf(
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0),
        intArrayOf(5, 10, 10, 10, 10, 10, 10, 5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(0, 0, 0, 5, 5, 0, 0, 0)
    )

    private val QUEEN_PST = arrayOf(
        intArrayOf(-20, -10, -10, -5, -5, -10, -10, -20),
        intArrayOf(-10, 0, 0, 0, 0, 0, 0, -10),
        intArrayOf(-10, 0, 5, 5, 5, 5, 0, -10),
        intArrayOf(-5, 0, 5, 5, 5, 5, 0, -5),
        intArrayOf(0, 0, 5, 5, 5, 5, 0, -5),
        intArrayOf(-10, 5, 5, 5, 5, 5, 0, -10),
        intArrayOf(-10, 0, 5, 0, 0, 0, 0, -10),
        intArrayOf(-20, -10, -10, -5, -5, -10, -10, -20)
    )

    private val KING_PST = arrayOf(
        intArrayOf(-30, -40, -40, -50, -50, -40, -40, -30),
        intArrayOf(-30, -40, -40, -50, -50, -40, -40, -30),
        intArrayOf(-30, -40, -40, -50, -50, -40, -40, -30),
        intArrayOf(-30, -40, -40, -50, -50, -40, -40, -30),
        intArrayOf(-20, -30, -30, -40, -40, -30, -30, -20),
        intArrayOf(-10, -20, -20, -20, -20, -20, -20, -10),
        intArrayOf(20, 20, 0, 0, 0, 0, 20, 20),
        intArrayOf(20, 30, 10, 0, 0, 10, 30, 20)
    )
}
