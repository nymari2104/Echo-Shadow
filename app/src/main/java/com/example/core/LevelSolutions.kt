package com.example.core

/**
 * Computed next-step hint derived by comparing the player's current [GameStateSnapshot.moveHistory]
 * against the verified winning sequence for a built-in level.
 *
 * @property stepIndex 0-based index of the step being suggested (0 = Step 1, 1 = Step 2, ...).
 * @property direction The recommended move direction for [stepIndex].
 * @property matchedPrefixCount Number of consecutive leading moves already matching the solution.
 * @property needsUndo True when the player has made at least one move that diverges from the
 * solution and should undo back to [matchedPrefixCount] before pressing [direction].
 */
data class StepHint(
    val stepIndex: Int,
    val direction: Direction,
    val matchedPrefixCount: Int,
    val needsUndo: Boolean
)

/**
 * Mathematically verified winning move sequences for all 40 built-in levels (World 1 & World 2),
 * serving as the single source of truth for both in-game step-by-step hints and unit tests.
 */
object LevelSolutions {

    val byLevelId: Map<Int, List<Direction>> = mapOf(
        // ==================== WORLD 1: THE ORIGINS (Levels 1..20) ====================

        // Level 1: Two-Floor Sync (K=4, 11 moves)
        1 to listOf(
            Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // Level 2: Double Trapdoor Tower (K=6, 16 moves)
        2 to listOf(
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.LEFT,
            Direction.LEFT, Direction.LEFT, Direction.UP, Direction.UP,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // Level 3: Quantum Ladder Lock (K=5, 12 moves)
        3 to listOf(
            Direction.LEFT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // Level 4: Controlled Collapse (K=5, 10 moves)
        4 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.UP,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // Level 5: Three-Ladder Weave (K=6, 14 moves)
        5 to listOf(
            Direction.RIGHT, Direction.LEFT, Direction.LEFT, Direction.LEFT, Direction.UP, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // Level 6: Dead-End Pulse (K=4, 7 moves — Zero Slack!)
        6 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.UP,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // Level 7: Sky Bridge Mutation (K=5, 11 moves — Zero Slack!)
        7 to listOf(
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // Level 8: Floor-Shift Elevator (K=5, 11 moves — Zero Slack!)
        8 to listOf(
            Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT,
            Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // Level 9: Vault Rug-Pull (K=5, 14 moves — Zero Slack!)
        9 to listOf(
            Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT,
            Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // Level 10: Ghost Ladder Desync (K=6, 13 moves — Zero Slack!)
        10 to listOf(
            Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // Level 11: Bootstrap Paradox Ladder (K=6, 14 moves — Zero Slack!)
        11 to listOf(
            Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.LEFT, Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // Level 12: Subterranean Intercept (K=6, 15 moves — Zero Slack!)
        12 to listOf(
            Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // Level 13: Chain-Reaction Paradox (K=7, 16 moves — Zero Slack!)
        13 to listOf(
            Direction.LEFT, Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // Level 14: Overhang Tunnel Drop (K=7, 16 moves — Zero Slack!)
        14 to listOf(
            Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // Level 15: The Grandmaster Paradox (K=8, 18 moves — Zero Slack!)
        15 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // Level 16: Four-Story Escalator (K=7, 4 Floors Y=0..6, 16 moves — Zero Slack!)
        16 to listOf(
            Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // Level 17: Skyscraper Cascade (K=7, 4 Floors Y=0..6, 16 moves — Zero Slack!)
        17 to listOf(
            Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // Level 18: Quad-Floor Inverted Relay (K=8, 4 Floors Y=0..6, 18 moves — Zero Slack!)
        18 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.UP, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // Level 19: Five-Story Babel (K=8, 5 Floors Y=0..8, 17 moves — Zero Slack!)
        19 to listOf(
            Direction.RIGHT, Direction.UP, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT
        ),

        // Level 20: Apex of Eternity (K=8, 5 Floors Y=0..8, 18 moves — Zero Slack!)
        20 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.UP, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // ==================== WORLD 2: QUANTUM TELEPORT PORTALS (Levels 21..40) ====================

        // World 2-1 (ID 21): Quantum Crossroads (K=5, 3 Floors, 13 moves)
        21 to listOf(
            Direction.UP, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-2 (ID 22): Twin-Portal Inversion (K=5, 3 Floors, 13 moves)
        22 to listOf(
            Direction.DOWN, Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-3 (ID 23): Portal Elevator Intercept (K=6, 3 Floors, 14 moves)
        23 to listOf(
            Direction.LEFT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT,
            Direction.DOWN, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-4 (ID 24): Trapdoor Into Portal (K=5, 3 Floors, 13 moves)
        24 to listOf(
            Direction.DOWN, Direction.LEFT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-5 (ID 25): Cross-Dimensional Weave (K=6, 3 Floors, 13 moves)
        25 to listOf(
            Direction.UP, Direction.LEFT, Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT,
            Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT
        ),

        // World 2-6 (ID 26): Triple-Gate Paradox (K=6, 3 Floors, 14 moves)
        26 to listOf(
            Direction.DOWN, Direction.LEFT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-7 (ID 27): Mid-Shaft Portal Catch (K=6, 3 Floors, 14 moves)
        27 to listOf(
            Direction.DOWN, Direction.LEFT, Direction.LEFT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-8 (ID 28): Four-Floor Quantum Spire (K=7, 4 Floors, 17 moves)
        28 to listOf(
            Direction.LEFT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-9 (ID 29): Inverted Sky Drop (K=7, 4 Floors, 17 moves)
        29 to listOf(
            Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.LEFT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-10 (ID 30): Five-Story Wormhole (K=8, 5 Floors, 18 moves)
        30 to listOf(
            Direction.UP, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-11 (ID 31): Quantum Fly-By Relay (K=7, 3 Floors, 14 moves)
        31 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-12 (ID 32): Ghost Overpass Portal (K=8, 3 Floors, 16 moves)
        32 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT
        ),

        // World 2-13 (ID 33): Phase-Shift Wormhole (K=8, 4 Floors, 16 moves)
        33 to listOf(
            Direction.UP, Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-14 (ID 34): Ping-Pong Portal Relay (K=8, 4 Floors, 16 moves)
        34 to listOf(
            Direction.UP, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.UP, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-15 (ID 35): Hold-And-Release Portal Drop (K=8, 4 Floors, 16 moves)
        35 to listOf(
            Direction.DOWN, Direction.LEFT, Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.UP, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-16 (ID 36): Five-Floor Quantum Hub (K=9, 5 Floors, 18 moves)
        36 to listOf(
            Direction.UP, Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.UP, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-17 (ID 37): Counter-Current Portals 5F (K=9, 5 Floors, 18 moves)
        37 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT,
            Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.LEFT, Direction.LEFT, Direction.LEFT, Direction.LEFT, Direction.LEFT
        ),

        // World 2-18 (ID 38): Double Portal Cascade 5F (K=9, 5 Floors, 18 moves)
        38 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-19 (ID 39): Six-Story Portal Labyrinth (K=10, 6 Floors, 20 moves)
        39 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        ),

        // World 2-20 (ID 40): Quantum Horizon Finale 6F (K=10, 6 Floors, 20 moves)
        40 to listOf(
            Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT
        )
    )

    /**
     * Checks [moveHistory] prefix-by-prefix against the verified solution for [levelId].
     * - 0 correct leading moves -> suggests Step 1 (index 0)
     * - 1 correct leading move  -> suggests Step 2 (index 1)
     * - 2 correct leading moves -> suggests Step 3 (index 2), etc.
     * If the player diverged after [matched] correct moves, [StepHint.needsUndo] is true while
     * still pointing at index [matched] so the player sees what step [matched + 1] should be.
     */
    fun computeStepHint(levelId: Int, moveHistory: List<Direction>): StepHint? {
        val solution = byLevelId[levelId] ?: return null
        var matched = 0
        while (matched < moveHistory.size && matched < solution.size && moveHistory[matched] == solution[matched]) {
            matched++
        }
        val nextDirection = solution.getOrNull(matched) ?: return null
        return StepHint(
            stepIndex = matched,
            direction = nextDirection,
            matchedPrefixCount = matched,
            needsUndo = moveHistory.size > matched
        )
    }
}

sealed interface HintRequestOutcome {
    /** A step hint is already visible for the current step; do not deduct another charge. */
    data object AlreadyRevealed : HintRequestOutcome

    /** No solution exists or the game is not currently playing; do nothing. */
    data object Unavailable : HintRequestOutcome

    /** Spent 1 charge and revealed the current step hint. */
    data class Revealed(val remainingHints: Int) : HintRequestOutcome

    /** Player has 0 hints remaining; prompt to watch a rewarded ad. */
    data object NeedsAdReward : HintRequestOutcome
}

/**
 * Pure consumable hint charge rules:
 * - New players begin with 3 hints ([DEFAULT_INITIAL_HINTS]).
 * - Watching a completed rewarded ad grants +1 hint ([REWARDED_AD_HINT_BONUS]).
 * - Tapping hint while a step is already revealed never double-charges.
 * - Completing the revealed step clears the active hint; undoing wrong moves keeps it visible.
 */
object HintEconomy {
    const val DEFAULT_INITIAL_HINTS = 3
    const val REWARDED_AD_HINT_BONUS = 1

    fun requestHint(
        hintCount: Int,
        isStepHintActive: Boolean,
        status: GameStatus,
        availableStepHint: StepHint?
    ): HintRequestOutcome {
        if (status != GameStatus.PLAYING || availableStepHint == null) {
            return HintRequestOutcome.Unavailable
        }
        if (isStepHintActive) {
            return HintRequestOutcome.AlreadyRevealed
        }
        return if (hintCount > 0) {
            HintRequestOutcome.Revealed(remainingHints = hintCount - 1)
        } else {
            HintRequestOutcome.NeedsAdReward
        }
    }

    fun applyAdReward(currentHintCount: Int): Int =
        currentHintCount.coerceAtLeast(0) + REWARDED_AD_HINT_BONUS

    fun shouldKeepStepHintAfterMove(
        wasActive: Boolean,
        moved: Boolean,
        prevHint: StepHint?,
        executedDirection: Direction,
        newStatus: GameStatus
    ): Boolean {
        if (!wasActive || newStatus != GameStatus.PLAYING) return false
        val completedHintedStep = moved &&
            prevHint != null &&
            !prevHint.needsUndo &&
            executedDirection == prevHint.direction
        return !completedHintedStep
    }
}
