package com.example.core

import kotlin.math.abs
import kotlin.math.floor
import kotlin.random.Random

/**
 * Pure 2-axis 30° isometric step directions matching Monument Valley / Echo Shadow geometry:
 * - AXIS_A_UP_RIGHT: primary ascending spine (+30° up-right, diamond top-right edge)
 * - AXIS_B_UP_LEFT: orthogonal 90° isometric turn (150° up-left, diamond top-left edge)
 * - AXIS_B_DOWN_RIGHT: descending orthogonal branch (-30° down-right, diamond bottom-right edge)
 */
enum class TrackAxis {
    NONE,
    AXIS_A_UP_RIGHT,
    AXIS_B_UP_LEFT,
    AXIS_B_DOWN_RIGHT
}

enum class TrackLinkStyle {
    ENERGY_BEAM,
    HOLO_BRIDGE,
    STAIRCASE,
    WALKWAY
}

enum class SideMonumentKind {
    RUINED_CRACKED,
    RUINED_BROKEN,
    RUINED_CRUMBLED
}

data class SideMonumentProp(
    val anchorNodeIndex: Int,
    val kind: SideMonumentKind,
    val gx: Int,
    val gy: Int,
    val elev: Float,
    val wx: Float,
    val wy: Float,
    val spinePos: Float,
    val axisFromAnchor: TrackAxis
)

data class DiagonalTrackNode(
    val indexInWorld: Int,
    val gx: Int,
    val gy: Int,
    val elev: Float,
    val wx: Float,
    val wy: Float,
    val spinePos: Float,
    val stepAxisFromPrev: TrackAxis,
    val linkFromPrev: TrackLinkStyle,
    val hasVerticalLadder: Boolean
)

data class DiagonalTrackSpec(
    val worldId: Int,
    val nodes: List<DiagonalTrackNode>,
    val sideMonuments: List<SideMonumentProp>,
    val smoothedSpineWx: List<Float>,
    val smoothedSpineWy: List<Float>,
    val maxCameraPos: Float
)

data class ProjectedTrackPoint(
    val xFraction: Float,
    val yFraction: Float,
    val t: Float,
    val perspectiveScale: Float,
    val edgeAlpha: Float,
    val unitXFrac: Float,
    val unitYFrac: Float
)

/**
 * Deterministic seeded 2-axis isometric lattice generator and 2.5D diagonal camera projector.
 * Uses a wide, airy 5-right / 2-up-left S-curve rhythm so levels sweep cleanly across the full
 * widescreen frame from bottom-left to top-right with zero crossing stairs or cramped switchbacks.
 */
object IsometricTrackGenerator {

    // Exact top-cap diamond pixel aspect ratio matching the isometric pillar sprites
    const val ISO_Y_RATIO: Float = 0.56f

    // Crisp 2.5D diagonal climb slope so both up-right runs and up-left turns visibly ascend
    const val STEP_Y_RATIO: Float = 0.43f
    const val ELEV_Y_SCALE: Float = 0.38f
    const val VISIBLE_SPAN: Float = 10.2f

    fun worldX(gx: Int, gy: Int): Float = (gx - gy).toFloat()

    fun worldY(gx: Int, gy: Int, elev: Float): Float =
        -(gx + gy) * STEP_Y_RATIO - elev * ELEV_Y_SCALE

    fun generateTrack(worldId: Int, levelCount: Int): DiagonalTrackSpec {
        if (levelCount <= 0) {
            return DiagonalTrackSpec(worldId, emptyList(), emptyList(), emptyList(), emptyList(), 0f)
        }

        val rng = Random(if (worldId == 2) 20260502L else 20260501L)
        val nodes = ArrayList<DiagonalTrackNode>(levelCount)
        val occupied = HashSet<Pair<Int, Int>>()

        var gx = 0
        var gy = 0
        var elev = 0f

        // Livelier meandering zig-zag cadence for both worlds (never 6 pillars in a dead-straight line)
        val turnStepsB = setOf(3, 6, 10, 11, 15, 18)
        val ladderIndices = if (worldId == 2) emptySet() else setOf(4, 9, 13, 17)

        for (i in 0 until levelCount) {
            val stepAxis: TrackAxis
            val linkStyle: TrackLinkStyle

            if (i == 0) {
                stepAxis = TrackAxis.NONE
                linkStyle = TrackLinkStyle.ENERGY_BEAM
            } else {
                val turnUpLeft = i in turnStepsB
                if (turnUpLeft && !occupied.contains(gx to (gy + 1))) {
                    gy += 1
                    elev += if (worldId == 2) {
                        0.48f + rng.nextFloat() * 0.14f
                    } else {
                        0.56f + rng.nextFloat() * 0.04f
                    }
                    stepAxis = TrackAxis.AXIS_B_UP_LEFT
                } else {
                    gx += 1
                    elev += if (worldId == 2) {
                        0.06f + rng.nextFloat() * 0.08f
                    } else {
                        when {
                            i <= 4 -> 0.05f
                            i == 5 -> 0.07f
                            else -> 0.05f + rng.nextFloat() * 0.02f
                        }
                    }
                    stepAxis = TrackAxis.AXIS_A_UP_RIGHT
                }

                linkStyle = if (worldId == 2) {
                    // World 2 wide luminous bridges are activated dynamically only when the next level is unlocked
                    TrackLinkStyle.ENERGY_BEAM
                } else {
                    when {
                        // True steep 3D steel staircases ONLY on rising +Axis B turns
                        stepAxis == TrackAxis.AXIS_B_UP_LEFT -> TrackLinkStyle.STAIRCASE
                        // Sleek low-profile steel walkways on upper +Axis A stretches
                        i >= 8 -> TrackLinkStyle.WALKWAY
                        else -> TrackLinkStyle.ENERGY_BEAM
                    }
                }
            }

            occupied.add(gx to gy)
            // Subtle zero-gravity lateral & vertical wave on World 2 islands for organic cosmic flow
            val w2WaveX = if (worldId == 2 && i > 0) {
                kotlin.math.sin(i * 1.15 + 0.55).toFloat() * 0.17f
            } else {
                0f
            }
            val w2WaveY = if (worldId == 2) {
                kotlin.math.sin(i * 1.55).toFloat() * 0.22f
            } else {
                0f
            }
            val wx = worldX(gx, gy) + w2WaveX
            val wy = worldY(gx, gy, elev) + w2WaveY

            nodes.add(
                DiagonalTrackNode(
                    indexInWorld = i,
                    gx = gx,
                    gy = gy,
                    elev = elev,
                    wx = wx,
                    wy = wy,
                    spinePos = i.toFloat(),
                    stepAxisFromPrev = stepAxis,
                    linkFromPrev = linkStyle,
                    hasVerticalLadder = worldId == 1 && i in ladderIndices
                )
            )
        }

        // Organic collision-free ruined & cracked ancient stone pillars scattered near World 1's path
        val sideMonuments = ArrayList<SideMonumentProp>()
        if (worldId == 1) {
            fun hasClearVisualSpace(candWx: Float, candWy: Float): Boolean {
                return nodes.none { n ->
                    abs(candWx - n.wx) < 1.05f && abs(candWy - n.wy) < 1.05f
                } && sideMonuments.none { m ->
                    abs(candWx - m.wx) < 1.35f && abs(candWy - m.wy) < 1.25f
                }
            }

            val ruinKinds = SideMonumentKind.entries
            val scatterAnchors = listOf(1, 4, 6, 8, 11, 14, 16, 18)
            val candidateOffsets = listOf(
                Triple(0, 1, TrackAxis.AXIS_B_UP_LEFT),
                Triple(0, -1, TrackAxis.AXIS_B_DOWN_RIGHT),
                Triple(-1, 1, TrackAxis.AXIS_B_UP_LEFT),
                Triple(1, -1, TrackAxis.AXIS_B_DOWN_RIGHT)
            )

            var lastKindIdx = -1
            for ((slotIdx, anchorIdx) in scatterAnchors.withIndex()) {
                val anchor = nodes.getOrNull(anchorIdx) ?: continue
                // Alternate preferred upper-left / lower-right flank with seeded variety
                val preferredOrder = if ((slotIdx + rng.nextInt(2)) % 2 == 0) {
                    candidateOffsets
                } else {
                    listOf(candidateOffsets[1], candidateOffsets[0], candidateOffsets[3], candidateOffsets[2])
                }

                for ((dxCell, dyCell, axisDir) in preferredOrder) {
                    val cell = (anchor.gx + dxCell) to (anchor.gy + dyCell)
                    if (cell in occupied) continue
                    val elevOffset = if (dyCell > 0) {
                        0.15f + rng.nextFloat() * 0.45f
                    } else {
                        -0.65f + rng.nextFloat() * 0.40f
                    }
                    val rElev = anchor.elev + elevOffset
                    val jitterWx = (rng.nextFloat() - 0.5f) * 0.24f
                    val jitterWy = (rng.nextFloat() - 0.5f) * 0.16f
                    val rWx = worldX(cell.first, cell.second) + jitterWx
                    val rWy = worldY(cell.first, cell.second, rElev) + jitterWy

                    if (hasClearVisualSpace(rWx, rWy)) {
                        occupied.add(cell)
                        var kindIdx = rng.nextInt(ruinKinds.size)
                        if (kindIdx == lastKindIdx) {
                            kindIdx = (kindIdx + 1) % ruinKinds.size
                        }
                        lastKindIdx = kindIdx
                        sideMonuments.add(
                            SideMonumentProp(
                                anchorNodeIndex = anchorIdx,
                                kind = ruinKinds[kindIdx],
                                gx = cell.first,
                                gy = cell.second,
                                elev = rElev,
                                wx = rWx,
                                wy = rWy,
                                spinePos = (anchor.spinePos + if (dyCell > 0) -0.18f else 0.22f)
                                    .coerceIn(0f, (levelCount - 1).toFloat()),
                                axisFromAnchor = axisDir
                            )
                        )
                        break
                    }
                }
            }
        }

        // Rolling 5-node smoothed spine curve so camera pans silky-smoothly around 90° turns
        val smoothedWx = List(nodes.size) { i ->
            var sum = 0f
            var weightSum = 0f
            for (k in -2..2) {
                val idx = (i + k).coerceIn(0, nodes.lastIndex)
                val w = when (k) {
                    0 -> 3.0f
                    -1, 1 -> 2.0f
                    else -> 1.0f
                }
                sum += nodes[idx].wx * w
                weightSum += w
            }
            sum / weightSum
        }
        val smoothedWy = List(nodes.size) { i ->
            var sum = 0f
            var weightSum = 0f
            for (k in -2..2) {
                val idx = (i + k).coerceIn(0, nodes.lastIndex)
                val w = when (k) {
                    0 -> 3.0f
                    -1, 1 -> 2.0f
                    else -> 1.0f
                }
                sum += nodes[idx].wy * w
                weightSum += w
            }
            sum / weightSum
        }

        val maxCameraPos = ((levelCount - 1).toFloat() - VISIBLE_SPAN * 0.76f).coerceAtLeast(0f)

        return DiagonalTrackSpec(
            worldId = worldId,
            nodes = nodes,
            sideMonuments = sideMonuments,
            smoothedSpineWx = smoothedWx,
            smoothedSpineWy = smoothedWy,
            maxCameraPos = maxCameraPos
        )
    }

    /**
     * Computes ideal cameraPos so a target level sits comfortably in the lower-mid focus sweet spot
     * while showing the sweeping diagonal path across the full screen width.
     */
    fun focusCameraPosForNode(
        track: DiagonalTrackSpec,
        indexInWorld: Int
    ): Float {
        val node = track.nodes.getOrNull(indexInWorld) ?: return 0f
        val desiredT = when {
            indexInWorld <= 3 -> 0.05f + indexInWorld * 0.10f
            indexInWorld >= track.nodes.lastIndex - 2 -> 0.74f
            else -> 0.42f
        }
        return (node.spinePos - VISIBLE_SPAN * desiredT).coerceIn(0f, track.maxCameraPos)
    }

    /**
     * Samples the smoothly interpolated camera look-at world point (wx, wy) for a given cameraPos.
     */
    fun sampleCameraWorldFocus(
        track: DiagonalTrackSpec,
        cameraPos: Float
    ): Pair<Float, Float> {
        if (track.nodes.isEmpty()) return 0f to 0f
        val focusIndex = (cameraPos + VISIBLE_SPAN * 0.42f).coerceIn(0f, track.nodes.lastIndex.toFloat())
        val lo = floor(focusIndex).toInt().coerceIn(0, track.nodes.lastIndex)
        val hi = (lo + 1).coerceAtMost(track.nodes.lastIndex)
        val frac = (focusIndex - lo).coerceIn(0f, 1f)
        val wx = track.smoothedSpineWx[lo] + (track.smoothedSpineWx[hi] - track.smoothedSpineWx[lo]) * frac
        val wy = track.smoothedSpineWy[lo] + (track.smoothedSpineWy[hi] - track.smoothedSpineWy[lo]) * frac
        return wx to wy
    }

    /**
     * Projects any rigid isometric world coordinate (wx, wy, spinePos) into normalized screen
     * space [0..1] with balanced widescreen horizontal sweep, foreground-to-horizon perspective
     * scaling, and Smart Dual-End Mist Fade.
     */
    fun projectPoint(
        wx: Float,
        wy: Float,
        spinePos: Float,
        cameraPos: Float,
        track: DiagonalTrackSpec,
        viewportAspect: Float = 16f / 9f
    ): ProjectedTrackPoint {
        val safeAspect = viewportAspect.coerceIn(1.1f, 2.8f)
        val (camWx, camWy) = sampleCameraWorldFocus(track, cameraPos)

        // Balanced widescreen horizontal sweep paired with crisp 2.5D vertical ascent
        val unitXFrac = (0.088f + (safeAspect - 1.78f).coerceIn(-0.35f, 0.55f) * 0.007f).coerceIn(0.080f, 0.092f)
        val unitYFrac = minOf(unitXFrac * safeAspect * 0.86f, 0.156f)

        val t = (spinePos - cameraPos) / VISIBLE_SPAN
        val clampedT = t.coerceIn(-0.20f, 1.20f)

        // Subtle foreground expansion & distant horizon compression so 10 levels read effortlessly
        val depthSpacing = (1.07f - clampedT * 0.23f).coerceIn(0.78f, 1.11f)
        val dx = (wx - camWx) * depthSpacing
        val dy = (wy - camWy) * depthSpacing

        val xFraction = 0.58f + dx * unitXFrac
        val yFraction = 0.48f + dy * unitYFrac

        val perspectiveScale = (1.08f - clampedT * 0.34f).coerceIn(0.68f, 1.12f)
        val edgeAlpha = computeDualEndEdgeAlpha(t, cameraPos, track.maxCameraPos)

        return ProjectedTrackPoint(
            xFraction = xFraction,
            yFraction = yFraction,
            t = t,
            perspectiveScale = perspectiveScale,
            edgeAlpha = edgeAlpha,
            unitXFrac = unitXFrac,
            unitYFrac = unitYFrac
        )
    }

    /**
     * Smart Dual-End Mist Fade:
     * - Near Level 1 (cameraPos ~ 0): bottom-left stays crisp (1.0); only far upper-right fades.
     * - Mid-journey: BOTH lower-left and upper-right ends dissolve smoothly (1.0 -> 0.0).
     * - Summit (cameraPos ~ maxCameraPos): top-right summit stays crisp; lower-left fades.
     */
    fun computeDualEndEdgeAlpha(
        t: Float,
        cameraPos: Float,
        maxCameraPos: Float
    ): Float {
        if (t < -0.24f || t > 1.24f) return 0f

        val beforeFadeWeight = ((cameraPos - 0.12f) / 0.72f).coerceIn(0f, 1f)
        val unscrolledLower = smoothstep(-0.22f, -0.02f, t)
        val scrolledLower = smoothstep(-0.04f, 0.24f, t)
        val lowerAlpha = unscrolledLower + (scrolledLower - unscrolledLower) * beforeFadeWeight

        val remainingAfter = (maxCameraPos - cameraPos).coerceAtLeast(0f)
        val afterFadeWeight = ((remainingAfter - 0.12f) / 0.72f).coerceIn(0f, 1f)
        val summitUpper = 1f - smoothstep(1.02f, 1.22f, t)
        val scrolledUpper = 1f - smoothstep(0.76f, 1.04f, t)
        val upperAlpha = summitUpper + (scrolledUpper - summitUpper) * afterFadeWeight

        return (lowerAlpha * upperAlpha).coerceIn(0f, 1f)
    }

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        if (edge1 <= edge0) return if (x >= edge1) 1f else 0f
        val k = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return k * k * (3f - 2f * k)
    }
}
