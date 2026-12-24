package com.example.ludo

import kotlin.random.Random

/**
 * Pure Kotlin official Royal Ludo rules engine + smart tactical AI bot.
 * Stateless so both offline games and Firestore online matches stay 100% deterministic.
 */
object LudoEngine {

    const val HOME_STEP = 56
    const val INITIAL_BOARD_STRING = "R:-1,-1,-1,-1|G:-1,-1,-1,-1|Y:-1,-1,-1,-1|B:-1,-1,-1,-1"

    fun initialPositions(): Map<LudoColor, List<Int>> = mapOf(
        LudoColor.RED to listOf(-1, -1, -1, -1),
        LudoColor.GREEN to listOf(-1, -1, -1, -1),
        LudoColor.YELLOW to listOf(-1, -1, -1, -1),
        LudoColor.BLUE to listOf(-1, -1, -1, -1)
    )

    fun colorsForPlayerCount(count: Int, preferred: LudoColor = LudoColor.RED): List<LudoColor> {
        return when (count) {
            2 -> listOf(preferred, oppositeColor(preferred))
            3 -> {
                val all = listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE)
                val start = all.indexOf(preferred).coerceAtLeast(0)
                listOf(all[start], all[(start + 1) % 4], all[(start + 2) % 4])
            }
            else -> {
                val all = listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE)
                val start = all.indexOf(preferred).coerceAtLeast(0)
                (0..3).map { all[(start + it) % 4] }
            }
        }
    }

    fun oppositeColor(color: LudoColor): LudoColor = when (color) {
        LudoColor.RED -> LudoColor.YELLOW
        LudoColor.YELLOW -> LudoColor.RED
        LudoColor.GREEN -> LudoColor.BLUE
        LudoColor.BLUE -> LudoColor.GREEN
    }

    fun serializeBoard(positions: Map<LudoColor, List<Int>>): String {
        return LudoColor.entries.joinToString("|") { c ->
            val list = positions[c] ?: listOf(-1, -1, -1, -1)
            "${c.shortCode}:${list.joinToString(",")}"
        }
    }

    fun deserializeBoard(encoded: String): Map<LudoColor, List<Int>> {
        val result = initialPositions().toMutableMap()
        if (encoded.isBlank()) return result
        encoded.split("|").forEach { part ->
            val split = part.split(":")
            if (split.size == 2) {
                val color = LudoColor.fromName(split[0])
                val steps = split[1].split(",").mapNotNull { it.trim().toIntOrNull()?.coerceIn(-1, HOME_STEP) }
                if (steps.size == 4) {
                    result[color] = steps
                }
            }
        }
        return result
    }

    fun legalTokenIds(
        positions: Map<LudoColor, List<Int>>,
        color: LudoColor,
        dice: Int
    ): List<Int> {
        if (dice !in 1..6) return emptyList()
        val steps = positions[color] ?: return emptyList()
        return steps.mapIndexedNotNull { idx, step ->
            when {
                step == -1 && dice == 6 -> idx
                step in 0 until HOME_STEP && step + dice <= HOME_STEP -> idx
                else -> null
            }
        }
    }

    fun applyMove(
        positions: Map<LudoColor, List<Int>>,
        color: LudoColor,
        tokenId: Int,
        dice: Int,
        activeColors: Set<LudoColor>
    ): LudoMoveOutcome {
        val next = positions.mapValues { it.value.toMutableList() }.toMutableMap()
        val list = next.getValue(color)
        val fromStep = list[tokenId]
        val toStep = if (fromStep == -1) 0 else (fromStep + dice).coerceAtMost(HOME_STEP)
        list[tokenId] = toStep

        val exitedYard = fromStep == -1
        val reachedHome = toStep == HOME_STEP
        val captured = mutableListOf<Pair<LudoColor, Int>>()

        // Capture opponents if landing on a non-safe outer square
        if (toStep in 0..50) {
            val targetOuter = LudoBoardPaths.outerIndexFor(color, toStep)
            if (targetOuter != null && targetOuter !in LudoBoardPaths.SAFE_OUTER_INDICES) {
                for (otherColor in activeColors) {
                    if (otherColor == color) continue
                    val otherList = next.getValue(otherColor)
                    for (oid in otherList.indices) {
                        val oStep = otherList[oid]
                        if (oStep in 0..50 && LudoBoardPaths.outerIndexFor(otherColor, oStep) == targetOuter) {
                            otherList[oid] = -1
                            captured.add(otherColor to oid)
                        }
                    }
                }
            }
        }

        val playerFinished = list.all { it == HOME_STEP }
        val bonusTurn = !playerFinished && (dice == 6 || captured.isNotEmpty() || reachedHome)

        val summary = when {
            playerFinished -> "${color.displayName} finished all 4 tokens!"
            reachedHome -> "${color.displayName} reached Home! Bonus roll!"
            captured.isNotEmpty() -> "${color.displayName} captured ${captured.first().first.displayName}! Bonus roll!"
            exitedYard -> "${color.displayName} unlocked a token!"
            dice == 6 -> "${color.displayName} rolled 6! Bonus roll!"
            else -> "${color.displayName} moved $dice steps"
        }

        return LudoMoveOutcome(
            newPositions = next.mapValues { it.value.toList() },
            movedFromStep = fromStep,
            movedToStep = toStep,
            capturedTokens = captured,
            reachedHome = reachedHome,
            exitedYard = exitedYard,
            bonusTurn = bonusTurn,
            playerFinished = playerFinished,
            summary = summary
        )
    }

    fun chooseAiToken(
        positions: Map<LudoColor, List<Int>>,
        color: LudoColor,
        dice: Int,
        activeColors: Set<LudoColor>,
        difficulty: LudoDifficulty
    ): Int? {
        val legal = legalTokenIds(positions, color, dice)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal.first()
        if (difficulty == LudoDifficulty.EASY && Random.nextFloat() < 0.45f) {
            return legal.random()
        }

        val scored = legal.map { tokenId ->
            val currentStep = positions.getValue(color)[tokenId]
            val outcome = applyMove(positions, color, tokenId, dice, activeColors)
            val newStep = outcome.movedToStep
            var score = 0.0

            // Top priorities
            if (outcome.reachedHome) score += 120.0
            if (outcome.capturedTokens.isNotEmpty()) score += 95.0 + outcome.capturedTokens.size * 20.0
            if (outcome.exitedYard) score += if (difficulty == LudoDifficulty.HARD) 72.0 else 58.0

            // Entering safe home stretch
            if (currentStep <= 50 && newStep in 51..55) score += 52.0

            // Landing on safe star square
            if (newStep in 0..50 && LudoBoardPaths.isSafeStep(color, newStep)) score += 38.0

            // Escaping danger behind current square
            if (difficulty != LudoDifficulty.EASY) {
                val dangerBefore = countThreats(positions, color, currentStep, activeColors)
                val dangerAfter = countThreats(outcome.newPositions, color, newStep, activeColors)
                score += (dangerBefore - dangerAfter) * if (difficulty == LudoDifficulty.HARD) 26.0 else 14.0
            }

            // Advance furthest vulnerable token slightly so bot finishes efficiently
            score += (newStep.coerceAtLeast(0)) * 0.55

            // Tiny natural jitter so identical positions feel alive
            score += Random.nextDouble(0.0, if (difficulty == LudoDifficulty.HARD) 2.5 else 12.0)

            tokenId to score
        }
        return scored.maxByOrNull { it.second }?.first ?: legal.first()
    }

    private fun countThreats(
        positions: Map<LudoColor, List<Int>>,
        color: LudoColor,
        step: Int,
        activeColors: Set<LudoColor>
    ): Int {
        if (step !in 0..50) return 0
        val myOuter = LudoBoardPaths.outerIndexFor(color, step) ?: return 0
        if (myOuter in LudoBoardPaths.SAFE_OUTER_INDICES) return 0
        var threats = 0
        for (other in activeColors) {
            if (other == color) continue
            for (oStep in positions[other].orEmpty()) {
                if (oStep !in 0..50) continue
                val oOuter = LudoBoardPaths.outerIndexFor(other, oStep) ?: continue
                val dist = (myOuter - oOuter + 52) % 52
                if (dist in 1..6) threats++
            }
        }
        return threats
    }
}
