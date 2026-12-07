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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.sin

private data class BuildingSpec(
    val xFraction: Float,
    val widthFraction: Float,
    val topFraction: Float,
    val alpha: Float,
    val windowCols: Int,
    val windowRows: Int
)

private data class DustMoteSpec(
    val xFraction: Float,
    val yOffset: Float,
    val radius: Float,
    val speedMul: Float,
    val alpha: Float,
    val swayPhase: Float
)

private val DistantBuildings = listOf(
    BuildingSpec(0.18f, 0.085f, 0.06f, 0.28f, 3, 12),
    BuildingSpec(0.275f, 0.065f, 0.22f, 0.22f, 2, 9),
    BuildingSpec(0.35f, 0.095f, 0.02f, 0.32f, 4, 14),
    BuildingSpec(0.46f, 0.07f, 0.28f, 0.19f, 2, 8),
    BuildingSpec(0.555f, 0.09f, 0.08f, 0.26f, 3, 12),
    BuildingSpec(0.735f, 0.085f, 0.04f, 0.30f, 3, 13)
)

private val AmbientDustMotes = List(26) { i ->
    val seed = (i * 37 + 13) % 100
    val seed2 = (i * 53 + 29) % 100
    DustMoteSpec(
        xFraction = 0.14f + (seed / 100f) * 0.72f,
        yOffset = seed2 / 100f,
        radius = 1.1f + (i % 3) * 0.65f,
        speedMul = 0.65f + (i % 4) * 0.22f,
        alpha = 0.14f + (i % 5) * 0.055f,
        swayPhase = (i * 1.17f)
    )
}

/**
 * Full-bleed Architectural Neon Noir nocturnal cityscape backdrop:
 * deep midnight vignette, distant skyline silhouettes with faint lit window slits,
 * an industrial X-braced steel truss tower on the right, and softly drifting light motes.
 */
@Composable
fun NoirAtmosphereBackdrop(
    worldId: Int,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "noirBackdrop")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dustDrift"
    )

    val edgeVoid = if (worldId == 2) Color(0xFF060613) else Color(0xFF040812)
    val midHaze = if (worldId == 2) Color(0xFF141838) else Color(0xFF122136)
    val centerGlow = if (worldId == 2) Color(0xFF1E2450) else Color(0xFF1B314D)
    val silhouetteColor = if (worldId == 2) Color(0xFF0B0E24) else Color(0xFF0A1322)
    val windowLightColor = if (worldId == 2) Color(0xFFB4C6FF) else Color(0xFFA8C9E8)
    val trussColor = if (worldId == 2) Color(0xFF28305E) else Color(0xFF223652)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 4f || h <= 4f) return@Canvas

        // 1. Deep nocturnal base gradient with soft central atmospheric glow
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(centerGlow, midHaze, edgeVoid),
                center = Offset(w * 0.50f, h * 0.44f),
                radius = maxOf(w, h) * 0.68f
            ),
            size = size
        )

        // 2. Subtle vertical light mist veil across the central playfield
        drawRect(
            brush = Brush.horizontalGradient(
                0.0f to edgeVoid.copy(alpha = 0.92f),
                0.18f to Color.Transparent,
                0.82f to Color.Transparent,
                1.0f to edgeVoid.copy(alpha = 0.92f)
            ),
            size = size
        )

        // 3. Distant Architectural Noir skyscraper silhouettes & faint lit window grids
        DistantBuildings.forEach { b ->
            val bx = w * b.xFraction
            val bw = w * b.widthFraction
            val by = h * b.topFraction
            val bh = h - by

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        silhouetteColor.copy(alpha = b.alpha * 1.4f),
                        silhouetteColor.copy(alpha = b.alpha * 0.65f)
                    ),
                    startY = by,
                    endY = h
                ),
                topLeft = Offset(bx, by),
                size = Size(bw, bh)
            )

            // Crisp faint vertical architectural rim highlight
            drawLine(
                color = windowLightColor.copy(alpha = 0.055f),
                start = Offset(bx, by),
                end = Offset(bx, h),
                strokeWidth = 1.2f
            )

            // Subtle lit window slit pattern
            val padX = bw * 0.16f
            val colSpan = (bw - padX * 2f) / b.windowCols.coerceAtLeast(1)
            val winW = (colSpan * 0.48f).coerceAtLeast(2f)
            val rowSpan = (bh * 0.72f) / b.windowRows.coerceAtLeast(1)
            val winH = (rowSpan * 0.46f).coerceAtLeast(3f)

            for (r in 0 until b.windowRows) {
                for (c in 0 until b.windowCols) {
                    val hash = (r * 17 + c * 31 + b.windowCols * 7) % 11
                    if (hash <= 3) {
                        val wx = bx + padX + c * colSpan
                        val wy = by + h * 0.04f + r * rowSpan
                        val winAlpha = if (hash == 0) 0.095f else 0.045f
                        drawRect(
                            color = windowLightColor.copy(alpha = winAlpha),
                            topLeft = Offset(wx, wy),
                            size = Size(winW, winH)
                        )
                    }
                }
            }
        }

        // 4. Signature right-side industrial X-braced steel truss tower (from concept art)
        val trussLeft = w * 0.682f
        val trussW = w * 0.036f
        val trussRight = trussLeft + trussW
        val trussTop = 0f
        val trussBottom = h * 0.92f
        drawLine(
            color = trussColor.copy(alpha = 0.42f),
            start = Offset(trussLeft, trussTop),
            end = Offset(trussLeft, trussBottom),
            strokeWidth = 2.2f
        )
        drawLine(
            color = trussColor.copy(alpha = 0.42f),
            start = Offset(trussRight, trussTop),
            end = Offset(trussRight, trussBottom),
            strokeWidth = 2.2f
        )
        val bayCount = 10
        val bayH = (trussBottom - trussTop) / bayCount
        for (i in 0 until bayCount) {
            val y0 = trussTop + i * bayH
            val y1 = y0 + bayH
            drawLine(
                color = trussColor.copy(alpha = 0.30f),
                start = Offset(trussLeft, y0),
                end = Offset(trussRight, y0),
                strokeWidth = 1.4f
            )
            drawLine(
                color = trussColor.copy(alpha = 0.26f),
                start = Offset(trussLeft, y0),
                end = Offset(trussRight, y1),
                strokeWidth = 1.4f
            )
            drawLine(
                color = trussColor.copy(alpha = 0.26f),
                start = Offset(trussRight, y0),
                end = Offset(trussLeft, y1),
                strokeWidth = 1.4f
            )
        }

        // 5. Soft floating ambient dust / light motes
        AmbientDustMotes.forEach { mote ->
            val progress = (mote.yOffset - driftPhase * mote.speedMul).let { raw ->
                ((raw % 1f) + 1f) % 1f
            }
            val sway = sin((driftPhase * 2f * PI + mote.swayPhase).toDouble()).toFloat() * w * 0.008f
            val cx = w * mote.xFraction + sway
            val cy = h * (0.08f + progress * 0.84f)
            val edgeFade = (sin(progress * PI).toFloat()).coerceIn(0f, 1f)
            val finalAlpha = mote.alpha * edgeFade

            if (finalAlpha > 0.01f) {
                drawCircle(
                    color = windowLightColor.copy(alpha = finalAlpha * 0.35f),
                    radius = mote.radius * 2.4f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = finalAlpha),
                    radius = mote.radius,
                    center = Offset(cx, cy)
                )
            }
        }

        // 6. Subtle bottom atmospheric dark fade so the floating tower pops cleanly
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to edgeVoid.copy(alpha = 0.35f),
                0.22f to Color.Transparent,
                0.76f to Color.Transparent,
                1.0f to edgeVoid.copy(alpha = 0.78f)
            ),
            size = size
        )
    }
}
