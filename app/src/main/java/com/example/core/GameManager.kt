package com.example.core

/**
 * GameManager: Orchestrates the turn-based puzzle loop, coordinating GridManager,
 * PlayerController, and ShadowController, supporting dynamic Path Mutation ("Sự Đột Biến")
 * and World 2 One-Way Tiles (which block backtracking, pin Shadows, and can trap entities).
 */
class GameManager(initialLevel: LevelData) {

    var level: LevelData = initialLevel
        private set

    var gridManager: GridManager = GridManager(initialLevel)
        private set

    private var playerController = PlayerController(initialLevel.start)
    private var shadowController = ShadowController(initialLevel.shadowMaxSteps, initialLevel.start)

    var stepCount: Int = 0
        private set

    var status: GameStatus = GameStatus.PLAYING
        private set

    var defeatReason: DefeatReason? = null
        private set

    var lastActionNote: String = "Bóng sẽ lưu ${initialLevel.shadowMaxSteps} bước đầu tiên của bạn."
        private set

    private var lastPlayerWarpEntry: GridCoord? = null
    private var lastShadowWarpEntry: GridCoord? = null

    private val moveHistory = mutableListOf<Direction>()
    private val historyStack = ArrayDeque<InternalHistoryEntry>()

    private data class InternalHistoryEntry(
        val stepCount: Int,
        val playerPos: GridCoord,
        val prevPlayerPos: GridCoord?,
        val playerFacing: Direction,
        val recordedPositions: List<GridCoord>,
        val recordedDirections: List<Direction>,
        val shadowPos: GridCoord?,
        val prevShadowPos: GridCoord?,
        val playbackIndex: Int,
        val isFinishedPlayback: Boolean,
        val status: GameStatus,
        val defeatReason: DefeatReason?,
        val lastActionNote: String,
        val moveHistory: List<Direction>
    )

    fun loadLevel(newLevel: LevelData) {
        level = newLevel
        gridManager = GridManager(newLevel)
        restart()
    }

    /**
     * Instant zero-latency restart of the current level.
     */
    fun restart(): GameStateSnapshot {
        playerController = PlayerController(level.start)
        shadowController = ShadowController(level.shadowMaxSteps, level.start)
        stepCount = 0
        status = GameStatus.PLAYING
        defeatReason = null
        lastPlayerWarpEntry = null
        lastShadowWarpEntry = null
        moveHistory.clear()
        historyStack.clear()
        lastActionNote = "Bóng sẽ lưu ${level.shadowMaxSteps} bước đầu tiên của bạn."
        return getSnapshot()
    }

    /**
     * Undoes the last step so players can experiment with timing without restarting from scratch.
     */
    fun undo(): GameStateSnapshot {
        val prev = historyStack.removeLastOrNull() ?: return getSnapshot()
        stepCount = prev.stepCount
        playerController.restore(prev.playerPos, prev.prevPlayerPos, prev.playerFacing)
        shadowController.restore(
            prev.recordedPositions,
            prev.recordedDirections,
            prev.shadowPos,
            prev.prevShadowPos,
            prev.playbackIndex,
            prev.isFinishedPlayback
        )
        moveHistory.clear()
        moveHistory.addAll(prev.moveHistory)
        status = prev.status
        defeatReason = prev.defeatReason
        lastActionNote = prev.lastActionNote
        lastPlayerWarpEntry = null
        lastShadowWarpEntry = null
        return getSnapshot()
    }

    private fun resolveEntityMoveWithWarp(
        origin: GridCoord,
        dir: Direction,
        otherEntityPos: GridCoord?
    ): GridManager.MoveResolution? {
        return when (dir) {
            Direction.UP, Direction.DOWN -> {
                val activeNow = gridManager.getActiveInactiveRoads(origin, otherEntityPos)
                gridManager.getLadderTargetWithWarp(
                    currentPos = origin,
                    direction = dir,
                    activeInactiveRoads = activeNow
                )
            }
            Direction.LEFT, Direction.RIGHT -> {
                gridManager.resolveHorizontalMoveWithWarp(
                    currentPos = origin,
                    direction = dir,
                    otherEntityPos = otherEntityPos
                )
            }
        }
    }

    private fun resolveEntityMove(
        origin: GridCoord,
        dir: Direction,
        otherEntityPos: GridCoord?
    ): GridCoord? = resolveEntityMoveWithWarp(origin, dir, otherEntityPos)?.finalPos

    /**
     * Determines why a Player move from [origin] in [direction] failed, returning a helpful
     * Vietnamese one-way block message if a One-Way Tile caused the block.
     */
    private fun findOneWayBlockReason(origin: GridCoord, direction: Direction, shadowPos: GridCoord?): String? {
        val exitDir = gridManager.getOneWayDirection(origin)
        if (exitDir != null && direction == exitDir.opposite()) {
            return "Bị chặn bởi sàn một chiều (${exitDir.symbol})! Không thể đi ngược."
        }
        if (direction == Direction.LEFT || direction == Direction.RIGHT) {
            val target = GridCoord(origin.x + direction.dx, origin.y)
            val active = gridManager.getActiveInactiveRoads(target, shadowPos)
            if (gridManager.isSolidRoad(target, active)) {
                val entryDir = gridManager.getOneWayDirection(target)
                if (entryDir != null && direction == entryDir.opposite()) {
                    return "Ô kế tiếp là sàn một chiều (${entryDir.symbol})! Không thể đi ngược chiều."
                }
            }
        } else {
            val activeNow = gridManager.getActiveInactiveRoads(origin, shadowPos)
            val target = gridManager.findConnectedLadderLanding(origin, direction, activeNow)
            if (target != null) {
                val entryDir = gridManager.getOneWayDirection(target)
                if (entryDir != null && direction == entryDir.opposite()) {
                    return "Cổng thang một chiều (${entryDir.symbol}) chặn hướng đi này!"
                }
            }
        }
        return null
    }

    /**
     * Checks whether the Player has at least one legal move (not blocked by One-Way Tiles or missing ladders).
     */
    private fun hasAnyLegalPlayerMove(playerPos: GridCoord, shadowPos: GridCoord?): Boolean {
        for (dir in Direction.entries) {
            val move = resolveEntityMove(playerPos, dir, shadowPos)
            if (move != null) return true
        }
        return false
    }

    /**
     * Executes 1 turn in the given [direction].
     */
    fun executeTurn(direction: Direction): Pair<Boolean, GameStateSnapshot> {
        if (status != GameStatus.PLAYING) {
            return false to getSnapshot()
        }

        val currentPos = playerController.currentPos
        val currentShadow = shadowController.currentPos
        val nextStepNumber = stepCount + 1
        val scheduledShadowDir = shadowController.getScheduledDirectionForStep(nextStepNumber)

        // Validate UP/DOWN ladder availability for Player (including phantom floors that may flash ON this turn)
        var possibleLadderIfActive: GridCoord? = null
        if (direction == Direction.UP || direction == Direction.DOWN) {
            possibleLadderIfActive = gridManager.getLadderTarget(
                currentPos = currentPos,
                direction = direction,
                activeInactiveRoads = gridManager.allInactiveRoadSet
            )
            if (possibleLadderIfActive == null) {
                val blockMsg = findOneWayBlockReason(currentPos, direction, currentShadow)
                if (blockMsg != null) {
                    lastActionNote = blockMsg
                }
                return false to getSnapshot()
            }
        }

        // Two-pass coupled resolution so Player can hold/flash a bridge for Shadow AND Shadow can flash a bridge/ladder floor for Player
        val prelimPlayerPos = resolveEntityMove(currentPos, direction, currentShadow) ?: possibleLadderIfActive
        if (prelimPlayerPos == null) {
            val blockMsg = findOneWayBlockReason(currentPos, direction, currentShadow)
            if (blockMsg != null) {
                lastActionNote = blockMsg
            }
            return false to getSnapshot()
        }

        val prelimShadowPos: GridCoord? = when {
            nextStepNumber < level.shadowMaxSteps -> null
            nextStepNumber == level.shadowMaxSteps -> level.start
            scheduledShadowDir != null && currentShadow != null -> {
                // Shadow executes its scheduled direction against the live GridManager!
                // If blocked by a One-Way Tile or missing ladder, Shadow stalls / gets pinned in place!
                resolveEntityMove(currentShadow, scheduledShadowDir, prelimPlayerPos) ?: currentShadow
            }
            else -> currentShadow
        }

        // Pass 2: Re-evaluate Player move with prelimShadowPos (critical for 1-tick Fly-By bridges & vertical flash-climbs!)
        val targetPlayerRes = resolveEntityMoveWithWarp(currentPos, direction, prelimShadowPos)
        if (targetPlayerRes == null) {
            val blockMsg = findOneWayBlockReason(currentPos, direction, prelimShadowPos)
            if (blockMsg != null) {
                lastActionNote = blockMsg
            }
            return false to getSnapshot()
        }
        val targetPlayerPos = targetPlayerRes.finalPos
        var playerWarpEntry = targetPlayerRes.warpEntry

        // Re-evaluate Shadow move with targetPlayerPos (in case Player just stepped onto a switch!)
        var shadowWarpEntry: GridCoord? = null
        val targetShadowPos: GridCoord? = when {
            nextStepNumber < level.shadowMaxSteps -> null
            nextStepNumber == level.shadowMaxSteps -> level.start
            scheduledShadowDir != null && currentShadow != null -> {
                val sRes = resolveEntityMoveWithWarp(currentShadow, scheduledShadowDir, targetPlayerPos)
                if (sRes != null) {
                    shadowWarpEntry = sRes.warpEntry
                    sRes.finalPos
                } else {
                    currentShadow
                }
            }
            else -> currentShadow
        }

        // Save history snapshot before mutating state
        historyStack.addLast(
            InternalHistoryEntry(
                stepCount = stepCount,
                playerPos = playerController.currentPos,
                prevPlayerPos = playerController.previousPos,
                playerFacing = playerController.facing,
                recordedPositions = shadowController.recordedPositions,
                recordedDirections = shadowController.recordedDirections,
                shadowPos = shadowController.currentPos,
                prevShadowPos = shadowController.previousPos,
                playbackIndex = shadowController.playbackIndex,
                isFinishedPlayback = shadowController.isFinishedPlayback,
                status = status,
                defeatReason = defeatReason,
                lastActionNote = lastActionNote,
                moveHistory = moveHistory.toList()
            )
        )

        // Commit turn
        stepCount = nextStepNumber
        moveHistory.add(direction)
        playerController.moveTo(targetPlayerPos, direction)
        shadowController.commitStep(
            newStepCount = stepCount,
            playerDirection = direction,
            newPlayerPos = playerController.currentPos,
            resolvedShadowPos = targetShadowPos
        )

        // Pass 3: End-of-turn gravity check if an InactiveRoad deactivated beneath Shadow or Player
        var activeRoadsNow = gridManager.getActiveInactiveRoads(
            playerController.currentPos,
            shadowController.currentPos
        )

        val sPosBeforeFall = shadowController.currentPos
        if (sPosBeforeFall != null && sPosBeforeFall.y >= 0 && !gridManager.isSolidRoad(sPosBeforeFall, activeRoadsNow)) {
            val fallenShadow = gridManager.findGravityLandingBelow(
                x = sPosBeforeFall.x,
                fromY = sPosBeforeFall.y,
                otherEntityPos = playerController.currentPos
            )
            val activeForFallenShadow = gridManager.getActiveInactiveRoads(playerController.currentPos, fallenShadow)
            val shadowFallRes = gridManager.applyTeleportWithEntry(fallenShadow, activeForFallenShadow)
            if (shadowFallRes.warpEntry != null) {
                shadowWarpEntry = shadowFallRes.warpEntry
            }
            shadowController.updateFallenPos(shadowFallRes.finalPos)
            activeRoadsNow = gridManager.getActiveInactiveRoads(
                playerController.currentPos,
                shadowController.currentPos
            )
        }

        val pPosBeforeFall = playerController.currentPos
        if (pPosBeforeFall.y >= 0 && !gridManager.isSolidRoad(pPosBeforeFall, activeRoadsNow)) {
            val fallenPlayer = gridManager.findGravityLandingBelow(
                x = pPosBeforeFall.x,
                fromY = pPosBeforeFall.y,
                otherEntityPos = shadowController.currentPos
            )
            val activeForFallenPlayer = gridManager.getActiveInactiveRoads(fallenPlayer, shadowController.currentPos)
            val playerFallRes = gridManager.applyTeleportWithEntry(fallenPlayer, activeForFallenPlayer)
            if (playerFallRes.warpEntry != null) {
                playerWarpEntry = playerFallRes.warpEntry
            }
            playerController.updateFallenPos(playerFallRes.finalPos)
        }

        lastPlayerWarpEntry = playerWarpEntry
        lastShadowWarpEntry = shadowWarpEntry

        val finalPlayerPos = playerController.currentPos
        val prevPlayerPos = playerController.previousPos
        val finalShadowPos = shadowController.currentPos
        val prevShadowPos = shadowController.previousPos

        // Evaluate Defeat Conditions
        // 1. Fall into Abyss (Y < 0)
        if (finalPlayerPos.y < 0) {
            status = GameStatus.DEFEAT
            defeatReason = DefeatReason.ABYSS_FALL
            lastActionNote = "Rơi xuống vực thẳm!"
            return true to getSnapshot()
        }

        // 2. Direct Collision (Player and Shadow on the exact same cell at the end of turn)
        if (finalShadowPos != null && finalPlayerPos == finalShadowPos) {
            status = GameStatus.DEFEAT
            defeatReason = DefeatReason.DIRECT_COLLISION
            lastActionNote = "Va chạm trực tiếp với Bóng tại $finalPlayerPos!"
            return true to getSnapshot()
        }

        // 3. Swap / Passing Collision (Player moves A -> B while Shadow moves B -> A)
        if (
            prevPlayerPos != null &&
            prevShadowPos != null &&
            finalShadowPos != null &&
            prevPlayerPos == finalShadowPos &&
            finalPlayerPos == prevShadowPos
        ) {
            status = GameStatus.DEFEAT
            defeatReason = DefeatReason.SWAP_COLLISION
            lastActionNote = "Bước xuyên qua Bóng giữa $prevPlayerPos và $finalPlayerPos!"
            return true to getSnapshot()
        }

        // Evaluate Victory Condition
        if (playerController.currentPos == level.goal) {
            status = GameStatus.VICTORY
            defeatReason = null
            lastActionNote = "Hoàn thành màn chơi sau $stepCount bước!"
            return true to getSnapshot()
        }

        // 4. Trapped by One-Way Tiles (Zero legal moves remaining on a One-Way level)
        if (level.oneWayTiles.isNotEmpty() && !hasAnyLegalPlayerMove(finalPlayerPos, finalShadowPos)) {
            status = GameStatus.DEFEAT
            defeatReason = DefeatReason.TRAPPED_BY_ONE_WAY
            lastActionNote = "Bạn đã bị mắc kẹt bởi sàn một chiều tại $finalPlayerPos!"
            return true to getSnapshot()
        }

        val playerWarpPair = lastPlayerWarpEntry?.let { gridManager.getTeleportPair(it) }
        val shadowWarpPair = lastShadowWarpEntry?.let { gridManager.getTeleportPair(it) }
        val maxK = level.shadowMaxSteps
        val baseNote = when {
            stepCount < maxK -> "Đang lưu bước $stepCount/$maxK"
            stepCount == maxK -> "Đã lưu đủ $maxK bước! Bóng xuất hiện và bắt đầu copy."
            stepCount < maxK * 2 -> "Bóng đang copy bước ${stepCount - maxK}/$maxK"
            else -> "Bóng đã đi hết $maxK bước và đứng yên tại $finalShadowPos."
        }
        lastActionNote = when {
            playerWarpPair != null -> "Dịch chuyển Cổng #${playerWarpPair.id} ➔ $finalPlayerPos • $baseNote"
            shadowWarpPair != null && stepCount > maxK && stepCount <= maxK * 2 ->
                "Bóng dịch chuyển Cổng #${shadowWarpPair.id} ➔ $finalShadowPos • $baseNote"
            else -> baseNote
        }

        return true to getSnapshot()
    }

    fun getSnapshot(): GameStateSnapshot {
        val pPos = playerController.currentPos
        val sPos = shadowController.currentPos
        val pressed = gridManager.getPressedPlates(pPos, sPos)
        val activeRoads = gridManager.getActiveInactiveRoads(pPos, sPos)
        return GameStateSnapshot(
            level = level,
            stepCount = stepCount,
            playerPos = pPos,
            prevPlayerPos = playerController.previousPos,
            playerFacing = playerController.facing,
            shadowPos = sPos,
            prevShadowPos = shadowController.previousPos,
            recordedPositions = shadowController.recordedPositions,
            recordedDirections = shadowController.recordedDirections,
            playbackIndex = shadowController.playbackIndex,
            shadowFinishedPlayback = shadowController.isFinishedPlayback,
            isPlatePressed = pressed.isNotEmpty(),
            pressedPlates = pressed,
            activeInactiveRoads = activeRoads,
            status = status,
            defeatReason = defeatReason,
            lastActionNote = lastActionNote,
            canUndo = historyStack.isNotEmpty(),
            playerWarpEntry = lastPlayerWarpEntry,
            shadowWarpEntry = lastShadowWarpEntry,
            moveHistory = moveHistory.toList()
        )
    }
}
