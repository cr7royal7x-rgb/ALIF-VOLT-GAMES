package com.example.chess

object PuzzleBank {
    val all: List<PuzzleDefinition> = listOf(
        PuzzleDefinition(
            id = "pz_scholars",
            titleBn = "Royal Finish",
            objectiveBn = "Checkmate in 1 (White to move)",
            hintBn = "Move the Queen to f7 — the Bishop protects her.",
            fen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            solutionMoves = listOf("h5f7"),
            coinReward = 80,
            xpReward = 50,
            difficultyBn = "Easy"
        ),
        PuzzleDefinition(
            id = "pz_back_rank",
            titleBn = "Back Rank Mate",
            objectiveBn = "Checkmate in 1 (White to move)",
            hintBn = "Slide the Rook all the way to the back rank at e8.",
            fen = "6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1",
            solutionMoves = listOf("e1e8"),
            coinReward = 85,
            xpReward = 55,
            difficultyBn = "Easy"
        ),
        PuzzleDefinition(
            id = "pz_arabian",
            titleBn = "Arabian Mate",
            objectiveBn = "Checkmate in 1 (White to move)",
            hintBn = "Bring the Rook to h7 with the Knight guarding it.",
            fen = "7k/R7/5N2/8/8/8/8/6K1 w - - 0 1",
            solutionMoves = listOf("a7h7"),
            coinReward = 100,
            xpReward = 65,
            difficultyBn = "Medium"
        ),
        PuzzleDefinition(
            id = "pz_smothered",
            titleBn = "Knight Trap",
            objectiveBn = "Checkmate in 1 (White to move)",
            hintBn = "Jump the Knight to f7 to smother the King!",
            fen = "6rk/6pp/8/4N3/8/8/8/6K1 w - - 0 1",
            solutionMoves = listOf("e5f7"),
            coinReward = 110,
            xpReward = 70,
            difficultyBn = "Medium"
        ),
        PuzzleDefinition(
            id = "pz_queen_box",
            titleBn = "Queen Crown",
            objectiveBn = "Checkmate in 1 (White to move)",
            hintBn = "Place the Queen on g7 right beside your King.",
            fen = "7k/5K2/8/8/8/8/8/Q7 w - - 0 1",
            solutionMoves = listOf("a1g7"),
            coinReward = 90,
            xpReward = 60,
            difficultyBn = "Easy"
        ),
        PuzzleDefinition(
            id = "pz_ladder",
            titleBn = "Double Rook Ladder",
            objectiveBn = "Checkmate in 1 (White to move)",
            hintBn = "Lift the b1 Rook to b8 to complete the ladder.",
            fen = "4k3/R7/8/8/8/8/8/1R4K1 w - - 0 1",
            solutionMoves = listOf("b1b8"),
            coinReward = 80,
            xpReward = 50,
            difficultyBn = "Easy"
        ),
        PuzzleDefinition(
            id = "pz_bishop_queen",
            titleBn = "Bishop-Queen Battery",
            objectiveBn = "Checkmate in 1 (White to move)",
            hintBn = "Move the Queen to g7 backed by your c3 Bishop.",
            fen = "6k1/5p1p/6pQ/8/8/2B5/8/6K1 w - - 0 1",
            solutionMoves = listOf("h6g7"),
            coinReward = 120,
            xpReward = 80,
            difficultyBn = "Medium"
        ),
        PuzzleDefinition(
            id = "pz_corridor_2",
            titleBn = "Corridor in Two",
            objectiveBn = "Checkmate in 2 (White to move)",
            hintBn = "Sacrifice the Rook on e8 first, then recapture with the Queen!",
            fen = "r5k1/3Q1ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1",
            solutionMoves = listOf("e1e8", "a8e8", "d7e8"),
            coinReward = 160,
            xpReward = 110,
            difficultyBn = "Hard"
        )
    )
}
