package com.example.chess

import com.example.data.currentEpochDay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object PuzzleBank {

    const val DAILY_PUZZLE_COUNT = 20

    val all: List<PuzzleDefinition> = listOf(
        // ---- Classic Mate-in-1 Patterns (1–32) ----
        PuzzleDefinition("pz_01", "Royal Finish", "Checkmate in 1 (White to move)", "Move the Queen to f7 — the Bishop protects her.", "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4", listOf("h5f7"), 80, 50, "Easy"),
        PuzzleDefinition("pz_02", "Back Rank e8", "Checkmate in 1 (White to move)", "Slide the Rook all the way to e8.", "6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1", listOf("e1e8"), 80, 50, "Easy"),
        PuzzleDefinition("pz_03", "Arabian Mate", "Checkmate in 1 (White to move)", "Bring the Rook to h7 with the Knight guarding it.", "7k/R7/5N2/8/8/8/8/6K1 w - - 0 1", listOf("a7h7"), 95, 60, "Medium"),
        PuzzleDefinition("pz_04", "Knight Trap", "Checkmate in 1 (White to move)", "Jump the Knight to f7 to smother the King!", "6rk/6pp/8/4N3/8/8/8/6K1 w - - 0 1", listOf("e5f7"), 100, 65, "Medium"),
        PuzzleDefinition("pz_05", "Queen Crown", "Checkmate in 1 (White to move)", "Place the Queen on g7 right beside your King.", "7k/5K2/8/8/8/8/8/Q7 w - - 0 1", listOf("a1g7"), 80, 50, "Easy"),
        PuzzleDefinition("pz_06", "Double Rook Ladder", "Checkmate in 1 (White to move)", "Lift the b1 Rook to b8 to complete the ladder.", "4k3/R7/8/8/8/8/8/1R4K1 w - - 0 1", listOf("b1b8"), 80, 50, "Easy"),
        PuzzleDefinition("pz_07", "Bishop-Queen Battery", "Checkmate in 1 (White to move)", "Move the Queen to g7 backed by your c3 Bishop.", "6k1/5p1p/6pQ/8/8/2B5/8/6K1 w - - 0 1", listOf("h6g7"), 95, 60, "Medium"),
        PuzzleDefinition("pz_08", "Back Rank a8", "Checkmate in 1 (White to move)", "Send the Rook down the open a-file to a8.", "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1", listOf("a1a8"), 80, 50, "Easy"),
        PuzzleDefinition("pz_09", "Kiss of Death", "Checkmate in 1 (White to move)", "Deliver mate with the Queen on b7 supported by the King.", "k7/8/2K5/8/8/8/8/1Q6 w - - 0 1", listOf("b1b7"), 80, 50, "Easy"),
        PuzzleDefinition("pz_10", "Corner Queen", "Checkmate in 1 (White to move)", "Slide the Queen to h7 protected by the g5 Knight.", "7k/6p1/8/6N1/8/8/8/5K1Q w - - 0 1", listOf("h1h7"), 90, 55, "Easy"),
        PuzzleDefinition("pz_11", "Opera Back Rank", "Checkmate in 1 (White to move)", "Drop the Rook onto c8 for a crisp back-rank mate.", "4k3/3ppp2/8/8/8/8/8/2R3K1 w - - 0 1", listOf("c1c8"), 95, 60, "Medium"),
        PuzzleDefinition("pz_12", "Rook & King Box", "Checkmate in 1 (White to move)", "Slide the Rook all the way to a8 for checkmate.", "6k1/8/6K1/8/8/8/8/R7 w - - 0 1", listOf("a1a8"), 80, 50, "Easy"),
        PuzzleDefinition("pz_13", "Queen-Pawn Guard", "Checkmate in 1 (White to move)", "Put the Queen on g7 supported by your f6 pawn.", "6k1/8/5P2/8/8/8/6Q1/6K1 w - - 0 1", listOf("g2g7"), 85, 50, "Easy"),
        PuzzleDefinition("pz_14", "Swallow's Tail", "Checkmate in 1 (White to move)", "Strike e8 with the Queen guarded by the e1 Rook.", "6k1/5ppp/8/8/8/8/4Q3/4R1K1 w - - 0 1", listOf("e2e8"), 90, 55, "Medium"),
        PuzzleDefinition("pz_15", "Queen-Rook Battery", "Checkmate in 1 (White to move)", "Move the Queen to h7 defended by the h1 Rook.", "7k/5pp1/8/8/8/8/7Q/6KR w - - 0 1", listOf("h2h7"), 90, 55, "Easy"),
        PuzzleDefinition("pz_16", "West Corridor", "Checkmate in 1 (White to move)", "Take the back rank on d8 with the Rook.", "1k6/ppp5/8/8/8/8/5PPP/3R2K1 w - - 0 1", listOf("d1d8"), 80, 50, "Easy"),
        PuzzleDefinition("pz_17", "Diagonal Arrow", "Checkmate in 1 (White to move)", "Fire the Queen to g7 with your b2 Bishop watching.", "6k1/5ppp/8/8/3Q4/8/1B6/6K1 w - - 0 1", listOf("d4g7"), 95, 60, "Medium"),
        PuzzleDefinition("pz_18", "Cornered Knight", "Checkmate in 1 (White to move)", "Blast the Rook to h8 while your Knight guards it!", "6k1/5pp1/6N1/8/8/8/8/5K1R w - - 0 1", listOf("h1h8"), 105, 65, "Medium"),
        PuzzleDefinition("pz_19", "Twin Rooks East", "Checkmate in 1 (White to move)", "Swing the g1 Rook up to g8.", "2k5/R7/8/8/8/8/8/6RK w - - 0 1", listOf("g1g8"), 80, 50, "Easy"),
        PuzzleDefinition("pz_20", "Crown Promotion", "Checkmate in 1 (White to move)", "Promote the pawn on d8 into a Queen for instant mate!", "6k1/3P1ppp/8/8/8/8/8/6K1 w - - 0 1", listOf("d7d8q"), 100, 65, "Medium"),
        PuzzleDefinition("pz_21", "Back Rank Promo", "Checkmate in 1 (White to move)", "Promote the c-pawn on c8 into a Queen.", "6k1/2P2ppp/8/8/8/8/5PPP/6K1 w - - 0 1", listOf("c7c8q"), 90, 55, "Easy"),
        PuzzleDefinition("pz_22", "King-Edge Finish", "Checkmate in 1 (White to move)", "Deliver mate on e8 with the Queen opposite your King.", "6k1/8/6K1/8/8/8/8/4Q3 w - - 0 1", listOf("e1e8"), 90, 55, "Easy"),
        PuzzleDefinition("pz_23", "Bishop Mate", "Checkmate in 1 (White to move)", "Slide the Queen to e8 supported by the b5 Bishop.", "6k1/5ppp/8/1B6/8/8/4Q3/6K1 w - - 0 1", listOf("e2e8"), 85, 50, "Easy"),
        PuzzleDefinition("pz_24", "Side Wall Rook", "Checkmate in 1 (White to move)", "Finish the King on a8 with your Rook.", "7k/5p1p/5K2/8/8/8/8/R7 w - - 0 1", listOf("a1a8"), 95, 60, "Medium"),
        PuzzleDefinition("pz_25", "F7 Execution", "Checkmate in 1 (White to move)", "Drop the Rook onto d8 guarded by your Queen!", "6k1/5ppp/8/8/8/8/4Q3/3R2K1 w - - 0 1", listOf("d1d8"), 100, 65, "Medium"),
        PuzzleDefinition("pz_26", "H-File Blitz", "Checkmate in 1 (White to move)", "Drive the Rook to h8 with the Queen covering g7.", "6k1/5p2/5Q2/8/8/8/8/6KR w - - 0 1", listOf("h1h8"), 95, 60, "Medium"),
        PuzzleDefinition("pz_27", "Golden Battery", "Checkmate in 1 (White to move)", "Queen to h7 — Bishop on d3 backs the diagonal.", "r4rk1/ppp2ppp/8/8/8/3B4/PPP2PPQ/R4RK1 w - - 0 1", listOf("h2h7"), 90, 55, "Easy"),
        PuzzleDefinition("pz_28", "Knight's Fortress", "Checkmate in 1 (White to move)", "Strike g7 with the Queen protected by your f5 Knight!", "7k/6pp/8/5N2/8/8/6Q1/6K1 w - - 0 1", listOf("g2g7"), 105, 65, "Medium"),
        PuzzleDefinition("pz_29", "West Rank Ladder", "Checkmate in 1 (White to move)", "Lift the a1 Rook all the way to a8!", "4k3/1R6/8/8/8/8/8/R5K1 w - - 0 1", listOf("a1a8"), 80, 50, "Easy"),
        PuzzleDefinition("pz_30", "King-Edge Queen", "Checkmate in 1 (White to move)", "Send the Queen to a8 while your King traps h8.", "7k/5N2/6K1/8/8/8/8/Q7 w - - 0 1", listOf("a1a8"), 95, 60, "Medium"),
        PuzzleDefinition("pz_31", "Smothered Wing", "Checkmate in 1 (White to move)", "Land the Knight on f7 beside the trapped King.", "6rk/6pp/8/4N3/8/8/8/6K1 w - - 0 1", listOf("e5f7"), 105, 65, "Medium"),
        PuzzleDefinition("pz_32", "Shadow Rank", "Checkmate in 1 (White to move)", "Checkmate instantly with the Queen on f8.", "7k/6pp/6P1/8/8/8/5Q2/6K1 w - - 0 1", listOf("f2f8"), 90, 55, "Easy"),

        // ---- Tactical Mate-in-2 Challenges (33–40) ----
        PuzzleDefinition("pz_33", "Corridor in Two", "Checkmate in 2 (White to move)", "Sacrifice the Rook on e8 first, then recapture with the Queen!", "r5k1/3Q1ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1", listOf("e1e8", "a8e8", "d7e8"), 150, 100, "Hard"),
        PuzzleDefinition("pz_34", "Rook Decoy in Two", "Checkmate in 2 (White to move)", "Strike e8 with the Rook, then finish with Queen to e8.", "r5k1/5ppp/8/8/Q7/8/5PPP/4R1K1 w - - 0 1", listOf("e1e8", "a8e8", "a4e8"), 150, 100, "Hard"),
        PuzzleDefinition("pz_35", "Back Rank Decoy", "Checkmate in 2 (White to move)", "Strike e8 with the Queen to force Rxe8, then recapture with the Rook!", "2r3k1/5ppp/8/8/8/8/4QPPP/4R1K1 w - - 0 1", listOf("e2e8", "c8e8", "e1e8"), 160, 110, "Hard"),
        PuzzleDefinition("pz_36", "Queen Corridor", "Checkmate in 1 (White to move)", "Slide the Rook to e8 backed by your f6 Bishop.", "6k1/5p1p/5Bp1/8/8/8/5PPP/4R1K1 w - - 0 1", listOf("e1e8"), 110, 70, "Medium"),
        PuzzleDefinition("pz_37", "Silent Dagger", "Checkmate in 1 (White to move)", "Deliver mate on e8 guarded by your Bishop on c6.", "6k1/5ppp/2B5/8/8/8/4R3/6K1 w - - 0 1", listOf("e2e8"), 85, 55, "Easy"),
        PuzzleDefinition("pz_38", "Crimson Diagonal", "Checkmate in 1 (White to move)", "Slide the Queen to b7 backed by your Rook on b1.", "1k6/p1p5/8/8/8/8/1Q6/1R4K1 w - - 0 1", listOf("b2b7"), 85, 55, "Easy"),
        PuzzleDefinition("pz_39", "Pawn Pin Mate", "Checkmate in 1 (White to move)", "Slide the Rook to g8 supported by your f7 pawn.", "4k3/5P2/4K3/8/8/8/8/6R1 w - - 0 1", listOf("g1g8"), 90, 55, "Easy"),
        PuzzleDefinition("pz_40", "Double Check Finish", "Checkmate in 1 (White to move)", "Slide the Queen to c8 right beside your King.", "k7/pp6/8/8/8/8/8/2Q3K1 w - - 0 1", listOf("c1c8"), 90, 55, "Easy")
    )

    /**
     * Returns EXACTLY 20 puzzles for the given calendar day (UTC epoch day).
     * Automatically rotates to a fresh set of 20 puzzles every midnight!
     */
    fun dailyPuzzles(epochDay: Long = currentEpochDay()): List<PuzzleDefinition> {
        val rng = Random(epochDay * 2654435761L + 7919L)
        return all.shuffled(rng).take(minOf(DAILY_PUZZLE_COUNT, all.size))
    }

    fun todayLabel(epochDay: Long = currentEpochDay()): String {
        val date = Date(epochDay * 86_400_000L)
        return SimpleDateFormat("MMM dd, yyyy", Locale.US).format(date)
    }
}
