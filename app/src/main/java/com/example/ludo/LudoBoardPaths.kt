package com.example.ludo

/**
 * Exact standard 15x15 Ludo board grid coordinates (row 0..14, col 0..14).
 * Verified cell-by-cell clockwise loop so tokens travel smoothly without jumps.
 */
object LudoBoardPaths {

    data class Cell(val row: Int, val col: Int)

    /** 52-cell outer clockwise loop starting at RED start (6, 1). */
    val OUTER_LOOP: List<Cell> = listOf(
        // 0..4 (RED lane bottom row of top-left arm, going right)
        Cell(6, 1), Cell(6, 2), Cell(6, 3), Cell(6, 4), Cell(6, 5),
        // 5..10 (up left column of top arm)
        Cell(5, 6), Cell(4, 6), Cell(3, 6), Cell(2, 6), Cell(1, 6), Cell(0, 6),
        // 11..12 (across top)
        Cell(0, 7), Cell(0, 8),
        // 13..17 (down right column of top arm; 13 is GREEN start)
        Cell(1, 8), Cell(2, 8), Cell(3, 8), Cell(4, 8), Cell(5, 8),
        // 18..23 (right across top row of right arm)
        Cell(6, 9), Cell(6, 10), Cell(6, 11), Cell(6, 12), Cell(6, 13), Cell(6, 14),
        // 24..25 (down right edge)
        Cell(7, 14), Cell(8, 14),
        // 26..30 (left across bottom row of right arm; 26 is YELLOW start)
        Cell(8, 13), Cell(8, 12), Cell(8, 11), Cell(8, 10), Cell(8, 9),
        // 31..36 (down right column of bottom arm)
        Cell(9, 8), Cell(10, 8), Cell(11, 8), Cell(12, 8), Cell(13, 8), Cell(14, 8),
        // 37..38 (left across bottom)
        Cell(14, 7), Cell(14, 6),
        // 39..43 (up left column of bottom arm; 39 is BLUE start)
        Cell(13, 6), Cell(12, 6), Cell(11, 6), Cell(10, 6), Cell(9, 6),
        // 44..49 (left across bottom row of left arm)
        Cell(8, 5), Cell(8, 4), Cell(8, 3), Cell(8, 2), Cell(8, 1), Cell(8, 0),
        // 50..51 (up left edge)
        Cell(7, 0), Cell(6, 0)
    )

    /** 8 safe squares on the 52-cell outer loop (4 starts + 4 stars). */
    val SAFE_OUTER_INDICES: Set<Int> = setOf(0, 8, 13, 21, 26, 34, 39, 47)
    val STAR_ONLY_INDICES: Set<Int> = setOf(8, 21, 34, 47)

    /** Private 5-cell home stretch lane for each color (relative steps 51..55). */
    private val HOME_STRETCHES: Map<LudoColor, List<Cell>> = mapOf(
        LudoColor.RED to listOf(Cell(7, 1), Cell(7, 2), Cell(7, 3), Cell(7, 4), Cell(7, 5)),
        LudoColor.GREEN to listOf(Cell(1, 7), Cell(2, 7), Cell(3, 7), Cell(4, 7), Cell(5, 7)),
        LudoColor.YELLOW to listOf(Cell(7, 13), Cell(7, 12), Cell(7, 11), Cell(7, 10), Cell(7, 9)),
        LudoColor.BLUE to listOf(Cell(13, 7), Cell(12, 7), Cell(11, 7), Cell(10, 7), Cell(9, 7))
    )

    /** Exact float positions inside the 6x6 corner yard for tokens 0..3. */
    private val YARD_SPOTS: Map<LudoColor, List<Pair<Float, Float>>> = mapOf(
        LudoColor.RED to listOf(1.9f to 1.9f, 4.1f to 1.9f, 1.9f to 4.1f, 4.1f to 4.1f),
        LudoColor.GREEN to listOf(10.9f to 1.9f, 13.1f to 1.9f, 10.9f to 4.1f, 13.1f to 4.1f),
        LudoColor.YELLOW to listOf(10.9f to 10.9f, 13.1f to 10.9f, 10.9f to 13.1f, 13.1f to 13.1f),
        LudoColor.BLUE to listOf(1.9f to 10.9f, 4.1f to 10.9f, 1.9f to 13.1f, 4.1f to 13.1f)
    )

    /** Exact float positions inside each color's center triangle (step 56). */
    private val GOAL_SPOTS: Map<LudoColor, List<Pair<Float, Float>>> = mapOf(
        LudoColor.RED to listOf(6.35f to 7.1f, 6.35f to 7.9f, 6.72f to 7.5f, 6.08f to 7.5f),
        LudoColor.GREEN to listOf(7.1f to 6.35f, 7.9f to 6.35f, 7.5f to 6.72f, 7.5f to 6.08f),
        LudoColor.YELLOW to listOf(8.65f to 7.1f, 8.65f to 7.9f, 8.28f to 7.5f, 8.92f to 7.5f),
        LudoColor.BLUE to listOf(7.1f to 8.65f, 7.9f to 8.65f, 7.5f to 8.28f, 7.5f to 8.92f)
    )

    fun outerIndexFor(color: LudoColor, step: Int): Int? {
        if (step !in 0..50) return null
        return (color.startIndex + step) % 52
    }

    fun isSafeStep(color: LudoColor, step: Int): Boolean {
        if (step !in 0..50) return true
        val idx = outerIndexFor(color, step) ?: return true
        return idx in SAFE_OUTER_INDICES
    }

    /**
     * Returns board coordinates in cell units `(colCenter, rowCenter)` within 0f..15f.
     */
    fun tokenCoords(color: LudoColor, tokenId: Int, step: Int): Pair<Float, Float> {
        val id = tokenId.coerceIn(0, 3)
        return when {
            step <= -1 -> YARD_SPOTS.getValue(color)[id]
            step in 0..50 -> {
                val cell = OUTER_LOOP[outerIndexFor(color, step)!!]
                (cell.col + 0.5f) to (cell.row + 0.5f)
            }
            step in 51..55 -> {
                val cell = HOME_STRETCHES.getValue(color)[step - 51]
                (cell.col + 0.5f) to (cell.row + 0.5f)
            }
            else -> GOAL_SPOTS.getValue(color)[id]
        }
    }

    fun homeStretchCell(color: LudoColor, index: Int): Cell = HOME_STRETCHES.getValue(color)[index]
}
