package com.example

import com.example.audio.EchoAcousticSynthesizer
import com.example.audio.EchoAmbientBed
import com.example.audio.StereoChamberReverb
import com.example.audio.softLimitSample
import com.example.core.DefeatReason
import com.example.core.Direction
import com.example.core.GameManager
import com.example.core.GameStatus
import com.example.core.GridCoord
import com.example.core.GridManager
import com.example.core.HintEconomy
import com.example.core.HintRequestOutcome
import com.example.core.IsometricTrackGenerator
import com.example.core.LevelData
import com.example.core.LevelProgression
import com.example.core.LevelRepository
import com.example.core.LevelSolutions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM Unit Tests for Echo: Your Shadow Is Late Core Logic.
 */
class ExampleUnitTest {

    @Test
    fun level7_skyBridgeMutation_playerHoldsLowerSwitchSoShadowWalksOnSkyIsland() {
        val level7 = LevelRepository.defaultLevels[6]
        val gm = GameManager(level7)

        // Steps 1..5 (K=5): Player walks RIGHT 5 times. Because (2,2) is inactive, Player falls to (2,0) on Step 2!
        repeat(5) { gm.executeTurn(Direction.RIGHT) }
        val after5 = gm.getSnapshot()
        assertEquals(GridCoord(5, 0), after5.playerPos)
        assertEquals(GridCoord(0, 2), after5.shadowPos)

        // Step 6: Player walks RIGHT to (6,0), Shadow moves RIGHT to (1,2)
        gm.executeTurn(Direction.RIGHT)
        assertEquals(GridCoord(6, 0), gm.getSnapshot().playerPos)
        assertEquals(GridCoord(1, 2), gm.getSnapshot().shadowPos)

        // Step 7: Player steps onto lower switch (7,0)!
        // Because Player is on (7,0), bridge (2,2) activates so Shadow mutates its trajectory and walks ACROSS (2,2) instead of falling!
        gm.executeTurn(Direction.RIGHT)
        val after7 = gm.getSnapshot()
        assertEquals(GridCoord(7, 0), after7.playerPos)
        assertEquals(GridCoord(2, 2), after7.shadowPos)
    }

    @Test
    fun level9_vaultRugPull_steppingOffSwitchDropsStationaryShadowIntoIsolatedVault() {
        val level9 = LevelRepository.defaultLevels[8]
        val gm = GameManager(level9)

        // Steps 1..5: RIGHT, RIGHT, UP, RIGHT, RIGHT -> Player ends at (4,2), Shadow spawns at (0,2)
        val rec = listOf(Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT)
        for (d in rec) gm.executeTurn(d)

        // Steps 6..10: LEFT, RIGHT, LEFT, RIGHT, LEFT -> Player holds (3,0) on even steps (6, 8, 10)
        // so Shadow climbs to Roof and lands on Roof Bridge (4,4) at Step 10!
        val play = listOf(Direction.LEFT, Direction.RIGHT, Direction.LEFT, Direction.RIGHT, Direction.LEFT)
        for (d in play) gm.executeTurn(d)
        val after10 = gm.getSnapshot()
        assertEquals(GridCoord(3, 0), after10.playerPos)
        assertEquals(GridCoord(4, 4), after10.shadowPos)
        assertTrue(after10.shadowFinishedPlayback)

        // Step 11: Player steps RIGHT off (3,0) to (4,0), deactivating Roof Bridge (4,4) under the stationary Shadow
        // and dropping Shadow straight into the isolated mid-air Vault Switch (4,2)!
        gm.executeTurn(Direction.RIGHT)
        val after11 = gm.getSnapshot()
        assertEquals(GridCoord(4, 0), after11.playerPos)
        assertEquals(GridCoord(4, 2), after11.shadowPos)
        assertTrue(after11.isPlatePressed)
    }

    @Test
    fun allFifteenDefaultLevels_areMathematicallySolvable() {
        val solutions: Map<Int, List<Direction>> = LevelSolutions.byLevelId

        assertEquals(40, LevelRepository.defaultLevels.size)
        assertEquals(20, LevelRepository.levelsForWorld(1).size)
        assertEquals(20, LevelRepository.levelsForWorld(2).size)

        for (level in LevelRepository.defaultLevels) {
            // For all World 2 levels (21..40), verify Crossroads Start (at least 3 legal non-fatal moves at Step 1),
            // zero One-Way tiles, and multi-pair Teleport Portals!
            if (level.worldId == 2) {
                assertTrue(
                    "World 2 Level ${level.id} (${level.name}) must have ZERO one-way tiles",
                    level.oneWayTiles.isEmpty()
                )
                assertTrue(
                    "World 2 Level ${level.id} (${level.name}) must have at least 2 Teleport Portal pairs",
                    level.teleports.size >= 2
                )
                assertTrue(
                    "World 2 Level ${level.id} (${level.name}) must use explicit ladderSegments",
                    level.ladderSegments.isNotEmpty()
                )
                val legalFirstMoves = Direction.entries.count { dir ->
                    val probeGm = GameManager(level)
                    val (moved, snap1) = probeGm.executeTurn(dir)
                    moved && snap1.status == GameStatus.PLAYING && snap1.playerPos.y >= 0
                }
                assertTrue(
                    "World 2 Level ${level.id} (${level.name}) must have at least 3 open non-fatal moves from start=${level.start} on Step 1, but had $legalFirstMoves",
                    legalFirstMoves >= 3
                )
            }

            val gm = GameManager(level)
            val moves = solutions[level.id] ?: error("Missing test solution for level ${level.id}")
            var crossedPrimaryBridge = false
            var crossedSecondaryBridge = false
            val playerVisitedDuringRecording = mutableSetOf(level.start)
            val shadowVisitedDuringPlayback = mutableSetOf<GridCoord>()
            for (move in moves) {
                val (moved, snapAfter) = gm.executeTurn(move)
                assertTrue(
                    "Move $move was unexpectedly rejected on Level ${level.id} (${level.name}) at ${gm.getSnapshot().playerPos}: ${gm.getSnapshot().lastActionNote}",
                    moved
                )
                if (snapAfter.stepCount <= level.shadowMaxSteps) {
                    playerVisitedDuringRecording.add(snapAfter.playerPos)
                } else {
                    snapAfter.shadowPos?.let { shadowVisitedDuringPlayback.add(it) }
                }
                if (snapAfter.playerPos in level.inactiveRoads) crossedPrimaryBridge = true
                if (snapAfter.playerPos in level.secondaryInactiveRoads) crossedSecondaryBridge = true
            }
            val snap = gm.getSnapshot()
            assertEquals(
                "Level ${level.id} (${level.name}) should end in VICTORY, but was ${snap.status} at ${snap.playerPos} (shadow=${snap.shadowPos}, note=${snap.lastActionNote})",
                GameStatus.VICTORY,
                snap.status
            )

            // Strict Segmented Ladder + Trajectory Desync + Fly-By + Zero-Parking assertions for Levels 31..40:
            if (level.id in 31..40) {
                assertTrue(
                    "Level ${level.id} must have Dual-Channel bridges preventing switch parking",
                    level.secondaryPressurePlates.isNotEmpty() && level.secondaryInactiveRoads.isNotEmpty()
                )
                assertTrue(
                    "Level ${level.id} solution must cross both Orange and Magenta 1-tick fly-by bridges",
                    crossedPrimaryBridge && crossedSecondaryBridge
                )
                val allPlates = (level.pressurePlates + level.secondaryPressurePlates).toSet()
                assertTrue(
                    "Level ${level.id}: Shadow must NOT be parked on any plate at victory (shadow=${snap.shadowPos})",
                    snap.shadowPos == null || snap.shadowPos !in allPlates
                )
                val playerTouchedSecondaryDuringRecording = level.secondaryPressurePlates.any { it in playerVisitedDuringRecording }
                assertEquals(
                    "Level ${level.id}: Player should NEVER walk across the secondary fly-by switches during recording (Trajectory Desync required!)",
                    false,
                    playerTouchedSecondaryDuringRecording
                )
                val shadowPressedSecondaryDuringPlayback = level.secondaryPressurePlates.any { it in shadowVisitedDuringPlayback }
                assertTrue(
                    "Level ${level.id}: Shadow must be diverted onto the secondary fly-by switches during playback",
                    shadowPressedSecondaryDuringPlayback
                )
            }
        }
    }

    @Test
    fun world2_teleportPortalsAreBidirectional() {
        val level21 = LevelRepository.defaultLevels.first { it.id == 21 }
        val gm = GameManager(level21)

        // From start (2,2), stepping LEFT onto Portal 1A (1,2) warps immediately to Portal 1B (3,0)!
        val (moved1, snap1) = gm.executeTurn(Direction.LEFT)
        assertTrue(moved1)
        assertEquals(GridCoord(3, 0), snap1.playerPos)

        // Stepping LEFT to (2,0) and RIGHT back onto Portal 1B (3,0) warps in reverse back to Portal 1A (1,2)!
        gm.executeTurn(Direction.LEFT)
        assertEquals(GridCoord(2, 0), gm.getSnapshot().playerPos)
        val (movedReverse, snapReverse) = gm.executeTurn(Direction.RIGHT)
        assertTrue(movedReverse)
        assertEquals(GridCoord(1, 2), snapReverse.playerPos)
    }

    @Test
    fun abyssFall_triggersDefeat() {
        val level1 = LevelRepository.defaultLevels[0]
        val gm = GameManager(level1)
        val (_, snap) = gm.executeTurn(Direction.LEFT)
        assertEquals(GameStatus.DEFEAT, snap.status)
        assertEquals(DefeatReason.ABYSS_FALL, snap.defeatReason)
        assertNotNull(snap.defeatReason)
    }

    @Test
    fun allPuzzleLevels_cannotBeWonSoloWithoutShadow() {
        val violations = mutableListOf<String>()
        for (level in LevelRepository.defaultLevels) {
            if (level.pressurePlates.isEmpty() && level.secondaryPressurePlates.isEmpty()) continue
            val grid = GridManager(level)
            val visited = mutableSetOf(level.start)
            val parent = mutableMapOf<GridCoord, Pair<GridCoord, Direction>>()
            val queue = ArrayDeque<GridCoord>()
            queue.add(level.start)

            var foundGoal = false
            while (queue.isNotEmpty() && !foundGoal) {
                val curr = queue.removeFirst()
                val activeBefore = grid.getActiveInactiveRoads(curr, null)
                for (dir in Direction.entries) {
                    val movedPos = when (dir) {
                        Direction.UP, Direction.DOWN -> grid.getLadderTarget(curr, dir, activeBefore)
                        Direction.LEFT, Direction.RIGHT -> grid.resolveHorizontalMove(curr, dir, null)
                    } ?: continue
                    if (movedPos.y < 0) continue

                    val activeAfter = grid.getActiveInactiveRoads(movedPos, null)
                    val finalPos = if (!grid.isSolidRoad(movedPos, activeAfter)) {
                        val fallen = grid.findGravityLandingBelow(movedPos.x, movedPos.y, null)
                        grid.applyTeleportIfPresent(fallen, grid.getActiveInactiveRoads(fallen, null))
                    } else {
                        movedPos
                    }
                    if (finalPos.y < 0) continue

                    if (finalPos == level.goal) {
                        parent[finalPos] = curr to dir
                        // Reconstruct solo winning path
                        val path = mutableListOf<String>()
                        var node: GridCoord? = finalPos
                        while (node != null && node != level.start) {
                            val p = parent[node] ?: break
                            path.add("${p.second}->$node")
                            node = p.first
                        }
                        path.reverse()
                        violations.add("Level ${level.id} (${level.name}) solo-winnable in ${path.size} moves: ${path.joinToString(", ")}")
                        foundGoal = true
                        break
                    }
                    if (visited.add(finalPos)) {
                        parent[finalPos] = curr to dir
                        queue.add(finalPos)
                    }
                }
            }
        }
        assertTrue(
            "Found levels that can be beaten SOLO without Shadow:\n${violations.joinToString("\n")}",
            violations.isEmpty()
        )
    }

    @Test
    fun acousticAudioEngine_producesBoundedFiniteStereoAudio() {
        val waves = listOf(
            EchoAcousticSynthesizer.synthesizeStep(1, 0),
            EchoAcousticSynthesizer.synthesizeStep(2, 3),
            EchoAcousticSynthesizer.synthesizeClimb(true, 1, 1),
            EchoAcousticSynthesizer.synthesizeClimb(false, 2, 2),
            EchoAcousticSynthesizer.synthesizeShadowSpawn(1),
            EchoAcousticSynthesizer.synthesizeDrop(1),
            EchoAcousticSynthesizer.synthesizePlate(2),
            EchoAcousticSynthesizer.synthesizeTeleportOut(1),
            EchoAcousticSynthesizer.synthesizeTeleportOut(2),
            EchoAcousticSynthesizer.synthesizeTeleportIn(1),
            EchoAcousticSynthesizer.synthesizeTeleportIn(2),
            EchoAcousticSynthesizer.synthesizeParadox(),
            EchoAcousticSynthesizer.synthesizeAbyss(),
            EchoAcousticSynthesizer.synthesizeVictory(1),
            EchoAcousticSynthesizer.synthesizeVictory(2),
            EchoAcousticSynthesizer.synthesizeUiClick(),
            EchoAcousticSynthesizer.synthesizeUndo(1),
            EchoAcousticSynthesizer.synthesizeRestart(2)
        )

        for (wave in waves) {
            assertTrue("Wave should not be empty", wave.isNotEmpty())
            var maxAbs = 0f
            for (s in wave) {
                assertTrue("Sample must be finite", s.isFinite())
                val a = kotlin.math.abs(s)
                if (a > maxAbs) maxAbs = a
            }
            assertTrue("Wave should be audible (maxAbs=$maxAbs)", maxAbs > 0.02f)
            assertTrue("Wave should stay bounded (maxAbs=$maxAbs)", maxAbs <= 1.25f)
        }

        // Verify StereoChamberReverb + EchoAmbientBed World 1 -> World 2 crossfade stay finite & audible
        val ambient = EchoAmbientBed()
        ambient.setWorld(1)
        ambient.setEnabled(true)
        val reverb = StereoChamberReverb()
        val amb = FloatArray(2)
        val rev = FloatArray(2)
        var maxStereo = 0f

        for (i in 0 until 22050) {
            if (i == 11025) ambient.setWorld(2)
            ambient.nextSample(amb)
            val impulse = if (i < 100) 0.4f else 0f
            reverb.processSample(amb[0] + impulse, amb[1] + impulse * 0.8f, rev)
            val l = softLimitSample(amb[0] + rev[0] * 0.6f)
            val r = softLimitSample(amb[1] + rev[1] * 0.6f)
            assertTrue(l.isFinite() && r.isFinite())
            maxStereo = maxOf(maxStereo, kotlin.math.abs(l), kotlin.math.abs(r))
        }
        assertTrue("Stereo mix should be audible and soft-limited (max=$maxStereo)", maxStereo in 0.01f..1.0f)
    }

    @Test
    fun stepHint_checksCurrentStepsAndAdvancesStepByStep() {
        val level21 = LevelRepository.defaultLevels.first { it.id == 21 }
        val gm = GameManager(level21)

        // 0 moves -> hints Step 1 (index 0, UP)
        val h0 = LevelSolutions.computeStepHint(level21.id, gm.getSnapshot().moveHistory)
        assertNotNull(h0)
        assertEquals(0, h0!!.stepIndex)
        assertEquals(Direction.UP, h0.direction)
        assertFalse(h0.needsUndo)

        // Wrong first move (LEFT instead of UP) -> still hints Step 1 (index 0, UP) with needsUndo=true
        gm.executeTurn(Direction.LEFT)
        val hWrongFirst = LevelSolutions.computeStepHint(level21.id, gm.getSnapshot().moveHistory)
        assertNotNull(hWrongFirst)
        assertEquals(0, hWrongFirst!!.stepIndex)
        assertEquals(Direction.UP, hWrongFirst.direction)
        assertTrue(hWrongFirst.needsUndo)

        // Undo restores moveHistory cleanly -> back to Step 1 without needsUndo
        gm.undo()
        assertTrue(gm.getSnapshot().moveHistory.isEmpty())

        // Follow Step 1 (UP) -> hints Step 2 (index 1, LEFT)
        gm.executeTurn(Direction.UP)
        val h1 = LevelSolutions.computeStepHint(level21.id, gm.getSnapshot().moveHistory)
        assertNotNull(h1)
        assertEquals(1, h1!!.stepIndex)
        assertEquals(Direction.LEFT, h1.direction)
        assertFalse(h1.needsUndo)

        // Follow Step 2 (LEFT) -> hints Step 3 (index 2, RIGHT)
        gm.executeTurn(Direction.LEFT)
        val h2 = LevelSolutions.computeStepHint(level21.id, gm.getSnapshot().moveHistory)
        assertNotNull(h2)
        assertEquals(2, h2!!.stepIndex)
        assertEquals(Direction.RIGHT, h2.direction)
        assertFalse(h2.needsUndo)

        // Follow remaining hints all the way to Victory (including steps past K=5)
        var guard = 0
        while (gm.getSnapshot().status == GameStatus.PLAYING && guard < 30) {
            val next = LevelSolutions.computeStepHint(level21.id, gm.getSnapshot().moveHistory)
            assertNotNull("Expected hint at step ${gm.getSnapshot().stepCount}", next)
            assertFalse(next!!.needsUndo)
            val (moved, _) = gm.executeTurn(next.direction)
            assertTrue(moved)
            guard++
        }
        assertEquals(GameStatus.VICTORY, gm.getSnapshot().status)
    }

    @Test
    fun hintEconomy_deductsProtectsAndRewardsCorrectly() {
        val level1 = LevelRepository.defaultLevels.first { it.id == 1 }
        val step1Hint = LevelSolutions.computeStepHint(level1.id, emptyList())
        assertNotNull(step1Hint)

        // Default starts at 3 hints
        assertEquals(3, HintEconomy.DEFAULT_INITIAL_HINTS)

        // First request spends 1 -> 2 remaining
        val r1 = HintEconomy.requestHint(
            hintCount = 3,
            isStepHintActive = false,
            status = GameStatus.PLAYING,
            availableStepHint = step1Hint
        )
        assertEquals(HintRequestOutcome.Revealed(2), r1)

        // Tapping hint again while already revealed does NOT double-charge
        val rDoubleTap = HintEconomy.requestHint(
            hintCount = 2,
            isStepHintActive = true,
            status = GameStatus.PLAYING,
            availableStepHint = step1Hint
        )
        assertEquals(HintRequestOutcome.AlreadyRevealed, rDoubleTap)

        // Executing the revealed step clears active hint; executing wrong/undo step keeps it
        assertFalse(
            HintEconomy.shouldKeepStepHintAfterMove(
                wasActive = true,
                moved = true,
                prevHint = step1Hint,
                executedDirection = step1Hint!!.direction,
                newStatus = GameStatus.PLAYING
            )
        )
        assertTrue(
            HintEconomy.shouldKeepStepHintAfterMove(
                wasActive = true,
                moved = true,
                prevHint = step1Hint.copy(needsUndo = true),
                executedDirection = step1Hint.direction,
                newStatus = GameStatus.PLAYING
            )
        )

        // At 0 hints, requesting a hint triggers NeedsAdReward prompt
        val rEmpty = HintEconomy.requestHint(
            hintCount = 0,
            isStepHintActive = false,
            status = GameStatus.PLAYING,
            availableStepHint = step1Hint
        )
        assertEquals(HintRequestOutcome.NeedsAdReward, rEmpty)

        // Completing a Rewarded Ad adds +1 hint
        assertEquals(1, HintEconomy.applyAdReward(0))
        assertEquals(4, HintEconomy.applyAdReward(3))
    }

    @Test
    fun levelProgression_enforcesStrictSequentialUnlockAndChapterPaging() {
        val levels = LevelRepository.defaultLevels
        val emptyCompleted = emptySet<Int>()

        // Fresh profile: only Level 1 (index 0) is unlocked; World 2 is fully locked
        assertTrue(LevelProgression.isLevelUnlocked(0, levels, emptyCompleted))
        assertFalse(LevelProgression.isLevelUnlocked(1, levels, emptyCompleted))
        assertFalse(LevelProgression.isLevelUnlocked(20, levels, emptyCompleted))
        assertEquals(0, LevelProgression.highestUnlockedIndex(levels, emptyCompleted))
        assertEquals(0, LevelProgression.defaultFocusIndexInWorld(1, levels, emptyCompleted))
        assertEquals(-1, LevelProgression.defaultFocusIndexInWorld(2, levels, emptyCompleted))

        // Clearing Levels 1..10 unlocks Level 11 (Chapter II index 1) while keeping Level 12 locked
        val firstTenIds = levels.take(10).map { it.id }.toSet()
        assertTrue(LevelProgression.isLevelUnlocked(10, levels, firstTenIds))
        assertFalse(LevelProgression.isLevelUnlocked(11, levels, firstTenIds))
        assertEquals(1, LevelProgression.chapterForIndexInWorld(10))
        assertEquals(0, LevelProgression.chapterForIndexInWorld(9))
        assertEquals(10, LevelProgression.defaultFocusIndexInWorld(1, levels, firstTenIds))

        // Clearing all 20 World 1 levels unlocks World 2 Level 1 (global index 20)
        val world1Ids = levels.take(20).map { it.id }.toSet()
        assertTrue(LevelProgression.isLevelUnlocked(20, levels, world1Ids))
        assertFalse(LevelProgression.isLevelUnlocked(21, levels, world1Ids))
        assertEquals(20, LevelProgression.defaultFocusIndexInWorld(2, levels, world1Ids))
    }

    @Test
    fun isometricTrackGenerator_isDeterministicAndFadesBothEndsInMiddle() {
        val w1a = IsometricTrackGenerator.generateTrack(worldId = 1, levelCount = 20)
        val w1b = IsometricTrackGenerator.generateTrack(worldId = 1, levelCount = 20)
        val w2 = IsometricTrackGenerator.generateTrack(worldId = 2, levelCount = 20)

        // Seeded 2-axis 30° lattice is 100% deterministic, strictly orthogonal per step, and collision-free
        assertEquals(w1a.nodes, w1b.nodes)
        assertEquals(w1a.sideMonuments, w1b.sideMonuments)
        assertEquals(20, w1a.nodes.size)
        assertEquals(20, w2.nodes.size)
        assertTrue("World 1 should include Echo Beacon & Terrace side monuments", w1a.sideMonuments.isNotEmpty())

        val w1Cells = HashSet<Pair<Int, Int>>()
        for (i in w1a.nodes.indices) {
            val n = w1a.nodes[i]
            assertTrue("Duplicate grid cell at node $i: (${n.gx}, ${n.gy})", w1Cells.add(n.gx to n.gy))
            if (i > 0) {
                val prev = w1a.nodes[i - 1]
                assertTrue(n.spinePos > prev.spinePos)
                val manhattan = kotlin.math.abs(n.gx - prev.gx) + kotlin.math.abs(n.gy - prev.gy)
                assertEquals("Every step must move strictly 1 unit along an isometric axis", 1, manhattan)
            }
        }
        for (m in w1a.sideMonuments) {
            assertTrue("Side monument collided with existing cell (${m.gx}, ${m.gy})", w1Cells.add(m.gx to m.gy))
        }
        assertTrue(w1a.maxCameraPos > 10f)

        // At start (cameraPos = 0): lower-left Level 1 stays crisp (1.0), far upper-right fades (< 0.35)
        val startAtBottom = IsometricTrackGenerator.computeDualEndEdgeAlpha(0.0f, 0f, w1a.maxCameraPos)
        val startAtFarTop = IsometricTrackGenerator.computeDualEndEdgeAlpha(0.98f, 0f, w1a.maxCameraPos)
        assertTrue("Expected Level 1 crisp at start, got $startAtBottom", startAtBottom > 0.95f)
        assertTrue("Expected far top-right faded at start, got $startAtFarTop", startAtFarTop < 0.35f)

        // In the middle of the 20 levels: BOTH lower-left & upper-right ends fade, while center stays crisp!
        val midCam = w1a.maxCameraPos * 0.5f
        val midLower = IsometricTrackGenerator.computeDualEndEdgeAlpha(0.02f, midCam, w1a.maxCameraPos)
        val midCenter = IsometricTrackGenerator.computeDualEndEdgeAlpha(0.50f, midCam, w1a.maxCameraPos)
        val midUpper = IsometricTrackGenerator.computeDualEndEdgeAlpha(0.98f, midCam, w1a.maxCameraPos)
        assertTrue("Expected lower-left faded in middle, got $midLower", midLower < 0.30f)
        assertTrue("Expected center crisp in middle, got $midCenter", midCenter > 0.99f)
        assertTrue("Expected upper-right faded in middle, got $midUpper", midUpper < 0.30f)

        // At the summit (cameraPos = maxCameraPos): summit stays crisp, lower-left fades
        val summitLower = IsometricTrackGenerator.computeDualEndEdgeAlpha(0.02f, w1a.maxCameraPos, w1a.maxCameraPos)
        val summitTop = IsometricTrackGenerator.computeDualEndEdgeAlpha(0.95f, w1a.maxCameraPos, w1a.maxCameraPos)
        assertTrue("Expected lower-left faded at summit, got $summitLower", summitLower < 0.30f)
        assertTrue("Expected summit crisp at top, got $summitTop", summitTop > 0.95f)
    }
}
