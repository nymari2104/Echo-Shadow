package com.example.ui

import androidx.compose.animation.core.Animatable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.core.GameStateSnapshot
import com.example.core.GameStatus
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

internal data class VictoryGoalVisual(
    val isActive: Boolean,
    val hasIgnited: Boolean,
    val progress: Float
)

/**
 * Orchestrates the Victory / Goal-Reached celebration animation:
 * waits briefly for the Player's final arrival motion (walk, drop, or portal warp) to touch the
 * Emerald Goal Prism, then triggers a multi-stage Crystal Resonance & Ascension beacon sequence.
 */
@Composable
internal fun rememberVictoryGoalVisual(
    snapshot: GameStateSnapshot
): VictoryGoalVisual {
    val isVictory = snapshot.status == GameStatus.VICTORY
    val progress = remember(snapshot.level.id) { Animatable(0f) }
    var hasIgnited by remember(snapshot.level.id) { mutableStateOf(false) }

    LaunchedEffect(isVictory, snapshot.level.id, snapshot.stepCount) {
        if (isVictory) {
            hasIgnited = false
            progress.snapTo(0f)

            val prev = snapshot.prevPlayerPos
            val goal = snapshot.level.goal
            val arrivalDelayMs = when {
                snapshot.playerWarpEntry != null -> 460L
                prev != null && prev.y > goal.y && abs(prev.x - goal.x) <= 1 -> 380L
                else -> 130L
            }
            delay(arrivalDelayMs)

            hasIgnited = true
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 920, easing = LinearEasing)
            )
        } else {
            hasIgnited = false
            progress.snapTo(0f)
        }
    }

    return VictoryGoalVisual(
        isActive = isVictory,
        hasIgnited = isVictory && hasIgnited,
        progress = progress.value.coerceIn(0f, 1f)
    )
}

private val VictoryEmeraldBright = Color(0xFF6EF9B2)
private val VictoryEmeraldCore = Color(0xFF10F58A)
private val VictoryEmeraldDeep = Color(0xFF047857)
private val VictoryCyan = Color(0xFF00F0FF)
private val VictoryMintWhite = Color(0xFFE8FFF6)

/**
 * Draws the Architectural Neon Noir Victory Ascension effect at the Goal pedestal:
 * 1. Vertical neon emerald-cyan sky beacon pillar
 * 2. Dual expanding harmonic shockwaves & pedestal floor reflection
 * 3. Cyan Player Cube seamlessly absorbing into the levitating supercharged Emerald Prism
 * 4. 4-point celestial diamond star-flare & 26 spiraling crystal sparkles rising skyward
 */
internal fun DrawScope.drawVictoryAscensionEffect(
    cellLeft: Float,
    cellSize: Float,
    slabTopY: Float,
    slabTopPlaneH: Float,
    progress: Float,
    pulsePhase: Float
) {
    val u = progress.coerceIn(0f, 1f)
    val easeOut = 1f - (1f - u).pow(2.4f)
    val cx = cellLeft + cellSize * 0.5f
    val baseY = slabTopY + slabTopPlaneH * 0.55f
    val prismW = (cellSize * 0.34f).coerceAtLeast(5.5f)
    val prismH = (cellSize * 0.76f).coerceAtLeast(11f)
    val breathe = 0.90f + 0.10f * sin(pulsePhase * 2f * PI).toFloat()

    // Smooth levitation lift with gentle floating hover once settled
    val levitationLift = cellSize * (0.34f * easeOut) + cellSize * 0.045f * sin(pulsePhase * 2f * PI).toFloat() * easeOut
    val prismBaseY = baseY - levitationLift
    val prismTopY = prismBaseY - prismH
    val prismCenterY = (prismBaseY + prismTopY) * 0.5f

    // 1. Vertical Emerald-Cyan Sky Beacon Pillar rising from the Goal Pedestal
    val beamRise = (u / 0.34f).coerceIn(0f, 1f)
    val beamWidthPeak = cellSize * (0.82f + 0.36f * sin((u * PI).coerceAtMost(PI)).toFloat())
    val beamAlpha = (0.30f + 0.34f * (1f - u * 0.55f)) * beamRise * breathe
    val beamTopY = (baseY - size.height * 0.92f * (1f - (1f - beamRise).pow(2f))).coerceAtLeast(0f)
    val beamHeight = (baseY - beamTopY).coerceAtLeast(1f)

    // Outer wide atmospheric beam
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                VictoryCyan.copy(alpha = beamAlpha * 0.32f),
                VictoryEmeraldCore.copy(alpha = beamAlpha * 0.65f),
                VictoryMintWhite.copy(alpha = beamAlpha * 0.85f)
            ),
            startY = beamTopY,
            endY = baseY
        ),
        topLeft = Offset(cx - beamWidthPeak * 0.5f, beamTopY),
        size = Size(beamWidthPeak, beamHeight)
    )

    // Inner razor-sharp luminous core beam
    val innerBeamW = beamWidthPeak * 0.28f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                VictoryEmeraldBright.copy(alpha = beamAlpha * 0.75f),
                Color.White.copy(alpha = beamAlpha * 0.95f)
            ),
            startY = beamTopY,
            endY = baseY
        ),
        topLeft = Offset(cx - innerBeamW * 0.5f, beamTopY),
        size = Size(innerBeamW, beamHeight)
    )

    // 2. Pedestal Floor Reflection Glow & Elliptical Ground Wave
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                VictoryEmeraldBright.copy(alpha = 0.75f * breathe),
                VictoryCyan.copy(alpha = 0.28f),
                Color.Transparent
            ),
            center = Offset(cx, baseY),
            radius = cellSize * 0.72f
        ),
        topLeft = Offset(cx - cellSize * 0.72f, baseY - slabTopPlaneH * 0.95f),
        size = Size(cellSize * 1.44f, slabTopPlaneH * 1.9f)
    )

    // 3. Dual Expanding Harmonic Shockwaves (0.00 -> 0.86)
    if (u < 0.88f) {
        val wt = (u / 0.88f).coerceIn(0f, 1f)
        val wEase = 1f - (1f - wt).pow(2.2f)
        val wFade = (1f - wt).pow(1.25f)

        // Primary Emerald ring
        drawCircle(
            color = VictoryEmeraldCore.copy(alpha = 0.92f * wFade),
            radius = cellSize * (0.24f + 1.65f * wEase),
            center = Offset(cx, prismCenterY),
            style = Stroke(width = (3.8f * wFade).coerceAtLeast(0.8f))
        )
        // Secondary Cyan dashed resonance ring
        drawCircle(
            color = VictoryCyan.copy(alpha = 0.78f * wFade),
            radius = cellSize * (0.16f + 1.24f * wEase),
            center = Offset(cx, prismCenterY),
            style = Stroke(
                width = (2.4f * wFade).coerceAtLeast(0.7f),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 6f), -wt * 36f)
            )
        )
    }

    // 4. Supercharged Emerald-Cyan Atmospheric Aura around the levitating Prism
    val auraRadius = cellSize * (1.15f + 0.42f * sin(u * PI).toFloat()) * breathe
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                VictoryMintWhite.copy(alpha = 0.56f * breathe),
                VictoryEmeraldCore.copy(alpha = 0.46f * breathe),
                VictoryCyan.copy(alpha = 0.18f),
                Color.Transparent
            ),
            center = Offset(cx, prismCenterY),
            radius = auraRadius
        ),
        radius = auraRadius,
        center = Offset(cx, prismCenterY)
    )

    // 5. Supercharged Faceted Emerald Prism (levitating with crisp scale pulse)
    val scalePulse = 1f + 0.20f * sin((u * 1.35f).coerceAtMost(1f) * PI).toFloat()
    val halfW = (prismW * 0.5f) * scalePulse
    val scaledH = prismH * scalePulse
    val sTopY = prismCenterY - scaledH * 0.5f
    val sBaseY = prismCenterY + scaledH * 0.5f
    val bevelH = (prismW * 0.28f * scalePulse).coerceAtLeast(2.6f)

    val leftFace = Path().apply {
        moveTo(cx - halfW, sTopY + bevelH)
        lineTo(cx, sTopY + bevelH * 1.55f)
        lineTo(cx, sBaseY)
        lineTo(cx - halfW, sBaseY - bevelH * 0.45f)
        close()
    }
    drawPath(
        path = leftFace,
        brush = Brush.verticalGradient(
            colors = listOf(Color.White, VictoryEmeraldBright, VictoryCyan),
            startY = sTopY,
            endY = sBaseY
        )
    )

    val rightFace = Path().apply {
        moveTo(cx, sTopY + bevelH * 1.55f)
        lineTo(cx + halfW, sTopY + bevelH)
        lineTo(cx + halfW, sBaseY - bevelH * 0.45f)
        lineTo(cx, sBaseY)
        close()
    }
    drawPath(
        path = rightFace,
        brush = Brush.verticalGradient(
            colors = listOf(VictoryEmeraldBright, VictoryEmeraldCore, VictoryEmeraldDeep),
            startY = sTopY,
            endY = sBaseY
        )
    )

    val topDiamond = Path().apply {
        moveTo(cx, sTopY)
        lineTo(cx + halfW, sTopY + bevelH)
        lineTo(cx, sTopY + bevelH * 1.55f)
        lineTo(cx - halfW, sTopY + bevelH)
        close()
    }
    drawPath(path = topDiamond, color = VictoryMintWhite)

    // Radiant fused cyan-white core gleaming inside the crystal
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, VictoryCyan.copy(alpha = 0.75f), Color.Transparent),
            center = Offset(cx, prismCenterY),
            radius = prismW * 0.85f * scalePulse
        ),
        radius = prismW * 0.85f * scalePulse,
        center = Offset(cx, prismCenterY)
    )

    // 6. Cyan Player Cube smoothly absorbing into the Emerald Prism (0.00 -> 0.30)
    if (u < 0.30f) {
        val mt = (u / 0.30f).coerceIn(0f, 1f)
        val mergeEase = mt * mt
        val absorbScale = (1f - 0.72f * mergeEase).coerceAtLeast(0.22f)
        val absorbAlpha = (1f - mergeEase).coerceIn(0f, 1f)
        val absorbLift = cellSize * 0.28f * mergeEase
        drawLuminousPlayerCube(
            cellLeft = cellLeft,
            cellSize = cellSize,
            slabTopY = slabTopY - absorbLift,
            slabTopPlaneH = slabTopPlaneH,
            pulsePhase = pulsePhase,
            rotationDeg = mergeEase * 90f,
            scaleX = absorbScale,
            scaleY = absorbScale,
            alpha = absorbAlpha
        )
    }

    // 7. Blinding Initial Resonance Star-Flare (0.00 -> 0.55) + Serene Ongoing Apex Glint
    val flareStrength = if (u < 0.55f) {
        sin((u / 0.55f) * PI).toFloat().coerceIn(0f, 1f)
    } else {
        0.26f * breathe
    }
    val flareLen = cellSize * (0.45f + 1.15f * flareStrength)
    drawLine(
        color = Color.White.copy(alpha = 0.92f * flareStrength.coerceAtLeast(0.35f)),
        start = Offset(cx - flareLen, prismCenterY),
        end = Offset(cx + flareLen, prismCenterY),
        strokeWidth = (3.2f * flareStrength).coerceAtLeast(1.1f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = VictoryEmeraldBright.copy(alpha = 0.85f * flareStrength.coerceAtLeast(0.35f)),
        start = Offset(cx, prismCenterY - flareLen * 0.85f),
        end = Offset(cx, prismCenterY + flareLen * 0.85f),
        strokeWidth = (2.6f * flareStrength).coerceAtLeast(1.0f),
        cap = StrokeCap.Round
    )

    // 8. 26 Celebratory Spiraling Emerald/Cyan/White Crystal Sparkles bursting upward
    if (u < 0.99f) {
        val burstFade = if (u > 0.72f) (1f - (u - 0.72f) / 0.28f).coerceIn(0f, 1f) else 1f
        for (i in 0 until 26) {
            val h1 = ((i * 41 + 11) % 27) / 26f
            val h2 = ((i * 29 + 5) % 23) / 22f
            val delayFrac = h1 * 0.16f
            val pt = ((u - delayFrac) / (1f - delayFrac)).coerceIn(0f, 1f)
            if (pt <= 0.01f) continue

            val pEase = 1f - (1f - pt).pow(2.0f)
            val spiralAngle = (i.toFloat() / 26f) * (2f * PI.toFloat()) + pt * (2.6f + h2 * 1.4f)
            val radius = cellSize * (0.18f + (0.48f + h2 * 0.85f) * sin(pEase * PI * 0.78f).toFloat())
            val riseY = cellSize * (0.75f + h1 * 1.85f) * pEase

            val px = cx + cos(spiralAngle) * radius
            val py = prismCenterY - riseY + sin(spiralAngle) * (cellSize * 0.14f)
            val twinkle = 0.65f + 0.35f * sin((pt * 14f + i * 2.1f).toDouble()).toFloat()
            val alpha = sin(pt * PI).toFloat().coerceIn(0f, 1f) * burstFade * twinkle
            val shardSize = (cellSize * (0.045f + h1 * 0.045f) * (1f - 0.35f * pt)).coerceIn(1.8f, 6.2f)

            val color = when (i % 4) {
                0 -> Color.White
                1 -> VictoryEmeraldBright
                2 -> VictoryCyan
                else -> Color(0xFFA7F3D0)
            }

            withTransform({
                rotate(degrees = 45f + pt * 180f + i * 19f, pivot = Offset(px, py))
            }) {
                drawRoundRect(
                    color = color.copy(alpha = 0.95f * alpha),
                    topLeft = Offset(px - shardSize * 0.5f, py - shardSize * 0.5f),
                    size = Size(shardSize, shardSize),
                    cornerRadius = CornerRadius(shardSize * 0.22f, shardSize * 0.22f)
                )
            }
        }
    }

    // 9. Continuous Serene Rising Victory Motes inside the Beacon (keeps celebrating behind popup)
    for (i in 0 until 10) {
        val mPhase = ((pulsePhase * 1.45f + i * 0.10f) % 1f)
        val sway = sin((mPhase * 4.5f + i * 1.9f).toDouble()).toFloat() * cellSize * 0.36f
        val mx = cx + sway
        val my = baseY - mPhase * (cellSize * 2.1f)
        val mAlpha = sin(mPhase * PI).toFloat().coerceIn(0f, 1f) * 0.82f * easeOut
        val mRadius = (cellSize * 0.030f).coerceIn(1.3f, 2.9f)
        drawCircle(
            color = (if (i % 2 == 0) VictoryEmeraldBright else VictoryCyan).copy(alpha = mAlpha),
            radius = mRadius,
            center = Offset(mx, my)
        )
    }
}
