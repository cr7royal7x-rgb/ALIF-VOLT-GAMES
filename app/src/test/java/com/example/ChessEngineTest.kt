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
        for (puzzle in PuzzleBank.all) {
            var state = ChessEngine.fromFen(puzzle.fen)
            for (uci in puzzle.solutionMoves) {
                val from = Square.fromAlgebraic(uci.substring(0, 2))
                val to = Square.fromAlgebraic(uci.substring(2, 4))
                val move = ChessEngine.legalMovesFrom(state, from).firstOrNull { it.to == to }
                assertTrue("Move $uci must be legal in puzzle ${puzzle.id}", move != null)
                state = ChessEngine.applyMove(state, move!!)
            }
            assertTrue(
                "Puzzle ${puzzle.id} should finish in Checkmate, got ${state.status}",
                state.status is GameStatus.Checkmate
            )
        }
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
}
