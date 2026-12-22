package com.example

import com.example.chess.ChessEngine
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.PuzzleBank
import com.example.chess.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

    @Test
    fun initialPositionHas20LegalMoves() {
        val state = ChessEngine.initialState()
        assertEquals(20, ChessEngine.allLegalMoves(state, PieceColor.WHITE).size)
        assertEquals(GameStatus.Active, state.status)
    }

    @Test
    fun allPuzzlesSolveToCheckmate() {
        val failures = mutableListOf<String>()
        for (puzzle in PuzzleBank.all) {
            var state = ChessEngine.fromFen(puzzle.fen)
            var ok = true
            for (uci in puzzle.solutionMoves) {
                val from = Square.fromAlgebraic(uci.substring(0, 2))
                val to = Square.fromAlgebraic(uci.substring(2, 4))
                val promoChar = uci.getOrNull(4)?.lowercaseChar()
                val move = ChessEngine.legalMovesFrom(state, from).firstOrNull { m ->
                    m.to == to && (promoChar == null || m.promotion?.symbol == promoChar)
                }
                if (move == null) {
                    failures.add("${puzzle.id}: illegal move $uci in ${puzzle.fen}")
                    ok = false
                    break
                }
                state = ChessEngine.applyMove(state, move)
            }
            if (ok && state.status !is GameStatus.Checkmate) {
                failures.add("${puzzle.id}: ended in ${state.status} instead of Checkmate (${puzzle.solutionMoves})")
            }
        }
        assertTrue("Puzzle failures:\n${failures.joinToString("\n")}", failures.isEmpty())
    }

    @Test
    fun dailyPuzzlesReturns20AndRotatesByDay() {
        val day1 = PuzzleBank.dailyPuzzles(20000L)
        val day2 = PuzzleBank.dailyPuzzles(20001L)
        assertEquals(20, day1.size)
        assertEquals(20, day2.size)
        assertEquals(20, day1.map { it.id }.toSet().size)
        assertTrue("Daily puzzles must rotate across days", day1.map { it.id } != day2.map { it.id })
    }

    @Test
    fun gmHintFindsInstantMateAndOpeningTheory() {
        val startHint = com.example.chess.ChessAi.analyzeBestMove(ChessEngine.initialState())
        assertTrue(startHint != null)
        assertEquals("e2e4", startHint!!.move.uci())

        val matePos = ChessEngine.fromFen("6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1")
        val mateHint = com.example.chess.ChessAi.analyzeBestMove(matePos)
        assertTrue(mateHint != null)
        assertEquals("e1e8", mateHint!!.move.uci())
        assertEquals("Mate in 1", mateHint.evalText)
    }

    @Test
    fun castlingAllowedWhenPathClear() {
        val state = ChessEngine.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val kingMoves = ChessEngine.legalMovesFrom(state, Square.fromAlgebraic("e1"))
        assertTrue(kingMoves.any { it.isCastleKingSide && it.to == Square.fromAlgebraic("g1") })
        assertTrue(kingMoves.any { it.isCastleQueenSide && it.to == Square.fromAlgebraic("c1") })
    }

    @Test
    fun enPassantCaptureWorks() {
        var state = ChessEngine.fromFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1")
        val pawnMoves = ChessEngine.legalMovesFrom(state, Square.fromAlgebraic("e5"))
        val ep = pawnMoves.firstOrNull { it.isEnPassant && it.to == Square.fromAlgebraic("d6") }
        assertTrue("En passant move should be legal", ep != null)
        state = ChessEngine.applyMove(state, ep!!)
        assertEquals(null, state.pieceAt(Square.fromAlgebraic("d5")))
        assertEquals(PieceColor.WHITE, state.pieceAt(Square.fromAlgebraic("d6"))?.color)
    }

    @Test
    fun toFenRoundTripsStartingAndMidgamePositions() {
        val start = ChessEngine.initialState()
        assertEquals(ChessEngine.STARTING_FEN, ChessEngine.toFen(start))
        val mid = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4"
        assertEquals(mid, ChessEngine.toFen(ChessEngine.fromFen(mid)))
    }
}
