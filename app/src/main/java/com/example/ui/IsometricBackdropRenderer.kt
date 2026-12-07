package com.example.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Painted 2.5D Isometric Architectural Backdrop Renderer for Level Select:
 * Renders the custom-painted World 1 (victorian clocktower + scaffolding + cyan mist) and
 * World 2 (cosmic astrolabe + twin obsidian quantum portal islands) backdrops with aspect-preserving
 * overscan cover-scaling, gentle parallax drift synced to diagonal track scrolling, subtle HUD
 * edge vignettes, and live animated portal pulse in World 2.
 */
internal fun DrawScope.drawIsometricWorldBackdrop(
    worldId: Int,
    backdropBitmap: ImageBitmap,
    scrollFraction: Float,
    flowPhase: Float
) {
    val w = size.width
    val h = size.height
    if (w <= 4f || h <= 4f) return

    // Deep midnight base fill before drawing overscanned painted artwork
    drawRect(
        color = if (worldId == 2) Color(0xFF060414) else Color(0xFF050B18),
        size = size
    )

    // Cover-scale with 1.10x overscan so parallax never exposes uncovered edges
    val overscan = 1.10f
    val imgW = backdropBitmap.width.toFloat().coerceAtLeast(1f)
    val imgH = backdropBitmap.height.toFloat().coerceAtLeast(1f)
    val scale = max(w / imgW, h / imgH) * overscan
    val dstW = imgW * scale
    val dstH = imgH * scale

    // Smooth parallax drift opposing diagonal upward scrolling
    val maxSlackX = (dstW - w).coerceAtLeast(0f) * 0.48f
    val maxSlackY = (dstH - h).coerceAtLeast(0f) * 0.48f
    val parallaxX = (0.5f - scrollFraction) * minOf(maxSlackX, w * 0.042f)
    val parallaxY = (scrollFraction - 0.5f) * minOf(maxSlackY, h * 0.036f)

    val dstLeft = (w - dstW) * 0.5f + parallaxX
    val dstTop = (h - dstH) * 0.5f + parallaxY

    drawImage(
        image = backdropBitmap,
        dstOffset = IntOffset(dstLeft.roundToInt(), dstTop.roundToInt()),
        dstSize = IntSize(dstW.roundToInt(), dstH.roundToInt()),
        filterQuality = FilterQuality.High
    )

    // Live animated quantum portal resonance over World 2's upper-left portal ring
    if (worldId == 2) {
        val pulse = 0.5f + 0.5f * sin((flowPhase * 2f * PI).toDouble()).toFloat()
        val portalCenter = Offset(
            x = dstLeft + dstW * 0.212f,
            y = dstTop + dstH * 0.305f
        )
        val portalR = dstW * (0.095f + pulse * 0.022f)
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to Color(0xFFD984FF).copy(alpha = 0.18f + pulse * 0.12f),
                    0.45f to Color(0xFF9F4DFF).copy(alpha = 0.08f + pulse * 0.05f),
                    1.00f to Color.Transparent
                ),
                center = portalCenter,
                radius = portalR
            ),
            center = portalCenter,
            radius = portalR
        )

        val sinkCenter = Offset(
            x = dstLeft + dstW * 0.335f,
            y = dstTop + dstH * 0.365f
        )
        val sinkR = dstW * (0.065f + (1f - pulse) * 0.015f)
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to Color(0xFFE6A8FF).copy(alpha = 0.16f + (1f - pulse) * 0.10f),
                    0.50f to Color(0xFF7D3CE8).copy(alpha = 0.06f),
                    1.00f to Color.Transparent
                ),
                center = sinkCenter,
                radius = sinkR
            ),
            center = sinkCenter,
            radius = sinkR
        )
    }

    // Subtle atmospheric edge veil for crisp HUD & foreground contrast
    val bottomFogTint = if (worldId == 2) Color(0xFF0B0721) else Color(0xFF071326)
    drawRect(
        brush = Brush.verticalGradient(
            0.00f to Color(0xFF030712).copy(alpha = 0.34f),
            0.16f to Color.Transparent,
            0.76f to Color.Transparent,
            1.00f to bottomFogTint.copy(alpha = 0.42f)
        ),
        size = size
    )
}
