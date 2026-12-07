package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.core.Direction
import com.example.core.GameStateSnapshot
import com.example.core.GameStatus
import com.example.core.LevelData
import com.example.core.LevelRepository
import com.example.core.StepHint
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElevatedSlateCard
import com.example.ui.theme.GoalEmerald
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.ParadoxCrimson
import com.example.ui.theme.PlateAmber
import com.example.ui.theme.PlayerCyan
import com.example.ui.theme.RoadLight
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.SubtleGridLine
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

val PrototypeButtonBg = Color(0xFF132036)
val PrototypeButtonBorder = Color(0xFF5D7BA6)
val StepSquareRed = Color(0xFFFF3B4E)
val World2AccentGold = Color(0xFFFACC15)
val HintStepGold = Color(0xFFFACC15)
val HintStepGoldLight = Color(0xFFFEF08A)
val HintStepGoldDark = Color(0xFF3A2906)

/**
 * Top-Center Row of Glowing Step Squares matching the Architectural Noir concept,
 * highlighting the active step-by-step hint slot in luminous Gold/Yellow when requested,
 * plus the compact World & Level indicator (`W1/W2 n/20`).
 */
@Composable
fun EchoStepSquaresTopCenter(
    snapshot: GameStateSnapshot,
    worldId: Int,
    indexInWorld: Int,
    worldTotalLevels: Int,
    canPrevLevel: Boolean = true,
    canNextLevel: Boolean = true,
    stepHint: StepHint? = null,
    onPrevLevel: () -> Unit,
    onNextLevel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val maxK = snapshot.level.shadowMaxSteps
    val worldAccent = if (worldId == 2) World2AccentGold else PlayerCyan
    val squareSize = if (maxK >= 9) 22.dp else 26.dp
    val squareSpacing = if (maxK >= 9) 5.dp else 6.dp
    val squareShape = RoundedCornerShape(3.dp)

    val pulseTransition = rememberInfiniteTransition(label = "stepHintPulse")
    val hintPulse by pulseTransition.animateFloat(
        initialValue = 0.48f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hintGlowAlpha"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(squareSpacing),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.testTag("step_counter_text")
        ) {
            for (i in 1..maxK) {
                val slotIndex = i - 1
                val recordedDir = snapshot.recordedDirections.getOrNull(slotIndex)
                val isHintedSlot = stepHint != null && stepHint.stepIndex == slotIndex
                val isCurrentlyCopying = snapshot.stepCount > maxK &&
                    snapshot.stepCount <= maxK * 2 &&
                    (snapshot.stepCount - maxK) == i
                val isCopiedDone = snapshot.stepCount > maxK && (snapshot.stepCount - maxK) > i

                val displayedSymbol = when {
                    isHintedSlot -> stepHint!!.direction.symbol
                    recordedDir != null -> recordedDir.symbol
                    else -> null
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(squareSize)
                        .drawBehind {
                            val glowColor = if (isHintedSlot) HintStepGold else StepSquareRed
                            val glowAlpha = when {
                                isHintedSlot -> hintPulse * 0.78f
                                isCurrentlyCopying -> 0.55f
                                recordedDir != null -> 0.36f
                                else -> 0.22f
                            }
                            drawRoundRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(glowColor.copy(alpha = glowAlpha), Color.Transparent),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.maxDimension * (if (isHintedSlot) 1.15f else 0.95f)
                                ),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                        .clip(squareShape)
                        .background(
                            when {
                                isHintedSlot -> HintStepGold.copy(alpha = 0.34f + hintPulse * 0.22f)
                                isCurrentlyCopying -> StepSquareRed.copy(alpha = 0.88f)
                                recordedDir != null -> StepSquareRed.copy(alpha = if (isCopiedDone) 0.42f else 0.72f)
                                else -> Color(0xFF1F0E18).copy(alpha = 0.55f)
                            }
                        )
                        .border(
                            width = if (isHintedSlot || isCurrentlyCopying) 1.8.dp else 1.2.dp,
                            color = when {
                                isHintedSlot -> HintStepGoldLight
                                isCurrentlyCopying -> Color.White
                                recordedDir != null -> StepSquareRed.copy(alpha = 0.95f)
                                else -> StepSquareRed.copy(alpha = 0.75f)
                            },
                            shape = squareShape
                        )
                        .then(
                            if (isHintedSlot) Modifier.testTag("step_hint_slot_$i") else Modifier
                        )
                ) {
                    if (displayedSymbol != null) {
                        Text(
                            text = displayedSymbol,
                            color = if (isHintedSlot) Color(0xFFFFFBEB) else Color.White,
                            fontSize = if (maxK >= 9) 11.sp else 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            style = if (isHintedSlot) {
                                TextStyle(
                                    shadow = Shadow(
                                        color = HintStepGold.copy(alpha = 0.9f),
                                        blurRadius = 8f
                                    )
                                )
                            } else {
                                TextStyle.Default
                            }
                        )
                    }
                }
            }

            // For steps beyond K (Shadow playback phase), show a matching golden next-step square right beside the K slots
            val postKHint = stepHint?.takeIf { it.stepIndex >= maxK }
            AnimatedVisibility(
                visible = postKHint != null,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.82f, animationSpec = tween(180)),
                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.82f, animationSpec = tween(140))
            ) {
                if (postKHint != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "›",
                            color = HintStepGold.copy(alpha = 0.85f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(squareSize)
                                .drawBehind {
                                    drawRoundRect(
                                        brush = Brush.radialGradient(
                                            colors = listOf(HintStepGold.copy(alpha = hintPulse * 0.78f), Color.Transparent),
                                            center = Offset(size.width / 2f, size.height / 2f),
                                            radius = size.maxDimension * 1.15f
                                        ),
                                        cornerRadius = CornerRadius(6f, 6f)
                                    )
                                }
                                .clip(squareShape)
                                .background(HintStepGold.copy(alpha = 0.34f + hintPulse * 0.22f))
                                .border(1.8.dp, HintStepGoldLight, squareShape)
                                .testTag("step_hint_extra_square")
                        ) {
                            Text(
                                text = postKHint.direction.symbol,
                                color = Color(0xFFFFFBEB),
                                fontSize = if (maxK >= 9) 11.sp else 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = HintStepGold.copy(alpha = 0.9f),
                                        blurRadius = 8f
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "◀",
                color = if (canPrevLevel) worldAccent else worldAccent.copy(alpha = 0.28f),
                fontSize = 12.sp,
                modifier = Modifier
                    .clickable(enabled = canPrevLevel, onClick = onPrevLevel)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .testTag("prev_level_button")
            )
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = worldAccent.copy(alpha = 0.22f)
            ) {
                Text(
                    text = "W$worldId",
                    color = worldAccent,
                    fontFamily = OrbitronFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
            Text(
                text = "${indexInWorld + 1}/$worldTotalLevels",
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                letterSpacing = 0.6.sp,
                color = Color(0xFFEAF5FF),
                maxLines = 1
            )
            Text(
                text = "▶",
                color = if (canNextLevel) worldAccent else worldAccent.copy(alpha = 0.28f),
                fontSize = 12.sp,
                modifier = Modifier
                    .clickable(enabled = canNextLevel, onClick = onNextLevel)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .testTag("next_level_button")
            )
        }
    }
}

/**
 * Top-Right Square Action Buttons matching Screenshot 1 (`↻` Restart, `☰` Menu, plus Hint & Undo).
 */
@Composable
fun EchoTopRightButtons(
    canUndo: Boolean,
    hintCount: Int,
    isHintActive: Boolean,
    highlightUndo: Boolean = false,
    onRestart: () -> Unit,
    onUndo: () -> Unit,
    onToggleHint: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalEchoStrings.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Consumable Step-by-Step Hint button with remaining count / '+' ad badge
        val showPlusAdBadge = hintCount <= 0 && !isHintActive
        Box(modifier = Modifier.size(48.dp)) {
            SquareHudButton(
                onClick = onToggleHint,
                testTag = "hint_button",
                contentDescription = strings.hintCd,
                active = isHintActive
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = strings.hintCd,
                    tint = when {
                        isHintActive -> HintStepGold
                        hintCount > 0 -> Color(0xFFFFF2B2)
                        else -> Color.White.copy(alpha = 0.72f)
                    },
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 2.dp, bottom = 2.dp)
                    .height(16.dp)
                    .widthIn(min = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (showPlusAdBadge) HintStepGold else Color(0xFF0A1426).copy(alpha = 0.94f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (showPlusAdBadge) HintStepGoldLight else HintStepGold.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 4.dp)
                    .testTag("hint_count_badge")
            ) {
                Text(
                    text = if (showPlusAdBadge) "+" else hintCount.toString(),
                    fontFamily = SpaceGroteskFamily,
                    fontSize = 10.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (showPlusAdBadge) Color(0xFF0A1426) else HintStepGoldLight
                )
            }
        }

        // Undo button (highlights in Gold when current moveHistory diverged from solution during hint)
        if (canUndo) {
            SquareHudButton(
                onClick = onUndo,
                testTag = "undo_button",
                contentDescription = strings.undoCd,
                active = highlightUndo
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = strings.undoCd,
                    tint = if (highlightUndo) HintStepGold else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Restart button (↻)
        SquareHudButton(
            onClick = onRestart,
            testTag = "restart_button",
            contentDescription = strings.restartCd
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = strings.restartCd,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        // Menu / Level Select button (☰)
        SquareHudButton(
            onClick = onOpenMenu,
            testTag = "levels_button",
            contentDescription = strings.menuCd
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = strings.menuCd,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun SquareHudButton(
    onClick: () -> Unit,
    testTag: String,
    contentDescription: String,
    active: Boolean = false,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = if (active) {
                        listOf(Color(0xFF283D60).copy(alpha = 0.88f), Color(0xFF142138).copy(alpha = 0.90f))
                    } else {
                        listOf(Color(0xFF1E304C).copy(alpha = 0.66f), Color(0xFF0E182B).copy(alpha = 0.72f))
                    }
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (active) PlateAmber else Color(0xFF9AC5F4)).copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.maxDimension * 0.65f
                    )
                )
            }
            .border(
                width = 1.dp,
                color = if (active) PlateAmber.copy(alpha = 0.75f) else Color(0xFF8FB4DE).copy(alpha = 0.30f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        content()
    }
}

/**
 * Bottom-Left Cross-Shaped (`+`) 4-Direction Virtual D-Pad matching Screenshot 1 (`image_95d34c03.png`).
 */
@Composable
fun EchoCrossDpad(
    enabled: Boolean,
    hintDirection: Direction? = null,
    onMove: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalEchoStrings.current
    val btnSize = 48.dp
    val gap = 4.dp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        CrossDpadCell(
            symbol = "▲",
            contentDescription = strings.dpadUpCd,
            enabled = enabled,
            isHinted = enabled && hintDirection == Direction.UP,
            testTag = "dpad_up",
            size = btnSize,
            onClick = { onMove(Direction.UP) }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CrossDpadCell(
                symbol = "◀",
                contentDescription = strings.dpadLeftCd,
                enabled = enabled,
                isHinted = enabled && hintDirection == Direction.LEFT,
                testTag = "dpad_left",
                size = btnSize,
                onClick = { onMove(Direction.LEFT) }
            )

            Spacer(modifier = Modifier.size(btnSize))

            CrossDpadCell(
                symbol = "▶",
                contentDescription = strings.dpadRightCd,
                enabled = enabled,
                isHinted = enabled && hintDirection == Direction.RIGHT,
                testTag = "dpad_right",
                size = btnSize,
                onClick = { onMove(Direction.RIGHT) }
            )
        }

        CrossDpadCell(
            symbol = "▼",
            contentDescription = strings.dpadDownCd,
            enabled = enabled,
            isHinted = enabled && hintDirection == Direction.DOWN,
            testTag = "dpad_down",
            size = btnSize,
            onClick = { onMove(Direction.DOWN) }
        )
    }
}

@Composable
private fun CrossDpadCell(
    symbol: String,
    contentDescription: String,
    enabled: Boolean,
    isHinted: Boolean = false,
    testTag: String,
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = when {
                        isHinted -> listOf(
                            HintStepGold.copy(alpha = 0.34f),
                            HintStepGoldDark.copy(alpha = 0.84f)
                        )
                        else -> listOf(
                            Color(0xFF1D2E49).copy(alpha = if (enabled) 0.62f else 0.32f),
                            Color(0xFF0C1526).copy(alpha = if (enabled) 0.72f else 0.38f)
                        )
                    }
                )
            )
            .drawBehind {
                if (enabled) {
                    val glowColor = if (isHinted) HintStepGold else Color(0xFFA7D2FF)
                    val glowAlpha = if (isHinted) 0.34f else 0.16f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor.copy(alpha = glowAlpha), Color.Transparent),
                            center = Offset(this.size.width / 2f, this.size.height / 2f),
                            radius = this.size.maxDimension * 0.72f
                        )
                    )
                }
            }
            .border(
                width = if (isHinted) 1.5.dp else 1.dp,
                color = when {
                    isHinted -> HintStepGold.copy(alpha = 0.92f)
                    enabled -> Color(0xFF8FB4DE).copy(alpha = 0.28f)
                    else -> Color(0xFF8FB4DE).copy(alpha = 0.12f)
                },
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Text(
            text = symbol,
            color = when {
                isHinted -> HintStepGoldLight
                enabled -> Color.White.copy(alpha = 0.94f)
                else -> Color.White.copy(alpha = 0.35f)
            },
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Architectural Neon Noir Frosted-Glass Outcome Popup (Victory / Defeat) matching Home's aesthetic:
 * midnight translucent glass panel, luminous top horizon beam, glowing Orbitron header,
 * atmospheric bilingual copy, and unified chamfered + frosted action buttons.
 */
@Composable
fun EchoOutcomeOverlay(
    snapshot: GameStateSnapshot,
    levelNumberInWorld: Int,
    onInstantRestart: () -> Unit,
    onUndoStep: () -> Unit,
    onNextLevel: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (snapshot.status == GameStatus.PLAYING) return

    val strings = LocalEchoStrings.current
    val isVictory = snapshot.status == GameStatus.VICTORY
    val accentColor = if (isVictory) GoalEmerald else Color(0xFFFF4D6A)
    val secondaryGlow = if (isVictory) PlayerCyan else Color(0xFFFF7A8F)
    val cardShape = RoundedCornerShape(14.dp)

    val titleText = if (isVictory) {
        strings.victoryTitle
    } else {
        strings.defeatTitle(snapshot.defeatReason)
    }
    val subtitleText = if (isVictory) {
        strings.victorySubtitle(snapshot.level.worldId, levelNumberInWorld, snapshot.stepCount)
    } else {
        strings.defeatSubtitle(snapshot.defeatReason)
    }

    Box(
        modifier = modifier
            .widthIn(min = 340.dp, max = 440.dp)
            .drawBehind {
                // Softly feathered elliptical ambient halo behind the frosted glass card
                val center = Offset(size.width * 0.5f, size.height * 0.45f)
                val rx = size.width * 0.66f
                val ry = size.height * 0.78f
                val ratioY = (ry / rx.coerceAtLeast(1f)).coerceIn(0.25f, 1.5f)
                scale(scaleX = 1f, scaleY = ratioY, pivot = center) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.00f to accentColor.copy(alpha = 0.18f),
                                0.50f to accentColor.copy(alpha = 0.08f),
                                0.80f to accentColor.copy(alpha = 0.02f),
                                1.00f to Color.Transparent
                            ),
                            center = center,
                            radius = rx
                        ),
                        radius = rx,
                        center = center
                    )
                }
            }
            .clip(cardShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF13223A).copy(alpha = 0.92f),
                        Color(0xFF070E1C).copy(alpha = 0.96f)
                    )
                )
            )
            .drawBehind {
                // Subtle inner top atmospheric light wash
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.65f
                    )
                )
                // Crisp luminous top horizon beam
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.85f),
                            secondaryGlow.copy(alpha = 0.95f),
                            accentColor.copy(alpha = 0.85f),
                            Color.Transparent
                        )
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, 3.2f)
                )
            }
            .border(
                width = 1.1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.70f),
                        Color(0xFF6B92C4).copy(alpha = 0.25f)
                    )
                ),
                shape = cardShape
            )
            .padding(horizontal = 22.dp, vertical = 18.dp)
            .testTag("outcome_banner")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Emblem + Title + Concise Atmospheric Subtitle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(accentColor.copy(alpha = 0.14f))
                        .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
                ) {
                    Icon(
                        imageVector = if (isVictory) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = titleText,
                        style = TextStyle(
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            letterSpacing = 1.4.sp,
                            color = if (isVictory) Color(0xFFD8FFF0) else Color(0xFFFFD8DF),
                            shadow = Shadow(
                                color = accentColor.copy(alpha = 0.65f),
                                blurRadius = 14f
                            )
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitleText,
                        style = TextStyle(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.5.sp,
                            color = Color(0xFFB5CAE3)
                        ),
                        textAlign = TextAlign.Start,
                        maxLines = 2
                    )
                }
            }

            // Action Row: Frosted Glass Secondary + Glowing Chamfered Primary CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isVictory && snapshot.canUndo) {
                    NoirFrostedActionButton(
                        text = strings.undoAction,
                        icon = Icons.AutoMirrored.Filled.Undo,
                        accentColor = PlayerCyan,
                        onClick = onUndoStep,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("outcome_undo_button")
                    )
                }

                if (isVictory) {
                    NoirFrostedActionButton(
                        text = strings.replayAction,
                        icon = Icons.Default.Refresh,
                        accentColor = Color(0xFF8FB4DE),
                        onClick = onInstantRestart,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("outcome_restart_button")
                    )

                    ChamferedNeonButton(
                        text = strings.nextLevelAction,
                        icon = Icons.Default.PlayArrow,
                        accentColor = GoalEmerald,
                        onClick = onNextLevel,
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("outcome_next_level_button")
                    )
                } else {
                    ChamferedNeonButton(
                        text = strings.retryAction,
                        icon = Icons.Default.Refresh,
                        accentColor = if (snapshot.canUndo) Color(0xFFFF5C77) else PlayerCyan,
                        onClick = onInstantRestart,
                        modifier = Modifier
                            .weight(1.15f)
                            .height(48.dp)
                            .testTag("outcome_restart_button")
                    )
                }
            }
        }
    }
}

/**
 * Landscape World & Level Grid Dialog (World 1 & World 2 tabs + 5-column Grid + JSON Editor).
 */
@Composable
fun LevelSelectorDialog(
    levels: List<LevelData>,
    currentLevelIndex: Int,
    completedLevelIds: Set<Int>,
    bestStepsByLevel: Map<Int, Int>,
    onSelectLevel: (Int) -> Unit,
    onOpenJsonEditor: () -> Unit,
    onDismiss: () -> Unit
) {
    val activeLevel = levels.getOrNull(currentLevelIndex)
    var selectedWorldId by remember(activeLevel?.worldId) {
        mutableIntStateOf(activeLevel?.worldId ?: 1)
    }

    val worlds = LevelRepository.worlds
    val selectedWorldInfo = worlds.firstOrNull { it.id == selectedWorldId } ?: worlds.first()
    val filteredLevels = remember(levels, selectedWorldId) {
        levels.filter { it.worldId == selectedWorldId }
    }
    val worldAccent = if (selectedWorldId == 2) World2AccentGold else PlayerCyan

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .border(1.5.dp, worldAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CHỌN THẾ GIỚI & MÀN CHƠI (${levels.size} MÀN)",
                            style = MaterialTheme.typography.titleMedium,
                            color = worldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        if (activeLevel != null) {
                            Text(
                                text = "Đang chơi: W${activeLevel.worldId} • ${activeLevel.name} — ${activeLevel.subtitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (BuildConfig.DEBUG) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onOpenJsonEditor()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PlateAmber),
                                modifier = Modifier.testTag("json_schema_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Code,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("JSON")
                            }
                        }

                        OutlinedButton(onClick = onDismiss) {
                            Text(stringResource(R.string.btn_close))
                        }
                    }
                }

                // World Switcher Tabs (World 1 vs World 2)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    worlds.forEach { world ->
                        val isWorldSelected = world.id == selectedWorldId
                        val tabAccent = if (world.id == 2) World2AccentGold else PlayerCyan
                        val worldLevelList = levels.filter { it.worldId == world.id }
                        val worldDoneCount = worldLevelList.count { it.id in completedLevelIds }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isWorldSelected) tabAccent.copy(alpha = 0.16f) else ElevatedSlateCard,
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = if (isWorldSelected) 1.5.dp else 1.dp,
                                    color = if (isWorldSelected) tabAccent else SubtleGridLine.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedWorldId = world.id }
                                .testTag("world_tab_${world.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = world.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isWorldSelected) tabAccent else TextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = world.subtitle,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = tabAccent.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "$worldDoneCount/${worldLevelList.size}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tabAccent,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // World Mechanic Callout Strip
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = worldAccent.copy(alpha = 0.09f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, worldAccent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = selectedWorldInfo.mechanicNote,
                        fontSize = 11.sp,
                        color = TextPrimary.copy(alpha = 0.9f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 5-Column Grid of Level Cards for Selected World
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .testTag("level_selector_grid"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(filteredLevels) { indexInWorld, level ->
                        val globalIndex = levels.indexOfFirst { it.id == level.id }
                        val isSelected = globalIndex == currentLevelIndex
                        val isCompleted = level.id in completedLevelIds
                        val bestSteps = bestStepsByLevel[level.id]
                        val maxY = rememberLevelMaxY(level)
                        val floorCount = (maxY / 2) + 1
                        val portalCount = level.teleports.size

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isSelected -> worldAccent.copy(alpha = 0.18f)
                                isCompleted -> GoalEmerald.copy(alpha = 0.10f)
                                else -> ElevatedSlateCard
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = when {
                                        isSelected -> worldAccent
                                        isCompleted -> GoalEmerald.copy(alpha = 0.65f)
                                        else -> SubtleGridLine.copy(alpha = 0.6f)
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (globalIndex >= 0) onSelectLevel(globalIndex)
                                }
                                .testTag("level_item_${level.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${level.worldId}-${indexInWorld + 1}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) worldAccent else TextPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (portalCount > 0) {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = World2AccentGold.copy(alpha = 0.22f)
                                            ) {
                                                Text(
                                                    text = "◈$portalCount",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = World2AccentGold,
                                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (floorCount >= 4) PlateAmber.copy(alpha = 0.22f) else PlayerCyan.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = "${floorCount}T",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (floorCount >= 4) PlateAmber else PlayerCyan,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = StepSquareRed.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = "K=${level.shadowMaxSteps}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = StepSquareRed,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = level.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (bestSteps != null) "Kỷ lục: ${bestSteps}b" else "${level.shadowMaxSteps} bước",
                                        fontSize = 10.sp,
                                        color = if (isCompleted) GoalEmerald else TextSecondary
                                    )
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = GoalEmerald,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun rememberLevelMaxY(level: LevelData): Int {
    val maxRoadY = level.roads.maxOfOrNull { it.y } ?: 0
    val maxInactiveY = (level.inactiveRoads + level.secondaryInactiveRoads).maxOfOrNull { it.y } ?: 0
    val maxPlateY = (level.pressurePlates + level.secondaryPressurePlates).maxOfOrNull { it.y } ?: 0
    val maxOneWayY = level.oneWayTiles.maxOfOrNull { it.coord.y } ?: 0
    val maxPortalY = level.teleports.flatMap { listOf(it.portalA.y, it.portalB.y) }.maxOrNull() ?: 0
    return maxOf(maxRoadY, maxInactiveY, maxPlateY, maxOneWayY, maxPortalY, level.start.y, level.goal.y)
}

/**
 * Data-Driven JSON Level Schema Inspector & Live Sandbox Editor.
 */
@Composable
fun JsonLevelEditorDialog(
    jsonDraft: String,
    errorMessage: String?,
    onJsonDraftChange: (String) -> Unit,
    onApplyJson: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .border(1.5.dp, PlateAmber.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "DATA-DRIVEN LEVEL JSON SCHEMA",
                    style = MaterialTheme.typography.titleLarge,
                    color = PlateAmber
                )

                OutlinedTextField(
                    value = jsonDraft,
                    onValueChange = onJsonDraftChange,
                    textStyle = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        color = RoadLight
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PlayerCyan,
                        unfocusedBorderColor = SubtleGridLine,
                        focusedContainerColor = DarkSlateBg,
                        unfocusedContainerColor = DarkSlateBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .testTag("json_editor_input")
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParadoxCrimson
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text(stringResource(R.string.btn_close))
                    }
                    Button(
                        onClick = onApplyJson,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PlateAmber,
                            contentColor = DarkSlateBg
                        ),
                        modifier = Modifier.testTag("apply_json_button")
                    ) {
                        Text(
                            text = stringResource(R.string.btn_load_json),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
