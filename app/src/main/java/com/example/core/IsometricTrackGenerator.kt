package com.example.core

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
    STAIRCASE
}

enum class SideMonumentKind {
    ECHO_BEACON,
    LOWER_TERRACE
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
 * Deterministic seeded 2-axis 30° isometric lattice generator and 2.5D diagonal camera projector.
 * Every step between consecutive levels and every decorative monument sits strictly on the
 * true isometric grid (gx, gy, elev) with aspect-corrected 2:1 (0.56) diamond alignment.
 */
object IsometricTrackGenerator {

    const val ISO_Y_RATIO: Float = 0.56f
    const val ELEV_Y_SCALE: Float = 0.44f
    const val VISIBLE_SPAN: Float = 8.4f

    fun worldX(gx: Int, gy: Int): Float = (gx - gy).toFloat()

    fun worldY(gx: Int, gy: Int, elev: Float): Float =
        -(gx + gy) * ISO_Y_RATIO - elev * ELEV_Y_SCALE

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

        // Balanced S-curve 2-axis cadence inspired by the reference architectural silhouette:
        // Long diagonal ascent along +Axis A, rhythmic 90° isometric turns along +Axis B, and clean return.
        val turnStepsB = if (worldId == 2) {
            setOf(6, 7, 12, 13, 17)
        } else {
            setOf(6, 7, 13, 14, 18)
        }
        val holoBridgeIndices = if (worldId == 2) {
            setOf(4, 10, 15)
        } else {
            setOf(5, 11, 16)
        }
        val ladderIndices = if (worldId == 2) {
            emptySet()
        } else {
            setOf(3, 8, 13, 18)
        }

        for (i in 0 until levelCount) {
            val stepAxis: TrackAxis
            val linkStyle: TrackLinkStyle

            if (i == 0) {
                stepAxis = TrackAxis.NONE
                linkStyle = TrackLinkStyle.ENERGY_BEAM
            } else {
                val turnUpLeft = i in turnStepsB || (i > 12 && i % 5 == 4 && rng.nextFloat() < 0.25f)
                if (turnUpLeft && !occupied.contains(gx to (gy + 1))) {
                    gy += 1
                    elev += 0.16f + rng.nextFloat() * 0.04f
                    stepAxis = TrackAxis.AXIS_B_UP_LEFT
                } else {
                    gx += 1
                    elev += when {
                        i <= 2 -> 0.02f
                        i == 3 -> 0.05f
                        else -> 0.025f + rng.nextFloat() * 0.025f
                    }
                    stepAxis = TrackAxis.AXIS_A_UP_RIGHT
                }

                linkStyle = if (worldId == 2) {
                    // World 2 uses only glowing quantum energy beams & translucent holographic bridges (no stone staircases)
                    if (i in holoBridgeIndices) TrackLinkStyle.HOLO_BRIDGE else TrackLinkStyle.ENERGY_BEAM
                } else {
                    when {
                        i in holoBridgeIndices -> TrackLinkStyle.HOLO_BRIDGE
                        stepAxis == TrackAxis.AXIS_B_UP_LEFT -> TrackLinkStyle.STAIRCASE
                        i >= 6 -> TrackLinkStyle.STAIRCASE
                        else -> TrackLinkStyle.ENERGY_BEAM
                    }
                }
            }

            occupied.add(gx to gy)
            val wx = worldX(gx, gy)
            val wy = worldY(gx, gy, elev)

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

        // Collision-free decorative architectural side-monuments on key milestone pillars (World 1)
        val sideMonuments = ArrayList<SideMonumentProp>()
        if (worldId == 1) {
            val milestoneAnchors = listOf(3, 10, 16)
            for (anchorIdx in milestoneAnchors) {
                val anchor = nodes.getOrNull(anchorIdx) ?: continue

                // Tall pale-stone Echo Beacon crowned with a glowing cyan cube on +Axis B (up-left)
                val beaconCell = anchor.gx to (anchor.gy + 1)
                if (beaconCell !in occupied) {
                    occupied.add(beaconCell)
                    val bElev = anchor.elev + 0.56f
                    sideMonuments.add(
                        SideMonumentProp(
                            anchorNodeIndex = anchorIdx,
                            kind = SideMonumentKind.ECHO_BEACON,
                            gx = beaconCell.first,
                            gy = beaconCell.second,
                            elev = bElev,
                            wx = worldX(beaconCell.first, beaconCell.second),
                            wy = worldY(beaconCell.first, beaconCell.second, bElev),
                            spinePos = anchor.spinePos - 0.15f,
                            axisFromAnchor = TrackAxis.AXIS_B_UP_LEFT
                        )
                    )
                }

                // Complementary lower foreground white terrace pillar descending along -Axis B (down-right)
                if (anchorIdx == 3 || anchorIdx == 10) {
                    val terraceCell = anchor.gx to (anchor.gy - 1)
                    if (terraceCell !in occupied) {
                        occupied.add(terraceCell)
                        val tElev = anchor.elev - 0.62f
                        sideMonuments.add(
                            SideMonumentProp(
                                anchorNodeIndex = anchorIdx,
                                kind = SideMonumentKind.LOWER_TERRACE,
                                gx = terraceCell.first,
                                gy = terraceCell.second,
                                elev = tElev,
                                wx = worldX(terraceCell.first, terraceCell.second),
                                wy = worldY(terraceCell.first, terraceCell.second, tElev),
                                spinePos = anchor.spinePos + 0.15f,
                                axisFromAnchor = TrackAxis.AXIS_B_DOWN_RIGHT
                            )
                        )
                    }
                }
            }
        }

        // Rolling 5-node smoothed spine curve so camera pans silky-smoothly around 90° isometric turns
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
     * Computes ideal cameraPos so a target level sits in the lower-mid focus sweet spot.
     */
    fun focusCameraPosForNode(
        track: DiagonalTrackSpec,
        indexInWorld: Int
    ): Float {
        val node = track.nodes.getOrNull(indexInWorld) ?: return 0f
        val desiredT = when {
            indexInWorld <= 3 -> 0.08f + indexInWorld * 0.09f
            indexInWorld >= track.nodes.lastIndex - 1 -> 0.72f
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
        val focusIndex = (cameraPos + VISIBLE_SPAN * 0.44f).coerceIn(0f, track.nodes.lastIndex.toFloat())
        val lo = floor(focusIndex).toInt().coerceIn(0, track.nodes.lastIndex)
        val hi = (lo + 1).coerceAtMost(track.nodes.lastIndex)
        val frac = (focusIndex - lo).coerceIn(0f, 1f)
        val wx = track.smoothedSpineWx[lo] + (track.smoothedSpineWx[hi] - track.smoothedSpineWx[lo]) * frac
        val wy = track.smoothedSpineWy[lo] + (track.smoothedSpineWy[hi] - track.smoothedSpineWy[lo]) * frac
        return wx to wy
    }

    /**
     * Projects any rigid isometric world coordinate (wx, wy, spinePos) into normalized screen
     * space [0..1] with aspect-corrected true 30° isometric parallelism, gentle foreground-to-horizon
     * perspective scaling, and Smart Dual-End Mist Fade.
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

        // Exact aspect-corrected unit steps so |Δpy / Δpx| == ISO_Y_RATIO (0.56) and 8-9 levels fit cleanly clear of HUD!
        val unitXFrac = minOf(0.076f, 0.140f / (safeAspect * ISO_Y_RATIO))
        val unitYFrac = unitXFrac * safeAspect

        val dx = wx - camWx
        val dy = wy - camWy
        val xFraction = 0.50f + dx * unitXFrac
        val yFraction = 0.53f + dy * unitYFrac

        val t = (spinePos - cameraPos) / VISIBLE_SPAN
        val perspectiveScale = (1.06f - t.coerceIn(-0.18f, 1.18f) * 0.24f).coerceIn(0.76f, 1.10f)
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
