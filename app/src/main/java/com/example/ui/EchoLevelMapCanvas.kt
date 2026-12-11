package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.core.DiagonalTrackSpec
import com.example.core.IsometricTrackGenerator
import com.example.core.SideMonumentKind
import com.example.core.SideMonumentProp
import com.example.core.TrackAxis
import com.example.core.TrackLinkStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Synchronized zero-gravity vertical bob offset for World 2 floating crystal islands,
 * shared between EchoLevelMapCanvas (sprites, crests, links) and EchoLevelSelectScreen (level numerals).
 */
internal fun world2IslandBobOffsetPx(
    worldId: Int,
    indexInWorld: Int,
    floatPhase: Float,
    viewportHeightPx: Float,
    perspectiveScale: Float
): Float {
    if (worldId != 2) return 0f
    val phase = floatPhase * 2.0 * PI + indexInWorld * 1.18
    return sin(phase).toFloat() * viewportHeightPx * 0.0115f * perspectiveScale
}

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
        val axis: TrackAxis,
        val style: TrackLinkStyle,
        val isNextLevelUnlocked: Boolean,
        val isCleared: Boolean,
        val isLeadingToSelected: Boolean,
        val alpha: Float,
        override val sortY: Float
    ) : DepthDrawable
}

/**
 * 2.5D Isometric Progression Track Canvas:
 * 1. World 1 custom-sliced Victorian Clocktower / Steel Scaffolding / Belltower diorama backdrop
 *    and World 2 cosmic portal backdrop with smooth parallax drift & live starlight dust
 * 2. Depth-sorted pathways: neon energy beams, translucent holo-bridges & isometric steel staircases
 * 3. Calibrated 2.5D isometric fluted columns (World 1: white/silver, emerald, cyan, dark slate) &
 *    faceted obsidian crystal shards (World 2) with dynamic halos, vertical steel ladders & echo rings
 * 4. Floating 3D status crests: glowing cyan/shadow Hero Cubes, Emerald Checkmarks & Violet Padlocks
 */
@Composable
internal fun EchoLevelMapCanvas(
    worldId: Int,
    track: DiagonalTrackSpec,
    renderedNodes: List<RenderedTrackNode>,
    cameraPos: Float,
    scrollFraction: Float,
    floatPhase: Float,
    shakingLevelId: Int?,
    shakeOffsetPx: Float,
    modifier: Modifier = Modifier
) {
    val appContext = LocalContext.current.applicationContext

    // Decode & cache bitmaps asynchronously on Dispatchers.IO so the first frame never stalls
    val crests by produceState(initialValue = LevelMapAssetCache.peekSharedCrests(), appContext) {
        if (value == null) {
            value = LevelMapAssetCache.getSharedCrests(appContext)
        }
    }
    val w1Assets by produceState(initialValue = LevelMapAssetCache.peekWorld1Assets(), appContext, worldId) {
        if (worldId == 1 && value == null) {
            value = LevelMapAssetCache.getWorld1Assets(appContext)
        }
    }
    val w2Assets by produceState(initialValue = LevelMapAssetCache.peekWorld2Assets(), appContext, worldId) {
        if (worldId == 2 && value == null) {
            value = LevelMapAssetCache.getWorld2Assets(appContext)
        }
    }

    // Quietly warm up the other world's assets off-thread once the active world is ready
    LaunchedEffect(worldId, w1Assets != null, w2Assets != null) {
        if (worldId == 1 && w1Assets != null && LevelMapAssetCache.peekWorld2Assets() == null) {
            LevelMapAssetCache.getWorld2Assets(appContext)
        } else if (worldId == 2 && w2Assets != null && LevelMapAssetCache.peekWorld1Assets() == null) {
            LevelMapAssetCache.getWorld1Assets(appContext)
        }
    }

    val activeWorldReady = (if (worldId == 2) w2Assets != null else w1Assets != null) && crests != null
    val spritesRevealAlpha by animateFloatAsState(
        targetValue = if (activeWorldReady) 1f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "mapSpritesReveal"
    )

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
        val baseRx = if (worldId == 1) {
            minOf(w * 0.0365f, h * 0.076f)
        } else {
            minOf(w * 0.038f, h * 0.078f)
        }
        val activeW1 = w1Assets
        val activeW2 = w2Assets
        val activeCrests = crests

        // LAYER 1 & 2: Isometric Architectural World Backdrop + Live Ambient Starlight Particles
        drawIsometricWorldBackdrop(
            worldId = worldId,
            world1Assets = activeW1,
            world2Assets = activeW2,
            scrollFraction = scrollFraction,
            flowPhase = flowPhase,
            backdropAlpha = spritesRevealAlpha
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
            val dyBob = world2IslandBobOffsetPx(
                worldId = worldId,
                indexInWorld = node.indexInWorld,
                floatPhase = floatPhase,
                viewportHeightPx = h,
                perspectiveScale = node.projected.perspectiveScale
            )
            Offset(w * node.projected.xFraction + dxShake, h * node.projected.yFraction + dyBob)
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

            val isNextLevelUnlocked = toNode.state != MapNodeVisualState.LOCKED
            val isClearedLink = fromNode.state == MapNodeVisualState.COMPLETED &&
                isNextLevelUnlocked
            val isLeadingToSelected = (fromNode.state == MapNodeVisualState.COMPLETED && toNode.state == MapNodeVisualState.SELECTED) ||
                (fromNode.state == MapNodeVisualState.SELECTED && isNextLevelUnlocked)

            val farY = minOf(c1.y, c2.y)
            val nearY = maxOf(c1.y, c2.y)
            val linkSortY = if (toNode.linkFromPrev == TrackLinkStyle.STAIRCASE) {
                farY + (nearY - farY) * 0.34f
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
                    axis = axis,
                    style = toNode.linkFromPrev,
                    isNextLevelUnlocked = isNextLevelUnlocked,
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
                            isNextLevelUnlocked = item.isNextLevelUnlocked,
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
                            axis = item.axis,
                            style = item.style,
                            stairBitmap = activeW1?.stairSegment,
                            isNextLevelUnlocked = item.isNextLevelUnlocked,
                            isCleared = item.isCleared,
                            isLeadingToSelected = item.isLeadingToSelected,
                            flowPhase = flowPhase,
                            linkIndex = item.fromIndex,
                            alpha = item.alpha,
                            spriteRevealAlpha = spritesRevealAlpha
                        )
                    }
                }

                is DepthDrawable.SideMonument -> {
                    drawWorld1SideMonument(
                        item = item,
                        w1 = activeW1,
                        spritesRevealAlpha = spritesRevealAlpha
                    )
                }

                is DepthDrawable.LevelPillar -> {
                    drawLevelPillarNode(
                        worldId = worldId,
                        item = item,
                        w1 = activeW1,
                        w2 = activeW2,
                        crests = activeCrests,
                        floatPhase = floatPhase,
                        pulsePhase = pulsePhase,
                        spritesRevealAlpha = spritesRevealAlpha
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawWorld1SideMonument(
    item: DepthDrawable.SideMonument,
    w1: World1MapAssets?,
    spritesRevealAlpha: Float
) {
    if (w1 == null) return
    val spec = when (item.prop.kind) {
        SideMonumentKind.RUINED_CRACKED -> w1.ruinCracked
        SideMonumentKind.RUINED_BROKEN -> w1.ruinBroken
        SideMonumentKind.RUINED_CRUMBLED -> w1.ruinCrumbled
    }
    // Slight organic scale & misty atmospheric opacity so ruined columns frame the path naturally
    val extraScale = when (item.prop.kind) {
        SideMonumentKind.RUINED_CRACKED -> 0.94f
        SideMonumentKind.RUINED_BROKEN -> 0.86f
        SideMonumentKind.RUINED_CRUMBLED -> 0.90f
    }
    drawAnchoredMapSprite(
        spec = spec,
        center = item.center,
        rx = item.rx,
        alpha = item.alpha * spritesRevealAlpha * 0.80f,
        extraScale = extraScale
    )
}

private fun DrawScope.drawLevelPillarNode(
    worldId: Int,
    item: DepthDrawable.LevelPillar,
    w1: World1MapAssets?,
    w2: World2MapAssets?,
    crests: SharedCrestSprites?,
    floatPhase: Float,
    pulsePhase: Float,
    spritesRevealAlpha: Float
) {
    val node = item.node
    val alpha = node.projected.edgeAlpha

    // Dynamic radial halo beneath active/completed/unlocked caps
    if (node.state == MapNodeVisualState.SELECTED || node.state == MapNodeVisualState.COMPLETED) {
        val haloCol = when {
            worldId == 2 && node.state == MapNodeVisualState.SELECTED -> Color(0xFFFFC857)
            worldId == 2 -> Color(0xFF2CE8FF)
            node.state == MapNodeVisualState.SELECTED -> Color(0xFF2CE8FF)
            else -> Color(0xFF24F2A8)
        }
        val haloR = item.rx * (if (node.state == MapNodeVisualState.SELECTED) 2.45f else 1.85f)
        scale(scaleX = 1f, scaleY = 0.62f, pivot = item.center) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to haloCol.copy(alpha = (if (node.state == MapNodeVisualState.SELECTED) 0.54f else 0.32f) * alpha),
                    0.50f to haloCol.copy(alpha = 0.15f * alpha),
                    1.0f to Color.Transparent,
                    center = item.center,
                    radius = haloR
                ),
                center = item.center,
                radius = haloR
            )
        }
    }

    // 2.5D Pillar (World 1: 4 distinct custom variants) / Floating Crystal Island (World 2: 4 custom variants)
    val spriteSpec = if (worldId == 2) {
        when (node.state) {
            MapNodeVisualState.SELECTED -> w2?.selected
            MapNodeVisualState.COMPLETED -> w2?.completed
            MapNodeVisualState.UNLOCKED -> w2?.unlocked
            MapNodeVisualState.LOCKED -> w2?.locked
        }
    } else {
        when (node.state) {
            MapNodeVisualState.SELECTED -> w1?.selected
            MapNodeVisualState.COMPLETED -> w1?.completed
            MapNodeVisualState.UNLOCKED -> w1?.unlocked
            MapNodeVisualState.LOCKED -> w1?.locked
        }
    }
    if (spriteSpec != null) {
        drawAnchoredMapSprite(
            spec = spriteSpec,
            center = item.center,
            rx = item.rx,
            alpha = alpha * spritesRevealAlpha
        )
    }

    // Custom 3D vertical steel ladder bolted along World 1 milestone column front-left face
    if (worldId == 1 && node.hasVerticalLadder && w1 != null) {
        drawWorld1VerticalLadderSprite(
            ladderBitmap = w1.verticalLadder,
            center = item.center,
            rx = item.rx,
            ry = item.ry,
            alpha = alpha * spritesRevealAlpha
        )
    }

    // Luminous accent for playable UNLOCKED (non-selected) nodes
    if (node.state == MapNodeVisualState.UNLOCKED) {
        if (worldId == 1) {
            drawPath(
                path = createIsoDiamond(item.center, item.rx * 0.99f, item.ry * 0.99f),
                color = Color(0xFF4BEBFF).copy(alpha = 0.72f * alpha),
                style = Stroke(width = (item.rx * 0.042f).coerceAtLeast(1.6f))
            )
        } else {
            scale(scaleX = 1f, scaleY = 0.62f, pivot = item.center) {
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFFFFD875).copy(alpha = 0.34f * alpha),
                        0.60f to Color(0xFFA855F7).copy(alpha = 0.14f * alpha),
                        1.0f to Color.Transparent,
                        center = item.center,
                        radius = item.rx * 1.55f
                    ),
                    center = item.center,
                    radius = item.rx * 1.55f
                )
            }
        }
    }

    // Animated expanding isometric square/diamond frame centered cleanly on the pillar top cap
    if (node.state == MapNodeVisualState.SELECTED) {
        val expand = 1.22f + pulsePhase * 0.66f
        val ringAlpha = (1f - pulsePhase).coerceIn(0f, 1f) * 0.90f * alpha
        val ringCol = if (worldId == 2) Color(0xFFFFE28A) else Color(0xFF8CFAFF)
        val capDiamondRy = if (worldId == 1) item.rx * 0.595f else item.ry
        drawPath(
            path = createIsoDiamond(item.center, item.rx * expand, capDiamondRy * expand),
            color = ringCol.copy(alpha = ringAlpha),
            style = Stroke(width = (item.rx * 0.052f).coerceAtLeast(2.2f))
        )
    }

    // LAYER 6: Floating 3D Status Crests (Hero Cubes / Emerald Checkmark / Violet Padlock)
    if (crests != null) {
        val crestAlpha = alpha * spritesRevealAlpha
        when (node.state) {
            MapNodeVisualState.SELECTED -> {
                val hover = sin((floatPhase * 2f * PI).toDouble()).toFloat() * (item.ry * 0.14f)
                val playerPos = Offset(item.center.x, item.center.y - item.ry * 1.54f + hover)
                val auraTint = if (worldId == 2) Color(0xFFFFD166) else Color(0xFF3BF4FF)

                // Crisp soft outer glow + compact dark-teal backing halo so the bright cyan-white cube
                // pops with unmistakable contrast against both World 1's cyan pillar top and World 2's gold crystal
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            auraTint.copy(alpha = 0.44f * crestAlpha),
                            auraTint.copy(alpha = 0.14f * crestAlpha),
                            Color.Transparent
                        ),
                        center = playerPos,
                        radius = item.rx * 1.44f
                    ),
                    center = playerPos,
                    radius = item.rx * 1.44f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF03192B).copy(alpha = 0.62f * crestAlpha),
                            Color(0xFF03192B).copy(alpha = 0.24f * crestAlpha),
                            Color.Transparent
                        ),
                        center = playerPos,
                        radius = item.rx * 0.84f
                    ),
                    center = playerPos,
                    radius = item.rx * 0.84f
                )
                drawCenteredCrestSprite(
                    image = crests.playerCube,
                    center = playerPos,
                    sizePx = item.rx * 1.24f,
                    alpha = crestAlpha
                )
            }

            MapNodeVisualState.COMPLETED -> {
                drawCenteredCrestSprite(
                    image = crests.check,
                    center = Offset(item.center.x, item.center.y - item.ry * 1.54f),
                    sizePx = item.rx * 0.90f,
                    alpha = crestAlpha
                )
            }

            MapNodeVisualState.LOCKED -> {
                drawCenteredCrestSprite(
                    image = crests.lock,
                    center = Offset(item.center.x, item.center.y - item.ry * 1.56f),
                    sizePx = item.rx * 0.92f,
                    alpha = crestAlpha
                )
            }

            MapNodeVisualState.UNLOCKED -> Unit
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
        filterQuality = FilterQuality.Medium
    )
}

private fun DrawScope.drawWorld1StairSprite(
    stairBitmap: ImageBitmap,
    p1: Offset,
    p2: Offset,
    avgRx: Float,
    flipHorizontal: Boolean,
    alpha: Float
) {
    if (alpha <= 0.015f) return
    val mid = Offset((p1.x + p2.x) * 0.5f, (p1.y + p2.y) * 0.5f)
    val spanX = abs(p2.x - p1.x)
    val spanY = abs(p2.y - p1.y)
    // Exact fit to sprite_w1_stair_segment.png entry/exit span (~62% W, ~62% H) so stairs never overhang or cross neighbors
    val dstW = (spanX / 0.62f).coerceIn(avgRx * 0.82f, avgRx * 2.15f)
    val dstH = (spanY / 0.62f).coerceIn(avgRx * 0.82f, dstW * 1.48f)
    val left = mid.x - dstW * 0.50f
    val top = mid.y - dstH * 0.53f

    if (flipHorizontal) {
        scale(scaleX = -1f, scaleY = 1f, pivot = mid) {
            drawImage(
                image = stairBitmap,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize(dstW.roundToInt().coerceAtLeast(1), dstH.roundToInt().coerceAtLeast(1)),
                alpha = alpha.coerceIn(0f, 1f),
                filterQuality = FilterQuality.Medium
            )
        }
    } else {
        drawImage(
            image = stairBitmap,
            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
            dstSize = IntSize(dstW.roundToInt().coerceAtLeast(1), dstH.roundToInt().coerceAtLeast(1)),
            alpha = alpha.coerceIn(0f, 1f),
            filterQuality = FilterQuality.Medium
        )
    }
}

private fun DrawScope.drawWorld1VerticalLadderSprite(
    ladderBitmap: ImageBitmap,
    center: Offset,
    rx: Float,
    ry: Float,
    alpha: Float
) {
    if (alpha <= 0.015f) return
    val dstW = rx * 0.64f
    val dstH = dstW * (ladderBitmap.height.toFloat() / ladderBitmap.width.toFloat())
    val left = center.x - rx * 0.84f
    val top = center.y + ry * 0.24f
    drawImage(
        image = ladderBitmap,
        dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
        dstSize = IntSize(dstW.roundToInt().coerceAtLeast(1), dstH.roundToInt().coerceAtLeast(1)),
        alpha = alpha.coerceIn(0f, 1f),
        filterQuality = FilterQuality.Medium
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
        filterQuality = FilterQuality.Medium
    )
}

private fun DrawScope.drawWorld1PathLink(
    p1: Offset,
    p2: Offset,
    edgeHalf: Offset,
    avgRx: Float,
    axis: TrackAxis,
    style: TrackLinkStyle,
    stairBitmap: ImageBitmap?,
    isNextLevelUnlocked: Boolean,
    isCleared: Boolean,
    isLeadingToSelected: Boolean,
    flowPhase: Float,
    linkIndex: Int,
    alpha: Float,
    spriteRevealAlpha: Float
) {
    val effectiveStyle = when {
        style == TrackLinkStyle.STAIRCASE -> TrackLinkStyle.STAIRCASE
        // Wide luminous holo-bridge is ONLY shown when the next level is unlocked and reachable
        isNextLevelUnlocked && style != TrackLinkStyle.WALKWAY -> TrackLinkStyle.HOLO_BRIDGE
        style == TrackLinkStyle.HOLO_BRIDGE && !isNextLevelUnlocked -> TrackLinkStyle.ENERGY_BEAM
        else -> style
    }

    when (effectiveStyle) {
        TrackLinkStyle.HOLO_BRIDGE -> {
            drawHoloBridge3DAlpha(
                p1 = p1,
                p2 = p2,
                edgeHalf = edgeHalf,
                avgRx = avgRx,
                color = when {
                    isLeadingToSelected -> Color(0xFFFFD166)
                    isCleared -> Color(0xFF3BF7D4)
                    else -> Color(0xFF4BEBFF)
                },
                flowPhase = flowPhase,
                alpha = alpha * 0.96f
            )
        }

        TrackLinkStyle.WALKWAY -> {
            // Sleek low-profile steel isometric bridge/catwalk strictly bounded between p1 and p2
            drawIsoStaircase3DAlpha(
                p1 = p1,
                p2 = p2,
                edgeHalf = edgeHalf,
                avgRx = avgRx,
                treadColor = if (isCleared) Color(0xFF6DF7EE) else Color(0xFF6D83A6),
                riserColor = if (isCleared) Color(0xFF154257) else Color(0xFF1A253B),
                railColor = if (isCleared) Color(0xFFB5FFFF) else Color(0xFF8FA7CC),
                stringerColor = Color(0xFF0C1524),
                alpha = alpha,
                glowTint = if (isCleared) Color(0xFF2CE8FF) else null
            )
        }

        TrackLinkStyle.STAIRCASE -> {
            if (stairBitmap != null) {
                if (isCleared || isLeadingToSelected) {
                    val glowCol = if (isLeadingToSelected) Color(0xFF3BF4FF) else Color(0xFF2CE8B8)
                    drawLine(
                        color = glowCol.copy(alpha = 0.24f * alpha),
                        start = p1,
                        end = p2,
                        strokeWidth = avgRx * 0.42f,
                        cap = StrokeCap.Round
                    )
                }
                val flipX = axis == TrackAxis.AXIS_B_UP_LEFT || axis == TrackAxis.AXIS_B_DOWN_RIGHT
                drawWorld1StairSprite(
                    stairBitmap = stairBitmap,
                    p1 = p1,
                    p2 = p2,
                    avgRx = avgRx,
                    flipHorizontal = flipX,
                    alpha = alpha * spriteRevealAlpha
                )
            } else {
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
    isNextLevelUnlocked: Boolean,
    isCleared: Boolean,
    isLeadingToSelected: Boolean,
    flowPhase: Float,
    linkIndex: Int,
    alpha: Float
) {
    // Wide luminous holo-bridge is ONLY shown when the next level is unlocked and reachable
    if (isNextLevelUnlocked) {
        val bridgeCol = when {
            isLeadingToSelected -> Color(0xFFFFCA58)
            isCleared -> Color(0xFF47F7E5)
            else -> Color(0xFFB57CFF)
        }
        drawHoloBridge3DAlpha(
            p1 = p1,
            p2 = p2,
            edgeHalf = edgeHalf,
            avgRx = avgRx,
            color = bridgeCol,
            flowPhase = flowPhase,
            alpha = alpha * 0.96f
        )
        val t = (flowPhase + linkIndex * 0.23f) % 1f
        val sparkPos = Offset(p1.x + (p2.x - p1.x) * t, p1.y + (p2.y - p1.y) * t)
        drawCircle(bridgeCol.copy(alpha = 0.50f * alpha), radius = avgRx * 0.18f, center = sparkPos)
        drawCircle(Color.White.copy(alpha = 0.96f * alpha), radius = avgRx * 0.068f, center = sparkPos)
        return
    }

    // Locked / upcoming World 2 links: sleek gently curved cosmic violet energy filament
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val dist = hypot(dx, dy).coerceAtLeast(1f)
    val perpX = -dy / dist
    val perpY = dx / dist
    val bowSign = if (linkIndex % 2 == 0) 1f else -1f
    val bow = dist * 0.115f * bowSign
    val ctrl = Offset(
        x = (p1.x + p2.x) * 0.5f + perpX * bow,
        y = (p1.y + p2.y) * 0.5f + perpY * bow
    )
    val curvePath = Path().apply {
        moveTo(p1.x, p1.y)
        quadraticTo(ctrl.x, ctrl.y, p2.x, p2.y)
    }

    val col = Color(0xFFB46EFF)
    val glowW = avgRx * 0.19f
    val coreW = avgRx * 0.052f

    drawPath(
        path = curvePath,
        color = col.copy(alpha = 0.22f * alpha),
        style = Stroke(width = glowW, cap = StrokeCap.Round)
    )
    drawPath(
        path = curvePath,
        color = col.copy(alpha = 0.72f * alpha),
        style = Stroke(width = coreW, cap = StrokeCap.Round)
    )
    drawPath(
        path = curvePath,
        color = Color.White.copy(alpha = 0.34f * alpha),
        style = Stroke(width = coreW * 0.40f, cap = StrokeCap.Round)
    )
}
