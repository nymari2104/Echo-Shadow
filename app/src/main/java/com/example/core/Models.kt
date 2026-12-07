package com.example.core

import org.json.JSONArray
import org.json.JSONObject

/**
 * Immutable 2D integer grid coordinate (X, Y).
 * Y = 0 is the lowest valid floor; Y < 0 is the Abyss.
 */
data class GridCoord(val x: Int, val y: Int) {
    override fun toString(): String = "($x, $y)"
}

enum class Direction(val dx: Int, val dy: Int, val label: String, val symbol: String) {
    LEFT(-1, 0, "LEFT", "←"),
    RIGHT(1, 0, "RIGHT", "→"),
    UP(0, 1, "UP", "↑"),
    DOWN(0, -1, "DOWN", "↓");

    fun opposite(): Direction = when (this) {
        LEFT -> RIGHT
        RIGHT -> LEFT
        UP -> DOWN
        DOWN -> UP
    }
}

/**
 * A tile that forbids moving against [allowedDirection] (both exiting from it and entering onto it).
 * Backtracking against the arrow is blocked and can trap the Player or pin the Shadow in place.
 */
data class OneWayTile(
    val coord: GridCoord,
    val allowedDirection: Direction
)

/**
 * Metadata describing a World / Chapter grouping levels with a shared signature mechanic.
 */
data class WorldInfo(
    val id: Int,
    val code: String,
    val name: String,
    val subtitle: String,
    val mechanicNote: String
)

enum class GameStatus {
    PLAYING,
    VICTORY,
    DEFEAT
}

enum class DefeatReason(val title: String, val description: String) {
    DIRECT_COLLISION(
        title = "TIME PARADOX",
        description = "You collided with your own shadow."
    ),
    SWAP_COLLISION(
        title = "TIMELINE FRACTURED",
        description = "You crossed paths with your shadow."
    ),
    ABYSS_FALL(
        title = "LOST IN THE VOID",
        description = "You stepped beyond the edge into darkness."
    ),
    TRAPPED_BY_ONE_WAY(
        title = "PATH LOCKED",
        description = "No valid moves remain ahead."
    )
}

/**
 * A vertical ladder segment at column [x] connecting only floors between [fromY] and [toY] (inclusive).
 * Prevents full-column ladder shortcuts when upper and lower floors share the same X coordinate.
 */
data class LadderSegment(
    val x: Int,
    val fromY: Int,
    val toY: Int
) {
    val minY: Int get() = minOf(fromY, toY)
    val maxY: Int get() = maxOf(fromY, toY)
}

/**
 * Bidirectional quantum teleport portal pair linking [portalA] and [portalB].
 * Stepping or landing onto [portalA] instantly warps the entity to [portalB] on the same turn,
 * and stepping or landing onto [portalB] instantly warps the entity to [portalA].
 */
data class TeleportPair(
    val id: Int,
    val portalA: GridCoord,
    val portalB: GridCoord
)

/**
 * Data-driven level definition matching the JSON specification.
 */
data class LevelData(
    val id: Int,
    val worldId: Int = 1,
    val name: String,
    val subtitle: String = "",
    val tutorialHint: String = "",
    val shadowMaxSteps: Int,
    val start: GridCoord,
    val goal: GridCoord,
    val roads: List<GridCoord>,
    val ladders: List<Int> = emptyList(),
    val pressurePlates: List<GridCoord>,
    val inactiveRoads: List<GridCoord>,
    val oneWayTiles: List<OneWayTile> = emptyList(),
    val secondaryPressurePlates: List<GridCoord> = emptyList(),
    val secondaryInactiveRoads: List<GridCoord> = emptyList(),
    val ladderSegments: List<LadderSegment> = emptyList(),
    val teleports: List<TeleportPair> = emptyList()
) {
    fun toJsonString(indentSpaces: Int = 2): String {
        val root = JSONObject()
        root.put("id", id)
        root.put("worldId", worldId)
        root.put("name", name)
        if (subtitle.isNotBlank()) root.put("subtitle", subtitle)
        if (tutorialHint.isNotBlank()) root.put("tutorialHint", tutorialHint)
        root.put("shadowMaxSteps", shadowMaxSteps)
        root.put("start", JSONObject().apply {
            put("x", start.x)
            put("y", start.y)
        })
        root.put("goal", JSONObject().apply {
            put("x", goal.x)
            put("y", goal.y)
        })
        root.put("roads", JSONArray().apply {
            roads.forEach { coord ->
                put(JSONObject().apply {
                    put("x", coord.x)
                    put("y", coord.y)
                })
            }
        })
        root.put("ladders", JSONArray().apply {
            ladders.forEach { col -> put(col) }
        })
        if (ladderSegments.isNotEmpty()) {
            root.put("ladderSegments", JSONArray().apply {
                ladderSegments.forEach { seg ->
                    put(JSONObject().apply {
                        put("x", seg.x)
                        put("fromY", seg.fromY)
                        put("toY", seg.toY)
                    })
                }
            })
        }
        if (teleports.isNotEmpty()) {
            root.put("teleports", JSONArray().apply {
                teleports.forEach { pair ->
                    put(JSONObject().apply {
                        put("id", pair.id)
                        put("aX", pair.portalA.x)
                        put("aY", pair.portalA.y)
                        put("bX", pair.portalB.x)
                        put("bY", pair.portalB.y)
                    })
                }
            })
        }
        root.put("pressurePlates", JSONArray().apply {
            pressurePlates.forEach { coord ->
                put(JSONObject().apply {
                    put("x", coord.x)
                    put("y", coord.y)
                })
            }
        })
        root.put("inactiveRoads", JSONArray().apply {
            inactiveRoads.forEach { coord ->
                put(JSONObject().apply {
                    put("x", coord.x)
                    put("y", coord.y)
                })
            }
        })
        if (oneWayTiles.isNotEmpty()) {
            root.put("oneWayTiles", JSONArray().apply {
                oneWayTiles.forEach { tile ->
                    put(JSONObject().apply {
                        put("x", tile.coord.x)
                        put("y", tile.coord.y)
                        put("direction", tile.allowedDirection.label)
                    })
                }
            })
        }
        if (secondaryPressurePlates.isNotEmpty()) {
            root.put("secondaryPressurePlates", JSONArray().apply {
                secondaryPressurePlates.forEach { coord ->
                    put(JSONObject().apply {
                        put("x", coord.x)
                        put("y", coord.y)
                    })
                }
            })
        }
        if (secondaryInactiveRoads.isNotEmpty()) {
            root.put("secondaryInactiveRoads", JSONArray().apply {
                secondaryInactiveRoads.forEach { coord ->
                    put(JSONObject().apply {
                        put("x", coord.x)
                        put("y", coord.y)
                    })
                }
            })
        }
        return root.toString(indentSpaces)
    }

    companion object {
        fun fromJsonString(jsonString: String): Result<LevelData> = runCatching {
            val obj = JSONObject(jsonString)
            val id = obj.optInt("id", 99)
            val worldId = obj.optInt("worldId", 1).coerceAtLeast(1)
            val name = obj.optString("name", "Custom Echo").ifBlank { "Custom Echo" }
            val subtitle = obj.optString("subtitle", "Custom Data-Driven Level")
            val tutorialHint = obj.optString(
                "tutorialHint",
                "Di chuyển K bước để Bóng lặp lại K hướng đi đó rồi đứng yên giữ công tắc mở đường."
            )
            val shadowMaxSteps = obj.getInt("shadowMaxSteps").coerceAtLeast(1)

            val startObj = obj.getJSONObject("start")
            val start = GridCoord(startObj.getInt("x"), startObj.getInt("y"))

            val goalObj = obj.getJSONObject("goal")
            val goal = GridCoord(goalObj.getInt("x"), goalObj.getInt("y"))

            val roadsArray = obj.getJSONArray("roads")
            val roads = buildList {
                for (i in 0 until roadsArray.length()) {
                    val item = roadsArray.getJSONObject(i)
                    add(GridCoord(item.getInt("x"), item.getInt("y")))
                }
            }

            val ladders = buildList {
                val arr = obj.optJSONArray("ladders")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        add(arr.getInt(i))
                    }
                }
            }

            val ladderSegments = buildList {
                val arr = obj.optJSONArray("ladderSegments")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        add(
                            LadderSegment(
                                x = item.getInt("x"),
                                fromY = item.getInt("fromY"),
                                toY = item.getInt("toY")
                            )
                        )
                    }
                }
            }

            val teleports = buildList {
                val arr = obj.optJSONArray("teleports")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        add(
                            TeleportPair(
                                id = item.optInt("id", i + 1),
                                portalA = GridCoord(item.getInt("aX"), item.getInt("aY")),
                                portalB = GridCoord(item.getInt("bX"), item.getInt("bY"))
                            )
                        )
                    }
                }
            }

            val pressurePlates = buildList {
                val arr = obj.optJSONArray("pressurePlates")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        add(GridCoord(item.getInt("x"), item.getInt("y")))
                    }
                }
            }

            val inactiveRoads = buildList {
                val arr = obj.optJSONArray("inactiveRoads")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        add(GridCoord(item.getInt("x"), item.getInt("y")))
                    }
                }
            }

            val oneWayTiles = buildList {
                val arr = obj.optJSONArray("oneWayTiles")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        val coord = GridCoord(item.getInt("x"), item.getInt("y"))
                        val dirStr = item.getString("direction").uppercase()
                        val dir = Direction.entries.firstOrNull { it.label == dirStr }
                            ?: error("Invalid oneWayTiles direction: $dirStr")
                        add(OneWayTile(coord, dir))
                    }
                }
            }

            val secondaryPressurePlates = buildList {
                val arr = obj.optJSONArray("secondaryPressurePlates")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        add(GridCoord(item.getInt("x"), item.getInt("y")))
                    }
                }
            }

            val secondaryInactiveRoads = buildList {
                val arr = obj.optJSONArray("secondaryInactiveRoads")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        add(GridCoord(item.getInt("x"), item.getInt("y")))
                    }
                }
            }

            LevelData(
                id = id,
                worldId = worldId,
                name = name,
                subtitle = subtitle,
                tutorialHint = tutorialHint,
                shadowMaxSteps = shadowMaxSteps,
                start = start,
                goal = goal,
                roads = roads,
                ladders = ladders,
                pressurePlates = pressurePlates,
                inactiveRoads = inactiveRoads,
                oneWayTiles = oneWayTiles,
                secondaryPressurePlates = secondaryPressurePlates,
                secondaryInactiveRoads = secondaryInactiveRoads,
                ladderSegments = ladderSegments,
                teleports = teleports
            )
        }
    }
}

/**
 * Immutable snapshot of the complete game state at a specific turn.
 */
data class GameStateSnapshot(
    val level: LevelData,
    val stepCount: Int,
    val playerPos: GridCoord,
    val prevPlayerPos: GridCoord?,
    val playerFacing: Direction,
    val shadowPos: GridCoord?,
    val prevShadowPos: GridCoord?,
    val recordedPositions: List<GridCoord>,
    val recordedDirections: List<Direction>,
    val playbackIndex: Int,
    val shadowFinishedPlayback: Boolean,
    val isPlatePressed: Boolean,
    val pressedPlates: Set<GridCoord>,
    val activeInactiveRoads: Set<GridCoord>,
    val status: GameStatus,
    val defeatReason: DefeatReason?,
    val lastActionNote: String,
    val canUndo: Boolean,
    val playerWarpEntry: GridCoord? = null,
    val shadowWarpEntry: GridCoord? = null,
    val moveHistory: List<Direction> = emptyList()
)
