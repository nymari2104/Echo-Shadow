package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
import com.example.core.DefeatReason
import com.example.core.GameStateSnapshot
import com.example.core.GameStatus
import com.example.core.GridCoord
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

internal data class ParadoxCollisionVisual(
    val isActive: Boolean,
    val progress: Float,
    val playerStart: GridCoord,
    val shadowStart: GridCoord,
    val impactGridX: Float,
    val impactGridY: Float,
    val shakeX: Float,
    val shakeY: Float
)

/**
 * Drives the 3-phase Time Paradox Collision animation whenever Player and Echo Shadow collide
 * (both Direct Collision on the same tile and Swap / Path-Crossing Collision mid-air).
 *
 * Phase 1 (0.00 -> 0.16): Player & Shadow slam head-on into the exact impact point.
 * Phase 2 (0.16 -> 0.36): Hit-stop temporal glitch, chromatic RGB split, screen shake & crimson arcs.
 * Phase 3 (0.36 -> 1.00): Blinding paradox flash, dual shockwaves & 28 shattering cyan/violet/crimson shards.
 */
@Composable
internal fun rememberParadoxCollisionVisual(
    snapshot: GameStateSnapshot
): ParadoxCollisionVisual {
    val isCollision = snapshot.status == GameStatus.DEFEAT &&
        (snapshot.defeatReason == DefeatReason.DIRECT_COLLISION ||
            snapshot.defeatReason == DefeatReason.SWAP_COLLISION)

    val progress = remember(snapshot.level.id) { Animatable(0f) }

    LaunchedEffect(isCollision, snapshot.level.id, snapshot.stepCount) {
        if (isCollision) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 860, easing = LinearEasing)
            )
        } else {
            progress.snapTo(0f)
        }
    }

    if (!isCollision) {
        return ParadoxCollisionVisual(
            isActive = false,
            progress = 0f,
            playerStart = snapshot.playerPos,
            shadowStart = snapshot.shadowPos ?: snapshot.playerPos,
            impactGridX = snapshot.playerPos.x.toFloat(),
            impactGridY = snapshot.playerPos.y.toFloat(),
            shakeX = 0f,
            shakeY = 0f
        )
    }

    val u = progress.value.coerceIn(0f, 1f)
    val pStart = snapshot.prevPlayerPos ?: snapshot.playerPos
    val sFinal = snapshot.shadowPos ?: snapshot.playerPos
    val sStart = snapshot.prevShadowPos ?: sFinal

    val impactX: Float
    val impactY: Float
    if (snapshot.defeatReason == DefeatReason.SWAP_COLLISION) {
        // Collide right at the midpoint between the two swapped tiles
        impactX = (snapshot.playerPos.x + sFinal.x) * 0.5f
        impactY = (snapshot.playerPos.y + sFinal.y) * 0.5f
    } else {
        impactX = snapshot.playerPos.x.toFloat()
        impactY = snapshot.playerPos.y.toFloat()
    }

    // Crisp damped high-frequency screen shake during hit-stop + explosion peak (0.16 -> 0.62)
    val (shakeX, shakeY) = if (u in 0.16f..0.62f) {
        val shakeT = ((u - 0.16f) / 0.46f).coerceIn(0f, 1f)
        val decay = (1f - shakeT).pow(1.6f)
        val boost = if (u in 0.34f..0.46f) 1.55f else 1.0f
        val amp = 11f * decay * boost
        val sx = sin(u * 145.0).toFloat() * amp
        val sy = cos(u * 118.0).toFloat() * amp * 0.72f
        sx to sy
    } else {
        0f to 0f
    }

    return ParadoxCollisionVisual(
        isActive = true,
        progress = u,
        playerStart = pStart,
        shadowStart = sStart,
        impactGridX = impactX,
        impactGridY = impactY,
        shakeX = shakeX,
        shakeY = shakeY
    )
}

private val ParadoxFlashCrimson = Color(0xFFFF2E54)
private val ParadoxCyan = Color(0xFF00F0FF)
private val ParadoxViolet = Color(0xFFA78BFA)
private val ParadoxObsidian = Color(0xFF1F2540)

internal fun DrawScope.drawTimeParadoxCollision(
    visual: ParadoxCollisionVisual,
    cellTopLeft: (Float, Float) -> Offset,
    cellSize: Float,
    slabOffsetY: Float,
    slabTopPlaneH: Float,
    pulsePhase: Float
) {
    val u = visual.progress.coerceIn(0f, 1f)
    val rushEnd = 0.16f
    val overloadEnd = 0.36f

    val impactTl = cellTopLeft(visual.impactGridX, visual.impactGridY)
    val cubeSize = (cellSize * 0.59f).coerceAtLeast(8f)
    val impactCenter = Offset(
        x = impactTl.x + cellSize * 0.5f,
        y = impactTl.y + slabOffsetY + slabTopPlaneH * 0.55f - cubeSize * 0.5f
    )

    if (u < rushEnd) {
        // Phase 1: Both cubes rush head-on into the exact collision point
        val t = (u / rushEnd).coerceIn(0f, 1f)
        val easeIn = t * t
        val px = visual.playerStart.x + (visual.impactGridX - visual.playerStart.x) * easeIn
        val py = visual.playerStart.y + (visual.impactGridY - visual.playerStart.y) * easeIn
        val sx = visual.shadowStart.x + (visual.impactGridX - visual.shadowStart.x) * easeIn
        val sy = visual.shadowStart.y + (visual.impactGridY - visual.shadowStart.y) * easeIn

        val pTl = cellTopLeft(px, py)
        val sTl = cellTopLeft(sx, sy)
        drawObsidianShadowCube(
            cellLeft = sTl.x,
            cellSize = cellSize,
            slabTopY = sTl.y + slabOffsetY,
            slabTopPlaneH = slabTopPlaneH,
            pulsePhase = pulsePhase
        )
        drawLuminousPlayerCube(
            cellLeft = pTl.x,
            cellSize = cellSize,
            slabTopY = pTl.y + slabOffsetY,
            slabTopPlaneH = slabTopPlaneH,
            pulsePhase = pulsePhase
        )
    } else if (u < overloadEnd) {
        // Phase 2: Hit-stop temporal glitch, chromatic RGB split, compression & crackling crimson arcs
        val ot = ((u - rushEnd) / (overloadEnd - rushEnd)).coerceIn(0f, 1f)
        val jitterX = sin(ot * 58.0).toFloat() * cellSize * (0.09f + 0.08f * ot)
        val jitterY = cos(ot * 47.0).toFloat() * cellSize * 0.045f
        val compress = 1f - 0.24f * ot + 0.08f * sin(ot * 36.0).toFloat()

        // Rising crimson/violet instability halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.55f * ot),
                    ParadoxFlashCrimson.copy(alpha = 0.60f * (0.4f + 0.6f * ot)),
                    ParadoxViolet.copy(alpha = 0.24f * ot),
                    Color.Transparent
                ),
                center = impactCenter,
                radius = cellSize * (0.65f + 0.55f * ot)
            ),
            radius = cellSize * (0.65f + 0.55f * ot),
            center = impactCenter
        )

        // Chromatic glitch split ghosts (left Cyan, right Violet/Crimson)
        val splitOffset = cellSize * (0.14f + 0.10f * sin(ot * 42.0).toFloat())
        drawObsidianShadowCube(
            cellLeft = impactTl.x + splitOffset + jitterX * 0.5f,
            cellSize = cellSize,
            slabTopY = impactTl.y + slabOffsetY + jitterY,
            slabTopPlaneH = slabTopPlaneH,
            pulsePhase = pulsePhase,
            rotationDeg = 8f * sin(ot * 50.0).toFloat(),
            scaleX = compress,
            scaleY = 1f + 0.18f * ot,
            alpha = 0.85f
        )
        drawLuminousPlayerCube(
            cellLeft = impactTl.x - splitOffset - jitterX * 0.5f,
            cellSize = cellSize,
            slabTopY = impactTl.y + slabOffsetY - jitterY,
            slabTopPlaneH = slabTopPlaneH,
            pulsePhase = pulsePhase,
            rotationDeg = -10f * cos(ot * 55.0).toFloat(),
            scaleX = compress,
            scaleY = 1f + 0.18f * ot,
            alpha = 0.90f
        )

        // Jagged crimson/white electric paradox arcs crackling around the collision core
        drawParadoxLightningArcs(
            center = impactCenter,
            radius = cellSize * (0.55f + 0.45f * ot),
            phase = ot,
            alpha = 0.92f
        )

        // Horizontal digital glitch slices
        drawGlitchScanBars(
            center = impactCenter,
            cellSize = cellSize,
            phase = ot,
            alpha = 0.78f
        )
    } else {
        // Phase 3: Explosive Paradox Shatter Annihilation
        val bt = ((u - overloadEnd) / (1f - overloadEnd)).coerceIn(0f, 1f)
        val easeOut = 1f - (1f - bt).pow(2.4f)
        val fade = (1f - bt).coerceIn(0f, 1f)

        // 1. Blinding white -> crimson core flash right at explosion trigger (bt: 0 -> 0.42)
        if (bt < 0.45f) {
            val flashFade = (1f - bt / 0.45f).pow(1.6f)
            val flashR = cellSize * (0.55f + 1.45f * (bt / 0.45f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f * flashFade),
                        ParadoxFlashCrimson.copy(alpha = 0.72f * flashFade),
                        ParadoxViolet.copy(alpha = 0.30f * flashFade),
                        Color.Transparent
                    ),
                    center = impactCenter,
                    radius = flashR
                ),
                radius = flashR,
                center = impactCenter
            )

            // Sharp 4-point temporal rift star-flare
            val flareLen = cellSize * (0.9f + 1.35f * easeOut) * flashFade
            drawLine(
                color = Color.White.copy(alpha = 0.92f * flashFade),
                start = Offset(impactCenter.x - flareLen, impactCenter.y),
                end = Offset(impactCenter.x + flareLen, impactCenter.y),
                strokeWidth = (3.8f * flashFade).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = ParadoxFlashCrimson.copy(alpha = 0.85f * flashFade),
                start = Offset(impactCenter.x, impactCenter.y - flareLen * 0.78f),
                end = Offset(impactCenter.x, impactCenter.y + flareLen * 0.78f),
                strokeWidth = (3.0f * flashFade).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )
        }

        // 2. Dual concentric Paradox Shockwave Rings
        if (bt < 0.88f) {
            val ringT = (bt / 0.88f).coerceIn(0f, 1f)
            val ringEase = 1f - (1f - ringT).pow(2.3f)
            val ringFade = (1f - ringT).pow(1.2f)

            // Primary Crimson solid shockwave
            drawCircle(
                color = ParadoxFlashCrimson.copy(alpha = 0.90f * ringFade),
                radius = cellSize * (0.25f + 1.55f * ringEase),
                center = impactCenter,
                style = Stroke(width = (4.2f * ringFade).coerceAtLeast(0.8f))
            )

            // Secondary Chromatic dashed temporal distortion ring
            drawCircle(
                color = ParadoxCyan.copy(alpha = 0.72f * ringFade),
                radius = cellSize * (0.18f + 1.18f * ringEase),
                center = impactCenter,
                style = Stroke(
                    width = (2.4f * ringFade).coerceAtLeast(0.7f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), ringT * 30f)
                )
            )
        }

        // 3. Lingering glitch scan-bars early in blast
        if (bt < 0.42f) {
            drawGlitchScanBars(
                center = impactCenter,
                cellSize = cellSize * 1.35f,
                phase = bt * 3f + 0.5f,
                alpha = (1f - bt / 0.42f) * 0.65f
            )
        }

        // 4. 28 Shattered Crystal Shards (Cyan/White from Player + Violet/Obsidian/Crimson from Shadow)
        if (bt < 0.98f) {
            val shardFade = (1f - bt).pow(0.75f).coerceIn(0f, 1f)
            for (i in 0 until 28) {
                val hash1 = ((i * 53 + 17) % 29) / 28f
                val hash2 = ((i * 31 + 7) % 23) / 22f
                val angle = (i.toFloat() / 28f) * (2f * PI.toFloat()) + (hash1 - 0.5f) * 0.38f
                val speed = cellSize * (0.72f + hash2 * 1.42f)
                val gravityDrop = cellSize * (0.55f + hash1 * 0.45f) * bt * bt

                val px = impactCenter.x + cos(angle) * speed * easeOut
                val py = impactCenter.y + sin(angle) * speed * easeOut + gravityDrop - cellSize * 0.18f * sin(bt * PI).toFloat()

                val shardSize = (cubeSize * (0.11f + hash1 * 0.13f) * (1f - 0.45f * bt)).coerceAtLeast(1.8f)
                val shardRot = (i * 29f) + (if (i % 2 == 0) 1f else -1f) * (320f + hash2 * 240f) * bt

                val color = when (i % 5) {
                    0 -> ParadoxCyan
                    1 -> ParadoxViolet
                    2 -> ParadoxFlashCrimson
                    3 -> Color.White
                    else -> ParadoxObsidian
                }
                val half = shardSize * 0.5f

                withTransform({
                    rotate(degrees = shardRot, pivot = Offset(px, py))
                }) {
                    drawRoundRect(
                        color = color.copy(alpha = 0.94f * shardFade),
                        topLeft = Offset(px - half, py - half),
                        size = Size(shardSize, shardSize * (0.75f + hash2 * 0.45f)),
                        cornerRadius = CornerRadius(shardSize * 0.18f, shardSize * 0.18f)
                    )
                    if (i % 5 == 4) {
                        // Violet neon rim on obsidian shards so they pop against the dark sky
                        drawRoundRect(
                            color = ParadoxViolet.copy(alpha = 0.85f * shardFade),
                            topLeft = Offset(px - half, py - half),
                            size = Size(shardSize, shardSize * (0.75f + hash2 * 0.45f)),
                            cornerRadius = CornerRadius(shardSize * 0.18f, shardSize * 0.18f),
                            style = Stroke(width = 1.2f)
                        )
                    }
                }
            }
        }

        // 5. Subtle pulsing temporal rift scar left behind while defeat popup is open
        val scarPulse = 0.45f + 0.35f * sin(pulsePhase * 4f * PI).toFloat()
        val scarAlpha = (bt * 1.4f).coerceAtMost(1f) * 0.42f * scarPulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ParadoxFlashCrimson.copy(alpha = scarAlpha), Color.Transparent),
                center = impactCenter,
                radius = cellSize * 0.45f
            ),
            radius = cellSize * 0.45f,
            center = impactCenter
        )
    }
}

private fun DrawScope.drawParadoxLightningArcs(
    center: Offset,
    radius: Float,
    phase: Float,
    alpha: Float
) {
    val arcCount = 5
    for (a in 0 until arcCount) {
        val baseAngle = (a.toFloat() / arcCount) * 2f * PI.toFloat() + phase * 5.5f
        val path = Path().apply {
            moveTo(center.x, center.y)
            val segs = 3
            for (s in 1..segs) {
                val frac = s.toFloat() / segs
                val jitter = sin((phase * 40f + a * 11f + s * 7f).toDouble()).toFloat() * 0.42f
                val ang = baseAngle + jitter * (1f - frac * 0.3f)
                val r = radius * frac
                lineTo(center.x + cos(ang) * r, center.y + sin(ang) * r)
            }
        }
        val arcColor = when (a % 3) {
            0 -> ParadoxFlashCrimson
            1 -> ParadoxCyan
            else -> Color.White
        }
        drawPath(
            path = path,
            color = arcColor.copy(alpha = alpha),
            style = Stroke(width = 2.0f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawGlitchScanBars(
    center: Offset,
    cellSize: Float,
    phase: Float,
    alpha: Float
) {
    for (i in 0 until 4) {
        val yOff = ((i - 1.5f) * cellSize * 0.24f) + sin((phase * 35f + i * 9f).toDouble()).toFloat() * cellSize * 0.08f
        val xShift = cos((phase * 48f + i * 13f).toDouble()).toFloat() * cellSize * 0.32f
        val barW = cellSize * (0.65f + (i % 2) * 0.45f)
        val barH = (cellSize * 0.055f).coerceIn(2f, 4.5f)
        val color = when (i % 3) {
            0 -> ParadoxFlashCrimson
            1 -> ParadoxCyan
            else -> ParadoxViolet
        }
        drawRect(
            color = color.copy(alpha = alpha),
            topLeft = Offset(center.x - barW * 0.5f + xShift, center.y + yOff),
            size = Size(barW, barH)
        )
    }
}
