package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.core.GridCoord
import com.example.core.LevelData
import com.example.core.TeleportPair
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

internal data class MotionTrailGhost(
    val gridX: Float,
    val gridY: Float,
    val rotationDeg: Float,
    val alpha: Float
)

internal data class TeleportBurstVisual(
    val entryCoord: GridCoord,
    val exitCoord: GridCoord,
    val pairId: Int,
    /** 0f..1f progress of particle disintegration at entryPortal (<= 0 or >= 1 when inactive) */
    val dissolveProgress: Float,
    /** 0f..1f progress of quantum energy pulse traveling from entry -> exit */
    val transitProgress: Float,
    /** 0f..1f progress of particle reassembly at exitPortal */
    val reassembleProgress: Float
)

internal data class EntityVisualMotion(
    val gridX: Float,
    val gridY: Float,
    val rotationDeg: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val alpha: Float = 1f,
    val impactProgress: Float = 0f,
    val trail: List<MotionTrailGhost> = emptyList(),
    val teleportBurst: TeleportBurstVisual? = null
)

private sealed interface ActiveTransition {
    data class Idle(val pos: GridCoord) : ActiveTransition
    data class Slide(val from: GridCoord, val to: GridCoord) : ActiveTransition
    data class DropTumble(
        val from: GridCoord,
        val to: GridCoord,
        val hopApex: Float,
        val spins: Int,
        val spinDir: Float,
        val isAbyssFall: Boolean
    ) : ActiveTransition
    data class TeleportWarp(
        val from: GridCoord,
        val entryPortal: GridCoord,
        val exitPortal: GridCoord,
        val pairId: Int,
        val isDropApproach: Boolean,
        val dropSpins: Int,
        val dropSpinDir: Float,
        val hopApex: Float
    ) : ActiveTransition
}

/**
 * Animates an entity (Player or Echo Shadow) between grid coordinates, distinguishing:
 * - Level reset / spawn: instant snap
 * - Quantum Portal Teleport (including self-returning loops where `prevPos == targetPos`!):
 *   glide or parabolic spin-drop onto entry portal -> shatter/dissolve into particles ->
 *   quantum pulse across link -> spiral & reassemble particles into solid cube at exit portal
 * - Gravity ledge-drop or vanished-bridge fall: parabolic upward hop, multi-turn mid-air spin,
 *   glowing motion trail ghosts, and landing squash-and-stretch + impact ripple
 * - Normal walk / ladder climb / undo: crisp smooth glide
 */
@Composable
internal fun rememberEntityMotionState(
    level: LevelData,
    stepCount: Int,
    targetPos: GridCoord?,
    activeInactiveRoads: Set<GridCoord>,
    warpEntry: GridCoord? = null
): EntityVisualMotion {
    val initial = targetPos ?: level.start
    val progress = remember(level.id) { Animatable(1f) }
    var transition by remember(level.id) { mutableStateOf<ActiveTransition>(ActiveTransition.Idle(initial)) }
    var lastCommittedPos by remember(level.id) { mutableStateOf(targetPos) }
    var lastStepCount by remember(level.id) { mutableStateOf(stepCount) }

    LaunchedEffect(level.id, stepCount, targetPos, warpEntry) {
        if (targetPos == null) {
            lastCommittedPos = null
            lastStepCount = stepCount
            transition = ActiveTransition.Idle(level.start)
            progress.snapTo(1f)
            return@LaunchedEffect
        }

        val prevPos = lastCommittedPos
        val isResetOrSpawn = prevPos == null || stepCount == 0
        val isUndo = stepCount < lastStepCount
        val isStepForward = stepCount > lastStepCount

        lastCommittedPos = targetPos
        lastStepCount = stepCount

        if (isResetOrSpawn) {
            transition = ActiveTransition.Idle(targetPos)
            progress.snapTo(1f)
            return@LaunchedEffect
        }

        // Check ground-truth portal warp BEFORE `prevPos == targetPos` so jumping/stepping into a portal
        // that links right back to the current tile still plays the full drop + particle warp sequence!
        val portalWarp = if (isStepForward && !isUndo) {
            resolveTeleportWarp(level, prevPos, targetPos, warpEntry, activeInactiveRoads)
        } else {
            null
        }

        if (portalWarp != null) {
            val (pair, entryPortal) = portalWarp
            val isDropIntoPortal = isGravityDropTransition(level, prevPos, entryPortal, activeInactiveRoads)
            val dropFloors = (prevPos.y - entryPortal.y).coerceAtLeast(1)
            val isHorizontalLeap = entryPortal.x != prevPos.x
            val hopApex = if (isHorizontalLeap) 0.50f else 0.28f
            val spins = if (dropFloors >= 4) 3 else 2
            val spinDir = when {
                entryPortal.x > prevPos.x -> 1f
                entryPortal.x < prevPos.x -> -1f
                else -> 1f
            }
            transition = ActiveTransition.TeleportWarp(
                from = prevPos,
                entryPortal = entryPortal,
                exitPortal = targetPos,
                pairId = pair.id,
                isDropApproach = isDropIntoPortal,
                dropSpins = spins,
                dropSpinDir = spinDir,
                hopApex = hopApex
            )
            progress.snapTo(0f)
            val durationMs = if (isDropIntoPortal) {
                (760 + (dropFloors - 2).coerceAtLeast(0) * 45).coerceIn(760, 900)
            } else {
                560
            }
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
            )
            transition = ActiveTransition.Idle(targetPos)
        } else if (prevPos == targetPos) {
            transition = ActiveTransition.Idle(targetPos)
            progress.snapTo(1f)
            return@LaunchedEffect
        } else if (!isUndo && isGravityDropTransition(level, prevPos, targetPos, activeInactiveRoads)) {
            val isAbyss = targetPos.y < 0
            val dropFloors = (prevPos.y - targetPos.y).coerceAtLeast(1)
            val isHorizontalLeap = targetPos.x != prevPos.x
            val hopApex = if (isHorizontalLeap) 0.56f else 0.30f
            val spins = when {
                isAbyss -> 4
                dropFloors >= 4 -> 3
                else -> 2
            }
            val spinDir = when {
                targetPos.x > prevPos.x -> 1f
                targetPos.x < prevPos.x -> -1f
                else -> 1f
            }
            transition = ActiveTransition.DropTumble(
                from = prevPos,
                to = targetPos,
                hopApex = hopApex,
                spins = spins,
                spinDir = spinDir,
                isAbyssFall = isAbyss
            )
            progress.snapTo(0f)
            val durationMs = if (isAbyss) {
                880
            } else {
                (500 + (dropFloors - 2).coerceAtLeast(0) * 55).coerceIn(500, 680)
            }
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
            )
            transition = ActiveTransition.Idle(targetPos)
        } else if (isUndo && prevPos.y < 0) {
            transition = ActiveTransition.Idle(targetPos)
            progress.snapTo(1f)
        } else {
            transition = ActiveTransition.Slide(from = prevPos, to = targetPos)
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = if (isUndo) 120 else 155, easing = FastOutSlowInEasing)
            )
            transition = ActiveTransition.Idle(targetPos)
        }
    }

    val u = progress.value.coerceIn(0f, 1f)
    return when (val current = transition) {
        is ActiveTransition.Idle -> if (current.pos.y < 0) {
            EntityVisualMotion(
                gridX = current.pos.x.toFloat(),
                gridY = -20f,
                alpha = 0f
            )
        } else {
            EntityVisualMotion(
                gridX = current.pos.x.toFloat(),
                gridY = current.pos.y.toFloat()
            )
        }
        is ActiveTransition.Slide -> EntityVisualMotion(
            gridX = lerp(current.from.x.toFloat(), current.to.x.toFloat(), u),
            gridY = lerp(current.from.y.toFloat(), current.to.y.toFloat(), u)
        )
        is ActiveTransition.DropTumble -> evaluateDropTumble(current, u)
        is ActiveTransition.TeleportWarp -> evaluateTeleportWarp(current, u)
    }
}

private fun evaluateTeleportWarp(
    warp: ActiveTransition.TeleportWarp,
    u: Float
): EntityVisualMotion {
    // Phase 1 (0.00 -> stepEnd): glide OR full parabolic spin-drop from `from` -> `entryPortal`
    // Phase 2 (stepEnd -> dissolveEnd): dissolve into swirling particles at `entryPortal` + quantum pulse to `exitPortal`
    // Phase 3 (reassembleStart -> 1.00): particles spiral inward & reassemble into solid cube at `exitPortal`
    val stepEnd = if (warp.isDropApproach) 0.42f else 0.20f
    val shrinkEnd = if (warp.isDropApproach) 0.55f else 0.38f
    val dissolveStart = stepEnd
    val dissolveEnd = if (warp.isDropApproach) 0.72f else 0.58f
    val transitStart = if (warp.isDropApproach) 0.54f else 0.36f
    val transitEnd = if (warp.isDropApproach) 0.76f else 0.64f
    val reassembleStart = if (warp.isDropApproach) 0.66f else 0.52f
    val reassembleEnd = 0.94f
    val materializeStart = if (warp.isDropApproach) 0.78f else 0.70f

    val dissolveP = ((u - dissolveStart) / (dissolveEnd - dissolveStart)).coerceIn(0f, 1f)
    val transitP = ((u - transitStart) / (transitEnd - transitStart)).coerceIn(0f, 1f)
    val reassembleP = ((u - reassembleStart) / (reassembleEnd - reassembleStart)).coerceIn(0f, 1f)

    val burst = TeleportBurstVisual(
        entryCoord = warp.entryPortal,
        exitCoord = warp.exitPortal,
        pairId = warp.pairId,
        dissolveProgress = if (u in dissolveStart..dissolveEnd) dissolveP else 0f,
        transitProgress = if (u in transitStart..transitEnd) transitP else 0f,
        reassembleProgress = if (u in reassembleStart..reassembleEnd) reassembleP else 0f
    )

    return when {
        u < stepEnd -> {
            val t = (u / stepEnd).coerceIn(0f, 1f)
            if (warp.isDropApproach) {
                val fx = warp.from.x.toFloat()
                val fy = warp.from.y.toFloat()
                val tx = warp.entryPortal.x.toFloat()
                val ty = warp.entryPortal.y.toFloat()
                val dropHeight = (fy - ty).coerceAtLeast(0.5f)
                val h = warp.hopApex
                val rootH = sqrt(h)
                val a = rootH + sqrt(h + dropHeight)
                val v0 = 2f * rootH * a
                val halfG = a * a

                fun evalX(s: Float): Float = fx + (tx - fx) * (1f - (1f - s).pow(1.85f))
                fun evalY(s: Float): Float = fy + v0 * s - halfG * s * s
                fun evalRot(s: Float): Float = warp.dropSpinDir * warp.dropSpins * 360f * (1f - (1f - s).pow(1.12f))

                val verticalSpeedFactor = ((t - 0.35f).coerceAtLeast(0f) / 0.65f).coerceIn(0f, 1f)
                val trailOffsets = floatArrayOf(0.055f, 0.115f, 0.175f)
                val trailAlphas = floatArrayOf(0.28f, 0.16f, 0.075f)
                val trail = buildList(3) {
                    for (idx in trailOffsets.indices) {
                        val sampleT = t - trailOffsets[idx]
                        if (sampleT > 0.01f) {
                            add(
                                MotionTrailGhost(
                                    gridX = evalX(sampleT),
                                    gridY = evalY(sampleT),
                                    rotationDeg = evalRot(sampleT),
                                    alpha = trailAlphas[idx]
                                )
                            )
                        }
                    }
                }
                EntityVisualMotion(
                    gridX = evalX(t),
                    gridY = evalY(t),
                    rotationDeg = evalRot(t),
                    scaleX = 1f - 0.08f * verticalSpeedFactor,
                    scaleY = 1f + 0.09f * verticalSpeedFactor,
                    alpha = 1f,
                    trail = trail,
                    teleportBurst = null
                )
            } else {
                val ease = 1f - (1f - t).pow(2f)
                val gx = lerp(warp.from.x.toFloat(), warp.entryPortal.x.toFloat(), ease)
                val gy = lerp(warp.from.y.toFloat(), warp.entryPortal.y.toFloat(), ease)
                EntityVisualMotion(
                    gridX = gx,
                    gridY = gy,
                    rotationDeg = 0f,
                    scaleX = 1f,
                    scaleY = 1f,
                    alpha = 1f,
                    teleportBurst = null
                )
            }
        }
        u < shrinkEnd -> {
            // Cube rapidly shrinks, stretches slightly upward, and fades out as it bursts into particles at entryPortal
            val shrinkT = ((u - stepEnd) / (shrinkEnd - stepEnd)).coerceIn(0f, 1f)
            val eased = shrinkT * shrinkT
            EntityVisualMotion(
                gridX = warp.entryPortal.x.toFloat(),
                gridY = warp.entryPortal.y.toFloat() + eased * 0.16f,
                rotationDeg = eased * 45f,
                scaleX = (1f - 0.72f * eased).coerceAtLeast(0.15f),
                scaleY = (1f + 0.18f * sin(shrinkT * PI).toFloat() - 0.65f * eased).coerceAtLeast(0.15f),
                alpha = (1f - eased).coerceIn(0f, 1f),
                teleportBurst = burst
            )
        }
        u < materializeStart -> {
            // Pure particle phase: cube body completely dissolved in transit
            EntityVisualMotion(
                gridX = warp.exitPortal.x.toFloat(),
                gridY = warp.exitPortal.y.toFloat(),
                alpha = 0f,
                teleportBurst = burst
            )
        }
        else -> {
            // Cube materializes from converging particles at exitPortal with crisp elastic pop-in
            val matT = ((u - materializeStart) / (1f - materializeStart)).coerceIn(0f, 1f)
            val alpha = (matT / 0.55f).coerceIn(0f, 1f)
            val overshoot = sin(matT * PI).toFloat() * 0.15f
            val baseScale = 0.42f + 0.58f * (1f - (1f - matT).pow(2.2f))
            val scale = (baseScale + overshoot).coerceIn(0.4f, 1.15f)
            val rot = (1f - matT).pow(2f) * -35f
            EntityVisualMotion(
                gridX = warp.exitPortal.x.toFloat(),
                gridY = warp.exitPortal.y.toFloat(),
                rotationDeg = rot,
                scaleX = scale,
                scaleY = scale,
                alpha = alpha,
                teleportBurst = burst
            )
        }
    }
}

private fun evaluateDropTumble(
    tumble: ActiveTransition.DropTumble,
    u: Float
): EntityVisualMotion {
    val flightEnd = if (tumble.isAbyssFall) 1f else 0.84f
    val fx = tumble.from.x.toFloat()
    val fy = tumble.from.y.toFloat()
    val tx = if (tumble.isAbyssFall) {
        fx + (tumble.to.x - fx) * 1.45f
    } else {
        tumble.to.x.toFloat()
    }
    val ty = if (tumble.isAbyssFall) -14f else tumble.to.y.toFloat()
    val dropHeight = (fy - ty).coerceAtLeast(0.5f)
    val h = tumble.hopApex

    // Closed-form gravity parabola: y(0) = fy, peak = fy + h, y(1) = ty
    val rootH = sqrt(h)
    val a = rootH + sqrt(h + dropHeight)
    val v0 = 2f * rootH * a
    val halfG = a * a

    fun evalX(t: Float): Float {
        val xEase = 1f - (1f - t).pow(if (tumble.isAbyssFall) 2.15f else 1.85f)
        return fx + (tx - fx) * xEase
    }

    fun evalY(t: Float): Float {
        return fy + v0 * t - halfG * t * t
    }

    fun evalRot(t: Float): Float {
        val spinEase = if (tumble.isAbyssFall) t else (1f - (1f - t).pow(1.12f))
        return tumble.spinDir * tumble.spins * 360f * spinEase
    }

    if (u < flightEnd) {
        val t = (u / flightEnd).coerceIn(0f, 1f)
        val curX = evalX(t)
        val curY = evalY(t)
        val rot = evalRot(t)

        val verticalSpeedFactor = ((t - 0.35f).coerceAtLeast(0f) / 0.65f).coerceIn(0f, 1f)
        val scaleX = 1f - 0.08f * verticalSpeedFactor
        val scaleY = 1f + 0.09f * verticalSpeedFactor

        val alpha = if (tumble.isAbyssFall && t > 0.86f) {
            (1f - ((t - 0.86f) / 0.14f)).coerceIn(0f, 1f)
        } else {
            1f
        }

        val trailOffsets = floatArrayOf(0.045f, 0.095f, 0.145f)
        val trailAlphas = floatArrayOf(0.28f, 0.16f, 0.075f)
        val trail = buildList(3) {
            for (idx in trailOffsets.indices) {
                val sampleT = t - trailOffsets[idx]
                if (sampleT > 0.01f) {
                    add(
                        MotionTrailGhost(
                            gridX = evalX(sampleT),
                            gridY = evalY(sampleT),
                            rotationDeg = evalRot(sampleT),
                            alpha = trailAlphas[idx] * alpha
                        )
                    )
                }
            }
        }

        return EntityVisualMotion(
            gridX = curX,
            gridY = curY,
            rotationDeg = rot,
            scaleX = scaleX,
            scaleY = scaleY,
            alpha = alpha,
            impactProgress = 0f,
            trail = trail
        )
    } else if (tumble.isAbyssFall) {
        return EntityVisualMotion(
            gridX = tx,
            gridY = -20f,
            rotationDeg = tumble.spinDir * tumble.spins * 360f,
            alpha = 0f
        )
    } else {
        val lt = ((u - flightEnd) / (1f - flightEnd)).coerceIn(0f, 1f)
        val squashWave = sin(lt * PI).toFloat()
        val scaleX = 1f + 0.24f * squashWave
        val scaleY = 1f - 0.22f * squashWave
        return EntityVisualMotion(
            gridX = tx,
            gridY = ty,
            rotationDeg = 0f,
            scaleX = scaleX,
            scaleY = scaleY,
            alpha = 1f,
            impactProgress = lt,
            trail = emptyList()
        )
    }
}

/**
 * Resolves whether moving from [from] to [to] triggered a Teleport Portal warp.
 * Prefers the authoritative [warpEntry] reported by GameManager (which also catches
 * self-returning portal loops where `from == to`), with geometric fallback.
 */
private fun resolveTeleportWarp(
    level: LevelData,
    from: GridCoord,
    to: GridCoord,
    warpEntry: GridCoord?,
    activeInactiveRoads: Set<GridCoord>
): Pair<TeleportPair, GridCoord>? {
    if (level.teleports.isEmpty()) return null
    if (warpEntry != null) {
        val pair = level.teleports.firstOrNull { it.portalA == warpEntry || it.portalB == warpEntry }
        if (pair != null) return pair to warpEntry
    }
    if (from == to) return null

    val pair = level.teleports.firstOrNull { it.portalA == to || it.portalB == to } ?: return null
    val entryPortal = if (pair.portalA == to) pair.portalB else pair.portalA

    val allInactive = (level.inactiveRoads + level.secondaryInactiveRoads).toSet()
    val entryIsCurrentlySolid = entryPortal !in allInactive || entryPortal in activeInactiveRoads

    val impossibleWithoutWarp = abs(to.x - from.x) > 1 || (to.y > from.y && to.x != from.x)
    if (impossibleWithoutWarp || entryIsCurrentlySolid) {
        return pair to entryPortal
    }
    return null
}

private fun isGravityDropTransition(
    level: LevelData,
    from: GridCoord,
    to: GridCoord,
    activeInactiveRoads: Set<GridCoord>
): Boolean {
    if (to.y >= from.y) return false
    if (abs(to.x - from.x) > 1) return false

    if (from.x == to.x && to.y >= 0) {
        val allInactive = (level.inactiveRoads + level.secondaryInactiveRoads).toSet()
        val fromBridgeVanished = from in allInactive && from !in activeInactiveRoads
        if (!fromBridgeVanished) {
            val segmentsAtCol = level.ladderSegments.filter { it.x == from.x }
            val hasLadderConnection = if (segmentsAtCol.isNotEmpty()) {
                segmentsAtCol.any { seg -> seg.minY <= to.y && seg.maxY >= from.y }
            } else {
                from.x in level.ladders
            }
            if (hasLadderConnection) return false
        }
    }

    return true
}

private fun lerp(start: Float, end: Float, fraction: Float): Float {
    return start + (end - start) * fraction
}

/**
 * Renders the 3-phase Quantum Teleport particle sequence:
 * 1. Disintegration: 16 luminous geometric crystal shards break off from the 4x4 cube grid at
 *    [entryTopLeft], swirling outward & evaporating with a portal surge flash.
 * 2. Quantum Transit: a glowing energy pulse zips from entry portal to exit portal.
 * 3. Reassembly: 16 swirling shards spiral inward around [exitTopLeft] and lock cleanly back into
 *    the 4x4 cube silhouette with a crisp convergence flash ring.
 */
internal fun DrawScope.drawTeleportParticleBurst(
    burst: TeleportBurstVisual,
    entryTopLeft: Offset,
    exitTopLeft: Offset,
    cellSize: Float,
    slabOffsetY: Float,
    slabTopPlaneH: Float,
    entityTint: Color,
    portalColor: Color
) {
    val cubeSize = (cellSize * 0.58f).coerceAtLeast(8f)
    val entryCenter = Offset(
        x = entryTopLeft.x + cellSize * 0.5f,
        y = entryTopLeft.y + slabOffsetY + slabTopPlaneH * 0.55f - cubeSize * 0.5f
    )
    val exitCenter = Offset(
        x = exitTopLeft.x + cellSize * 0.5f,
        y = exitTopLeft.y + slabOffsetY + slabTopPlaneH * 0.55f - cubeSize * 0.5f
    )

    // 1. Entry Portal Disintegration Particles
    val dp = burst.dissolveProgress
    if (dp > 0.005f && dp < 0.995f) {
        val fadeOut = (1f - dp).coerceIn(0f, 1f)
        val easeOut = 1f - (1f - dp).pow(2.1f)

        // Bright surge flash & expanding quantum shockwave at entry portal
        val flashAlpha = (1f - (dp / 0.45f).coerceIn(0f, 1f)) * 0.72f
        if (flashAlpha > 0.01f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = flashAlpha), portalColor.copy(alpha = flashAlpha * 0.65f), Color.Transparent),
                    center = entryCenter,
                    radius = cellSize * (0.45f + 0.55f * dp)
                ),
                radius = cellSize * (0.45f + 0.55f * dp),
                center = entryCenter
            )
        }
        drawCircle(
            color = portalColor.copy(alpha = 0.85f * fadeOut),
            radius = cellSize * (0.20f + 0.58f * easeOut),
            center = entryCenter,
            style = Stroke(width = (3.0f * fadeOut).coerceAtLeast(0.8f))
        )

        // 16 crystal shards breaking out of the 4x4 cube silhouette
        drawSwirlingCubeParticles(
            cubeCenter = entryCenter,
            cubeSize = cubeSize,
            cellSize = cellSize,
            spreadFactor = easeOut,
            swirlRadians = easeOut * 2.35f,
            verticalLift = -easeOut * cellSize * 0.42f,
            alphaFactor = fadeOut.pow(0.85f),
            sizeFactor = 1f - 0.58f * dp,
            spinPhase = dp * 290f,
            entityTint = entityTint,
            portalColor = portalColor
        )
    }

    // 2. Quantum Transit Energy Comet linking Entry -> Exit
    val tp = burst.transitProgress
    if (tp > 0.01f && tp < 0.99f) {
        val tailT = (tp - 0.28f).coerceAtLeast(0f)
        val headPos = Offset(
            x = lerp(entryCenter.x, exitCenter.x, tp),
            y = lerp(entryCenter.y, exitCenter.y, tp)
        )
        val tailPos = Offset(
            x = lerp(entryCenter.x, exitCenter.x, tailT),
            y = lerp(entryCenter.y, exitCenter.y, tailT)
        )
        val arcAlpha = sin(tp * PI).toFloat().coerceIn(0f, 1f)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, portalColor.copy(alpha = 0.85f * arcAlpha), Color.White.copy(alpha = 0.95f * arcAlpha)),
                start = tailPos,
                end = headPos
            ),
            start = tailPos,
            end = headPos,
            strokeWidth = (cellSize * 0.085f).coerceIn(2.5f, 5.2f),
            cap = StrokeCap.Round
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.95f * arcAlpha), entityTint.copy(alpha = 0.55f * arcAlpha), Color.Transparent),
                center = headPos,
                radius = cellSize * 0.24f
            ),
            radius = cellSize * 0.24f,
            center = headPos
        )
    }

    // 3. Exit Portal Reassembly Particles (spiral inward & fuse into cube)
    val rp = burst.reassembleProgress
    if (rp > 0.005f && rp < 0.995f) {
        // Starts wide (spread=1) and locks cleanly into exact 4x4 cube (spread=0)
        val easeIn = 1f - (1f - rp).pow(2.4f)
        val invSpread = (1f - easeIn).coerceIn(0f, 1f)
        val fadeIn = (rp / 0.22f).coerceIn(0f, 1f)
        val fadeAtLock = if (rp > 0.78f) (1f - (rp - 0.78f) / 0.22f).coerceIn(0f, 1f) else 1f
        val particleAlpha = fadeIn * fadeAtLock

        // Imploding convergence ring shrinking into exit portal
        if (rp < 0.78f) {
            val ringT = (rp / 0.78f).coerceIn(0f, 1f)
            drawCircle(
                color = portalColor.copy(alpha = 0.72f * sin(ringT * PI).toFloat()),
                radius = cellSize * (0.76f * (1f - ringT) + 0.16f),
                center = exitCenter,
                style = Stroke(width = (2.4f * (1f - ringT * 0.5f)).coerceAtLeast(1f))
            )
        }

        // Crisp materialization flash burst right as particles fuse together
        if (rp > 0.62f) {
            val popT = ((rp - 0.62f) / 0.38f).coerceIn(0f, 1f)
            val popFade = (1f - popT).coerceIn(0f, 1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.70f * popFade),
                        entityTint.copy(alpha = 0.45f * popFade),
                        Color.Transparent
                    ),
                    center = exitCenter,
                    radius = cellSize * (0.28f + 0.55f * popT)
                ),
                radius = cellSize * (0.28f + 0.55f * popT),
                center = exitCenter
            )
            drawCircle(
                color = entityTint.copy(alpha = 0.80f * popFade),
                radius = cellSize * (0.22f + 0.48f * popT),
                center = exitCenter,
                style = Stroke(width = (2.2f * popFade).coerceAtLeast(0.8f))
            )
        }

        if (particleAlpha > 0.01f) {
            drawSwirlingCubeParticles(
                cubeCenter = exitCenter,
                cubeSize = cubeSize,
                cellSize = cellSize,
                spreadFactor = invSpread,
                swirlRadians = -invSpread * 2.55f,
                verticalLift = -invSpread * cellSize * 0.34f,
                alphaFactor = particleAlpha,
                sizeFactor = 0.52f + 0.52f * easeIn,
                spinPhase = -invSpread * 270f,
                entityTint = entityTint,
                portalColor = portalColor
            )
        }
    }
}

private fun DrawScope.drawSwirlingCubeParticles(
    cubeCenter: Offset,
    cubeSize: Float,
    cellSize: Float,
    spreadFactor: Float,
    swirlRadians: Float,
    verticalLift: Float,
    alphaFactor: Float,
    sizeFactor: Float,
    spinPhase: Float,
    entityTint: Color,
    portalColor: Color
) {
    val shardBaseSize = (cubeSize * 0.19f).coerceAtLeast(2.4f) * sizeFactor
    val halfCube = cubeSize * 0.5f

    for (row in 0 until 4) {
        for (col in 0 until 4) {
            val idx = row * 4 + col
            // Grid coordinate within the 4x4 cube silhouette (-0.375..+0.375)
            val relX = ((col + 0.5f) / 4f - 0.5f) * cubeSize
            val relY = ((row + 0.5f) / 4f - 0.5f) * cubeSize

            // Deterministic per-shard speed/angle variation so it feels organic & energetic
            val hash = ((idx * 37 + 13) % 16) / 15f
            val baseAngle = atan2(relY.toDouble(), relX.toDouble()).toFloat() + (hash - 0.5f) * 0.55f
            val travelDist = cellSize * (0.42f + hash * 0.52f) * spreadFactor
            val swirledAngle = baseAngle + swirlRadians * (0.72f + hash * 0.5f)

            val px = cubeCenter.x + relX * (1f - spreadFactor * 0.35f) + cos(swirledAngle) * travelDist
            val py = cubeCenter.y + relY * (1f - spreadFactor * 0.35f) + sin(swirledAngle) * travelDist + verticalLift * (0.65f + hash * 0.6f)

            val color = when (idx % 3) {
                0 -> Color.White
                1 -> entityTint
                else -> portalColor
            }
            val shardRot = spinPhase * (0.8f + hash * 0.5f) + idx * 22.5f
            val halfShard = shardBaseSize * 0.5f

            withTransform({
                rotate(degrees = shardRot, pivot = Offset(px, py))
            }) {
                // Soft glow halo on outer shards
                if (halfCube > 4f) {
                    drawCircle(
                        color = color.copy(alpha = 0.28f * alphaFactor),
                        radius = shardBaseSize * 0.95f,
                        center = Offset(px, py)
                    )
                }
                drawRoundRect(
                    color = color.copy(alpha = 0.94f * alphaFactor),
                    topLeft = Offset(px - halfShard, py - halfShard),
                    size = Size(shardBaseSize, shardBaseSize),
                    cornerRadius = CornerRadius(shardBaseSize * 0.22f, shardBaseSize * 0.22f)
                )
            }
        }
    }
}
