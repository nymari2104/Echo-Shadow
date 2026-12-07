package com.example.core

/**
 * Pure sequential progression engine for Echo Shadow:
 * - Level 1 (global index 0) is always unlocked.
 * - Any subsequent level N unlocks strictly once level N-1 is completed
 *   (or if level N itself was already completed in persisted progress).
 * - World 2 (starting after World 1's 20th level) unlocks seamlessly upon
 *   clearing World 1 Level 20.
 */
object LevelProgression {

    const val LEVELS_PER_CHAPTER: Int = 10

    fun isLevelUnlocked(
        globalIndex: Int,
        levels: List<LevelData>,
        completedLevelIds: Set<Int>
    ): Boolean {
        if (globalIndex !in levels.indices) return false
        if (globalIndex == 0) return true
        val level = levels[globalIndex]
        if (level.id in completedLevelIds) return true
        val previousLevel = levels[globalIndex - 1]
        return previousLevel.id in completedLevelIds
    }

    fun highestUnlockedIndex(
        levels: List<LevelData>,
        completedLevelIds: Set<Int>
    ): Int {
        if (levels.isEmpty()) return 0
        var highest = 0
        for (i in levels.indices) {
            if (isLevelUnlocked(i, levels, completedLevelIds)) {
                highest = i
            }
        }
        return highest
    }

    /**
     * Returns the chapter index (0 = Levels 1-10, 1 = Levels 11-20) for a 0-based index within a world.
     */
    fun chapterForIndexInWorld(indexInWorld: Int): Int =
        (indexInWorld.coerceAtLeast(0)) / LEVELS_PER_CHAPTER

    /**
     * Returns the first unlocked global index inside a specific world, prioritizing the active
     * frontier (first uncompleted unlocked level), or -1 if the entire world is still locked.
     */
    fun defaultFocusIndexInWorld(
        worldId: Int,
        levels: List<LevelData>,
        completedLevelIds: Set<Int>
    ): Int {
        val worldIndices = levels.indices.filter { levels[it].worldId == worldId }
        val unlockedIndices = worldIndices.filter { isLevelUnlocked(it, levels, completedLevelIds) }
        if (unlockedIndices.isEmpty()) return -1
        return unlockedIndices.firstOrNull { levels[it].id !in completedLevelIds }
            ?: unlockedIndices.last()
    }
}
