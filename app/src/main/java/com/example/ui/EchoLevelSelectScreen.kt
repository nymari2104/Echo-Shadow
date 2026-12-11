package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.IsometricTrackGenerator
import com.example.core.LevelData
import com.example.core.LevelProgression
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt

private val MapVoidBg = Color(0xFF050914)
private val World1Cyan = Color(0xFF2CE8FF)
private val World2Gold = Color(0xFFF5B731)
private val World2Violet = Color(0xFFA76BFF)

/**
 * Continuous 20-Level Diagonal 2.5D Progression Track Level Selector:
 * - Deterministic seeded isometric zigzag track ascending from bottom-left (Level 1)
 *   to top-right (Level 20) for both World 1 (fluted columns) and World 2 (crystal shards).
 * - Natural swipe-down drag + fling inertia pulls newer upper-right levels smoothly into focus.
 * - Smart Dual-End Mist Fade dissolves both ends smoothly when viewing mid-journey levels.
 * - Flat illustrated clocktower / quantum-portal flank art drifts at 0.15x parallax for 2.5D depth.
 */
@Composable
fun EchoLevelSelectScreen(
    levels: List<LevelData>,
    currentLevelIndex: Int,
    completedLevelIds: Set<Int>,
    showHomeShortcut: Boolean,
    onLaunchLevel: (Int) -> Unit,
    onLockedLevelTap: () -> Unit = {},
    onOpenHome: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }
    val strings = LocalEchoStrings.current
    val coroutineScope = rememberCoroutineScope()

    val activeLevel = levels.getOrNull(currentLevelIndex)
    var selectedWorldId by remember(activeLevel?.worldId) {
        mutableIntStateOf(activeLevel?.worldId ?: 1)
    }

    val levelGlobalIndexById = remember(levels) {
        levels.mapIndexed { idx, level -> level.id to idx }.toMap()
    }

    val worldLevels = remember(levels, selectedWorldId) {
        levels.filter { it.worldId == selectedWorldId }
    }

    val track = remember(selectedWorldId, worldLevels.size) {
        IsometricTrackGenerator.generateTrack(selectedWorldId, worldLevels.size)
    }

    var previewGlobalIndex by remember(currentLevelIndex) {
        mutableIntStateOf(
            if (LevelProgression.isLevelUnlocked(currentLevelIndex, levels, completedLevelIds)) {
                currentLevelIndex
            } else {
                LevelProgression.highestUnlockedIndex(levels, completedLevelIds)
            }
        )
    }

    // Continuous 1D diagonal camera position [0f .. track.maxCameraPos]
    val cameraAnim = remember(selectedWorldId) {
        val targetId = levels.getOrNull(previewGlobalIndex)?.id
        val idxInWorld = worldLevels.indexOfFirst { it.id == targetId }.coerceAtLeast(0)
        Animatable(IsometricTrackGenerator.focusCameraPosForNode(track, idxInWorld))
    }

    // Lock-shake animation & transient unlock hint banner
    var shakingLevelId by remember { mutableStateOf<Int?>(null) }
    val shakeAnim = remember { Animatable(0f) }
    var lockedToastText by remember { mutableStateOf<String?>(null) }
    var lockedToastJob by remember { mutableStateOf<Job?>(null) }

    fun triggerLockedFeedback(levelId: Int, message: String) {
        onLockedLevelTap()
        shakingLevelId = levelId
        lockedToastText = message
        lockedToastJob?.cancel()
        lockedToastJob = coroutineScope.launch {
            launch {
                shakeAnim.snapTo(0f)
                listOf(-10f, 10f, -7f, 7f, -4f, 3f, 0f).forEach { target ->
                    shakeAnim.animateTo(target, animationSpec = tween(durationMillis = 36))
                }
                shakingLevelId = null
            }
            delay(2200L)
            lockedToastText = null
        }
    }

    // Re-sync preview level & smooth camera focus whenever switching Worlds
    LaunchedEffect(selectedWorldId, levels, completedLevelIds, track) {
        val currentPreview = levels.getOrNull(previewGlobalIndex)
        val previewValidInWorld = currentPreview != null &&
            currentPreview.worldId == selectedWorldId &&
            LevelProgression.isLevelUnlocked(previewGlobalIndex, levels, completedLevelIds)

        val focusIdxInWorld = if (previewValidInWorld) {
            worldLevels.indexOfFirst { it.id == currentPreview!!.id }.coerceAtLeast(0)
        } else {
            val defaultGlobal = LevelProgression.defaultFocusIndexInWorld(
                worldId = selectedWorldId,
                levels = levels,
                completedLevelIds = completedLevelIds
            )
            previewGlobalIndex = defaultGlobal
            if (defaultGlobal >= 0) {
                val targetId = levels[defaultGlobal].id
                worldLevels.indexOfFirst { it.id == targetId }.coerceAtLeast(0)
            } else {
                0
            }
        }
        val desiredCamera = IsometricTrackGenerator.focusCameraPosForNode(track, focusIdxInWorld)
        cameraAnim.updateBounds(lowerBound = 0f, upperBound = track.maxCameraPos)
        cameraAnim.animateTo(desiredCamera, animationSpec = tween(durationMillis = 380))
    }

    val isWorld2Unlocked = remember(levels, completedLevelIds) {
        LevelProgression.defaultFocusIndexInWorld(2, levels, completedLevelIds) >= 0
    }
    val completedInWorld = remember(worldLevels, completedLevelIds) {
        worldLevels.count { it.id in completedLevelIds }
    }
    val selectedIndexInWorld = remember(worldLevels, levels, previewGlobalIndex) {
        val targetId = levels.getOrNull(previewGlobalIndex)?.id ?: return@remember -1
        worldLevels.indexOfFirst { it.id == targetId }
    }

    val worldAccent = if (selectedWorldId == 2) World2Gold else World1Cyan
    val worldSecondary = if (selectedWorldId == 2) World2Violet else Color(0xFF06D6A0)
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MapVoidBg)
            .testTag("level_selector_grid")
    ) {
        val viewportWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val viewportHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val viewportAspect = viewportWidthPx / viewportHeightPx
        val diagonalPx = hypot(viewportWidthPx * 0.65f, viewportHeightPx * 0.56f).coerceAtLeast(240f)
        val pxPerUnit = (diagonalPx / IsometricTrackGenerator.VISIBLE_SPAN).coerceAtLeast(48f)

        val currentCameraPos = cameraAnim.value
        val scrollFraction = if (track.maxCameraPos > 0.01f) {
            (currentCameraPos / track.maxCameraPos).coerceIn(0f, 1f)
        } else {
            0f
        }

        val floatTransition = rememberInfiniteTransition(label = "worldIslandFloat")
        val floatPhase by floatTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "islandBobPhase"
        )

        // Project all 20 nodes live onto the true 30° isometric lattice for current cameraPos
        val renderedNodes = worldLevels.mapIndexed { idxInWorld, level ->
            val trackNode = track.nodes[idxInWorld]
            val globalIdx = levelGlobalIndexById[level.id] ?: -1
            val isUnlocked = LevelProgression.isLevelUnlocked(globalIdx, levels, completedLevelIds)
            val isCompleted = level.id in completedLevelIds
            val isSelected = isUnlocked && globalIdx == previewGlobalIndex
            val state = when {
                !isUnlocked -> MapNodeVisualState.LOCKED
                isSelected -> MapNodeVisualState.SELECTED
                isCompleted -> MapNodeVisualState.COMPLETED
                else -> MapNodeVisualState.UNLOCKED
            }
            val projected = IsometricTrackGenerator.projectPoint(
                wx = trackNode.wx,
                wy = trackNode.wy,
                spinePos = trackNode.spinePos,
                cameraPos = currentCameraPos,
                track = track,
                viewportAspect = viewportAspect
            )
            RenderedTrackNode(
                indexInWorld = idxInWorld,
                levelId = level.id,
                state = state,
                stepAxisFromPrev = trackNode.stepAxisFromPrev,
                linkFromPrev = trackNode.linkFromPrev,
                hasVerticalLadder = trackNode.hasVerticalLadder,
                projected = projected
            )
        }

        val visibleIndices = renderedNodes.filter { it.projected.edgeAlpha >= 0.35f }
        val rangeStart = (visibleIndices.firstOrNull()?.indexInWorld ?: 0) + 1
        val rangeEnd = (visibleIndices.lastOrNull()?.indexInWorld ?: 0) + 1

        // Interactive 2.5D Gesture Container: Swipe DOWN (or down-left) glides UP to reveal new levels!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(selectedWorldId, track, pxPerUnit) {
                    val velocityTracker = VelocityTracker()
                    detectDragGestures(
                        onDragStart = {
                            velocityTracker.resetTracking()
                            coroutineScope.launch { cameraAnim.stop() }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            // Swiping downward (+y) or down-left (-x, +y) pulls higher levels down into view
                            val diagonalDeltaPx = dragAmount.y * 0.88f - dragAmount.x * 0.42f
                            val deltaU = diagonalDeltaPx / pxPerUnit
                            coroutineScope.launch {
                                val nextPos = (cameraAnim.value + deltaU).coerceIn(0f, track.maxCameraPos)
                                cameraAnim.snapTo(nextPos)
                            }
                        },
                        onDragEnd = {
                            val vel = velocityTracker.calculateVelocity()
                            val diagVelU = (vel.y * 0.88f - vel.x * 0.42f) / pxPerUnit
                            coroutineScope.launch {
                                cameraAnim.updateBounds(lowerBound = 0f, upperBound = track.maxCameraPos)
                                cameraAnim.animateDecay(
                                    initialVelocity = diagVelU,
                                    animationSpec = exponentialDecay(frictionMultiplier = 2.6f)
                                )
                            }
                        }
                    )
                }
        ) {
            // 1. UNIFIED 6-LAYER TRUE 30° ISOMETRIC 2.5D TRACK & SCENERY CANVAS
            EchoLevelMapCanvas(
                worldId = selectedWorldId,
                track = track,
                renderedNodes = renderedNodes,
                cameraPos = currentCameraPos,
                scrollFraction = scrollFraction,
                floatPhase = floatPhase,
                shakingLevelId = shakingLevelId,
                shakeOffsetPx = shakeAnim.value,
                modifier = Modifier.fillMaxSize()
            )

            // 2. ACCESSIBLE TAP HITBOXES (>=48dp) & CENTERED CAP NUMERALS SYNCED TO DUAL-END FADE
            val hitW = 68.dp
            val hitH = 52.dp
            val hitHalfWPx = with(density) { (hitW / 2).toPx() }
            val hitHalfHPx = with(density) { (hitH / 2).toPx() }

            renderedNodes.forEach { node ->
                val alpha = node.projected.edgeAlpha
                if (alpha < 0.20f) return@forEach

                val level = worldLevels[node.indexInWorld]
                val globalIdx = levelGlobalIndexById[level.id] ?: -1
                val isLocked = node.state == MapNodeVisualState.LOCKED
                val isSelected = node.state == MapNodeVisualState.SELECTED
                val isCompleted = node.state == MapNodeVisualState.COMPLETED
                val isBrightCap = isSelected || isCompleted ||
                    (selectedWorldId == 1 && node.state == MapNodeVisualState.UNLOCKED)
                val dxShake = if (level.id == shakingLevelId) shakeAnim.value else 0f
                val dyBob = world2IslandBobOffsetPx(
                    worldId = selectedWorldId,
                    indexInWorld = node.indexInWorld,
                    floatPhase = floatPhase,
                    viewportHeightPx = viewportHeightPx,
                    perspectiveScale = node.projected.perspectiveScale
                )

                val offsetX = (viewportWidthPx * node.projected.xFraction + dxShake - hitHalfWPx).roundToInt()
                val offsetY = (viewportHeightPx * node.projected.yFraction + dyBob - hitHalfHPx).roundToInt()

                val numberColor = when (node.state) {
                    MapNodeVisualState.SELECTED -> if (selectedWorldId == 2) Color(0xFF281402) else Color(0xFF041A29)
                    MapNodeVisualState.COMPLETED -> Color(0xFF032126)
                    MapNodeVisualState.UNLOCKED -> if (selectedWorldId == 1) Color(0xFF0A1D33) else Color(0xFFF2F8FF)
                    MapNodeVisualState.LOCKED -> if (selectedWorldId == 2) Color(0xFFC8B8F0) else Color(0xFFC2D4F0)
                }
                val interactionSource = remember(level.id) { MutableInteractionSource() }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset { IntOffset(offsetX, offsetY) }
                        .size(width = hitW, height = hitH)
                        .minimumInteractiveComponentSize()
                        .graphicsLayer { this.alpha = alpha }
                        .semantics {
                            contentDescription = strings.levelNodeCd(
                                worldId = selectedWorldId,
                                levelInWorld = node.indexInWorld + 1,
                                completed = isCompleted,
                                unlocked = !isLocked
                            )
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(
                                bounded = false,
                                radius = 30.dp,
                                color = if (isLocked) Color(0xFF9E77E8) else worldAccent
                            ),
                            role = Role.Button
                        ) {
                            if (isLocked) {
                                val prevLevel = levels.getOrNull(globalIdx - 1)
                                val hintMessage = if (prevLevel != null) {
                                    val prevWorldLevels = levels.filter { it.worldId == prevLevel.worldId }
                                    val prevNum = prevWorldLevels.indexOfFirst { it.id == prevLevel.id } + 1
                                    strings.lockedLevelDetailHint(prevLevel.worldId, prevNum.coerceAtLeast(1))
                                } else {
                                    strings.lockedLevelHint
                                }
                                triggerLockedFeedback(level.id, hintMessage)
                            } else if (globalIdx >= 0) {
                                if (isSelected) {
                                    onLaunchLevel(globalIdx)
                                } else {
                                    previewGlobalIndex = globalIdx
                                    if (node.projected.t < 0.22f || node.projected.t > 0.78f) {
                                        val recenter = IsometricTrackGenerator.focusCameraPosForNode(
                                            track = track,
                                            indexInWorld = node.indexInWorld
                                        )
                                        coroutineScope.launch {
                                            cameraAnim.animateTo(recenter, animationSpec = tween(durationMillis = 320))
                                        }
                                    }
                                }
                            }
                        }
                        .testTag("level_item_${level.id}")
                ) {
                    val scaledFontSp = ((if (isSelected) 16.5f else 14.8f) *
                        (0.86f + node.projected.perspectiveScale * 0.18f)).coerceIn(12.5f, 17.5f)
                    Text(
                        text = "${node.indexInWorld + 1}",
                        style = TextStyle(
                            fontFamily = OrbitronFamily,
                            fontWeight = if (isBrightCap) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = scaledFontSp.sp,
                            color = numberColor,
                            shadow = if (!isBrightCap) {
                                Shadow(color = Color.Black.copy(alpha = 0.85f), blurRadius = 6f)
                            } else {
                                Shadow(color = Color.White.copy(alpha = 0.45f), blurRadius = 2f)
                            }
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        // 4. LAYER 4: FLOATING SAFE-AREA NEON NOIR HUD CHROME
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // TOP BAR: World Title Plate | W1 / W2 Pill Switcher | Home & Close
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    WorldTitlePlate(
                        worldId = selectedWorldId,
                        worldName = strings.worldHeaderTitle(selectedWorldId),
                        accent = worldAccent
                    )
                }

                WorldPillSwitcher(
                    selectedWorldId = selectedWorldId,
                    isWorld2Unlocked = isWorld2Unlocked,
                    onSelectWorld = { selectedWorldId = it }
                )

                Box(
                    contentAlignment = Alignment.CenterEnd,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showHomeShortcut) {
                            CircularNoirGlassButton(
                                onClick = onOpenHome,
                                testTag = "level_select_home_button"
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = strings.goHomeCd,
                                    tint = Color(0xFFD6F3FF),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        CircularNoirGlassButton(
                            onClick = onClose,
                            testTag = "level_select_close_button",
                            accentBorder = Color(0xFF4BEBFF),
                            modifier = Modifier.drawBehind {
                                val r = size.minDimension * 0.48f
                                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                                drawCircle(
                                    color = Color(0xFF4BEBFF).copy(alpha = 0.28f),
                                    radius = r + 3.dp.toPx(),
                                    center = c,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.2f)
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = strings.closeMenuCd,
                                tint = Color(0xFFF0FCFF),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            // TRANSIENT LOCKED-LEVEL HINT PILL
            AnimatedVisibility(
                visible = lockedToastText != null,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(220)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 52.dp)
            ) {
                lockedToastText?.let { msg ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF140F28).copy(alpha = 0.88f))
                            .border(1.dp, Color(0xFFA76BFF).copy(alpha = 0.58f), CircleShape)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("locked_level_toast")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFFC8A6FF),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = msg,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = Color(0xFFF0E8FF),
                            maxLines = 1
                        )
                    }
                }
            }

            // BOTTOM BAR: Progress Capsule | Live 1..20 Diagonal Scroll Indicator | Play Level CTA
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    WorldProgressCapsule(
                        completed = completedInWorld,
                        total = worldLevels.size,
                        unitLabel = strings.levelsUnitLabel,
                        accent = worldSecondary
                    )
                }

                DiagonalScrollTrackPill(
                    rangeStart = rangeStart,
                    rangeEnd = rangeEnd,
                    total = worldLevels.size,
                    scrollFraction = scrollFraction,
                    accent = worldAccent,
                    onRecenterFrontier = {
                        val targetIdx = if (selectedIndexInWorld >= 0) selectedIndexInWorld else 0
                        val targetCam = IsometricTrackGenerator.focusCameraPosForNode(track, targetIdx)
                        coroutineScope.launch {
                            cameraAnim.animateTo(targetCam, animationSpec = tween(durationMillis = 360))
                        }
                    }
                )

                Box(
                    contentAlignment = Alignment.CenterEnd,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                ) {
                    val canLaunchPreview = selectedIndexInWorld >= 0 &&
                        LevelProgression.isLevelUnlocked(previewGlobalIndex, levels, completedLevelIds)

                    if (canLaunchPreview) {
                        ChamferedNeonButton(
                            text = strings.playLevelCta(selectedIndexInWorld + 1),
                            accentColor = Color(0xFFF5B731),
                            icon = null,
                            trailingIcon = Icons.Default.PlayArrow,
                            doubleBorderGlow = true,
                            onClick = { onLaunchLevel(previewGlobalIndex) },
                            modifier = Modifier
                                .widthIn(min = 152.dp)
                                .height(48.dp)
                                .testTag("level_select_play_now_button")
                        )
                    } else {
                        LockedWorldCtaBadge(
                            text = strings.world2LockedCta,
                            onClick = {
                                triggerLockedFeedback(
                                    levelId = -1,
                                    message = strings.lockedLevelDetailHint(1, 20)
                                )
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("level_select_play_now_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagonalScrollTrackPill(
    rangeStart: Int,
    rangeEnd: Int,
    total: Int,
    scrollFraction: Float,
    accent: Color,
    onRecenterFrontier: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF070E1C).copy(alpha = 0.72f))
            .border(1.dp, Color(0xFF6B92C4).copy(alpha = 0.24f), RoundedCornerShape(10.dp))
            .clickable(onClick = onRecenterFrontier)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .testTag("diagonal_scroll_indicator")
    ) {
        Text(
            text = "$rangeStart–$rangeEnd / $total",
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFFD9F0FF),
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .width(78.dp)
                .height(3.5.dp)
                .clip(CircleShape)
                .background(Color(0xFF1A2940))
                .drawBehind {
                    val thumbW = size.width * 0.34f
                    val travel = (size.width - thumbW).coerceAtLeast(0f)
                    val x = travel * scrollFraction
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(x, 0f),
                        size = Size(thumbW, size.height)
                    )
                }
        )
    }
}

@Composable
private fun WorldTitlePlate(
    worldId: Int,
    worldName: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(topStart = 4.dp, topEnd = 10.dp, bottomEnd = 4.dp, bottomStart = 10.dp)
    val prefixColor = if (worldId == 2) Color(0xFF47E6FF) else World1Cyan
    val titleColor = Color(0xFFFFD875)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF081428).copy(alpha = 0.84f),
                        Color(0xFF071020).copy(alpha = 0.72f)
                    )
                )
            )
            .drawBehind {
                val bracket = 14f
                val stroke = 2.4f
                drawLine(prefixColor.copy(alpha = 0.92f), Offset(0f, 0f), Offset(bracket, 0f), stroke)
                drawLine(prefixColor.copy(alpha = 0.92f), Offset(0f, 0f), Offset(0f, bracket), stroke)
                drawLine(accent.copy(alpha = 0.82f), Offset(size.width - bracket, size.height), Offset(size.width, size.height), stroke)
                drawLine(accent.copy(alpha = 0.82f), Offset(size.width, size.height - bracket), Offset(size.width, size.height), stroke)
                // Delicate top & bottom cyber hairline accents
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(prefixColor.copy(alpha = 0.55f), Color.Transparent)
                    ),
                    topLeft = Offset(bracket, 0f),
                    size = Size(size.width * 0.45f, 1.5f)
                )
            }
            .border(1.dp, prefixColor.copy(alpha = 0.36f), shape)
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Text(
            text = "WORLD $worldId:",
            style = TextStyle(
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                letterSpacing = 1.0.sp,
                color = prefixColor,
                shadow = Shadow(color = prefixColor.copy(alpha = 0.50f), blurRadius = 8f)
            ),
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = worldName,
            style = TextStyle(
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                letterSpacing = 0.8.sp,
                color = titleColor,
                shadow = Shadow(color = titleColor.copy(alpha = 0.35f), blurRadius = 6f)
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WorldPillSwitcher(
    selectedWorldId: Int,
    isWorld2Unlocked: Boolean,
    onSelectWorld: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF0A1324).copy(alpha = 0.86f))
            .border(1.dp, Color(0xFF7EA7DC).copy(alpha = 0.38f), CircleShape)
            .padding(4.dp)
    ) {
        WorldSegmentChip(
            label = "W1",
            accent = World2Gold,
            selected = selectedWorldId == 1,
            showLock = false,
            onClick = { onSelectWorld(1) },
            modifier = Modifier.testTag("world_tab_1")
        )
        WorldSegmentChip(
            label = "W2",
            accent = World2Gold,
            selected = selectedWorldId == 2,
            showLock = !isWorld2Unlocked,
            onClick = { onSelectWorld(2) },
            modifier = Modifier.testTag("world_tab_2")
        )
    }
}

@Composable
private fun WorldSegmentChip(
    label: String,
    accent: Color,
    selected: Boolean,
    showLock: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .width(60.dp)
            .height(34.dp)
            .drawBehind {
                if (selected) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = size.maxDimension * 0.72f
                        )
                    )
                }
            }
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = if (selected) {
                        listOf(accent.copy(alpha = 0.40f), accent.copy(alpha = 0.18f))
                    } else {
                        listOf(Color.Transparent, Color.Transparent)
                    }
                )
            )
            .border(
                width = if (selected) 1.3.dp else 0.dp,
                color = if (selected) accent.copy(alpha = 0.94f) else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.9.sp,
                color = if (selected) Color(0xFFFFF8E8) else Color(0xFF8BA4C7),
                maxLines = 1
            )
            if (showLock) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (selected) accent else Color(0xFF7D93B5),
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

@Composable
private fun WorldProgressCapsule(
    completed: Int,
    total: Int,
    unitLabel: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)
    val progress = if (total > 0) (completed.toFloat() / total).coerceIn(0f, 1f) else 0f

    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF091222).copy(alpha = 0.84f))
            .border(1.dp, Color(0xFF749ED4).copy(alpha = 0.34f), shape)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFD166).copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(20.dp.toPx(), size.height * 0.5f),
                        radius = 22.dp.toPx()
                    )
                )
                if (progress > 0f) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFFD166), accent)
                        ),
                        topLeft = Offset(0f, size.height - 3.dp.toPx()),
                        size = Size(size.width * progress, 3.dp.toPx())
                    )
                }
            }
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        val appContext = LocalContext.current.applicationContext
        val starBitmap by produceState(initialValue = LevelMapAssetCache.peekSharedCrests()?.star, appContext) {
            if (value == null) {
                value = LevelMapAssetCache.getSharedCrests(appContext).star
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val cachedStar = starBitmap
            if (cachedStar != null) {
                Image(
                    bitmap = cachedStar,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFD166),
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = "$completed / $total $unitLabel",
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.7.sp,
                color = Color(0xFFEAF5FF),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LockedWorldCtaBadge(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(SharedChamferHexShape)
            .background(Color(0xFF151229).copy(alpha = 0.86f))
            .border(1.2.dp, Color(0xFF8C68D9).copy(alpha = 0.52f), SharedChamferHexShape)
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = Color(0xFFC4A1FF),
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFFD9C9FF),
            maxLines = 1
        )
    }
}
