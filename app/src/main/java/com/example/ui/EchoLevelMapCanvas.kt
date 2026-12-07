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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.core.DiagonalTrackSpec
import com.example.core.IsometricTrackGenerator
import com.example.core.SideMonumentKind
import com.example.core.SideMonumentProp
import com.example.core.TrackAxis
import com.example.core.TrackLinkStyle
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private data class MapSpriteSpec(
    val image: ImageBitmap,
    val anchorX: Float,
    val anchorY: Float,
    val diamondRxFrac: Float
)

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

    data class PathLink(
        val fromIndex: Int,
        val p1: Offset,
        val p2: Offset,
        val edgeHalf: Offset,
        val avgRx: Float,
        val style: TrackLinkStyle,
        val isCleared: Boolean,
        val isLeadingToSelected: Boolean,
        val alpha: Float,
        override val sortY: Float
    ) : DepthDrawable
}

/**
 * Hybrid Painted + Real-Time VFX 2.5D Isometric Progression Track Canvas:
 * 1. Overscanned painted World 1 (clocktowers & abyss mist) / World 2 (cosmic portal islands)
 *    backdrop with parallax drift & live quantum portal resonance
 * 2. Depth-sorted pathways: glowing neon energy beams, holographic bridges & 3D staircases
 * 3. Calibrated painted 2.5D isometric fluted columns (World 1) & faceted obsidian crystal
 *    islands (World 2) with dynamic radial glow halos & animated isometric echo rings
 * 4. Painted 3D glowing Player/Shadow Hero Cubes, Emerald Checkmarks & Violet Neon Padlocks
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
    // Load painted 2.5D sprites & backdrops compiled in drawable-nodpi/
    val bgWorld1 = ImageBitmap.imageResource(R.drawable.bg_level_map_w1)
    val bgWorld2 = ImageBitmap.imageResource(R.drawable.bg_level_map_w2)

    val w1PillarCompleted = ImageBitmap.imageResource(R.drawable.sprite_w1_pillar_completed)
    val w1PillarSelected = ImageBitmap.imageResource(R.drawable.sprite_w1_pillar_selected)
    val w1PillarLocked = ImageBitmap.imageResource(R.drawable.sprite_w1_pillar_locked)
    val w1BeaconProp = ImageBitmap.imageResource(R.drawable.sprite_w1_beacon_prop)
    val w1TerraceProp = ImageBitmap.imageResource(R.drawable.sprite_w1_terrace_prop)

    val w2ShardCompleted = ImageBitmap.imageResource(R.drawable.sprite_w2_shard_completed)
    val w2ShardSelected = ImageBitmap.imageResource(R.drawable.sprite_w2_shard_selected)
    val w2ShardLocked = ImageBitmap.imageResource(R.drawable.sprite_w2_shard_locked)

    val crestPlayerCube = ImageBitmap.imageResource(R.drawable.sprite_crest_player_cube)
    val crestShadowCube = ImageBitmap.imageResource(R.drawable.sprite_crest_shadow_cube)
    val crestCheck = ImageBitmap.imageResource(R.drawable.sprite_crest_check)
    val crestLock = ImageBitmap.imageResource(R.drawable.sprite_crest_lock)

    // Calibrated normalized diamond anchor coordinates from sprite QA
    val w1CompletedSpec = MapSpriteSpec(w1PillarCompleted, anchorX = 0.5010f, anchorY = 0.1395f, diamondRxFrac = 0.4239f)
    val w1SelectedSpec = MapSpriteSpec(w1PillarSelected, anchorX = 0.5010f, anchorY = 0.1395f, diamondRxFrac = 0.4239f)
    val w1LockedSpec = MapSpriteSpec(w1PillarLocked, anchorX = 0.5010f, anchorY = 0.1395f, diamondRxFrac = 0.4239f)
    val w1BeaconSpec = MapSpriteSpec(w1BeaconProp, anchorX = 0.5010f, anchorY = 0.2803f, diamondRxFrac = 0.4239f)
    val w1TerraceSpec = MapSpriteSpec(w1TerraceProp, anchorX = 0.5010f, anchorY = 0.1395f, diamondRxFrac = 0.4239f)

    val w2CompletedSpec = MapSpriteSpec(w2ShardCompleted, anchorX = 0.5000f, anchorY = 0.2400f, diamondRxFrac = 0.4200f)
    val w2SelectedSpec = MapSpriteSpec(w2ShardSelected, anchorX = 0.5000f, anchorY = 0.2400f, diamondRxFrac = 0.4200f)
    val w2LockedSpec = MapSpriteSpec(w2ShardLocked, anchorX = 0.5000f, anchorY = 0.2400f, diamondRxFrac = 0.4200f)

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
        val baseRx = minOf(w * 0.043f, h * 0.086f)

        // LAYER 1 & 2: Painted 2.5D Isometric World Backdrop + Live Ambient Starlight Particles
        drawIsometricWorldBackdrop(
            worldId = worldId,
            backdropBitmap = if (worldId == 2) bgWorld2 else bgWorld1,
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

        val drawables = ArrayList<DepthDrawable>(renderedNodes.size * 2 + track.sideMonuments.size)

        // Collect visible level nodes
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

        // Collect connecting path links ordered cleanly in depth between adjacent nodes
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
            val c1 = nodeCenters[i]
            val c2 = nodeCenters[i + 1]
            val p1 = diamondEdgeMidpoint(c1, rx1, ry1, axis, outgoing = true)
            val p2 = diamondEdgeMidpoint(c2, rx2, ry2, axis, outgoing = false)
            val avgRx = (rx1 + rx2) * 0.5f
            val avgRy = avgRx * IsometricTrackGenerator.ISO_Y_RATIO
            val edgeHalf = diamondEdgeHalfVector(avgRx, avgRy, axis, widthRatio = 0.34f)

            val isClearedLink = fromNode.state == MapNodeVisualState.COMPLETED &&
                toNode.state != MapNodeVisualState.LOCKED
            val isLeadingToSelected = (fromNode.state == MapNodeVisualState.COMPLETED && toNode.state == MapNodeVisualState.SELECTED) ||
                (fromNode.state == MapNodeVisualState.SELECTED && toNode.state != MapNodeVisualState.LOCKED)

            // Beams & holo bridges sit cleanly behind both diamond caps; staircases interleave between far and near
            val farY = minOf(c1.y, c2.y)
            val nearY = maxOf(c1.y, c2.y)
            val linkSortY = if (toNode.linkFromPrev == TrackLinkStyle.STAIRCASE) {
                farY + (nearY - farY) * 0.32f
            } else {
                farY - 1f
            }

            drawables.add(
                DepthDrawable.PathLink(
                    fromIndex = i,
                    p1 = p1,
                    p2 = p2,
                    edgeHalf = edgeHalf,
                    avgRx = avgRx,
                    style = toNode.linkFromPrev,
                    isCleared = isClearedLink,
                    isLeadingToSelected = isLeadingToSelected,
                    alpha = linkAlpha,
                    sortY = linkSortY
                )
            )
        }

        // Collect World 1 scenic milestone side monuments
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
                    drawables.add(
                        DepthDrawable.SideMonument(
                            prop = prop,
                            center = c,
                            anchorCenter = anchorCenter,
                            rx = mRx,
                            anchorRx = anchorRx,
                            alpha = alpha,
                            sortY = c.y
                        )
                    )
                }
            }
        }

        // LAYER 3–6: Unified Back-to-Front Painter's Algorithm Sort (smaller Y drawn first!)
        drawables.sortBy { it.sortY }
        drawables.forEach { item ->
            when (item) {
                is DepthDrawable.PathLink -> {
                    if (worldId == 2) {
                        drawWorld2PathLink(
                            p1 = item.p1,
                            p2 = item.p2,
                            edgeHalf = item.edgeHalf,
                            avgRx = item.avgRx,
                            style = item.style,
                            isCleared = item.isCleared,
                            isLeadingToSelected = item.isLeadingToSelected,
                            flowPhase = flowPhase,
                            linkIndex = item.fromIndex,
                            alpha = item.alpha
                        )
                    } else {
                        drawWorld1PathLink(
                            p1 = item.p1,
                            p2 = item.p2,
                            edgeHalf = item.edgeHalf,
                            avgRx = item.avgRx,
                            style = item.style,
                            isCleared = item.isCleared,
                            isLeadingToSelected = item.isLeadingToSelected,
                            flowPhase = flowPhase,
                            linkIndex = item.fromIndex,
                            alpha = item.alpha
                        )
                    }
                }

                is DepthDrawable.SideMonument -> {
                    when (item.prop.kind) {
                        SideMonumentKind.ECHO_BEACON -> {
                            val beaconPulse = 0.5f + 0.5f * sin((floatPhase * 2f * PI).toDouble()).toFloat()
                            val cubeGlowCenter = Offset(item.center.x, item.center.y - item.rx * 0.56f * 1.46f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to Color(0xFF42F0FF).copy(alpha = (0.36f + beaconPulse * 0.14f) * item.alpha),
                                    0.5f to Color(0xFF1EC8FF).copy(alpha = 0.12f * item.alpha),
                                    1.0f to Color.Transparent,
                                    center = cubeGlowCenter,
                                    radius = item.rx * 1.8f
                                ),
                                center = cubeGlowCenter,
                                radius = item.rx * 1.8f
                            )
                            drawAnchoredMapSprite(
                                spec = w1BeaconSpec,
                                center = item.center,
                                rx = item.rx,
                                alpha = item.alpha
                            )
                            // Staircase attaches cleanly from Echo Beacon's front-right edge down to milestone pillar
                            val mRy = item.rx * IsometricTrackGenerator.ISO_Y_RATIO
                            val aRy = item.anchorRx * IsometricTrackGenerator.ISO_Y_RATIO
                            val avgRx = (item.rx + item.anchorRx) * 0.5f
                            val avgRy = avgRx * IsometricTrackGenerator.ISO_Y_RATIO
                            val pBeacon = diamondEdgeMidpoint(item.center, item.rx, mRy, TrackAxis.AXIS_B_UP_LEFT, outgoing = false)
                            val pAnchor = diamondEdgeMidpoint(item.anchorCenter, item.anchorRx, aRy, TrackAxis.AXIS_B_UP_LEFT, outgoing = true)
                            drawIsoStaircase3DAlpha(
                                p1 = pBeacon,
                                p2 = pAnchor,
                                edgeHalf = diamondEdgeHalfVector(avgRx, avgRy, TrackAxis.AXIS_B_UP_LEFT, widthRatio = 0.34f),
                                avgRx = avgRx,
                                treadColor = Color(0xFF9EBBE0),
                                riserColor = Color(0xFF1E304A),
                                railColor = Color(0xFFD6EAFF),
                                stringerColor = Color(0xFF0E192B),
                                alpha = item.alpha
                            )
                        }

                        SideMonumentKind.LOWER_TERRACE -> {
                            val mRy = item.rx * IsometricTrackGenerator.ISO_Y_RATIO
                            val aRy = item.anchorRx * IsometricTrackGenerator.ISO_Y_RATIO
                            val avgRx = (item.rx + item.anchorRx) * 0.5f
                            val avgRy = avgRx * IsometricTrackGenerator.ISO_Y_RATIO
                            val pAnchor = diamondEdgeMidpoint(item.anchorCenter, item.anchorRx, aRy, TrackAxis.AXIS_B_DOWN_RIGHT, outgoing = true)
                            val pTerrace = diamondEdgeMidpoint(item.center, item.rx, mRy, TrackAxis.AXIS_B_DOWN_RIGHT, outgoing = false)

                            drawAnchoredMapSprite(
                                spec = w1TerraceSpec,
                                center = item.center,
                                rx = item.rx,
                                alpha = item.alpha
                            )
                            // Staircase lands cleanly onto the terrace's upper diamond deck
                            drawIsoStaircase3DAlpha(
                                p1 = pAnchor,
                                p2 = pTerrace,
                                edgeHalf = diamondEdgeHalfVector(avgRx, avgRy, TrackAxis.AXIS_B_DOWN_RIGHT, widthRatio = 0.34f),
                                avgRx = avgRx,
                                treadColor = Color(0xFF93B2D6),
                                riserColor = Color(0xFF1B2C45),
                                railColor = Color(0xFFC7E1F9),
                                stringerColor = Color(0xFF0E192B),
                                alpha = item.alpha
                            )
                        }
                    }
                }

                is DepthDrawable.LevelPillar -> {
                    val node = item.node
                    val alpha = node.projected.edgeAlpha

                    // Dynamic radial halo beneath active/completed caps
                    if (node.state == MapNodeVisualState.SELECTED || node.state == MapNodeVisualState.COMPLETED) {
                        val haloCol = when {
                            worldId == 2 && node.state == MapNodeVisualState.SELECTED -> Color(0xFFFFC857)
                            worldId == 2 -> Color(0xFF2CE8FF)
                            node.state == MapNodeVisualState.SELECTED -> Color(0xFF2CE8FF)
                            else -> Color(0xFF1CF2CC)
                        }
                        val haloR = item.rx * (if (node.state == MapNodeVisualState.SELECTED) 2.45f else 1.85f)
                        scale(scaleX = 1f, scaleY = 0.62f, pivot = item.center) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to haloCol.copy(alpha = (if (node.state == MapNodeVisualState.SELECTED) 0.56f else 0.34f) * alpha),
                                    0.50f to haloCol.copy(alpha = 0.16f * alpha),
                                    1.0f to Color.Transparent,
                                    center = item.center,
                                    radius = haloR
                                ),
                                center = item.center,
                                radius = haloR
                            )
                        }
                    }

                    // Painted 2.5D Pillar / Crystal Shard Sprite
                    val spriteSpec = if (worldId == 2) {
                        when (node.state) {
                            MapNodeVisualState.SELECTED -> w2SelectedSpec
                            MapNodeVisualState.COMPLETED -> w2CompletedSpec
                            MapNodeVisualState.UNLOCKED, MapNodeVisualState.LOCKED -> w2LockedSpec
                        }
                    } else {
                        when (node.state) {
                            MapNodeVisualState.SELECTED -> w1SelectedSpec
                            MapNodeVisualState.COMPLETED -> w1CompletedSpec
                            MapNodeVisualState.UNLOCKED, MapNodeVisualState.LOCKED -> w1LockedSpec
                        }
                    }
                    drawAnchoredMapSprite(
                        spec = spriteSpec,
                        center = item.center,
                        rx = item.rx,
                        alpha = alpha
                    )

                    // Optional crisp steel vertical ladder along World 1 milestone column shaft
                    if (worldId == 1 && node.hasVerticalLadder) {
                        drawColumnVerticalLadderAlpha(
                            center = item.center,
                            rx = item.rx,
                            ry = item.ry,
                            canvasHeight = h,
                            tint = if (node.state == MapNodeVisualState.SELECTED) Color(0xFF9DF6FF) else Color(0xFF7B98C2),
                            alpha = alpha
                        )
                    }

                    // Crisp luminous rim accent for playable UNLOCKED (non-selected) nodes so they distinguish from LOCKED
                    if (node.state == MapNodeVisualState.UNLOCKED) {
                        val rimAccent = if (worldId == 2) Color(0xFFFFD875) else Color(0xFF4BEBFF)
                        drawPath(
                            path = createIsoDiamond(item.center, item.rx * 0.99f, item.ry * 0.99f),
                            color = rimAccent.copy(alpha = 0.85f * alpha),
                            style = Stroke(width = (item.rx * 0.044f).coerceAtLeast(1.6f))
                        )
                    }

                    // Animated expanding isometric echo ring on Selected node
                    if (node.state == MapNodeVisualState.SELECTED) {
                        val expand = 1.08f + pulsePhase * 0.56f
                        val ringAlpha = (1f - pulsePhase).coerceIn(0f, 1f) * 0.88f * alpha
                        val ringCol = if (worldId == 2) Color(0xFFFFE28A) else Color(0xFF8CFAFF)
                        drawPath(
                            path = createIsoDiamond(item.center, item.rx * expand, item.ry * expand),
                            color = ringCol.copy(alpha = ringAlpha),
                            style = Stroke(width = (item.rx * 0.045f).coerceAtLeast(1.8f))
                        )
                    }

                    // LAYER 6: Floating Painted State Crests (Hero Cubes / Checkmark / Padlock)
                    when (node.state) {
                        MapNodeVisualState.SELECTED -> {
                            val hover = sin((floatPhase * 2f * PI).toDouble()).toFloat() * (item.ry * 0.14f)
                            val playerPos = Offset(item.center.x - item.rx * 0.24f, item.center.y - item.ry * 1.38f + hover)
                            val shadowPos = Offset(item.center.x + item.rx * 0.28f, item.center.y - item.ry * 1.62f - hover * 0.72f)
                            val auraTint = if (worldId == 2) Color(0xFFFFD166) else Color(0xFF3BF4FF)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(auraTint.copy(alpha = 0.42f * alpha), Color.Transparent),
                                    center = Offset(item.center.x, item.center.y - item.ry * 1.45f),
                                    radius = item.rx * 1.30f
                                ),
                                center = Offset(item.center.x, item.center.y - item.ry * 1.45f),
                                radius = item.rx * 1.30f
                            )
                            drawCenteredCrestSprite(
                                image = crestShadowCube,
                                center = shadowPos,
                                sizePx = item.rx * 0.80f,
                                alpha = alpha
                            )
                            drawCenteredCrestSprite(
                                image = crestPlayerCube,
                                center = playerPos,
                                sizePx = item.rx * 0.88f,
                                alpha = alpha
                            )
                        }

                        MapNodeVisualState.COMPLETED -> {
                            drawCenteredCrestSprite(
                                image = crestCheck,
                                center = Offset(item.center.x, item.center.y - item.ry * 1.48f),
                                sizePx = item.rx * 0.84f,
                                alpha = alpha
                            )
                        }

                        MapNodeVisualState.LOCKED -> {
                            drawCenteredCrestSprite(
                                image = crestLock,
                                center = Offset(item.center.x, item.center.y - item.ry * 1.50f),
                                sizePx = item.rx * 0.90f,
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

private fun DrawScope.drawAnchoredMapSprite(
    spec: MapSpriteSpec,
    center: Offset,
    rx: Float,
    alpha: Float,
    extraScale: Float = 1f
) {
    if (alpha <= 0.015f) return
    val dstW = (rx / spec.diamondRxFrac) * extraScale
    val dstH = dstW * (spec.image.height.toFloat() / spec.image.width.toFloat())
    val dstLeft = center.x - dstW * spec.anchorX
    val dstTop = center.y - dstH * spec.anchorY
    drawImage(
        image = spec.image,
        dstOffset = IntOffset(dstLeft.roundToInt(), dstTop.roundToInt()),
        dstSize = IntSize(dstW.roundToInt().coerceAtLeast(1), dstH.roundToInt().coerceAtLeast(1)),
        alpha = alpha.coerceIn(0f, 1f),
        filterQuality = FilterQuality.High
    )
}

private fun DrawScope.drawCenteredCrestSprite(
    image: ImageBitmap,
    center: Offset,
    sizePx: Float,
    alpha: Float
) {
    if (alpha <= 0.015f || sizePx < 2f) return
    val half = sizePx * 0.5f
    drawImage(
        image = image,
        dstOffset = IntOffset((center.x - half).roundToInt(), (center.y - half).roundToInt()),
        dstSize = IntSize(sizePx.roundToInt().coerceAtLeast(1), sizePx.roundToInt().coerceAtLeast(1)),
        alpha = alpha.coerceIn(0f, 1f),
        filterQuality = FilterQuality.High
    )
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
                riserColor = if (isCleared) Color(0xFF154257) else Color(0xFF1F2D45),
                railColor = if (isCleared) Color(0xFFB5FFFF) else Color(0xFF9EB6DB),
                stringerColor = Color(0xFF0C1524),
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
            val glowStroke = avgRx * 0.30f
            val coreStroke = avgRx * (if (isCleared || isLeadingToSelected) 0.095f else 0.055f)
            if (isCleared || isLeadingToSelected) {
                drawLine(beamCol.copy(alpha = 0.42f * alpha), p1, p2, strokeWidth = glowStroke, cap = StrokeCap.Round)
            }
            drawLine(
                color = beamCol.copy(alpha = (if (isCleared || isLeadingToSelected) 0.98f else 0.58f) * alpha),
                start = p1,
                end = p2,
                strokeWidth = coreStroke,
                cap = StrokeCap.Round
            )
            if (isCleared || isLeadingToSelected) {
                drawLine(Color.White.copy(alpha = 0.80f * alpha), p1, p2, strokeWidth = coreStroke * 0.42f, cap = StrokeCap.Round)
            }
        }
    }

    if (isCleared || isLeadingToSelected) {
        val t = (flowPhase + linkIndex * 0.21f) % 1f
        val sparkPos = Offset(p1.x + (p2.x - p1.x) * t, p1.y + (p2.y - p1.y) * t)
        val sparkCol = if (isLeadingToSelected) Color(0xFFFFE79A) else Color(0xFFB8FFFF)
        drawCircle(sparkCol.copy(alpha = 0.50f * alpha), radius = avgRx * 0.17f, center = sparkPos)
        drawCircle(Color.White.copy(alpha = 0.96f * alpha), radius = avgRx * 0.065f, center = sparkPos)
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
            color = when {
                isLeadingToSelected -> Color(0xFFFFCA58)
                isCleared -> Color(0xFF47F7E5)
                else -> Color(0xFFA770FF)
            },
            flowPhase = flowPhase,
            alpha = alpha * (if (isCleared || isLeadingToSelected) 0.98f else 0.84f)
        )
        return
    }

    // Crisp straight isometric quantum energy beam matching target World 2 aesthetic
    val col = when {
        isLeadingToSelected -> Color(0xFFFFD166)
        isCleared -> Color(0xFF3DF7DF)
        else -> Color(0xFFB46EFF)
    }
    val glowW = avgRx * (if (isCleared || isLeadingToSelected) 0.30f else 0.20f)
    val coreW = avgRx * (if (isCleared || isLeadingToSelected) 0.092f else 0.058f)

    drawLine(
        color = col.copy(alpha = (if (isCleared || isLeadingToSelected) 0.44f else 0.24f) * alpha),
        start = p1,
        end = p2,
        strokeWidth = glowW,
        cap = StrokeCap.Round
    )
    drawLine(
        color = col.copy(alpha = (if (isCleared || isLeadingToSelected) 0.98f else 0.78f) * alpha),
        start = p1,
        end = p2,
        strokeWidth = coreW,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color.White.copy(alpha = (if (isCleared || isLeadingToSelected) 0.82f else 0.38f) * alpha),
        start = p1,
        end = p2,
        strokeWidth = coreW * 0.40f,
        cap = StrokeCap.Round
    )

    if (isCleared || isLeadingToSelected) {
        val t = (flowPhase + linkIndex * 0.23f) % 1f
        val sparkPos = Offset(p1.x + (p2.x - p1.x) * t, p1.y + (p2.y - p1.y) * t)
        drawCircle(col.copy(alpha = 0.48f * alpha), radius = avgRx * 0.17f, center = sparkPos)
        drawCircle(Color.White.copy(alpha = 0.96f * alpha), radius = avgRx * 0.065f, center = sparkPos)
    }
}
