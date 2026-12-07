package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import com.example.core.DiagonalTrackSpec
import com.example.core.IsometricTrackGenerator
import com.example.core.SideMonumentKind
import com.example.core.SideMonumentProp
import com.example.core.TrackAxis
import com.example.core.TrackLinkStyle
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

private sealed interface DepthDrawable {
    val sortY: Float

    data class LevelPillar(
        val node: RenderedTrackNode,
        val center: Offset,
        val rx: Float,
        val ry: Float,
        override val sortY: Float
    ) : DepthDrawable

    data class SideMonument(
        val prop: SideMonumentProp,
        val center: Offset,
        val anchorCenter: Offset,
        val rx: Float,
        val anchorRx: Float,
        val alpha: Float,
        override val sortY: Float
    ) : DepthDrawable
}

/**
 * Unified 6-Layer True 30° Isometric 2.5D Progression Track Canvas:
 * 1. Deep midnight-navy/cosmos volumetric mist & starlight dust
 * 2. Procedural 30° isometric flank architecture (Victorian clocktowers + steel scaffolding for W1;
 *    floating obsidian monoliths + quantum portals for W2) drifting at 0.18x parallax
 * 3. Edge-to-edge 3D extruded staircases, glowing holographic bridges & warm energy beams
 * 4. Back-to-front depth-sorted chunky pillars (or floating crystal shards) + Echo Beacon & Terrace props
 * 5. High-contrast left-lit / right-shaded architectural fluting & downward cap light-wash
 * 6. Floating Hero Echo Cubes, Emerald Checkmarks & Luminous Violet Neon Padlocks synced with dual-end fade
 */
@Composable
internal fun EchoLevelMapCanvas(
    worldId: Int,
    track: DiagonalTrackSpec,
    renderedNodes: List<RenderedTrackNode>,
    cameraPos: Float,
    scrollFraction: Float,
    shakingLevelId: Int?,
    shakeOffsetPx: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "diagonalTrackAnim")
    val flowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pathEnergyFlow"
    )
    val floatPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "heroHover"
    )
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "selectedPulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 4f || h <= 4f || renderedNodes.isEmpty()) return@Canvas

        val aspect = w / h
        // Proportional chunky architectural diamond size (NO raw-px ceiling clamp!)
        val baseRx = minOf(w * 0.052f, h * 0.106f)

        // LAYER 1 & 2: Procedural 30° Isometric World Backdrop + Volumetric Mist + Ambient Dust
        drawIsometricWorldBackdrop(
            worldId = worldId,
            scrollFraction = scrollFraction,
            flowPhase = flowPhase
        )
        drawTrackAmbientParticles(
            w = w,
            h = h,
            baseRx = baseRx,
            flowPhase = flowPhase,
            tint = if (worldId == 2) Color(0xFFD9B8FF) else Color(0xFF7AF2FF)
        )

        val nodeCenters = renderedNodes.map { node ->
            val dxShake = if (node.levelId == shakingLevelId) shakeOffsetPx else 0f
            Offset(w * node.projected.xFraction + dxShake, h * node.projected.yFraction)
        }
        val nodeRadiiX = renderedNodes.map { node -> baseRx * node.projected.perspectiveScale }

        // Build unified depth-sorted draw list combining level pillars & side monuments
        val drawables = ArrayList<DepthDrawable>(renderedNodes.size + track.sideMonuments.size)
        renderedNodes.forEachIndexed { idx, node ->
            if (node.projected.edgeAlpha > 0.015f) {
                val c = nodeCenters[idx]
                val rx = nodeRadiiX[idx]
                drawables.add(
                    DepthDrawable.LevelPillar(
                        node = node,
                        center = c,
                        rx = rx,
                        ry = rx * IsometricTrackGenerator.ISO_Y_RATIO,
                        sortY = c.y
                    )
                )
            }
        }

        val visibleMonuments = ArrayList<DepthDrawable.SideMonument>()
        if (worldId == 1) {
            track.sideMonuments.forEach { prop ->
                val anchorNode = renderedNodes.getOrNull(prop.anchorNodeIndex) ?: return@forEach
                val anchorCenter = nodeCenters[prop.anchorNodeIndex]
                val anchorRx = nodeRadiiX[prop.anchorNodeIndex]
                val proj = IsometricTrackGenerator.projectPoint(
                    wx = prop.wx,
                    wy = prop.wy,
                    spinePos = prop.spinePos,
                    cameraPos = cameraPos,
                    track = track,
                    viewportAspect = aspect
                )
                val alpha = minOf(proj.edgeAlpha, anchorNode.projected.edgeAlpha)
                if (alpha > 0.02f) {
                    val c = Offset(w * proj.xFraction, h * proj.yFraction)
                    val mRx = baseRx * proj.perspectiveScale * 0.88f
                    val item = DepthDrawable.SideMonument(
                        prop = prop,
                        center = c,
                        anchorCenter = anchorCenter,
                        rx = mRx,
                        anchorRx = anchorRx,
                        alpha = alpha,
                        sortY = c.y
                    )
                    visibleMonuments.add(item)
                    drawables.add(item)
                }
            }
        }

        // LAYER 3: Edge-to-Edge Connecting Pathways (drawn cleanly behind foreground caps)
        for (i in 0 until renderedNodes.size - 1) {
            val fromNode = renderedNodes[i]
            val toNode = renderedNodes[i + 1]
            val linkAlpha = sqrt((fromNode.projected.edgeAlpha * toNode.projected.edgeAlpha).coerceAtLeast(0f))
            if (linkAlpha <= 0.015f) continue

            val rx1 = nodeRadiiX[i]
            val ry1 = rx1 * IsometricTrackGenerator.ISO_Y_RATIO
            val rx2 = nodeRadiiX[i + 1]
            val ry2 = rx2 * IsometricTrackGenerator.ISO_Y_RATIO
            val axis = toNode.stepAxisFromPrev
            val p1 = diamondEdgeMidpoint(nodeCenters[i], rx1, ry1, axis, outgoing = true)
            val p2 = diamondEdgeMidpoint(nodeCenters[i + 1], rx2, ry2, axis, outgoing = false)
            val avgRx = (rx1 + rx2) * 0.5f
            val avgRy = avgRx * IsometricTrackGenerator.ISO_Y_RATIO
            val edgeHalf = diamondEdgeHalfVector(avgRx, avgRy, axis, widthRatio = 0.34f)

            val isClearedLink = fromNode.state == MapNodeVisualState.COMPLETED &&
                toNode.state != MapNodeVisualState.LOCKED
            val isLeadingToSelected = (fromNode.state == MapNodeVisualState.COMPLETED && toNode.state == MapNodeVisualState.SELECTED) ||
                (fromNode.state == MapNodeVisualState.SELECTED && toNode.state != MapNodeVisualState.LOCKED)

            if (worldId == 2) {
                drawWorld2PathLink(
                    p1 = p1,
                    p2 = p2,
                    edgeHalf = edgeHalf,
                    avgRx = avgRx,
                    style = toNode.linkFromPrev,
                    isCleared = isClearedLink,
                    isLeadingToSelected = isLeadingToSelected,
                    flowPhase = flowPhase,
                    linkIndex = i,
                    alpha = linkAlpha
                )
            } else {
                drawWorld1PathLink(
                    p1 = p1,
                    p2 = p2,
                    edgeHalf = edgeHalf,
                    avgRx = avgRx,
                    style = toNode.linkFromPrev,
                    isCleared = isClearedLink,
                    isLeadingToSelected = isLeadingToSelected,
                    flowPhase = flowPhase,
                    linkIndex = i,
                    alpha = linkAlpha
                )
            }
        }

        // Draw upper Echo Beacon staircases BEFORE foreground pillars so anchor caps overlap cleanly
        visibleMonuments.filter { it.prop.kind == SideMonumentKind.ECHO_BEACON }.forEach { m ->
            val mRy = m.rx * IsometricTrackGenerator.ISO_Y_RATIO
            val aRy = m.anchorRx * IsometricTrackGenerator.ISO_Y_RATIO
            val avgRx = (m.rx + m.anchorRx) * 0.5f
            val avgRy = avgRx * IsometricTrackGenerator.ISO_Y_RATIO
            val pBeacon = diamondEdgeMidpoint(m.center, m.rx, mRy, TrackAxis.AXIS_B_UP_LEFT, outgoing = false)
            val pAnchor = diamondEdgeMidpoint(m.anchorCenter, m.anchorRx, aRy, TrackAxis.AXIS_B_UP_LEFT, outgoing = true)
            drawIsoStaircase3DAlpha(
                p1 = pBeacon,
                p2 = pAnchor,
                edgeHalf = diamondEdgeHalfVector(avgRx, avgRy, TrackAxis.AXIS_B_UP_LEFT, widthRatio = 0.34f),
                avgRx = avgRx,
                treadColor = Color(0xFF9BBBE0),
                riserColor = Color(0xFF1F324D),
                railColor = Color(0xFFD2E8FF),
                stringerColor = Color(0xFF101D30),
                alpha = m.alpha
            )
        }

        // LAYER 4 & 5: Unified Back-to-Front Painter's Algorithm Sort (smaller Y drawn first!)
        drawables.sortBy { it.sortY }
        drawables.forEach { item ->
            when (item) {
                is DepthDrawable.SideMonument -> {
                    when (item.prop.kind) {
                        SideMonumentKind.ECHO_BEACON -> {
                            drawEchoBeaconPillarAlpha(
                                center = item.center,
                                canvasHeight = h,
                                rx = item.rx,
                                floatPhase = floatPhase,
                                alpha = item.alpha
                            )
                        }
                        SideMonumentKind.LOWER_TERRACE -> {
                            // Draw steep descending 3D staircase from milestone anchor down to foreground terrace
                            val mRy = item.rx * IsometricTrackGenerator.ISO_Y_RATIO
                            val aRy = item.anchorRx * IsometricTrackGenerator.ISO_Y_RATIO
                            val avgRx = (item.rx + item.anchorRx) * 0.5f
                            val avgRy = avgRx * IsometricTrackGenerator.ISO_Y_RATIO
                            val pAnchor = diamondEdgeMidpoint(item.anchorCenter, item.anchorRx, aRy, TrackAxis.AXIS_B_DOWN_RIGHT, outgoing = true)
                            val pTerrace = diamondEdgeMidpoint(item.center, item.rx, mRy, TrackAxis.AXIS_B_DOWN_RIGHT, outgoing = false)
                            drawIsoStaircase3DAlpha(
                                p1 = pAnchor,
                                p2 = pTerrace,
                                edgeHalf = diamondEdgeHalfVector(avgRx, avgRy, TrackAxis.AXIS_B_DOWN_RIGHT, widthRatio = 0.34f),
                                avgRx = avgRx,
                                treadColor = Color(0xFF91B0D4),
                                riserColor = Color(0xFF1B2C45),
                                railColor = Color(0xFFC5DFF7),
                                stringerColor = Color(0xFF0E192B),
                                alpha = item.alpha
                            )
                            drawLowerTerracePillarAlpha(
                                center = item.center,
                                canvasHeight = h,
                                rx = item.rx,
                                alpha = item.alpha
                            )
                        }
                    }
                }
                is DepthDrawable.LevelPillar -> {
                    val node = item.node
                    val alpha = node.projected.edgeAlpha
                    if (worldId == 2) {
                        drawWorld2FacetedShardNode(
                            center = item.center,
                            rx = item.rx,
                            ry = item.ry,
                            state = node.state,
                            pulsePhase = pulsePhase,
                            floatPhase = floatPhase,
                            seed = node.indexInWorld,
                            alpha = alpha
                        )
                    } else {
                        drawWorld1FlutedColumnNode(
                            center = item.center,
                            canvasHeight = h,
                            rx = item.rx,
                            ry = item.ry,
                            state = node.state,
                            pulsePhase = pulsePhase,
                            hasVerticalLadder = node.hasVerticalLadder,
                            alpha = alpha
                        )
                    }

                    // LAYER 6: Floating State Crests (Hero Cubes / Emerald Checkmark / Violet Neon Padlock)
                    when (node.state) {
                        MapNodeVisualState.SELECTED -> {
                            val hover = sin((floatPhase * 2f * PI).toDouble()).toFloat() * (item.ry * 0.14f)
                            drawHeroCubesAlpha(
                                center = item.center,
                                rx = item.rx,
                                ry = item.ry,
                                hoverOffset = hover,
                                worldId = worldId,
                                alpha = alpha
                            )
                        }
                        MapNodeVisualState.COMPLETED -> {
                            drawCheckmarkAlpha(
                                center = Offset(item.center.x, item.center.y - item.ry * 1.46f),
                                scalePx = item.rx * 0.28f,
                                tint = if (worldId == 2) Color(0xFF3DF7DF) else Color(0xFF35F5CE),
                                alpha = alpha
                            )
                        }
                        MapNodeVisualState.LOCKED -> {
                            drawNeonPadlockAlpha(
                                center = Offset(item.center.x, item.center.y - item.ry * 1.48f),
                                scalePx = item.rx * 0.29f,
                                tint = Color(0xFFC878FF),
                                alpha = alpha
                            )
                        }
                        MapNodeVisualState.UNLOCKED -> Unit
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawWorld1PathLink(
    p1: Offset,
    p2: Offset,
    edgeHalf: Offset,
    avgRx: Float,
    style: TrackLinkStyle,
    isCleared: Boolean,
    isLeadingToSelected: Boolean,
    flowPhase: Float,
    linkIndex: Int,
    alpha: Float
) {
    when (style) {
        TrackLinkStyle.HOLO_BRIDGE -> {
            drawHoloBridge3DAlpha(
                p1 = p1,
                p2 = p2,
                edgeHalf = edgeHalf,
                avgRx = avgRx,
                color = if (isCleared) Color(0xFF3BF7D4) else Color(0xFF7B9DFF),
                flowPhase = flowPhase,
                alpha = alpha * (if (isCleared) 1.0f else 0.86f)
            )
        }
        TrackLinkStyle.STAIRCASE -> {
            drawIsoStaircase3DAlpha(
                p1 = p1,
                p2 = p2,
                edgeHalf = edgeHalf,
                avgRx = avgRx,
                treadColor = if (isCleared) Color(0xFF6DF7EE) else Color(0xFF7C95BA),
                riserColor = if (isCleared) Color(0xFF154257) else Color(0xFF202E47),
                railColor = if (isCleared) Color(0xFFB5FFFF) else Color(0xFF9EB6DB),
                stringerColor = Color(0xFF0E1728),
                alpha = alpha,
                glowTint = if (isCleared) Color(0xFF2CE8FF) else null
            )
        }
        TrackLinkStyle.ENERGY_BEAM -> {
            val beamCol = when {
                isLeadingToSelected -> Color(0xFFFFD166)
                isCleared -> Color(0xFF3EF7E4)
                else -> Color(0xFF6F8EB8)
            }
            val glowStroke = avgRx * 0.24f
            val coreStroke = avgRx * (if (isCleared || isLeadingToSelected) 0.088f else 0.052f)
            if (isCleared || isLeadingToSelected) {
                drawLine(beamCol.copy(alpha = 0.34f * alpha), p1, p2, strokeWidth = glowStroke, cap = StrokeCap.Round)
            }
            drawLine(
                color = beamCol.copy(alpha = (if (isCleared || isLeadingToSelected) 0.96f else 0.56f) * alpha),
                start = p1,
                end = p2,
                strokeWidth = coreStroke,
                cap = StrokeCap.Round
            )
            if (isCleared || isLeadingToSelected) {
                drawLine(Color.White.copy(alpha = 0.72f * alpha), p1, p2, strokeWidth = coreStroke * 0.40f, cap = StrokeCap.Round)
            }
        }
    }

    if (isCleared || isLeadingToSelected) {
        val t = (flowPhase + linkIndex * 0.21f) % 1f
        val sparkPos = Offset(p1.x + (p2.x - p1.x) * t, p1.y + (p2.y - p1.y) * t)
        val sparkCol = if (isLeadingToSelected) Color(0xFFFFE79A) else Color(0xFFB8FFFF)
        drawCircle(sparkCol.copy(alpha = 0.45f * alpha), radius = avgRx * 0.16f, center = sparkPos)
        drawCircle(Color.White.copy(alpha = 0.95f * alpha), radius = avgRx * 0.06f, center = sparkPos)
    }
}

private fun DrawScope.drawWorld2PathLink(
    p1: Offset,
    p2: Offset,
    edgeHalf: Offset,
    avgRx: Float,
    style: TrackLinkStyle,
    isCleared: Boolean,
    isLeadingToSelected: Boolean,
    flowPhase: Float,
    linkIndex: Int,
    alpha: Float
) {
    if (style == TrackLinkStyle.HOLO_BRIDGE) {
        drawHoloBridge3DAlpha(
            p1 = p1,
            p2 = p2,
            edgeHalf = edgeHalf,
            avgRx = avgRx,
            color = if (isCleared) Color(0xFFD984FF) else Color(0xFF9E70F0),
            flowPhase = flowPhase,
            alpha = alpha * (if (isCleared) 0.96f else 0.80f)
        )
        return
    }

    if (style == TrackLinkStyle.STAIRCASE) {
        drawIsoStaircase3DAlpha(
            p1 = p1,
            p2 = p2,
            edgeHalf = edgeHalf,
            avgRx = avgRx,
            treadColor = if (isCleared) Color(0xFF62F7EB) else Color(0xFF8C72BA),
            riserColor = Color(0xFF1D1338),
            railColor = if (isCleared) Color(0xFFBDFCF7) else Color(0xFFB496E8),
            stringerColor = Color(0xFF0E081F),
            alpha = alpha,
            glowTint = if (isCleared) Color(0xFF3DF7DF) else Color(0xFF9D5CFF)
        )
        return
    }

    val mid = Offset((p1.x + p2.x) * 0.5f, (p1.y + p2.y) * 0.5f)
    val ctrl = Offset(mid.x, mid.y + if (linkIndex % 2 == 0) avgRx * 0.18f else -avgRx * 0.16f)
    val arcPath = Path().apply {
        moveTo(p1.x, p1.y)
        quadraticTo(ctrl.x, ctrl.y, p2.x, p2.y)
    }

    val col = when {
        isLeadingToSelected -> Color(0xFFFFD166)
        isCleared -> Color(0xFF3DF7DF)
        else -> Color(0xFFA975F5)
    }
    val glowW = avgRx * 0.24f
    val coreW = avgRx * (if (isCleared || isLeadingToSelected) 0.085f else 0.052f)

    if (isCleared || isLeadingToSelected) {
        drawPath(arcPath, col.copy(alpha = 0.34f * alpha), style = Stroke(width = glowW, cap = StrokeCap.Round))
    }
    drawPath(
        path = arcPath,
        color = col.copy(alpha = (if (isCleared || isLeadingToSelected) 0.96f else 0.58f) * alpha),
        style = Stroke(width = coreW, cap = StrokeCap.Round)
    )

    if (isCleared || isLeadingToSelected) {
        val t = (flowPhase + linkIndex * 0.23f) % 1f
        val sparkPos = evalQuadBezier(p1, ctrl, p2, t)
        drawCircle(col.copy(alpha = 0.45f * alpha), radius = avgRx * 0.16f, center = sparkPos)
        drawCircle(Color.White.copy(alpha = 0.95f * alpha), radius = avgRx * 0.06f, center = sparkPos)
    }
}

private fun DrawScope.drawWorld1FlutedColumnNode(
    center: Offset,
    canvasHeight: Float,
    rx: Float,
    ry: Float,
    state: MapNodeVisualState,
    pulsePhase: Float,
    hasVerticalLadder: Boolean,
    alpha: Float
) {
    val capDepth = ry * 0.48f
    val collarH = ry * 0.32f
    val shaftInset = rx * 0.18f
    val shaftEndY = (center.y + ry + capDepth + canvasHeight * 0.46f).coerceAtMost(canvasHeight + 8f)

    // 1. Chunky High-Contrast Two-Face Fluted Stone Monolith Shaft
    val leftTop = Offset(center.x - rx + shaftInset, center.y + capDepth + collarH * 0.35f)
    val midTop = Offset(center.x, center.y + ry + capDepth + collarH)
    val rightTop = Offset(center.x + rx - shaftInset, center.y + capDepth + collarH * 0.35f)

    val leftTopCol = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFF4BEBFF)
        MapNodeVisualState.COMPLETED -> Color(0xFF6BE8D8)
        MapNodeVisualState.UNLOCKED -> Color(0xFF56739C)
        MapNodeVisualState.LOCKED -> Color(0xFF3E5070)
    }
    val leftMidCol = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFF1495BD)
        MapNodeVisualState.COMPLETED -> Color(0xFF287D7F)
        MapNodeVisualState.UNLOCKED -> Color(0xFF2F4566)
        MapNodeVisualState.LOCKED -> Color(0xFF23304A)
    }
    val rightTopCol = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFF138BB5)
        MapNodeVisualState.COMPLETED -> Color(0xFF24858A)
        MapNodeVisualState.UNLOCKED -> Color(0xFF2A3E5E)
        MapNodeVisualState.LOCKED -> Color(0xFF222F47)
    }
    val rightMidCol = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFF0A4D6E)
        MapNodeVisualState.COMPLETED -> Color(0xFF124652)
        MapNodeVisualState.UNLOCKED -> Color(0xFF152238)
        MapNodeVisualState.LOCKED -> Color(0xFF121A2C)
    }

    drawPath(
        Path().apply {
            moveTo(leftTop.x, leftTop.y)
            lineTo(midTop.x, midTop.y)
            lineTo(midTop.x, shaftEndY)
            lineTo(leftTop.x, shaftEndY)
            close()
        },
        Brush.verticalGradient(
            0.0f to leftTopCol.copy(alpha = 0.96f * alpha),
            0.48f to leftMidCol.copy(alpha = 0.80f * alpha),
            1.0f to Color.Transparent,
            startY = midTop.y,
            endY = shaftEndY
        )
    )
    drawPath(
        Path().apply {
            moveTo(midTop.x, midTop.y)
            lineTo(rightTop.x, rightTop.y)
            lineTo(rightTop.x, shaftEndY)
            lineTo(midTop.x, shaftEndY)
            close()
        },
        Brush.verticalGradient(
            0.0f to rightTopCol.copy(alpha = 0.95f * alpha),
            0.48f to rightMidCol.copy(alpha = 0.78f * alpha),
            1.0f to Color.Transparent,
            startY = midTop.y,
            endY = shaftEndY
        )
    )

    // Carved vertical architectural stone flutes (3 crisp grooves per face!)
    val fluteW = (rx * 0.042f).coerceAtLeast(1.4f)
    for (f in listOf(0.28f, 0.54f, 0.78f)) {
        val lx = leftTop.x + (midTop.x - leftTop.x) * f
        val ly = leftTop.y + (midTop.y - leftTop.y) * f
        drawLine(
            Brush.verticalGradient(listOf(Color(0xFF071121).copy(alpha = 0.36f * alpha), Color.Transparent), ly, shaftEndY),
            Offset(lx, ly),
            Offset(lx, shaftEndY),
            strokeWidth = fluteW
        )
        val rxP = midTop.x + (rightTop.x - midTop.x) * f
        val ryP = midTop.y + (rightTop.y - midTop.y) * f
        drawLine(
            Brush.verticalGradient(listOf(Color(0xFF040A14).copy(alpha = 0.44f * alpha), Color.Transparent), ryP, shaftEndY),
            Offset(rxP, ryP),
            Offset(rxP, shaftEndY),
            strokeWidth = fluteW
        )
    }

    // Center sharp vertical architectural ridge highlight
    val ridgeTint = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFFB5FFFF)
        MapNodeVisualState.COMPLETED -> Color(0xFF7CFCE6)
        MapNodeVisualState.UNLOCKED -> Color(0xFF9AC2ED)
        MapNodeVisualState.LOCKED -> Color(0xFF6B85B0)
    }
    drawLine(
        Brush.verticalGradient(
            listOf(ridgeTint.copy(alpha = (if (state == MapNodeVisualState.LOCKED) 0.48f else 0.88f) * alpha), Color.Transparent),
            midTop.y,
            shaftEndY
        ),
        midTop,
        Offset(midTop.x, shaftEndY),
        strokeWidth = (rx * 0.036f).coerceAtLeast(1.4f)
    )

    // 2. Overhanging Architectural Capital Collar + Deep Cast Under-Shadow
    val collarRx = rx * 0.90f
    val collarRy = ry * 0.90f
    val collarC = Offset(center.x, center.y + capDepth * 0.84f)
    drawPath(
        Path().apply {
            moveTo(collarC.x - collarRx, collarC.y)
            lineTo(collarC.x, collarC.y + collarRy)
            lineTo(collarC.x, collarC.y + collarRy + collarH)
            lineTo(collarC.x - collarRx, collarC.y + collarH)
            close()
        },
        when (state) {
            MapNodeVisualState.SELECTED -> Color(0xFF0E688A)
            MapNodeVisualState.COMPLETED -> Color(0xFF0E5E61)
            else -> Color(0xFF1A2840)
        }.copy(alpha = 0.96f * alpha)
    )
    drawPath(
        Path().apply {
            moveTo(collarC.x + collarRx, collarC.y)
            lineTo(collarC.x, collarC.y + collarRy)
            lineTo(collarC.x, collarC.y + collarRy + collarH)
            lineTo(collarC.x + collarRx, collarC.y + collarH)
            close()
        },
        when (state) {
            MapNodeVisualState.SELECTED -> Color(0xFF073E59)
            MapNodeVisualState.COMPLETED -> Color(0xFF083D42)
            else -> Color(0xFF0E1729)
        }.copy(alpha = 0.96f * alpha)
    )

    // Optional vertical steel ladder mounted flush along left shaft face
    if (hasVerticalLadder) {
        drawColumnVerticalLadderAlpha(
            center = center,
            rx = rx,
            ry = ry,
            canvasHeight = canvasHeight,
            tint = if (state == MapNodeVisualState.SELECTED) Color(0xFF8EF4FF) else Color(0xFF7B98C2),
            alpha = alpha
        )
    }

    // 3. Soft Feathered Glow Halo under Active / Completed Caps
    if (state == MapNodeVisualState.SELECTED || state == MapNodeVisualState.COMPLETED) {
        val haloCol = if (state == MapNodeVisualState.SELECTED) Color(0xFF2CE8FF) else Color(0xFF1CF2CC)
        val haloR = rx * (if (state == MapNodeVisualState.SELECTED) 2.35f else 1.85f)
        scale(scaleX = 1f, scaleY = 0.62f, pivot = center) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to haloCol.copy(alpha = (if (state == MapNodeVisualState.SELECTED) 0.56f else 0.36f) * alpha),
                    0.50f to haloCol.copy(alpha = 0.16f * alpha),
                    1.0f to Color.Transparent,
                    center = center,
                    radius = haloR
                ),
                center = center,
                radius = haloR
            )
        }
    }

    // 4. Pulsing Concentric Isometric Echo Ring on Selected Pillar
    if (state == MapNodeVisualState.SELECTED) {
        val expand = 1.08f + pulsePhase * 0.54f
        val ringAlpha = (1f - pulsePhase).coerceIn(0f, 1f) * 0.85f * alpha
        drawPath(
            path = createIsoDiamond(center, rx * expand, ry * expand),
            color = Color(0xFF8CFAFF).copy(alpha = ringAlpha),
            style = Stroke(width = (rx * 0.044f).coerceAtLeast(1.8f))
        )
    }

    // 5. Sculpted Chunky Beveled 2.5D Isometric Top Cap
    val (topStart, topEnd) = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFFB5FFFF) to Color(0xFF1ED8FA)
        MapNodeVisualState.COMPLETED -> Color(0xFF56FAD9) to Color(0xFF0FB5A4)
        MapNodeVisualState.UNLOCKED -> Color(0xFF5A79A6) to Color(0xFF334A6E)
        MapNodeVisualState.LOCKED -> Color(0xFF4C6082) to Color(0xFF303F5C)
    }
    drawBeveledCapAlpha(
        center = center,
        rx = rx,
        ry = ry,
        capDepth = capDepth,
        topColorStart = topStart,
        topColorEnd = topEnd,
        leftLipColor = when (state) {
            MapNodeVisualState.SELECTED -> Color(0xFF13B4DB)
            MapNodeVisualState.COMPLETED -> Color(0xFF0B998E)
            MapNodeVisualState.UNLOCKED -> Color(0xFF3D5880)
            MapNodeVisualState.LOCKED -> Color(0xFF334563)
        },
        rightLipColor = when (state) {
            MapNodeVisualState.SELECTED -> Color(0xFF097599)
            MapNodeVisualState.COMPLETED -> Color(0xFF066966)
            MapNodeVisualState.UNLOCKED -> Color(0xFF213452)
            MapNodeVisualState.LOCKED -> Color(0xFF1C273D)
        },
        rimColor = when (state) {
            MapNodeVisualState.SELECTED -> Color(0xFFF2FFFF)
            MapNodeVisualState.COMPLETED -> Color(0xFFC2FFF4).copy(alpha = 0.94f)
            MapNodeVisualState.UNLOCKED -> Color(0xFFA2C9F5).copy(alpha = 0.78f)
            MapNodeVisualState.LOCKED -> Color(0xFF7B95C2).copy(alpha = 0.62f)
        },
        rimWidth = (rx * (if (state == MapNodeVisualState.SELECTED) 0.052f else 0.034f)).coerceAtLeast(1.5f),
        alpha = alpha,
        innerSpecular = (state == MapNodeVisualState.SELECTED || state == MapNodeVisualState.COMPLETED)
    )
}

private fun DrawScope.drawWorld2FacetedShardNode(
    center: Offset,
    rx: Float,
    ry: Float,
    state: MapNodeVisualState,
    pulsePhase: Float,
    floatPhase: Float,
    seed: Int,
    alpha: Float
) {
    val capDepth = ry * 0.46f
    val tipDrop = ry * (if (state == MapNodeVisualState.SELECTED) 3.35f else 2.85f)

    // 1. Soft Feathered Glow Halo
    if (state == MapNodeVisualState.SELECTED || state == MapNodeVisualState.COMPLETED) {
        val haloCol = if (state == MapNodeVisualState.SELECTED) Color(0xFFFFC857) else Color(0xFF2CE8FF)
        val haloR = rx * (if (state == MapNodeVisualState.SELECTED) 2.45f else 1.88f)
        scale(scaleX = 1f, scaleY = 0.64f, pivot = center) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to haloCol.copy(alpha = (if (state == MapNodeVisualState.SELECTED) 0.56f else 0.36f) * alpha),
                    0.50f to haloCol.copy(alpha = 0.16f * alpha),
                    1.0f to Color.Transparent,
                    center = center,
                    radius = haloR
                ),
                center = center,
                radius = haloR
            )
        }
    }

    // 2. Chunky Jagged 4-Facet Inverted Obsidian Crystal-Shard Underside
    val leftEdge = Offset(center.x - rx * 0.92f, center.y + capDepth * 0.60f)
    val leftMid = Offset(center.x - rx * 0.38f, center.y + ry * 0.78f + capDepth)
    val midFront = Offset(center.x, center.y + ry + capDepth)
    val rightMid = Offset(center.x + rx * 0.42f, center.y + ry * 0.74f + capDepth)
    val rightEdge = Offset(center.x + rx * 0.92f, center.y + capDepth * 0.60f)
    val tip = Offset(center.x + rx * (if (seed % 2 == 0) 0.04f else -0.04f), center.y + tipDrop)
    val subTipL = Offset(center.x - rx * 0.36f, center.y + tipDrop * 0.72f)
    val subTipR = Offset(center.x + rx * 0.38f, center.y + tipDrop * 0.68f)

    val litRock = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFF7D532B)
        MapNodeVisualState.COMPLETED -> Color(0xFF236285)
        MapNodeVisualState.UNLOCKED -> Color(0xFF453180)
        MapNodeVisualState.LOCKED -> Color(0xFF392866)
    }
    val midRock = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFF4D311A)
        MapNodeVisualState.COMPLETED -> Color(0xFF163E59)
        MapNodeVisualState.UNLOCKED -> Color(0xFF2D1E57)
        MapNodeVisualState.LOCKED -> Color(0xFF261A47)
    }
    val darkRock = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFF29180D)
        MapNodeVisualState.COMPLETED -> Color(0xFF0D253B)
        MapNodeVisualState.UNLOCKED -> Color(0xFF191036)
        MapNodeVisualState.LOCKED -> Color(0xFF160E2E)
    }

    drawPath(
        Path().apply { moveTo(leftEdge.x, leftEdge.y); lineTo(leftMid.x, leftMid.y); lineTo(subTipL.x, subTipL.y); close() },
        litRock.copy(alpha = alpha)
    )
    drawPath(
        Path().apply { moveTo(leftMid.x, leftMid.y); lineTo(midFront.x, midFront.y); lineTo(tip.x, tip.y); lineTo(subTipL.x, subTipL.y); close() },
        midRock.copy(alpha = alpha)
    )
    drawPath(
        Path().apply { moveTo(midFront.x, midFront.y); lineTo(rightMid.x, rightMid.y); lineTo(subTipR.x, subTipR.y); lineTo(tip.x, tip.y); close() },
        darkRock.copy(alpha = alpha)
    )
    drawPath(
        Path().apply { moveTo(rightMid.x, rightMid.y); lineTo(rightEdge.x, rightEdge.y); lineTo(subTipR.x, subTipR.y); close() },
        Color(0xFF0E0821).copy(alpha = alpha)
    )

    // Luminous crystal fissure vein
    val veinCol = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFFFFDE7D)
        MapNodeVisualState.COMPLETED -> Color(0xFF54FAE2)
        MapNodeVisualState.UNLOCKED -> Color(0xFFC396FF)
        MapNodeVisualState.LOCKED -> Color(0xFF9469EB)
    }
    drawLine(
        Brush.verticalGradient(
            listOf(veinCol.copy(alpha = (if (state == MapNodeVisualState.LOCKED) 0.50f else 0.90f) * alpha), Color.Transparent),
            midFront.y,
            tip.y
        ),
        midFront,
        tip,
        strokeWidth = (rx * 0.036f).coerceAtLeast(1.4f)
    )

    // Drifting obsidian pebble beneath floating island
    val pBob = sin((floatPhase * 2f * PI + seed * 1.1f).toDouble()).toFloat() * (rx * 0.06f)
    val pPos = Offset(center.x + rx * (if (seed % 2 == 0) -0.45f else 0.45f), tip.y + ry * 0.24f + pBob)
    drawPath(createIsoDiamond(pPos, rx * 0.11f, rx * 0.08f), litRock.copy(alpha = 0.88f * alpha))

    // 3. Expanding Isometric Echo Ring on Selected Island
    if (state == MapNodeVisualState.SELECTED) {
        val expand = 1.08f + pulsePhase * 0.54f
        val ringAlpha = (1f - pulsePhase).coerceIn(0f, 1f) * 0.85f * alpha
        drawPath(
            path = createIsoDiamond(center, rx * expand, ry * expand),
            color = Color(0xFFFFE28A).copy(alpha = ringAlpha),
            style = Stroke(width = (rx * 0.044f).coerceAtLeast(1.8f))
        )
    }

    // 4. Sculpted Beveled 2.5D Isometric Top Cap
    val (topStart, topEnd) = when (state) {
        MapNodeVisualState.SELECTED -> Color(0xFFFFF4C4) to Color(0xFFF5A623)
        MapNodeVisualState.COMPLETED -> Color(0xFF56FAF0) to Color(0xFF0FBAC7)
        MapNodeVisualState.UNLOCKED -> Color(0xFF5C3FA3) to Color(0xFF332066)
        MapNodeVisualState.LOCKED -> Color(0xFF47337A) to Color(0xFF2B1D52)
    }
    drawBeveledCapAlpha(
        center = center,
        rx = rx,
        ry = ry,
        capDepth = capDepth,
        topColorStart = topStart,
        topColorEnd = topEnd,
        leftLipColor = when (state) {
            MapNodeVisualState.SELECTED -> Color(0xFFD98A16)
            MapNodeVisualState.COMPLETED -> Color(0xFF0A949E)
            MapNodeVisualState.UNLOCKED -> Color(0xFF422A80)
            MapNodeVisualState.LOCKED -> Color(0xFF32225E)
        },
        rightLipColor = when (state) {
            MapNodeVisualState.SELECTED -> Color(0xFF9E5E0A)
            MapNodeVisualState.COMPLETED -> Color(0xFF06636E)
            MapNodeVisualState.UNLOCKED -> Color(0xFF25164D)
            MapNodeVisualState.LOCKED -> Color(0xFF1D123B)
        },
        rimColor = when (state) {
            MapNodeVisualState.SELECTED -> Color(0xFFFFFAE0)
            MapNodeVisualState.COMPLETED -> Color(0xFFC2FFF9).copy(alpha = 0.94f)
            MapNodeVisualState.UNLOCKED -> Color(0xFFC9A6FF).copy(alpha = 0.78f)
            MapNodeVisualState.LOCKED -> Color(0xFF9C78EB).copy(alpha = 0.62f)
        },
        rimWidth = (rx * (if (state == MapNodeVisualState.SELECTED) 0.052f else 0.034f)).coerceAtLeast(1.5f),
        alpha = alpha,
        innerSpecular = (state == MapNodeVisualState.SELECTED || state == MapNodeVisualState.COMPLETED)
    )
}
