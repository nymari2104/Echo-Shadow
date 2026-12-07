package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import com.example.core.Direction
import com.example.core.GameStateSnapshot
import kotlin.math.abs
import kotlin.math.min

private val OneWaySlabGold = Color(0xFFFACC15)
private val OneWayArrowDark = Color(0xFF1A1625)
private val WireframeOrange = Color(0xFFFF8C2A)
private val WireframeMagenta = Color(0xFFFF4DD2)

private val Portal1Violet = Color(0xFFB366FF)
private val Portal1Core = Color(0xFFE9D5FF)
private val Portal2Teal = Color(0xFF14F1C6)
private val Portal2Core = Color(0xFFCCFBF1)
private val Portal3Gold = Color(0xFFFBBF24)
private val Portal3Core = Color(0xFFFEF3C7)

private fun portalColorsForId(pairId: Int): Pair<Color, Color> = when ((pairId - 1).mod(3)) {
    0 -> Portal1Violet to Portal1Core
    1 -> Portal2Teal to Portal2Core
    else -> Portal3Gold to Portal3Core
}

/**
 * 2.5D Architectural Neon Noir Grid Board Renderer:
 * beveled multi-plane slabs, 3D metallic ladders with endcaps & sockets,
 * glowing pressure plates, wireframe/energy bridges, faceted emerald goal prism,
 * luminous cyan player cube, obsidian shadow mirror, and quantum teleport portals.
 */
@Composable
fun EchoGridBoard(
    snapshot: GameStateSnapshot,
    onDirectionSwipe: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    val level = snapshot.level
    val portalCoords = remember(level) {
        level.teleports.flatMap { listOf(it.portalA, it.portalB) }
    }
    val allPoints = remember(level, portalCoords) {
        level.roads + level.inactiveRoads + level.secondaryInactiveRoads +
            level.pressurePlates + level.secondaryPressurePlates +
            level.oneWayTiles.map { it.coord } + portalCoords + listOf(level.start, level.goal)
    }
    val hasDualChannel = remember(level) {
        level.secondaryPressurePlates.isNotEmpty() || level.secondaryInactiveRoads.isNotEmpty()
    }
    val oneWayMap = remember(level) {
        level.oneWayTiles.associate { it.coord to it.allowedDirection }
    }
    val portalPairByCoord = remember(level) {
        buildMap {
            level.teleports.forEach { pair ->
                put(pair.portalA, pair)
                put(pair.portalB, pair)
            }
        }
    }
    val minX = remember(allPoints) { allPoints.minOfOrNull { it.x } ?: 0 }
    val maxX = remember(allPoints) { allPoints.maxOfOrNull { it.x } ?: 8 }
    val minY = remember(allPoints) { (allPoints.minOfOrNull { it.y } ?: 0).coerceAtMost(0) }
    val maxY = remember(allPoints) { allPoints.maxOfOrNull { it.y } ?: 0 }

    val playerMotion = rememberEntityMotionState(
        level = level,
        stepCount = snapshot.stepCount,
        targetPos = snapshot.playerPos,
        activeInactiveRoads = snapshot.activeInactiveRoads,
        warpEntry = snapshot.playerWarpEntry
    )
    val shadowMotion = rememberEntityMotionState(
        level = level,
        stepCount = snapshot.stepCount,
        targetPos = snapshot.shadowPos,
        activeInactiveRoads = snapshot.activeInactiveRoads,
        warpEntry = snapshot.shadowWarpEntry
    )
    val paradoxVisual = rememberParadoxCollisionVisual(snapshot = snapshot)
    val victoryVisual = rememberVictoryGoalVisual(snapshot = snapshot)

    val infiniteTransition = rememberInfiniteTransition(label = "boardGlow")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulsePhase"
    )

    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .pointerInput(snapshot.level.id) {
                detectDragGestures(
                    onDragStart = {
                        dragAccumX = 0f
                        dragAccumY = 0f
                    },
                    onDragEnd = {
                        val threshold = 40f
                        if (abs(dragAccumX) > abs(dragAccumY) && abs(dragAccumX) > threshold) {
                            onDirectionSwipe(if (dragAccumX > 0) Direction.RIGHT else Direction.LEFT)
                        } else if (abs(dragAccumY) > threshold) {
                            onDirectionSwipe(if (dragAccumY < 0) Direction.UP else Direction.DOWN)
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragAccumX += dragAmount.x
                        dragAccumY += dragAmount.y
                    }
                )
            }
            .testTag("echo_grid_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 16f || size.height <= 16f) return@Canvas

            val cols = (maxX - minX + 1).coerceAtLeast(1)
            val rows = (maxY - minY + 1).coerceAtLeast(1)

            // Generous safe margins so D-Pad, Top Step Squares, and Top-Right HUD never overlap the board
            val horizontalPad = size.width * 0.16f
            val verticalPad = when {
                maxY >= 10 -> size.height * 0.145f
                maxY >= 6 -> size.height * 0.17f
                else -> size.height * 0.21f
            }
            val availW = (size.width - horizontalPad * 2f).coerceAtLeast(64f)
            val availH = (size.height - verticalPad * 2f).coerceAtLeast(64f)

            val verticalScale = when {
                maxY >= 10 -> 0.54f
                maxY >= 8 -> 0.60f
                maxY >= 6 -> 0.70f
                else -> 0.94f
            }

            val maxCellByWidth = availW / cols
            val maxCellByHeight = availH / ((rows - 1) * verticalScale + 1.25f)
            val maxAllowedCell = (size.width * 0.088f).coerceAtLeast(12f)
            val cellSize = min(maxCellByWidth, maxCellByHeight)
                .coerceAtMost(maxAllowedCell)
                .coerceAtLeast(8f)
            val rowPitch = cellSize * verticalScale

            val boardW = cols * cellSize
            val boardH = (rows - 1) * rowPitch + cellSize
            val originLeft = (size.width - boardW) / 2f + paradoxVisual.shakeX
            val originTop = (size.height - boardH) / 2f + size.height * 0.02f + paradoxVisual.shakeY

            fun cellTopLeft(gx: Float, gy: Float): Offset {
                val colIdx = gx - minX
                val rowIdx = maxY - gy
                return Offset(
                    x = originLeft + colIdx * cellSize,
                    y = originTop + rowIdx * rowPitch
                )
            }

            val slabTotalHeight = (cellSize * 0.30f).coerceAtLeast(6f)
            val slabTopPlaneH = slabTotalHeight * 0.34f
            val slabGap = (cellSize * 0.045f).coerceIn(1f, cellSize * 0.16f)
            val slabWidth = (cellSize - slabGap * 2f).coerceAtLeast(4f)
            val slabOffsetY = cellSize - slabTotalHeight

            val allInactiveSet = (level.inactiveRoads + level.secondaryInactiveRoads).toSet()
            val allFloorTiles = (level.roads + allInactiveSet + level.oneWayTiles.map { it.coord } + portalCoords + listOf(level.start, level.goal)).toSet()
            val permanentSet = (level.roads + level.start + level.goal + oneWayMap.keys + (portalCoords.toSet() - allInactiveSet)).toSet()
            val plateSet = (level.pressurePlates + level.secondaryPressurePlates).toSet()

            // 0. Subtle quantum link arcs connecting Teleport Portal pairs (A <-> B)
            level.teleports.forEach { pair ->
                val (primaryColor, _) = portalColorsForId(pair.id)
                val tlA = cellTopLeft(pair.portalA.x.toFloat(), pair.portalA.y.toFloat())
                val tlB = cellTopLeft(pair.portalB.x.toFloat(), pair.portalB.y.toFloat())
                val centerA = Offset(tlA.x + cellSize * 0.5f, tlA.y + slabOffsetY - cellSize * 0.25f)
                val centerB = Offset(tlB.x + cellSize * 0.5f, tlB.y + slabOffsetY - cellSize * 0.25f)
                drawLine(
                    color = primaryColor.copy(alpha = 0.24f),
                    start = centerA,
                    end = centerB,
                    strokeWidth = 1.6f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 6f), 0f)
                )
            }

            // 1. Permanent 2.5D Beveled Architectural Floor Slabs
            permanentSet.forEach { coord ->
                val tl = cellTopLeft(coord.x.toFloat(), coord.y.toFloat())
                val oneWayDir = oneWayMap[coord]
                val portalPair = portalPairByCoord[coord]
                val palette = when {
                    oneWayDir != null -> OneWayGoldPalette
                    coord == level.start -> StartSlabPalette
                    portalPair != null -> portalSlabPaletteForId(portalPair.id)
                    coord == level.goal || coord in plateSet -> SteelSlabPalette
                    else -> NormalSlabPalette
                }
                val slabLeft = tl.x + slabGap
                val slabTop = tl.y + slabOffsetY
                drawBeveledSlab25D(
                    left = slabLeft,
                    top = slabTop,
                    width = slabWidth,
                    totalHeight = slabTotalHeight,
                    palette = palette
                )

                if (oneWayDir != null) {
                    drawOneWayDirectionIndicator(
                        slabTopLeft = Offset(slabLeft, slabTop),
                        slabWidth = slabWidth,
                        slabHeight = slabTotalHeight,
                        cellSize = cellSize,
                        direction = oneWayDir
                    )
                }
            }

            // 2. Primary Inactive Roads (Dashed amber wireframe when OFF; glowing 2.5D block when ON)
            level.inactiveRoads.forEach { coord ->
                val tl = cellTopLeft(coord.x.toFloat(), coord.y.toFloat())
                val isActive = coord in snapshot.activeInactiveRoads
                val slabLeft = tl.x + slabGap
                val slabTop = tl.y + slabOffsetY
                if (isActive) {
                    drawBeveledSlab25D(
                        left = slabLeft,
                        top = slabTop,
                        width = slabWidth,
                        totalHeight = slabTotalHeight,
                        palette = OrangeBridgePalette
                    )
                } else {
                    drawInactiveWireframeBridge25D(
                        left = slabLeft,
                        top = slabTop,
                        width = slabWidth,
                        totalHeight = slabTotalHeight,
                        tint = WireframeOrange
                    )
                }
            }

            // 2b. Secondary Inactive Roads (Channel B — Neon Magenta Fly-By Bridges)
            level.secondaryInactiveRoads.forEach { coord ->
                val tl = cellTopLeft(coord.x.toFloat(), coord.y.toFloat())
                val isActive = coord in snapshot.activeInactiveRoads
                val slabLeft = tl.x + slabGap
                val slabTop = tl.y + slabOffsetY
                if (isActive) {
                    drawBeveledSlab25D(
                        left = slabLeft,
                        top = slabTop,
                        width = slabWidth,
                        totalHeight = slabTotalHeight,
                        palette = MagentaBridgePalette
                    )
                } else {
                    drawInactiveWireframeBridge25D(
                        left = slabLeft,
                        top = slabTop,
                        width = slabWidth,
                        totalHeight = slabTotalHeight,
                        tint = WireframeMagenta
                    )
                }
            }

            // 3. 3D Metallic Ladders with spherical top caps and circular floor sockets
            val explicitCols = level.ladderSegments.map { it.x }.toSet()
            val visualSegments = buildList {
                level.ladderSegments.forEach { seg ->
                    add(Triple(seg.x, seg.minY, seg.maxY))
                }
                level.ladders.filter { it !in explicitCols }.forEach { ladderX ->
                    val ys = allFloorTiles.filter { it.x == ladderX }.map { it.y }
                    val lowY = ys.minOrNull() ?: 0
                    val highY = ys.maxOrNull() ?: maxY
                    add(Triple(ladderX, lowY, highY))
                }
            }
            visualSegments.forEach { (ladderX, lowY, highY) ->
                val topCell = cellTopLeft(ladderX.toFloat(), highY.toFloat())
                val bottomCell = cellTopLeft(ladderX.toFloat(), lowY.toFloat())
                drawMetallicLadder3D(
                    cellLeft = topCell.x,
                    cellSize = cellSize,
                    topSlabY = topCell.y + slabOffsetY,
                    bottomSlabY = bottomCell.y + slabOffsetY,
                    slabTopPlaneH = slabTopPlaneH,
                    floorDelta = (highY - lowY).coerceAtLeast(1)
                )
            }

            // 4. World 2 Quantum Teleport Portals (permanent & phantom portals)
            level.teleports.forEach { pair ->
                val (ringColor, coreColor) = portalColorsForId(pair.id)
                listOf(pair.portalA, pair.portalB).forEach { portalCoord ->
                    val tl = cellTopLeft(portalCoord.x.toFloat(), portalCoord.y.toFloat())
                    val isPhantomInactive = portalCoord in allInactiveSet && portalCoord !in snapshot.activeInactiveRoads
                    drawQuantumPortal25D(
                        cellLeft = tl.x,
                        cellSize = cellSize,
                        slabTopY = tl.y + slabOffsetY,
                        slabTotalHeight = slabTotalHeight,
                        pairId = pair.id,
                        ringColor = ringColor,
                        coreColor = coreColor,
                        isPhantomInactive = isPhantomInactive,
                        pulsePhase = pulsePhase
                    )
                }
            }

            // 5. Primary & Secondary Glowing 3D Pressure Plates
            level.pressurePlates.forEach { plate ->
                val plateTl = cellTopLeft(plate.x.toFloat(), plate.y.toFloat())
                drawGlowingPressurePlate3D(
                    cellLeft = plateTl.x,
                    cellSize = cellSize,
                    slabTopY = plateTl.y + slabOffsetY,
                    slabTopPlaneH = slabTopPlaneH,
                    isPressed = plate in snapshot.pressedPlates,
                    isSecondary = false
                )
            }
            level.secondaryPressurePlates.forEach { plate ->
                val plateTl = cellTopLeft(plate.x.toFloat(), plate.y.toFloat())
                drawGlowingPressurePlate3D(
                    cellLeft = plateTl.x,
                    cellSize = cellSize,
                    slabTopY = plateTl.y + slabOffsetY,
                    slabTopPlaneH = slabTopPlaneH,
                    isPressed = plate in snapshot.pressedPlates,
                    isSecondary = true
                )
            }

            // 6. Faceted 3D Emerald Goal Prism (or full Victory Ascension celebration once ignited)
            val goalTl = cellTopLeft(level.goal.x.toFloat(), level.goal.y.toFloat())
            if (!victoryVisual.hasIgnited) {
                drawEmeraldGoalPrism(
                    cellLeft = goalTl.x,
                    cellSize = cellSize,
                    slabTopY = goalTl.y + slabOffsetY,
                    slabTopPlaneH = slabTopPlaneH,
                    pulsePhase = pulsePhase
                )
            }

            // 7 & 8. Entities: either dramatic Time Paradox Collision sequence OR normal Shadow + Player
            if (paradoxVisual.isActive) {
                drawTimeParadoxCollision(
                    visual = paradoxVisual,
                    cellTopLeft = ::cellTopLeft,
                    cellSize = cellSize,
                    slabOffsetY = slabOffsetY,
                    slabTopPlaneH = slabTopPlaneH,
                    pulsePhase = pulsePhase
                )
            } else {
                // 7. Obsidian Echo Shadow Cube (with drop-tumble trail, landing shockwave & teleport particles)
                if (snapshot.shadowPos != null) {
                    val shadowTl = cellTopLeft(shadowMotion.gridX, shadowMotion.gridY)
                    if (shadowMotion.impactProgress > 0f) {
                        drawLandingImpactWave(
                            cellLeft = shadowTl.x,
                            cellSize = cellSize,
                            slabTopY = shadowTl.y + slabOffsetY,
                            slabTopPlaneH = slabTopPlaneH,
                            progress = shadowMotion.impactProgress,
                            tint = Color(0xFFA78BFA)
                        )
                    }
                    shadowMotion.trail.forEach { ghost ->
                        val ghostTl = cellTopLeft(ghost.gridX, ghost.gridY)
                        drawEntityTrailGhost(
                            cellLeft = ghostTl.x,
                            cellSize = cellSize,
                            slabTopY = ghostTl.y + slabOffsetY,
                            slabTopPlaneH = slabTopPlaneH,
                            rotationDeg = ghost.rotationDeg,
                            alpha = ghost.alpha,
                            tint = Color(0xFF8B5CF6)
                        )
                    }
                    if (shadowMotion.alpha > 0.01f) {
                        drawObsidianShadowCube(
                            cellLeft = shadowTl.x,
                            cellSize = cellSize,
                            slabTopY = shadowTl.y + slabOffsetY,
                            slabTopPlaneH = slabTopPlaneH,
                            pulsePhase = pulsePhase,
                            rotationDeg = shadowMotion.rotationDeg,
                            scaleX = shadowMotion.scaleX,
                            scaleY = shadowMotion.scaleY,
                            alpha = shadowMotion.alpha
                        )
                    }
                    shadowMotion.teleportBurst?.let { burst ->
                        val (portalRingColor, _) = portalColorsForId(burst.pairId)
                        drawTeleportParticleBurst(
                            burst = burst,
                            entryTopLeft = cellTopLeft(burst.entryCoord.x.toFloat(), burst.entryCoord.y.toFloat()),
                            exitTopLeft = cellTopLeft(burst.exitCoord.x.toFloat(), burst.exitCoord.y.toFloat()),
                            cellSize = cellSize,
                            slabOffsetY = slabOffsetY,
                            slabTopPlaneH = slabTopPlaneH,
                            entityTint = Color(0xFFA78BFA),
                            portalColor = portalRingColor
                        )
                    }
                }

                // 8. Luminous Cyan Player Cube (or Victory Ascension Beacon once merged with Goal)
                if (victoryVisual.hasIgnited) {
                    drawVictoryAscensionEffect(
                        cellLeft = goalTl.x,
                        cellSize = cellSize,
                        slabTopY = goalTl.y + slabOffsetY,
                        slabTopPlaneH = slabTopPlaneH,
                        progress = victoryVisual.progress,
                        pulsePhase = pulsePhase
                    )
                } else {
                    val playerTl = cellTopLeft(playerMotion.gridX, playerMotion.gridY)
                    if (playerMotion.impactProgress > 0f) {
                        drawLandingImpactWave(
                            cellLeft = playerTl.x,
                            cellSize = cellSize,
                            slabTopY = playerTl.y + slabOffsetY,
                            slabTopPlaneH = slabTopPlaneH,
                            progress = playerMotion.impactProgress,
                            tint = Color(0xFF00F0FF)
                        )
                    }
                    playerMotion.trail.forEach { ghost ->
                        val ghostTl = cellTopLeft(ghost.gridX, ghost.gridY)
                        drawEntityTrailGhost(
                            cellLeft = ghostTl.x,
                            cellSize = cellSize,
                            slabTopY = ghostTl.y + slabOffsetY,
                            slabTopPlaneH = slabTopPlaneH,
                            rotationDeg = ghost.rotationDeg,
                            alpha = ghost.alpha,
                            tint = Color(0xFF00E5FF)
                        )
                    }
                    if (playerMotion.alpha > 0.01f) {
                        drawLuminousPlayerCube(
                            cellLeft = playerTl.x,
                            cellSize = cellSize,
                            slabTopY = playerTl.y + slabOffsetY,
                            slabTopPlaneH = slabTopPlaneH,
                            pulsePhase = pulsePhase,
                            rotationDeg = playerMotion.rotationDeg,
                            scaleX = playerMotion.scaleX,
                            scaleY = playerMotion.scaleY,
                            alpha = playerMotion.alpha
                        )
                    }
                    playerMotion.teleportBurst?.let { burst ->
                        val (portalRingColor, _) = portalColorsForId(burst.pairId)
                        drawTeleportParticleBurst(
                            burst = burst,
                            entryTopLeft = cellTopLeft(burst.entryCoord.x.toFloat(), burst.entryCoord.y.toFloat()),
                            exitTopLeft = cellTopLeft(burst.exitCoord.x.toFloat(), burst.exitCoord.y.toFloat()),
                            cellSize = cellSize,
                            slabOffsetY = slabOffsetY,
                            slabTopPlaneH = slabTopPlaneH,
                            entityTint = Color(0xFF00F0FF),
                            portalColor = portalRingColor
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawOneWayDirectionIndicator(
    slabTopLeft: Offset,
    slabWidth: Float,
    slabHeight: Float,
    cellSize: Float,
    direction: Direction
) {
    val cx = slabTopLeft.x + slabWidth / 2f
    val slabCy = slabTopLeft.y + slabHeight * 0.48f
    val underCy = slabTopLeft.y + slabHeight + (cellSize * 0.12f).coerceAtLeast(5f)
    val chevHalf = (cellSize * 0.10f).coerceIn(3f, 7f)
    val strokeW = (cellSize * 0.045f).coerceIn(1.8f, 3.2f)
    val innerHalf = (slabHeight * 0.22f).coerceAtLeast(1.5f)

    when (direction) {
        Direction.RIGHT, Direction.LEFT -> {
            drawChevron(cx - chevHalf * 0.8f, underCy, chevHalf * 0.85f, direction, OneWaySlabGold, strokeW)
            drawChevron(cx + chevHalf * 0.8f, underCy, chevHalf * 0.85f, direction, OneWaySlabGold, strokeW)
            drawChevron(cx, slabCy, innerHalf, direction, OneWayArrowDark, strokeW * 0.7f)
        }
        Direction.UP, Direction.DOWN -> {
            drawChevron(cx, underCy, chevHalf, direction, OneWaySlabGold, strokeW)
            drawChevron(cx, slabCy, innerHalf, direction, OneWayArrowDark, strokeW * 0.7f)
        }
    }
}

private fun DrawScope.drawChevron(
    cx: Float,
    cy: Float,
    radius: Float,
    direction: Direction,
    color: Color,
    strokeWidth: Float
) {
    val path = Path().apply {
        when (direction) {
            Direction.RIGHT -> {
                moveTo(cx - radius * 0.55f, cy - radius * 0.8f)
                lineTo(cx + radius * 0.55f, cy)
                lineTo(cx - radius * 0.55f, cy + radius * 0.8f)
            }
            Direction.LEFT -> {
                moveTo(cx + radius * 0.55f, cy - radius * 0.8f)
                lineTo(cx - radius * 0.55f, cy)
                lineTo(cx + radius * 0.55f, cy + radius * 0.8f)
            }
            Direction.UP -> {
                moveTo(cx - radius * 0.85f, cy + radius * 0.45f)
                lineTo(cx, cy - radius * 0.55f)
                lineTo(cx + radius * 0.85f, cy + radius * 0.45f)
            }
            Direction.DOWN -> {
                moveTo(cx - radius * 0.85f, cy - radius * 0.45f)
                lineTo(cx, cy + radius * 0.55f)
                lineTo(cx + radius * 0.85f, cy - radius * 0.45f)
            }
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
