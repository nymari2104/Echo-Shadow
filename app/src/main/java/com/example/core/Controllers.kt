package com.example.core

/**
 * PlayerController: Manages the player's position, previous position, and movement state.
 */
class PlayerController(startPos: GridCoord) {
    var currentPos: GridCoord = startPos
        private set

    var previousPos: GridCoord? = null
        private set

    var facing: Direction = Direction.RIGHT
        private set

    fun moveTo(newPos: GridCoord, direction: Direction) {
        previousPos = currentPos
        currentPos = newPos
        if (direction == Direction.LEFT || direction == Direction.RIGHT) {
            facing = direction
        }
    }

    fun updateFallenPos(fallenPos: GridCoord) {
        currentPos = fallenPos
    }

    fun restore(pos: GridCoord, prevPos: GridCoord?, dir: Direction) {
        currentPos = pos
        previousPos = prevPos
        facing = dir
    }
}

/**
 * ShadowController: Implements the finite K-step direction-copying Shadow mechanic with Path Mutation:
 *
 * - Level specifies K = [shadowMaxSteps].
 * - Steps 1 .. K (Recording Phase):
 *   Records the player's first K directions ([recordedDirections]) and positions ([recordedPositions]).
 *   When the player completes step K (newStepCount == K), the Shadow spawns at [startPos].
 * - Steps K + 1 .. 2K (Playback Phase):
 *   On each turn, the Shadow executes the recorded direction `recordedDirections[copyIdx]` against
 *   the live GridManager! If the Player holds a switch that changes a bridge state along the Shadow's
 *   route, the Shadow's trajectory dynamically mutates (e.g. walking across a newly-solid bridge instead
 *   of falling, or climbing to a higher floor)!
 * - Steps > 2K (Stationary Phase):
 *   Once all K recorded moves have been copied, the Shadow stands still permanently (though if it is
 *   standing on an InactiveRoad that deactivates beneath it, gravity still drops it!).
 */
class ShadowController(
    val shadowMaxSteps: Int,
    private val startPos: GridCoord
) {
    private val _recordedPositions = mutableListOf<GridCoord>()
    val recordedPositions: List<GridCoord> get() = _recordedPositions.toList()

    private val _recordedDirections = mutableListOf<Direction>()
    val recordedDirections: List<Direction> get() = _recordedDirections.toList()

    var currentPos: GridCoord? = null
        private set

    var previousPos: GridCoord? = null
        private set

    var playbackIndex: Int = -1
        private set

    var isFinishedPlayback: Boolean = false
        private set

    /**
     * Returns the Direction the Shadow intends to execute on [nextStepCount], or null if not in playback.
     */
    fun getScheduledDirectionForStep(nextStepCount: Int): Direction? {
        if (nextStepCount <= shadowMaxSteps || nextStepCount > shadowMaxSteps * 2) return null
        val copyIdx = nextStepCount - shadowMaxSteps - 1
        return _recordedDirections.getOrNull(copyIdx)
    }

    /**
     * Commits the turn state for [newStepCount].
     */
    fun commitStep(
        newStepCount: Int,
        playerDirection: Direction,
        newPlayerPos: GridCoord,
        resolvedShadowPos: GridCoord?
    ) {
        previousPos = currentPos

        if (newStepCount <= shadowMaxSteps) {
            _recordedPositions.add(newPlayerPos)
            _recordedDirections.add(playerDirection)
        }

        when {
            newStepCount < shadowMaxSteps -> {
                currentPos = null
                playbackIndex = -1
                isFinishedPlayback = false
            }
            newStepCount == shadowMaxSteps -> {
                currentPos = startPos
                playbackIndex = 0
                isFinishedPlayback = false
            }
            newStepCount <= shadowMaxSteps * 2 -> {
                val copyIdx = newStepCount - shadowMaxSteps - 1
                playbackIndex = copyIdx + 1
                currentPos = resolvedShadowPos
                isFinishedPlayback = (newStepCount == shadowMaxSteps * 2)
            }
            else -> {
                playbackIndex = shadowMaxSteps
                currentPos = resolvedShadowPos
                isFinishedPlayback = true
            }
        }
    }

    fun updateFallenPos(fallenPos: GridCoord) {
        currentPos = fallenPos
    }

    fun restore(
        recordedPos: List<GridCoord>,
        recordedDirs: List<Direction>,
        shadowPos: GridCoord?,
        prevShadowPos: GridCoord?,
        index: Int,
        finished: Boolean
    ) {
        _recordedPositions.clear()
        _recordedPositions.addAll(recordedPos)
        _recordedDirections.clear()
        _recordedDirections.addAll(recordedDirs)
        currentPos = shadowPos
        previousPos = prevShadowPos
        playbackIndex = index
        isFinishedPlayback = finished
    }
}
