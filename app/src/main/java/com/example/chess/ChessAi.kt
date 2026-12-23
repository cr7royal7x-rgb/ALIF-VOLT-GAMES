package com.example.chess

import kotlin.math.abs
import kotlin.random.Random

data class HintResult(
    val move: ChessMove,
    val evalText: String,
    val sourceLabel: String
)

/**
 * High-speed Grandmaster-inspired chess engine using:
 * - Primitive IntArray(64) board with make/unmake move stack (zero GC per node)
 * - Zobrist hashing + Transposition Table (EXACT / LOWER / UPPER)
 * - Iterative Deepening Negamax Alpha-Beta with Principal Variation ordering
 * - Quiescence Search (captures + promotions) to prevent horizon blunders
 * - Killer moves & History heuristic
 * - Tapered Middlegame/Endgame PeSTO-style Piece-Square evaluation + King safety + Pawn structure
 * - Grandmaster Opening Book for sharp early theory
 */
object ChessAi {

    private const val INF = 1_000_000
    private const val MATE_SCORE = 100_000
    private const val MATE_THRESHOLD = 90_000

    // Piece encoding: 0 = empty, 1..6 = White P,N,B,R,Q,K, 9..14 = Black p,n,b,r,q,k
    private const val EMPTY = 0
    private const val WP = 1; private const val WN = 2; private const val WB = 3
    private const val WR = 4; private const val WQ = 5; private const val WK = 6
    private const val BP = 9; private const val BN = 10; private const val BB = 11
    private const val BR = 12; private const val BQ = 13; private const val BK = 14

    private fun pieceTypeOf(p: Int): Int = p and 7
    private fun pieceColorOf(p: Int): Int = (p ushr 3) and 1 // 0 = white, 1 = black
    private fun makePiece(color: Int, type: Int): Int = (color shl 3) or type

    // Move flags encoded in Int:
    // bits 0..5: from (0..63)
    // bits 6..11: to (0..63)
    // bits 12..14: promoType (0 or 2..5)
    // bit 15: isCapture
    // bit 16: isEp
    // bit 17: isCastle
    private fun encodeMove(
        from: Int,
        to: Int,
        promo: Int = 0,
        isCap: Boolean = false,
        isEp: Boolean = false,
        isCastle: Boolean = false
    ): Int = from or (to shl 6) or (promo shl 12) or
        (if (isCap) 1 shl 15 else 0) or
        (if (isEp) 1 shl 16 else 0) or
        (if (isCastle) 1 shl 17 else 0)

    private fun mFrom(m: Int) = m and 63
    private fun mTo(m: Int) = (m ushr 6) and 63
    private fun mPromo(m: Int) = (m ushr 12) and 7
    private fun mIsCap(m: Int) = (m and (1 shl 15)) != 0
    private fun mIsEp(m: Int) = (m and (1 shl 16)) != 0
    private fun mIsCastle(m: Int) = (m and (1 shl 17)) != 0

    // Castling bits: 1=WK, 2=WQ, 4=BK, 8=BQ
    private const val CASTLE_WK = 1
    private const val CASTLE_WQ = 2
    private const val CASTLE_BK = 4
    private const val CASTLE_BQ = 8

    // Transposition Table
    private const val TT_SIZE = 1 shl 17 // 131,072 entries
    private const val TT_MASK = TT_SIZE - 1
    private const val TT_EXACT = 0
    private const val TT_ALPHA = 1 // upper bound
    private const val TT_BETA = 2  // lower bound

    private val ZOBRIST_PIECE = Array(16) { LongArray(64) }
    private val ZOBRIST_CASTLE = LongArray(16)
    private val ZOBRIST_EP = LongArray(65)
    private val ZOBRIST_SIDE: Long

    init {
        val rng = Random(20261222L)
        for (p in 0..15) for (sq in 0..63) ZOBRIST_PIECE[p][sq] = rng.nextLong()
        for (c in 0..15) ZOBRIST_CASTLE[c] = rng.nextLong()
        for (e in 0..64) ZOBRIST_EP[e] = rng.nextLong()
        ZOBRIST_SIDE = rng.nextLong()
    }

    private val KNIGHT_OFFSETS = arrayOf(
        intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, -2), intArrayOf(-1, 2),
        intArrayOf(1, -2), intArrayOf(1, 2), intArrayOf(2, -1), intArrayOf(2, 1)
    )
    private val KING_OFFSETS = arrayOf(
        intArrayOf(-1, -1), intArrayOf(-1, 0), intArrayOf(-1, 1),
        intArrayOf(0, -1), intArrayOf(0, 1),
        intArrayOf(1, -1), intArrayOf(1, 0), intArrayOf(1, 1)
    )
    private val BISHOP_DIRS = arrayOf(intArrayOf(-1, -1), intArrayOf(-1, 1), intArrayOf(1, -1), intArrayOf(1, 1))
    private val ROOK_DIRS = arrayOf(intArrayOf(-1, 0), intArrayOf(1, 0), intArrayOf(0, -1), intArrayOf(0, 1))

    // GM Opening Book (FEN key -> list of top-theory UCI moves)
    private val OPENING_BOOK: Map<String, List<String>> = mapOf(
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -" to listOf("e2e4", "d2d4", "c2c4", "g1f3"),
        // Responses to 1. e4
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq -" to listOf("c7c5", "e7e5", "e7e6", "c7c6"),
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3" to listOf("c7c5", "e7e5", "e7e6", "c7c6"),
        // Responses to 1. d4
        "rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR b KQkq -" to listOf("g8f6", "d7d5", "e7e6"),
        "rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR b KQkq d3" to listOf("g8f6", "d7d5", "e7e6"),
        // Responses to 1. c4 / 1. Nf3
        "rnbqkbnr/pppppppp/8/8/2P5/8/PP1PPPPP/RNBQKBNR b KQkq -" to listOf("e7e5", "g8f6", "c7c5"),
        "rnbqkbnr/pppppppp/8/8/2P5/8/PP1PPPPP/RNBQKBNR b KQkq c3" to listOf("e7e5", "g8f6", "c7c5"),
        "rnbqkbnr/pppppppp/8/8/8/5N2/PPPPPPPP/RNBQKB1R b KQkq -" to listOf("d7d5", "g8f6", "c7c5"),
        // 1. e4 e5
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to listOf("g1f3", "b1c3", "f1c4"),
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6" to listOf("g1f3", "b1c3", "f1c4"),
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq -" to listOf("b8c6", "g8f6"),
        "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq -" to listOf("f1b5", "f1c4", "d2d4"),
        "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R b KQkq -" to listOf("f8c5", "g8f6"),
        "r1bqkbnr/pppp1ppp/2n5/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R b KQkq -" to listOf("a7a6", "g8f6"),
        "r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq -" to listOf("c2c3", "d2d3", "b2b4"),
        "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq -" to listOf("d2d3", "b1c3", "f3g5"),
        // 1. e4 c5 (Sicilian)
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to listOf("g1f3", "b1c3", "c2c3"),
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq c6" to listOf("g1f3", "b1c3", "c2c3"),
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq -" to listOf("d7d6", "b8c6", "e7e6"),
        "rnbqkbnr/pp2pppp/3p4/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq -" to listOf("d2d4", "f1b5"),
        "rnbqkbnr/pp2pppp/3p4/2p5/3PP3/5N2/PPP2PPP/RNBQKB1R b KQkq -" to listOf("c5d4"),
        "rnbqkbnr/pp2pppp/3p4/2p5/3PP3/5N2/PPP2PPP/RNBQKB1R b KQkq d3" to listOf("c5d4"),
        "rnbqkbnr/pp2pppp/3p4/8/3pP3/5N2/PPP2PPP/RNBQKB1R w KQkq -" to listOf("f3d4"),
        "rnbqkbnr/pp2pppp/3p4/8/3NP3/8/PPP2PPP/RNBQKB1R b KQkq -" to listOf("g8f6"),
        "rnbqkb1r/pp2pppp/3p1n2/8/3NP3/8/PPP2PPP/RNBQKB1R w KQkq -" to listOf("b1c3"),
        "rnbqkb1r/pp2pppp/3p1n2/8/3NP3/2N5/PPP2PPP/R1BQKB1R b KQkq -" to listOf("a7a6", "g7g6", "e7e6", "b8c6"),
        // 1. e4 e6 (French)
        "rnbqkbnr/pppp1ppp/4p3/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to listOf("d2d4"),
        "rnbqkbnr/pppp1ppp/4p3/8/3PP3/8/PPP2PPP/RNBQKBNR b KQkq -" to listOf("d7d5"),
        "rnbqkbnr/pppp1ppp/4p3/8/3PP3/8/PPP2PPP/RNBQKBNR b KQkq d3" to listOf("d7d5"),
        "rnbqkbnr/ppp2ppp/4p3/3p4/3PP3/8/PPP2PPP/RNBQKBNR w KQkq -" to listOf("b1c3", "b1d2", "e4e5"),
        // 1. e4 c6 (Caro-Kann)
        "rnbqkbnr/pp1ppppp/2p5/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to listOf("d2d4"),
        "rnbqkbnr/pp1ppppp/2p5/8/3PP3/8/PPP2PPP/RNBQKBNR b KQkq -" to listOf("d7d5"),
        "rnbqkbnr/pp1ppppp/2p5/8/3PP3/8/PPP2PPP/RNBQKBNR b KQkq d3" to listOf("d7d5"),
        "rnbqkbnr/pp2pppp/2p5/3p4/3PP3/8/PPP2PPP/RNBQKBNR w KQkq -" to listOf("b1c3", "e4e5", "e4d5"),
        // 1. d4 d5 (QGD / Slav)
        "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w KQkq -" to listOf("c2c4", "g1f3", "c1f4"),
        "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w KQkq d6" to listOf("c2c4", "g1f3", "c1f4"),
        "rnbqkbnr/ppp1pppp/8/3p4/2PP4/8/PP2PPPP/RNBQKBNR b KQkq -" to listOf("e7e6", "c7c6", "d5c4"),
        "rnbqkbnr/ppp1pppp/8/3p4/2PP4/8/PP2PPPP/RNBQKBNR b KQkq c3" to listOf("e7e6", "c7c6", "d5c4"),
        // 1. d4 Nf6
        "rnbqkb1r/pppppppp/5n2/8/3P4/8/PPP1PPPP/RNBQKBNR w KQkq -" to listOf("c2c4", "g1f3", "c1f4"),
        "rnbqkb1r/pppppppp/5n2/8/2PP4/8/PP2PPPP/RNBQKBNR b KQkq -" to listOf("e7e6", "g7g6", "d7d5"),
        "rnbqkb1r/pppppppp/5n2/8/2PP4/8/PP2PPPP/RNBQKBNR b KQkq c3" to listOf("e7e6", "g7g6", "d7d5"),
        "rnbqkb1r/pppppp1p/5np1/8/2PP4/8/PP2PPPP/RNBQKBNR w KQkq -" to listOf("b1c3", "g1f3"),
        "rnbqkb1r/pppppp1p/5np1/8/2PP4/2N5/PP2PPPP/R1BQKBNR b KQkq -" to listOf("f8g7", "d7d5")
    )

    fun chooseBestMove(state: BoardState, difficulty: ChessDifficulty): ChessMove? {
        val legal = ChessEngine.allLegalMoves(state, state.turn)
        if (legal.isEmpty()) return null

        return when (difficulty) {
            ChessDifficulty.EASY -> chooseEasy(state, legal)
            ChessDifficulty.MEDIUM -> {
                val res = EngineSession(state, timeLimitMs = 280L, maxDepth = 4).search()
                if (res != null && Random.nextFloat() < 0.85f) {
                    res.move
                } else {
                    val pool = legal.sortedByDescending { m ->
                        (if (m.isCapture) 200 else 0) + Random.nextInt(0, 120)
                    }
                    pool.first()
                }
            }
            ChessDifficulty.HARD -> {
                lookupBookMove(state, legal)?.let { return it }
                EngineSession(state, timeLimitMs = 850L, maxDepth = 8).search()?.move ?: legal.first()
            }
        }
    }

    fun chooseHintMove(state: BoardState): ChessMove? = analyzeBestMove(state)?.move

    /**
     * Grandmaster-depth analysis for the Hint lightbulb button.
     * Runs safely on Dispatchers.Default with a deep iterative deepening search.
     */
    fun analyzeBestMove(state: BoardState): HintResult? {
        val legal = ChessEngine.allLegalMoves(state, state.turn)
        if (legal.isEmpty()) return null

        // Check immediate mate-in-1 first so hints are 100% instant & exact
        for (move in legal) {
            val next = ChessEngine.applyMove(state, move)
            if (next.status is GameStatus.Checkmate) {
                return HintResult(move, "Mate in 1", "Forced Mate")
            }
        }

        // Opening theory book check
        if (state.fullMoveNumber <= 8) {
            val bookMove = lookupBookMove(state, legal)
            if (bookMove != null) {
                return HintResult(bookMove, "Theory Book", "GM Book")
            }
        }

        // Full iterative deepening GM engine search
        val session = EngineSession(state, timeLimitMs = 1150L, maxDepth = 9)
        val result = session.search() ?: return HintResult(legal.first(), "Best", "Engine")
        val whitePerspective = if (state.turn == PieceColor.WHITE) result.score else -result.score
        val evalText = formatEval(result.score, whitePerspective)
        val source = "Depth ${result.depth}"
        return HintResult(result.move, evalText, source)
    }

    /**
     * Fast real evaluation-based move badge classifier (runs on Dispatchers.Default).
     * Returns Brilliant (!!), Great (!), Best (★), Inaccuracy (?!), Blunder (??), or null.
     */
    fun classifyMove(before: BoardState, move: ChessMove, after: BoardState): MoveQuality? {
        if (after.status is GameStatus.Checkmate) return MoveQuality.BRILLIANT
        val isCheck = after.status is GameStatus.Check
        val mover = before.turn

        // Quick search before the move to find the engine's reference score
        val bestBefore = EngineSession(before, timeLimitMs = 95L, maxDepth = 3).search() ?: return null
        val bestScore = bestBefore.score // from mover perspective
        val playedBest = bestBefore.move.from == move.from && bestBefore.move.to == move.to &&
            bestBefore.move.promotion == move.promotion

        // Quick search after the move from opponent perspective, negated back to mover perspective
        val afterSearch = EngineSession(after, timeLimitMs = 90L, maxDepth = 3).search()
        val afterScore = if (afterSearch != null) -afterSearch.score else {
            when (after.status) {
                is GameStatus.Checkmate -> MATE_SCORE
                is GameStatus.Stalemate,
                is GameStatus.DrawInsufficientMaterial,
                is GameStatus.DrawFiftyMove,
                is GameStatus.DrawRepetition -> 0
                else -> bestScore
            }
        }

        val drop = bestScore - afterScore
        val capturedPiece = before.pieceAt(move.to)
        val movedPiece = before.pieceAt(move.from)
        val materialSac = movedPiece != null && (capturedPiece == null || movedPiece.type.value > capturedPiece.type.value + 1)

        return when {
            afterScore >= MATE_THRESHOLD -> MoveQuality.BRILLIANT
            (playedBest && isCheck && materialSac && afterScore > 120) -> MoveQuality.BRILLIANT
            (playedBest && (isCheck || capturedPiece != null) && afterScore > 100) -> MoveQuality.GREAT
            drop >= 280 -> MoveQuality.BLUNDER
            drop >= 145 -> MoveQuality.INACCURACY
            playedBest && before.fullMoveNumber >= 2 -> MoveQuality.BEST
            else -> null
        }
    }

    private fun lookupBookMove(state: BoardState, legal: List<ChessMove>): ChessMove? {
        val key = state.positionKey()
        val ucis = OPENING_BOOK[key] ?: return null
        val matching = ucis.mapNotNull { uci -> legal.firstOrNull { it.uci().equals(uci, true) } }
        return if (matching.isNotEmpty()) matching[0] else null
    }

    private fun formatEval(sideScore: Int, whiteScore: Int): String {
        if (abs(sideScore) >= MATE_THRESHOLD) {
            val plies = (MATE_SCORE - abs(sideScore)).coerceAtLeast(1)
            val movesToMate = (plies + 1) / 2
            return if (sideScore > 0) "Mate in $movesToMate" else "Defend M$movesToMate"
        }
        val pawns = whiteScore / 100.0
        val sign = if (pawns >= 0) "+" else ""
        return "$sign${String.format(java.util.Locale.US, "%.1f", pawns)}"
    }

    private fun chooseEasy(state: BoardState, legal: List<ChessMove>): ChessMove {
        val ordered = legal.sortedByDescending { move ->
            val next = ChessEngine.applyMove(state, move)
            val isMate = next.status is GameStatus.Checkmate
            val capVal = if (move.isCapture) (state.pieceAt(move.to)?.type?.value ?: 1) * 100 else 0
            (if (isMate) 5000 else 0) + capVal + Random.nextInt(0, 180)
        }
        val pool = ordered.take(minOf(4, ordered.size))
        return pool[Random.nextInt(pool.size)]
    }

    private data class SearchResult(val move: ChessMove, val score: Int, val depth: Int)

    private class EngineSession(
        private val rootState: BoardState,
        private val timeLimitMs: Long,
        private val maxDepth: Int
    ) {
        private val board = IntArray(64)
        private var turn = 0 // 0=white, 1=black
        private var castling = 0
        private var epSquare = -1
        private var hash = 0L

        // Undo stack (max ply 64)
        private val undoCap = IntArray(64)
        private val undoCastle = IntArray(64)
        private val undoEp = IntArray(64)
        private val undoHash = LongArray(64)
        private var ply = 0

        // TT tables (parallel primitive arrays for zero allocations)
        private val ttKey = LongArray(TT_SIZE)
        private val ttScore = IntArray(TT_SIZE)
        private val ttMove = IntArray(TT_SIZE)
        private val ttDepth = ByteArray(TT_SIZE)
        private val ttFlag = ByteArray(TT_SIZE)

        // Killer moves & history heuristic
        private val killers = Array(64) { IntArray(2) }
        private val history = Array(2) { IntArray(4096) }

        private var deadlineMs = 0L
        private var stopSearch = false
        private var nodes = 0L

        // Pre-allocated move buffers per ply to avoid list allocations in hot loops
        private val moveBuf = Array(64) { IntArray(220) }
        private val scoreBuf = Array(64) { IntArray(220) }

        init {
            for (r in 0..7) {
                for (c in 0..7) {
                    val p = rootState.board[r][c] ?: continue
                    val pt = when (p.type) {
                        PieceType.PAWN -> 1
                        PieceType.KNIGHT -> 2
                        PieceType.BISHOP -> 3
                        PieceType.ROOK -> 4
                        PieceType.QUEEN -> 5
                        PieceType.KING -> 6
                    }
                    val col = if (p.color == PieceColor.WHITE) 0 else 1
                    val sq = r * 8 + c
                    val code = makePiece(col, pt)
                    board[sq] = code
                    hash = hash xor ZOBRIST_PIECE[code][sq]
                }
            }
            turn = if (rootState.turn == PieceColor.WHITE) 0 else 1
            if (turn == 1) hash = hash xor ZOBRIST_SIDE

            if (rootState.castling.whiteKingSide) castling = castling or CASTLE_WK
            if (rootState.castling.whiteQueenSide) castling = castling or CASTLE_WQ
            if (rootState.castling.blackKingSide) castling = castling or CASTLE_BK
            if (rootState.castling.blackQueenSide) castling = castling or CASTLE_BQ
            hash = hash xor ZOBRIST_CASTLE[castling]

            epSquare = rootState.enPassantTarget?.let { it.row * 8 + it.col } ?: -1
            hash = hash xor ZOBRIST_EP[if (epSquare >= 0) epSquare else 64]
        }

        fun search(): SearchResult? {
            deadlineMs = System.currentTimeMillis() + timeLimitMs
            val rootLegalCount = generatePseudoLegal(0, capturesOnly = false)
            val rootLegal = mutableListOf<Int>()
            for (i in 0 until rootLegalCount) {
                val m = moveBuf[0][i]
                if (makeMove(m)) {
                    rootLegal.add(m)
                    unmakeMove(m)
                }
            }
            if (rootLegal.isEmpty()) return null
            if (rootLegal.size == 1) {
                return SearchResult(toChessMove(rootLegal[0]), 0, 1)
            }

            var bestMove = rootLegal[0]
            var bestScore = 0
            var reachedDepth = 1

            for (depth in 1..maxDepth) {
                stopSearch = false
                var curBestMove = bestMove
                var curBestScore = -INF
                var alpha = -INF
                val beta = INF

                // Put previous iteration's best move first
                rootLegal.sortByDescending { m ->
                    if (m == bestMove) 1_000_000 else moveHeuristic(m, 0)
                }

                for (m in rootLegal) {
                    if (!makeMove(m)) continue
                    val score = -negamax(depth - 1, -beta, -alpha, 1)
                    unmakeMove(m)

                    if (stopSearch) break
                    if (score > curBestScore) {
                        curBestScore = score
                        curBestMove = m
                    }
                    if (score > alpha) alpha = score
                }

                if (stopSearch) break
                bestMove = curBestMove
                bestScore = curBestScore
                reachedDepth = depth

                // Found forced mate — no need to burn extra time unless very shallow
                if (abs(bestScore) >= MATE_THRESHOLD && depth >= 3) break
                if (System.currentTimeMillis() >= deadlineMs - 20L) break
            }

            return SearchResult(toChessMove(bestMove), bestScore, reachedDepth)
        }

        private fun checkTime() {
            nodes++
            if ((nodes and 1023L) == 0L && System.currentTimeMillis() >= deadlineMs) {
                stopSearch = true
            }
        }

        private fun negamax(depth: Int, alphaInit: Int, beta: Int, curPly: Int): Int {
            checkTime()
            if (stopSearch) return 0
            if (curPly >= 60) return evaluate()

            if (depth <= 0) {
                return quiescence(alphaInit, beta, curPly)
            }

            var alpha = alphaInit
            val origAlpha = alphaInit

            // Transposition Table lookup
            val idx = (hash.toInt() and TT_MASK)
            var ttBest = 0
            if (ttKey[idx] == hash) {
                ttBest = ttMove[idx]
                if (ttDepth[idx].toInt() >= depth) {
                    var score = ttScore[idx]
                    if (score >= MATE_THRESHOLD) score -= curPly
                    else if (score <= -MATE_THRESHOLD) score += curPly

                    when (ttFlag[idx].toInt()) {
                        TT_EXACT -> return score
                        TT_ALPHA -> if (score <= alpha) return score
                        TT_BETA -> if (score >= beta) return score
                    }
                }
            }

            val inCheck = isKingInCheck(turn)
            val extDepth = if (inCheck && curPly < 14) depth + 1 else depth

            val count = generatePseudoLegal(curPly, capturesOnly = false)
            val moves = moveBuf[curPly]
            val scores = scoreBuf[curPly]
            for (i in 0 until count) {
                val m = moves[i]
                scores[i] = when {
                    m == ttBest -> 2_000_000
                    m == killers[curPly][0] -> 450_000
                    m == killers[curPly][1] -> 420_000
                    else -> moveHeuristic(m, curPly)
                }
            }

            var legalCount = 0
            var bestScore = -INF
            var bestMove = 0

            for (i in 0 until count) {
                // Incremental selection sort for fast beta cutoffs
                var bestIdx = i
                for (j in i + 1 until count) {
                    if (scores[j] > scores[bestIdx]) bestIdx = j
                }
                val tmpM = moves[i]; moves[i] = moves[bestIdx]; moves[bestIdx] = tmpM
                val tmpS = scores[i]; scores[i] = scores[bestIdx]; scores[bestIdx] = tmpS

                val m = moves[i]
                if (!makeMove(m)) continue
                legalCount++

                val score = -negamax(extDepth - 1, -beta, -alpha, curPly + 1)
                unmakeMove(m)

                if (stopSearch) return 0

                if (score > bestScore) {
                    bestScore = score
                    bestMove = m
                }
                if (score > alpha) {
                    alpha = score
                    if (alpha >= beta) {
                        if (!mIsCap(m) && mPromo(m) == 0) {
                            if (killers[curPly][0] != m) {
                                killers[curPly][1] = killers[curPly][0]
                                killers[curPly][0] = m
                            }
                            val ft = (mFrom(m) shl 6) or mTo(m)
                            history[turn][ft] = (history[turn][ft] + depth * depth).coerceAtMost(350_000)
                        }
                        break
                    }
                }
            }

            if (legalCount == 0) {
                return if (inCheck) -MATE_SCORE + curPly else 0
            }

            // Store in TT
            val flag = when {
                bestScore <= origAlpha -> TT_ALPHA
                bestScore >= beta -> TT_BETA
                else -> TT_EXACT
            }
            val storeScore = when {
                bestScore >= MATE_THRESHOLD -> bestScore + curPly
                bestScore <= -MATE_THRESHOLD -> bestScore - curPly
                else -> bestScore
            }
            ttKey[idx] = hash
            ttScore[idx] = storeScore
            ttMove[idx] = bestMove
            ttDepth[idx] = depth.toByte()
            ttFlag[idx] = flag.toByte()

            return bestScore
        }

        private fun quiescence(alphaInit: Int, beta: Int, curPly: Int): Int {
            checkTime()
            if (stopSearch) return 0
            if (curPly >= 60) return evaluate()

            val standPat = evaluate()
            if (standPat >= beta) return beta
            var alpha = if (standPat > alphaInit) standPat else alphaInit

            val count = generatePseudoLegal(curPly, capturesOnly = true)
            val moves = moveBuf[curPly]
            val scores = scoreBuf[curPly]
            for (i in 0 until count) {
                scores[i] = moveHeuristic(moves[i], curPly)
            }

            for (i in 0 until count) {
                var bestIdx = i
                for (j in i + 1 until count) {
                    if (scores[j] > scores[bestIdx]) bestIdx = j
                }
                val tmpM = moves[i]; moves[i] = moves[bestIdx]; moves[bestIdx] = tmpM
                val tmpS = scores[i]; scores[i] = scores[bestIdx]; scores[bestIdx] = tmpS

                val m = moves[i]
                if (!makeMove(m)) continue
                val score = -quiescence(-beta, -alpha, curPly + 1)
                unmakeMove(m)

                if (stopSearch) return 0
                if (score >= beta) return beta
                if (score > alpha) alpha = score
            }
            return alpha
        }

        private fun moveHeuristic(m: Int, curPly: Int): Int {
            val from = mFrom(m)
            val to = mTo(m)
            var score = 0
            val promo = mPromo(m)
            if (promo != 0) score += 900_000 + promo * 1000
            if (mIsCap(m)) {
                val victim = if (mIsEp(m)) 1 else pieceTypeOf(board[to])
                val attacker = pieceTypeOf(board[from])
                score += 500_000 + victim * 1200 - attacker * 100
            }
            if (mIsCastle(m)) score += 120
            if (!mIsCap(m) && promo == 0) {
                score += history[turn][(from shl 6) or to]
            }
            return score
        }

        private fun makeMove(m: Int): Boolean {
            val from = mFrom(m)
            val to = mTo(m)
            val piece = board[from]
            val cap = board[to]
            val color = turn

            undoCap[ply] = cap
            undoCastle[ply] = castling
            undoEp[ply] = epSquare
            undoHash[ply] = hash
            ply++

            // Update hash: remove moving piece, old castle, old ep
            hash = hash xor ZOBRIST_PIECE[piece][from]
            if (cap != EMPTY) hash = hash xor ZOBRIST_PIECE[cap][to]
            hash = hash xor ZOBRIST_CASTLE[castling]
            hash = hash xor ZOBRIST_EP[if (epSquare >= 0) epSquare else 64]

            board[from] = EMPTY
            epSquare = -1

            val promo = mPromo(m)
            val placed = if (promo != 0) makePiece(color, promo) else piece
            board[to] = placed
            hash = hash xor ZOBRIST_PIECE[placed][to]

            // En passant capture
            if (mIsEp(m)) {
                val capSq = if (color == 0) to + 8 else to - 8
                val epPawn = board[capSq]
                board[capSq] = EMPTY
                hash = hash xor ZOBRIST_PIECE[epPawn][capSq]
            }

            // Double pawn push sets ep square
            if (pieceTypeOf(piece) == 1 && abs(to - from) == 16) {
                epSquare = (from + to) / 2
            }

            // Castling rook move
            if (mIsCastle(m)) {
                when (to) {
                    62 -> { // White O-O
                        val r = board[63]; board[63] = EMPTY; board[61] = r
                        hash = hash xor ZOBRIST_PIECE[r][63] xor ZOBRIST_PIECE[r][61]
                    }
                    58 -> { // White O-O-O
                        val r = board[56]; board[56] = EMPTY; board[59] = r
                        hash = hash xor ZOBRIST_PIECE[r][56] xor ZOBRIST_PIECE[r][59]
                    }
                    6 -> { // Black O-O
                        val r = board[7]; board[7] = EMPTY; board[5] = r
                        hash = hash xor ZOBRIST_PIECE[r][7] xor ZOBRIST_PIECE[r][5]
                    }
                    2 -> { // Black O-O-O
                        val r = board[0]; board[0] = EMPTY; board[3] = r
                        hash = hash xor ZOBRIST_PIECE[r][0] xor ZOBRIST_PIECE[r][3]
                    }
                }
            }

            // Update castling rights
            if (from == 60 || to == 60) castling = castling and (CASTLE_WK or CASTLE_WQ).inv()
            if (from == 4 || to == 4) castling = castling and (CASTLE_BK or CASTLE_BQ).inv()
            if (from == 63 || to == 63) castling = castling and CASTLE_WK.inv()
            if (from == 56 || to == 56) castling = castling and CASTLE_WQ.inv()
            if (from == 7 || to == 7) castling = castling and CASTLE_BK.inv()
            if (from == 0 || to == 0) castling = castling and CASTLE_BQ.inv()

            hash = hash xor ZOBRIST_CASTLE[castling]
            hash = hash xor ZOBRIST_EP[if (epSquare >= 0) epSquare else 64]

            turn = color xor 1
            hash = hash xor ZOBRIST_SIDE

            // Verify moving side's king is not left in check
            if (isKingInCheck(color)) {
                unmakeMove(m)
                return false
            }
            return true
        }

        private fun unmakeMove(m: Int) {
            ply--
            val from = mFrom(m)
            val to = mTo(m)
            val movedColor = turn xor 1
            turn = movedColor

            val placed = board[to]
            val originalPiece = if (mPromo(m) != 0) makePiece(movedColor, 1) else placed
            board[from] = originalPiece
            board[to] = undoCap[ply]

            if (mIsEp(m)) {
                val capSq = if (movedColor == 0) to + 8 else to - 8
                board[capSq] = makePiece(movedColor xor 1, 1)
            }

            if (mIsCastle(m)) {
                when (to) {
                    62 -> { board[63] = board[61]; board[61] = EMPTY }
                    58 -> { board[56] = board[59]; board[59] = EMPTY }
                    6 -> { board[7] = board[5]; board[5] = EMPTY }
                    2 -> { board[0] = board[3]; board[3] = EMPTY }
                }
            }

            castling = undoCastle[ply]
            epSquare = undoEp[ply]
            hash = undoHash[ply]
        }

        private fun isKingInCheck(color: Int): Boolean {
            val kingCode = makePiece(color, 6)
            var kingSq = -1
            for (i in 0..63) {
                if (board[i] == kingCode) { kingSq = i; break }
            }
            if (kingSq == -1) return false
            return isSquareAttacked(kingSq, color xor 1)
        }

        private fun isSquareAttacked(sq: Int, byColor: Int): Boolean {
            val r = sq ushr 3
            val c = sq and 7

            // Pawns
            val pr = if (byColor == 0) r + 1 else r - 1
            if (pr in 0..7) {
                val pawn = makePiece(byColor, 1)
                if (c > 0 && board[pr * 8 + c - 1] == pawn) return true
                if (c < 7 && board[pr * 8 + c + 1] == pawn) return true
            }

            // Knights
            val knight = makePiece(byColor, 2)
            for (off in KNIGHT_OFFSETS) {
                val nr = r + off[0]; val nc = c + off[1]
                if (nr in 0..7 && nc in 0..7 && board[nr * 8 + nc] == knight) return true
            }

            // Bishops / Queens
            val bishop = makePiece(byColor, 3)
            val queen = makePiece(byColor, 5)
            for (dir in BISHOP_DIRS) {
                var nr = r + dir[0]; var nc = c + dir[1]
                while (nr in 0..7 && nc in 0..7) {
                    val p = board[nr * 8 + nc]
                    if (p != EMPTY) {
                        if (p == bishop || p == queen) return true
                        break
                    }
                    nr += dir[0]; nc += dir[1]
                }
            }

            // Rooks / Queens
            val rook = makePiece(byColor, 4)
            for (dir in ROOK_DIRS) {
                var nr = r + dir[0]; var nc = c + dir[1]
                while (nr in 0..7 && nc in 0..7) {
                    val p = board[nr * 8 + nc]
                    if (p != EMPTY) {
                        if (p == rook || p == queen) return true
                        break
                    }
                    nr += dir[0]; nc += dir[1]
                }
            }

            // King
            val king = makePiece(byColor, 6)
            for (off in KING_OFFSETS) {
                val nr = r + off[0]; val nc = c + off[1]
                if (nr in 0..7 && nc in 0..7 && board[nr * 8 + nc] == king) return true
            }
            return false
        }

        private fun generatePseudoLegal(curPly: Int, capturesOnly: Boolean): Int {
            val out = moveBuf[curPly]
            var n = 0
            val color = turn
            val opp = color xor 1

            for (sq in 0..63) {
                val p = board[sq]
                if (p == EMPTY || pieceColorOf(p) != color) continue
                val r = sq ushr 3
                val c = sq and 7
                when (pieceTypeOf(p)) {
                    1 -> { // Pawn
                        val dir = if (color == 0) -1 else 1
                        val startRow = if (color == 0) 6 else 1
                        val promoRow = if (color == 0) 0 else 7
                        val nr = r + dir

                        // Push
                        if (nr in 0..7) {
                            val one = nr * 8 + c
                            if (board[one] == EMPTY) {
                                if (nr == promoRow) {
                                    out[n++] = encodeMove(sq, one, promo = 5)
                                    if (!capturesOnly) {
                                        out[n++] = encodeMove(sq, one, promo = 4)
                                        out[n++] = encodeMove(sq, one, promo = 3)
                                        out[n++] = encodeMove(sq, one, promo = 2)
                                    }
                                } else if (!capturesOnly) {
                                    out[n++] = encodeMove(sq, one)
                                    if (r == startRow) {
                                        val two = (r + 2 * dir) * 8 + c
                                        if (board[two] == EMPTY) out[n++] = encodeMove(sq, two)
                                    }
                                }
                            }

                            // Captures
                            for (dc in intArrayOf(-1, 1)) {
                                val nc = c + dc
                                if (nc !in 0..7) continue
                                val targetSq = nr * 8 + nc
                                val tp = board[targetSq]
                                if (tp != EMPTY && pieceColorOf(tp) == opp) {
                                    if (nr == promoRow) {
                                        out[n++] = encodeMove(sq, targetSq, promo = 5, isCap = true)
                                        out[n++] = encodeMove(sq, targetSq, promo = 4, isCap = true)
                                        out[n++] = encodeMove(sq, targetSq, promo = 3, isCap = true)
                                        out[n++] = encodeMove(sq, targetSq, promo = 2, isCap = true)
                                    } else {
                                        out[n++] = encodeMove(sq, targetSq, isCap = true)
                                    }
                                } else if (targetSq == epSquare) {
                                    out[n++] = encodeMove(sq, targetSq, isCap = true, isEp = true)
                                }
                            }
                        }
                    }

                    2 -> { // Knight
                        for (off in KNIGHT_OFFSETS) {
                            val nr = r + off[0]; val nc = c + off[1]
                            if (nr !in 0..7 || nc !in 0..7) continue
                            val to = nr * 8 + nc
                            val tp = board[to]
                            if (tp == EMPTY) {
                                if (!capturesOnly) out[n++] = encodeMove(sq, to)
                            } else if (pieceColorOf(tp) == opp) {
                                out[n++] = encodeMove(sq, to, isCap = true)
                            }
                        }
                    }

                    3 -> n = genSliding(sq, r, c, opp, BISHOP_DIRS, capturesOnly, out, n)
                    4 -> n = genSliding(sq, r, c, opp, ROOK_DIRS, capturesOnly, out, n)
                    5 -> {
                        n = genSliding(sq, r, c, opp, BISHOP_DIRS, capturesOnly, out, n)
                        n = genSliding(sq, r, c, opp, ROOK_DIRS, capturesOnly, out, n)
                    }

                    6 -> { // King
                        for (off in KING_OFFSETS) {
                            val nr = r + off[0]; val nc = c + off[1]
                            if (nr !in 0..7 || nc !in 0..7) continue
                            val to = nr * 8 + nc
                            val tp = board[to]
                            if (tp == EMPTY) {
                                if (!capturesOnly) out[n++] = encodeMove(sq, to)
                            } else if (pieceColorOf(tp) == opp) {
                                out[n++] = encodeMove(sq, to, isCap = true)
                            }
                        }
                        if (!capturesOnly && !isSquareAttacked(sq, opp)) {
                            if (color == 0 && sq == 60) {
                                if ((castling and CASTLE_WK) != 0 &&
                                    board[61] == EMPTY && board[62] == EMPTY &&
                                    board[63] == WR &&
                                    !isSquareAttacked(61, opp) && !isSquareAttacked(62, opp)
                                ) {
                                    out[n++] = encodeMove(60, 62, isCastle = true)
                                }
                                if ((castling and CASTLE_WQ) != 0 &&
                                    board[59] == EMPTY && board[58] == EMPTY && board[57] == EMPTY &&
                                    board[56] == WR &&
                                    !isSquareAttacked(59, opp) && !isSquareAttacked(58, opp)
                                ) {
                                    out[n++] = encodeMove(60, 58, isCastle = true)
                                }
                            } else if (color == 1 && sq == 4) {
                                if ((castling and CASTLE_BK) != 0 &&
                                    board[5] == EMPTY && board[6] == EMPTY &&
                                    board[7] == BR &&
                                    !isSquareAttacked(5, opp) && !isSquareAttacked(6, opp)
                                ) {
                                    out[n++] = encodeMove(4, 6, isCastle = true)
                                }
                                if ((castling and CASTLE_BQ) != 0 &&
                                    board[3] == EMPTY && board[2] == EMPTY && board[1] == EMPTY &&
                                    board[0] == BR &&
                                    !isSquareAttacked(3, opp) && !isSquareAttacked(2, opp)
                                ) {
                                    out[n++] = encodeMove(4, 2, isCastle = true)
                                }
                            }
                        }
                    }
                }
            }
            return n
        }

        private fun genSliding(
            sq: Int,
            r: Int,
            c: Int,
            opp: Int,
            dirs: Array<IntArray>,
            capturesOnly: Boolean,
            out: IntArray,
            startN: Int
        ): Int {
            var n = startN
            for (dir in dirs) {
                var nr = r + dir[0]; var nc = c + dir[1]
                while (nr in 0..7 && nc in 0..7) {
                    val to = nr * 8 + nc
                    val tp = board[to]
                    if (tp == EMPTY) {
                        if (!capturesOnly) out[n++] = encodeMove(sq, to)
                    } else {
                        if (pieceColorOf(tp) == opp) out[n++] = encodeMove(sq, to, isCap = true)
                        break
                    }
                    nr += dir[0]; nc += dir[1]
                }
            }
            return n
        }

        /**
         * Tapered Middlegame/Endgame PeSTO evaluation with pawn structure,
         * bishop pair, rook file bonuses, passed pawns, and king safety.
         */
        private fun evaluate(): Int {
            var mgScore = 0
            var egScore = 0
            var phase = 0
            var wBishops = 0
            var bBishops = 0
            var wKingSq = 60
            var bKingSq = 4

            val wPawnFiles = IntArray(8)
            val bPawnFiles = IntArray(8)
            val wPawnMaxRank = IntArray(8) { -1 } // furthest row from white perspective (smaller row = closer to 0)
            val bPawnMinRank = IntArray(8) { 8 }

            for (sq in 0..63) {
                val p = board[sq]
                if (p == EMPTY) continue
                val color = pieceColorOf(p)
                val type = pieceTypeOf(p)
                val r = sq ushr 3
                val c = sq and 7
                val pstIdx = if (color == 0) sq else ((7 - r) * 8 + c)

                val mg = when (type) {
                    1 -> {
                        if (color == 0) {
                            wPawnFiles[c]++
                            if (wPawnMaxRank[c] == -1 || r < wPawnMaxRank[c]) wPawnMaxRank[c] = r
                        } else {
                            bPawnFiles[c]++
                            if (bPawnMinRank[c] == 8 || r > bPawnMinRank[c]) bPawnMinRank[c] = r
                        }
                        MG_PAWN_VAL + MG_PAWN_PST[pstIdx]
                    }
                    2 -> { phase += 1; MG_KNIGHT_VAL + MG_KNIGHT_PST[pstIdx] }
                    3 -> {
                        phase += 1
                        if (color == 0) wBishops++ else bBishops++
                        MG_BISHOP_VAL + MG_BISHOP_PST[pstIdx]
                    }
                    4 -> { phase += 2; MG_ROOK_VAL + MG_ROOK_PST[pstIdx] }
                    5 -> { phase += 4; MG_QUEEN_VAL + MG_QUEEN_PST[pstIdx] }
                    6 -> {
                        if (color == 0) wKingSq = sq else bKingSq = sq
                        MG_KING_PST[pstIdx]
                    }
                    else -> 0
                }
                val eg = when (type) {
                    1 -> EG_PAWN_VAL + EG_PAWN_PST[pstIdx]
                    2 -> EG_KNIGHT_VAL + EG_KNIGHT_PST[pstIdx]
                    3 -> EG_BISHOP_VAL + EG_BISHOP_PST[pstIdx]
                    4 -> EG_ROOK_VAL + EG_ROOK_PST[pstIdx]
                    5 -> EG_QUEEN_VAL + EG_QUEEN_PST[pstIdx]
                    6 -> EG_KING_PST[pstIdx]
                    else -> 0
                }

                if (color == 0) {
                    mgScore += mg; egScore += eg
                } else {
                    mgScore -= mg; egScore -= eg
                }
            }

            // Bishop pair bonus
            if (wBishops >= 2) { mgScore += 32; egScore += 48 }
            if (bBishops >= 2) { mgScore -= 32; egScore -= 48 }

            // Pawn structure: doubled, isolated, passed pawns
            for (c in 0..7) {
                if (wPawnFiles[c] > 1) { mgScore -= 12 * (wPawnFiles[c] - 1); egScore -= 18 * (wPawnFiles[c] - 1) }
                if (bPawnFiles[c] > 1) { mgScore += 12 * (bPawnFiles[c] - 1); egScore += 18 * (bPawnFiles[c] - 1) }

                val wLeft = if (c > 0) wPawnFiles[c - 1] else 0
                val wRight = if (c < 7) wPawnFiles[c + 1] else 0
                if (wPawnFiles[c] > 0 && wLeft == 0 && wRight == 0) { mgScore -= 14; egScore -= 16 }

                val bLeft = if (c > 0) bPawnFiles[c - 1] else 0
                val bRight = if (c < 7) bPawnFiles[c + 1] else 0
                if (bPawnFiles[c] > 0 && bLeft == 0 && bRight == 0) { mgScore += 14; egScore += 16 }

                // Passed white pawn
                if (wPawnFiles[c] > 0) {
                    val wr = wPawnMaxRank[c]
                    val oppBlock = (c > 0 && bPawnMinRank[c - 1] != 8 && bPawnMinRank[c - 1] > wr) ||
                        (bPawnMinRank[c] != 8 && bPawnMinRank[c] > wr) ||
                        (c < 7 && bPawnMinRank[c + 1] != 8 && bPawnMinRank[c + 1] > wr)
                    if (!oppBlock && wr in 1..5) {
                        val adv = 6 - wr
                        mgScore += PASSED_BONUS_MG[adv]
                        egScore += PASSED_BONUS_EG[adv]
                    }
                }
                // Passed black pawn
                if (bPawnFiles[c] > 0) {
                    val br = bPawnMinRank[c]
                    val oppBlock = (c > 0 && wPawnMaxRank[c - 1] != -1 && wPawnMaxRank[c - 1] < br) ||
                        (wPawnMaxRank[c] != -1 && wPawnMaxRank[c] < br) ||
                        (c < 7 && wPawnMaxRank[c + 1] != -1 && wPawnMaxRank[c + 1] < br)
                    if (!oppBlock && br in 2..6) {
                        val adv = br - 1
                        mgScore -= PASSED_BONUS_MG[adv]
                        egScore -= PASSED_BONUS_EG[adv]
                    }
                }
            }

            // Rook open / semi-open file & 7th rank bonus
            for (sq in 0..63) {
                val p = board[sq]
                if (p == WR) {
                    val r = sq ushr 3; val c = sq and 7
                    if (wPawnFiles[c] == 0) {
                        mgScore += if (bPawnFiles[c] == 0) 24 else 12
                        egScore += if (bPawnFiles[c] == 0) 14 else 6
                    }
                    if (r == 1) { mgScore += 20; egScore += 28 }
                } else if (p == BR) {
                    val r = sq ushr 3; val c = sq and 7
                    if (bPawnFiles[c] == 0) {
                        mgScore -= if (wPawnFiles[c] == 0) 24 else 12
                        egScore -= if (wPawnFiles[c] == 0) 14 else 6
                    }
                    if (r == 6) { mgScore -= 20; egScore -= 28 }
                }
            }

            // Middlegame King Pawn Shield bonus
            val wkc = wKingSq and 7
            val wkr = wKingSq ushr 3
            if (wkr >= 6) {
                for (dc in -1..1) {
                    val fc = wkc + dc
                    if (fc in 0..7 && board[6 * 8 + fc] == WP) mgScore += 10
                    else if (fc in 0..7 && board[5 * 8 + fc] == WP) mgScore += 6
                }
            }
            val bkc = bKingSq and 7
            val bkr = bKingSq ushr 3
            if (bkr <= 1) {
                for (dc in -1..1) {
                    val fc = bkc + dc
                    if (fc in 0..7 && board[1 * 8 + fc] == BP) mgScore -= 10
                    else if (fc in 0..7 && board[2 * 8 + fc] == BP) mgScore -= 6
                }
            }

            val mgPhase = phase.coerceAtMost(24)
            val egPhase = 24 - mgPhase
            val whiteScore = (mgScore * mgPhase + egScore * egPhase) / 24
            return if (turn == 0) whiteScore else -whiteScore
        }

        private fun toChessMove(m: Int): ChessMove {
            val from = mFrom(m)
            val to = mTo(m)
            val promo = when (mPromo(m)) {
                2 -> PieceType.KNIGHT
                3 -> PieceType.BISHOP
                4 -> PieceType.ROOK
                5 -> PieceType.QUEEN
                else -> null
            }
            val fSq = Square(from ushr 3, from and 7)
            val tSq = Square(to ushr 3, to and 7)
            return ChessEngine.legalMovesFrom(rootState, fSq)
                .firstOrNull { it.to == tSq && it.promotion == promo }
                ?: ChessMove(fSq, tSq, promo, isCapture = mIsCap(m))
        }
    }

    // Tapered piece values (centipawns)
    private const val MG_PAWN_VAL = 82
    private const val EG_PAWN_VAL = 94
    private const val MG_KNIGHT_VAL = 337
    private const val EG_KNIGHT_VAL = 281
    private const val MG_BISHOP_VAL = 365
    private const val EG_BISHOP_VAL = 297
    private const val MG_ROOK_VAL = 477
    private const val EG_ROOK_VAL = 512
    private const val MG_QUEEN_VAL = 1025
    private const val EG_QUEEN_VAL = 936

    private val PASSED_BONUS_MG = intArrayOf(0, 5, 10, 18, 32, 58, 95)
    private val PASSED_BONUS_EG = intArrayOf(0, 12, 22, 36, 62, 105, 165)

    // PeSTO-style Piece-Square Tables (index 0 = a8, index 63 = h1 for White)
    private val MG_PAWN_PST = intArrayOf(
          0,   0,   0,   0,   0,   0,  0,   0,
         98, 134,  61,  95,  68, 126, 34, -11,
         -6,   7,  26,  31,  65,  56, 25, -20,
        -14,  13,   6,  21,  23,  12, 17, -23,
        -27,  -2,  -5,  12,  17,   6, 10, -25,
        -26,  -4,  -4, -10,   3,   3, 33, -12,
        -35,  -1, -20, -23, -15,  24, 38, -22,
          0,   0,   0,   0,   0,   0,  0,   0
    )

    private val EG_PAWN_PST = intArrayOf(
          0,   0,   0,   0,   0,   0,   0,   0,
        178, 173, 158, 134, 147, 132, 165, 187,
         94, 100,  85,  67,  56,  53,  82,  84,
         32,  24,  13,   5,  -2,   4,  17,  17,
         13,   9,  -3,  -7,  -7,  -8,   3,  -1,
          4,   7,  -6,   1,   0,  -5,  -1,  -8,
         13,   8,   8,  10,  13,   0,   2,  -7,
          0,   0,   0,   0,   0,   0,   0,   0
    )

    private val MG_KNIGHT_PST = intArrayOf(
        -167, -89, -34, -49,  61, -97, -15, -107,
         -73, -41,  72,  36,  23,  62,   7,  -17,
         -47,  60,  37,  65,  84, 129,  73,   44,
          -9,  17,  19,  53,  37,  69,  18,   22,
         -13,   4,  16,  13,  28,  19,  21,   -8,
         -23,  -9,  12,  10,  19,  17,  25,  -16,
         -29, -53, -12,  -3,  -1,  18, -14,  -19,
        -105, -21, -58, -33, -17, -28, -19,  -23
    )

    private val EG_KNIGHT_PST = intArrayOf(
        -58, -38, -13, -28, -31, -27, -63, -99,
        -25,  -8, -25,  -2,  -9, -25, -24, -52,
        -24, -20,  10,   9,  -1,  -9, -19, -41,
        -17,   3,  22,  22,  22,  11,   8, -18,
        -18,  -6,  16,  25,  16,  17,   4, -18,
        -23,  -3,  -1,  15,  10,  -3, -20, -22,
        -42, -20, -10,  -5,  -2, -20, -23, -44,
        -29, -51, -23, -15, -22, -18, -50, -64
    )

    private val MG_BISHOP_PST = intArrayOf(
        -29,   4, -82, -37, -25, -42,   7,  -8,
        -26,  16, -18, -13,  30,  59,  18, -47,
        -16,  37,  43,  40,  35,  50,  37,  -2,
         -4,   5,  19,  50,  37,  37,   7,  -2,
         -6,  13,  13,  26,  34,  12,  10,   4,
          0,  15,  15,  15,  14,  27,  18,  10,
          4,  15,  16,   0,   7,  21,  33,   1,
        -33,  -3, -14, -21, -13, -12, -39, -21
    )

    private val EG_BISHOP_PST = intArrayOf(
        -14, -21, -11,  -8, -7,  -9, -17, -24,
         -8,  -4,   7, -12, -3, -13,  -4, -14,
          2,  -8,   0,  -1, -2,   6,   0,   4,
         -3,   9,  12,   9, 14,  10,   3,   2,
         -6,   3,  13,  19,  7,  10,  -3,  -9,
        -12,  -3,   8,  10, 13,   3,  -7, -15,
        -14, -18,  -7,  -1,  4,  -9, -15, -27,
        -23,  -9, -23,  -5, -9, -16,  -5, -17
    )

    private val MG_ROOK_PST = intArrayOf(
         32,  42,  32,  51, 63,  9,  31,  43,
         27,  32,  58,  62, 80, 67,  26,  44,
         -5,  19,  26,  36, 17, 45,  61,  16,
        -24, -11,   7,  26, 24, 35,  -8, -20,
        -36, -26, -12,  -1,  9, -7,   6, -23,
        -45, -25, -16, -17,  3,  0,  -5, -33,
        -44, -16, -20,  -9, -1, 11,  -6, -71,
        -19, -13,   1,  17, 16,  7, -37, -26
    )

    private val EG_ROOK_PST = intArrayOf(
        13, 10, 18, 15, 12,  12,   8,   5,
        11, 13, 13, 11, -3,   3,   8,   3,
         7,  7,  7,  5,  4,  -3,  -5,  -3,
         4,  3, 13,  1,  2,   1,  -1,   2,
         3,  5,  8,  4, -5,  -6,  -8, -11,
        -4,  0, -5, -1, -7, -12,  -8, -16,
        -6, -6,  0,  2, -9,  -9, -11,  -3,
        -9,  2,  3, -1, -5, -13,   4, -20
    )

    private val MG_QUEEN_PST = intArrayOf(
        -28,   0,  29,  12,  59,  44,  43,  45,
        -24, -39,  -5,   1, -16,  57,  28,  54,
        -13, -17,   7,   8,  29,  56,  47,  57,
        -27, -27, -16, -16,  -1,  17,  -2,   1,
         -9, -26,  -9, -10,  -2,  -4,   3,  -3,
        -14,   2, -11,  -2,  -5,   2,  14,   5,
        -35,  -8,  11,   2,   8,  15,  -3,   1,
         -1, -18,  -9,  10, -15, -25, -31, -50
    )

    private val EG_QUEEN_PST = intArrayOf(
         -9,  22,  22,  27,  27,  19,  10,  20,
        -17,  20,  32,  41,  58,  25,  30,   0,
        -20,   6,   9,  49,  47,  35,  19,   9,
          3,  22,  24,  45,  57,  40,  57,  36,
        -18,  28,  19,  47,  31,  34,  39,  23,
        -16, -27,  15,   6,   9,  17,  10,   5,
        -22, -23, -30, -16, -16, -23, -36, -32,
        -33, -28, -22, -43,  -5, -32, -20, -41
    )

    private val MG_KING_PST = intArrayOf(
        -65,  23,  16, -15, -56, -34,   2,  13,
         29,  -1, -20,  -7,  -8,  -4, -38, -29,
         -9,  24,   2, -16, -20,   6,  22, -22,
        -17, -20, -12, -27, -30, -25, -14, -36,
        -49,  -1, -27, -39, -46, -44, -33, -51,
        -14, -14, -22, -46, -44, -30, -15, -27,
          1,   7,  -8, -64, -43, -16,   9,   8,
        -15,  36,  12, -54,   8, -28,  24,  14
    )

    private val EG_KING_PST = intArrayOf(
        -74, -35, -18, -18, -11,  15,   4, -17,
        -12,  17,  14,  17,  17,  38,  23,  11,
         10,  17,  23,  15,  20,  45,  44,  13,
         -8,  22,  24,  27,  26,  33,  26,   3,
        -18,  -4,  21,  24,  27,  23,   9, -11,
        -19,  -3,  11,  21,  23,  16,   7,  -9,
        -27, -11,   4,  13,  14,   4,  -5, -17,
        -53, -34, -21, -11, -28, -14, -24, -43
    )
}
