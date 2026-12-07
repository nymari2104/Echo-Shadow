package com.example.core

/**
 * GridManager: Engine-agnostic grid coordinate manager.
 * Validates roads, ladder columns, gravity drops, Dual-Channel pressure plates & linked inactive
 * roads (Primary Orange + Secondary Magenta), and World 2 One-Way Tiles.
 */
class GridManager(val level: LevelData) {

    private val primaryInactiveRoadSet: Set<GridCoord> = level.inactiveRoads.toSet()
    private val secondaryInactiveRoadSet: Set<GridCoord> = level.secondaryInactiveRoads.toSet()
    val allInactiveRoadSet: Set<GridCoord> = primaryInactiveRoadSet + secondaryInactiveRoadSet

    private val allPortalCoords: Set<GridCoord> =
        level.teleports.flatMap { listOf(it.portalA, it.portalB) }.toSet()

    private val permanentRoadSet: Set<GridCoord> =
        (level.roads + level.start + level.goal + level.oneWayTiles.map { it.coord } +
            (allPortalCoords - allInactiveRoadSet)).toSet()

    private val primaryPlateSet: Set<GridCoord> = level.pressurePlates.toSet()
    private val secondaryPlateSet: Set<GridCoord> = level.secondaryPressurePlates.toSet()
    private val allPlateSet: Set<GridCoord> = primaryPlateSet + secondaryPlateSet

    private val ladderColSet: Set<Int> = level.ladders.toSet()
    private val explicitSegmentCols: Set<Int> = level.ladderSegments.map { it.x }.toSet()
    private val oneWayTileMap: Map<GridCoord, Direction> =
        level.oneWayTiles.associate { it.coord to it.allowedDirection }

    private val teleportDestinationMap: Map<GridCoord, GridCoord> = buildMap {
        level.teleports.forEach { pair ->
            put(pair.portalA, pair.portalB)
            put(pair.portalB, pair.portalA)
        }
    }

    private val teleportPairByCoord: Map<GridCoord, TeleportPair> = buildMap {
        level.teleports.forEach { pair ->
            put(pair.portalA, pair)
            put(pair.portalB, pair)
        }
    }

    val minX: Int
    val maxX: Int
    val minY: Int = 0
    val maxY: Int

    init {
        val allCoords = permanentRoadSet + allInactiveRoadSet + allPlateSet + allPortalCoords + listOf(level.start, level.goal)
        minX = (allCoords.minOfOrNull { it.x } ?: 0).coerceAtMost(0)
        maxX = (allCoords.maxOfOrNull { it.x } ?: 8).coerceAtLeast(6)
        maxY = (allCoords.maxOfOrNull { it.y } ?: 2).coerceAtLeast(2)
    }

    fun isPressurePlate(coord: GridCoord): Boolean = coord in allPlateSet

    fun isInactiveRoadTile(coord: GridCoord): Boolean = coord in allInactiveRoadSet

    fun isLadderColumn(x: Int): Boolean = x in ladderColSet || x in explicitSegmentCols

    fun getTeleportDestination(coord: GridCoord): GridCoord? = teleportDestinationMap[coord]

    fun getTeleportPair(coord: GridCoord): TeleportPair? = teleportPairByCoord[coord]

    /**
     * Captures the resulting coordinate of a move along with the entry portal coordinate
     * if a Quantum Teleport Portal warp occurred during that move.
     */
    data class MoveResolution(
        val finalPos: GridCoord,
        val warpEntry: GridCoord? = null
    )

    /**
     * If [coord] is a valid floor landing (`y >= 0`) and both [coord] and its linked portal
     * destination are currently solid/active roads, returns the linked destination portal coordinate
     * along with [coord] as `warpEntry`.
     */
    fun applyTeleportWithEntry(coord: GridCoord, activeInactiveRoads: Set<GridCoord>): MoveResolution {
        if (coord.y < 0) return MoveResolution(coord)
        if (!isSolidRoad(coord, activeInactiveRoads)) return MoveResolution(coord)
        val dest = teleportDestinationMap[coord] ?: return MoveResolution(coord)
        if (!isSolidRoad(dest, activeInactiveRoads)) return MoveResolution(coord)
        return MoveResolution(finalPos = dest, warpEntry = coord)
    }

    /**
     * If [coord] is a valid floor landing (`y >= 0`) and both [coord] and its linked portal
     * destination are currently solid/active roads, returns the linked destination portal coordinate.
     */
    fun applyTeleportIfPresent(coord: GridCoord, activeInactiveRoads: Set<GridCoord>): GridCoord {
        return applyTeleportWithEntry(coord, activeInactiveRoads).finalPos
    }

    /**
     * Returns all vertical ladder segments `[minY..maxY]` at column [x].
     * If explicit [LevelData.ladderSegments] exist for [x], uses those exact segments;
     * otherwise, if [x] is in legacy [LevelData.ladders], spans the lowest to highest floor in column [x].
     */
    fun getLadderRangesForColumn(x: Int): List<IntRange> {
        val explicit = level.ladderSegments.filter { it.x == x }.map { it.minY..it.maxY }
        if (explicit.isNotEmpty()) return explicit
        if (x !in ladderColSet) return emptyList()
        val floorsInCol = (permanentRoadSet + allInactiveRoadSet)
            .filter { it.x == x }
            .map { it.y }
        val low = floorsInCol.minOrNull() ?: 0
        val high = floorsInCol.maxOrNull() ?: maxY
        return listOf(low..high)
    }

    fun getOneWayDirection(coord: GridCoord): Direction? = oneWayTileMap[coord]

    /**
     * Checks if leaving [origin] in [direction] is forbidden by a One-Way Tile on [origin].
     */
    fun isExitBlockedByOneWay(origin: GridCoord, direction: Direction): Boolean {
        val allowed = oneWayTileMap[origin] ?: return false
        return direction == allowed.opposite()
    }

    /**
     * Checks if entering [target] in [direction] is forbidden by a One-Way Tile on [target].
     */
    fun isEntryBlockedByOneWay(target: GridCoord, direction: Direction): Boolean {
        val allowed = oneWayTileMap[target] ?: return false
        return direction == allowed.opposite()
    }

    /**
     * Returns the set of all pressure plates (primary + secondary) currently pressed by Player or Shadow.
     */
    fun getPressedPlates(playerPos: GridCoord, shadowPos: GridCoord?): Set<GridCoord> {
        return allPlateSet.filter { plate ->
            plate == playerPos || (shadowPos != null && plate == shadowPos)
        }.toSet()
    }

    /**
     * Returns the exact set of currently solid InactiveRoad tiles based on each channel's pressed plates.
     */
    fun getActiveInactiveRoads(playerPos: GridCoord, shadowPos: GridCoord?): Set<GridCoord> {
        val primaryOn = primaryPlateSet.any { it == playerPos || (shadowPos != null && it == shadowPos) }
        val secondaryOn = secondaryPlateSet.any { it == playerPos || (shadowPos != null && it == shadowPos) }
        if (!primaryOn && !secondaryOn) return emptySet()
        return buildSet {
            if (primaryOn) addAll(primaryInactiveRoadSet)
            if (secondaryOn) addAll(secondaryInactiveRoadSet)
        }
    }

    /**
     * Checks if a coordinate currently acts as a solid road (either permanent Road or active InactiveRoad).
     */
    fun isSolidRoad(coord: GridCoord, activeInactiveRoads: Set<GridCoord>): Boolean {
        if (coord in permanentRoadSet) return true
        if (coord in activeInactiveRoads) return true
        return false
    }

    /**
     * Finds the vertical bounds (lowest floor Y to highest floor Y) for a ladder at column [x].
     */
    fun getLadderVerticalSpan(x: Int): IntRange? {
        val ranges = getLadderRangesForColumn(x)
        if (ranges.isEmpty()) return null
        val low = ranges.minOf { it.first }
        val high = ranges.maxOf { it.last }
        return low..high
    }

    /**
     * Finds the next floor along a connected ladder segment at [currentPos] in [direction]
     * without checking one-way tile restrictions (used both for movement and one-way block diagnostics).
     */
    fun findConnectedLadderLanding(
        currentPos: GridCoord,
        direction: Direction,
        activeInactiveRoads: Set<GridCoord>
    ): GridCoord? {
        if (direction != Direction.UP && direction != Direction.DOWN) return null
        val matchingRanges = getLadderRangesForColumn(currentPos.x).filter { range ->
            when (direction) {
                Direction.UP -> currentPos.y in range && currentPos.y < range.last
                Direction.DOWN -> currentPos.y in range && currentPos.y > range.first
                else -> false
            }
        }
        if (matchingRanges.isEmpty()) return null

        val candidateFloors = (permanentRoadSet + activeInactiveRoads)
            .filter { coord ->
                coord.x == currentPos.x && matchingRanges.any { coord.y in it }
            }
            .map { it.y }
            .distinct()
            .sorted()

        return when (direction) {
            Direction.UP -> {
                val nextY = candidateFloors.firstOrNull { it > currentPos.y }
                nextY?.let { GridCoord(currentPos.x, it) }
            }
            Direction.DOWN -> {
                val nextY = candidateFloors.lastOrNull { it < currentPos.y }
                nextY?.let { GridCoord(currentPos.x, it) }
            }
            else -> null
        }
    }

    /**
     * Checks if an entity at [currentPos] can climb [direction] (UP or DOWN) on a ladder,
     * returning both the final coordinate and any entry portal coordinate traversed.
     */
    fun getLadderTargetWithWarp(
        currentPos: GridCoord,
        direction: Direction,
        activeInactiveRoads: Set<GridCoord>
    ): MoveResolution? {
        if (direction != Direction.UP && direction != Direction.DOWN) return null
        if (isExitBlockedByOneWay(currentPos, direction)) return null
        val target = findConnectedLadderLanding(currentPos, direction, activeInactiveRoads) ?: return null
        if (isEntryBlockedByOneWay(target, direction)) return null
        return applyTeleportWithEntry(target, activeInactiveRoads)
    }

    /**
     * Checks if an entity at [currentPos] can climb [direction] (UP or DOWN) on a ladder.
     * Enforces segmented ladder bounds, One-Way Tiles, and instant Teleport Portal arrival.
     */
    fun getLadderTarget(
        currentPos: GridCoord,
        direction: Direction,
        activeInactiveRoads: Set<GridCoord>
    ): GridCoord? = getLadderTargetWithWarp(currentPos, direction, activeInactiveRoads)?.finalPos

    /**
     * Resolves a horizontal move (LEFT or RIGHT) from [currentPos], returning both the final
     * coordinate and any entry portal coordinate traversed.
     */
    fun resolveHorizontalMoveWithWarp(
        currentPos: GridCoord,
        direction: Direction,
        otherEntityPos: GridCoord?
    ): MoveResolution? {
        if (isExitBlockedByOneWay(currentPos, direction)) return null

        val nextX = currentPos.x + direction.dx
        val sameFloorCandidate = GridCoord(nextX, currentPos.y)

        val activeAtSameFloor = getActiveInactiveRoads(sameFloorCandidate, otherEntityPos)
        if (isSolidRoad(sameFloorCandidate, activeAtSameFloor)) {
            if (isEntryBlockedByOneWay(sameFloorCandidate, direction)) return null
            return applyTeleportWithEntry(sameFloorCandidate, activeAtSameFloor)
        }

        // Otherwise, apply gravity downward in column nextX below currentPos.y
        val gravityLanding = findGravityLandingBelow(nextX, currentPos.y, otherEntityPos)
        val activeAtGravityLanding = getActiveInactiveRoads(gravityLanding, otherEntityPos)
        return applyTeleportWithEntry(gravityLanding, activeAtGravityLanding)
    }

    /**
     * Resolves a horizontal move (LEFT or RIGHT) from [currentPos], including One-Way Tile blocking,
     * automatic gravity fall, and instant Teleport Portal arrival.
     */
    fun resolveHorizontalMove(
        currentPos: GridCoord,
        direction: Direction,
        otherEntityPos: GridCoord?
    ): GridCoord? = resolveHorizontalMoveWithWarp(currentPos, direction, otherEntityPos)?.finalPos

    /**
     * Finds the highest solid floor in column [x] strictly below [fromY].
     * If none exists, returns GridCoord(x, -1) (Abyss).
     */
    fun findGravityLandingBelow(
        x: Int,
        fromY: Int,
        otherEntityPos: GridCoord?
    ): GridCoord {
        for (candidateY in (fromY - 1) downTo 0) {
            val candidate = GridCoord(x, candidateY)
            val activeIfLanded = getActiveInactiveRoads(candidate, otherEntityPos)
            if (isSolidRoad(candidate, activeIfLanded)) {
                return candidate
            }
        }
        return GridCoord(x, -1) // Abyss (Y < 0)
    }
}
