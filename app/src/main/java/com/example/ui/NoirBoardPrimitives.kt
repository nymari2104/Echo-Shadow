package com.example.ui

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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class SlabPalette25D(
    val topLight: Color,
    val topShade: Color,
    val frontTop: Color,
    val frontBottom: Color,
    val chamferTop: Color,
    val chamferBottom: Color,
    val edgeHighlight: Color,
    val glowColor: Color? = null
)

internal val NormalSlabPalette = SlabPalette25D(
    topLight = Color(0xFFFFFFFF),
    topShade = Color(0xFFDCE5F2),
    frontTop = Color(0xFFB5C3D6),
    frontBottom = Color(0xFF93A3BA),
    chamferTop = Color(0xFF5A6B85),
    chamferBottom = Color(0xFF39475E),
    edgeHighlight = Color(0xFFFFFFFF)
)

internal val SteelSlabPalette = SlabPalette25D(
    topLight = Color(0xFF94A6BE),
    topShade = Color(0xFF70829C),
    frontTop = Color(0xFF5A6B82),
    frontBottom = Color(0xFF435268),
    chamferTop = Color(0xFF313D50),
    chamferBottom = Color(0xFF202938),
    edgeHighlight = Color(0xFFC8D7EA)
)

internal val StartSlabPalette = SlabPalette25D(
    topLight = Color(0xFF9AF7FF),
    topShade = Color(0xFF38E8FF),
    frontTop = Color(0xFF1CC8E8),
    frontBottom = Color(0xFF0E96BA),
    chamferTop = Color(0xFF0D6E8F),
    chamferBottom = Color(0xFF084863),
    edgeHighlight = Color(0xFFE6FFFF),
    glowColor = Color(0xFF00E5FF)
)

internal val OrangeBridgePalette = SlabPalette25D(
    topLight = Color(0xFFFFDE8A),
    topShade = Color(0xFFFFA726),
    frontTop = Color(0xFFFF8400),
    frontBottom = Color(0xFFD95B00),
    chamferTop = Color(0xFF9E3B00),
    chamferBottom = Color(0xFF692300),
    edgeHighlight = Color(0xFFFFF3C4),
    glowColor = Color(0xFFFF8C00)
)

internal val MagentaBridgePalette = SlabPalette25D(
    topLight = Color(0xFFFFB5F0),
    topShade = Color(0xFFFF55DB),
    frontTop = Color(0xFFE61FB5),
    frontBottom = Color(0xFFB30C8A),
    chamferTop = Color(0xFF7A065E),
    chamferBottom = Color(0xFF4F033D),
    edgeHighlight = Color(0xFFFFE0F8),
    glowColor = Color(0xFFFF2EC4)
)

internal val OneWayGoldPalette = SlabPalette25D(
    topLight = Color(0xFFFEF08A),
    topShade = Color(0xFFFACC15),
    frontTop = Color(0xFFEAB308),
    frontBottom = Color(0xFFCA8A04),
    chamferTop = Color(0xFF854D0E),
    chamferBottom = Color(0xFF593106),
    edgeHighlight = Color(0xFFFFFBEB),
    glowColor = Color(0xFFFACC15)
)

internal fun portalSlabPaletteForId(pairId: Int): SlabPalette25D = when ((pairId - 1).mod(3)) {
    0 -> SlabPalette25D(
        topLight = Color(0xFFE9D5FF),
        topShade = Color(0xFFC084FC),
        frontTop = Color(0xFFA855F7),
        frontBottom = Color(0xFF7E22CE),
        chamferTop = Color(0xFF581C87),
        chamferBottom = Color(0xFF3B0764),
        edgeHighlight = Color(0xFFF5EBFF),
        glowColor = Color(0xFFB366FF)
    )
    1 -> SlabPalette25D(
        topLight = Color(0xFFCCFBF1),
        topShade = Color(0xFF2DD4BF),
        frontTop = Color(0xFF14B8A6),
        frontBottom = Color(0xFF0F766E),
        chamferTop = Color(0xFF115E59),
        chamferBottom = Color(0xFF0B3B38),
        edgeHighlight = Color(0xFFE6FFFA),
        glowColor = Color(0xFF14F1C6)
    )
    else -> SlabPalette25D(
        topLight = Color(0xFFFEF3C7),
        topShade = Color(0xFFFCD34D),
        frontTop = Color(0xFFF59E0B),
        frontBottom = Color(0xFFB45309),
        chamferTop = Color(0xFF78350F),
        chamferBottom = Color(0xFF4A1D06),
        edgeHighlight = Color(0xFFFFFBEB),
        glowColor = Color(0xFFFBBF24)
    )
}

/**
 * Draws a crisp 2.5D beveled architectural floor block matching the concept art:
 * top lit trapezoid + shaded front vertical face + inward-tapered dark under-chamfer.
 */
internal fun DrawScope.drawBeveledSlab25D(
    left: Float,
    top: Float,
    width: Float,
    totalHeight: Float,
    palette: SlabPalette25D,
    alpha: Float = 1f
) {
    val right = left + width
    val topPlaneH = totalHeight * 0.34f
    val frontFaceH = totalHeight * 0.30f
    val chamferH = totalHeight - topPlaneH - frontFaceH
    val topInset = width * 0.045f
    val bottomInset = width * 0.11f

    val frontTopY = top + topPlaneH
    val chamferTopY = frontTopY + frontFaceH
    val bottomY = top + totalHeight

    // Optional soft outer glow halo beneath colored energy slabs
    palette.glowColor?.let { glow ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.28f * alpha), Color.Transparent),
                center = Offset(left + width * 0.5f, frontTopY),
                radius = width * 0.88f
            ),
            radius = width * 0.88f,
            center = Offset(left + width * 0.5f, frontTopY)
        )
    }

    // Subtle dark drop shadow beneath chamfer
    drawOval(
        color = Color(0xFF020612).copy(alpha = 0.42f * alpha),
        topLeft = Offset(left + bottomInset * 0.8f, bottomY - chamferH * 0.25f),
        size = Size(width - bottomInset * 1.6f, chamferH * 0.9f)
    )

    // 1. Bottom inward-tapered dark chamfer trapezoid
    val chamferPath = Path().apply {
        moveTo(left, chamferTopY)
        lineTo(right, chamferTopY)
        lineTo(right - bottomInset, bottomY)
        lineTo(left + bottomInset, bottomY)
        close()
    }
    drawPath(
        path = chamferPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.chamferTop.copy(alpha = alpha),
                palette.chamferBottom.copy(alpha = alpha)
            ),
            startY = chamferTopY,
            endY = bottomY
        )
    )

    // 2. Front vertical face
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.frontTop.copy(alpha = alpha),
                palette.frontBottom.copy(alpha = alpha)
            ),
            startY = frontTopY,
            endY = chamferTopY
        ),
        topLeft = Offset(left, frontTopY),
        size = Size(width, frontFaceH + 0.5f)
    )

    // 3. Bright top perspective plane
    val topPath = Path().apply {
        moveTo(left + topInset, top)
        lineTo(right - topInset, top)
        lineTo(right, frontTopY)
        lineTo(left, frontTopY)
        close()
    }
    drawPath(
        path = topPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.topLight.copy(alpha = alpha),
                palette.topShade.copy(alpha = alpha)
            ),
            startY = top,
            endY = frontTopY
        )
    )

    // 4. Crisp front lip highlight
    drawLine(
        color = palette.edgeHighlight.copy(alpha = 0.72f * alpha),
        start = Offset(left + 1f, frontTopY),
        end = Offset(right - 1f, frontTopY),
        strokeWidth = 1.2f
    )
}

/**
 * Draws an inactive/hollow dashed 2.5D wireframe bridge matching the concept art.
 */
internal fun DrawScope.drawInactiveWireframeBridge25D(
    left: Float,
    top: Float,
    width: Float,
    totalHeight: Float,
    tint: Color
) {
    val topPlaneH = totalHeight * 0.34f
    val wireH = totalHeight * 0.64f
    val frontTopY = top + topPlaneH
    val wireBottomY = top + wireH
    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)

    // Faint hollow interior tint
    drawRect(
        color = tint.copy(alpha = 0.08f),
        topLeft = Offset(left, top),
        size = Size(width, wireH)
    )

    // Dashed outer wireframe box
    drawRect(
        color = tint.copy(alpha = 0.68f),
        topLeft = Offset(left, top),
        size = Size(width, wireH),
        style = Stroke(width = 1.6f, pathEffect = dash)
    )

    // Dashed inner horizontal ridge separating top & front perspective edge
    drawLine(
        color = tint.copy(alpha = 0.52f),
        start = Offset(left, frontTopY),
        end = Offset(left + width, frontTopY),
        strokeWidth = 1.3f,
        pathEffect = dash
    )

    // Faint bottom corner ticks
    drawLine(
        color = tint.copy(alpha = 0.28f),
        start = Offset(left + 2f, wireBottomY),
        end = Offset(left + width - 2f, wireBottomY),
        strokeWidth = 1.0f,
        pathEffect = dash
    )
}

/**
 * Draws a 3D metallic ladder with shaded cylindrical rails, spherical top end-caps,
 * and circular floor sockets anchored onto the lower slab (making segmented ladder bounds unmistakable).
 */
internal fun DrawScope.drawMetallicLadder3D(
    cellLeft: Float,
    cellSize: Float,
    topSlabY: Float,
    bottomSlabY: Float,
    slabTopPlaneH: Float,
    floorDelta: Int
) {
    val railLeft = cellLeft + cellSize * 0.26f
    val railRight = cellLeft + cellSize * 0.74f
    val railRadius = (cellSize * 0.042f).coerceIn(1.8f, 4.2f)
    val railWidth = railRadius * 2f

    // Top caps rise slightly above the upper floor surface; base sockets rest on the lower floor surface
    val railTop = topSlabY - (cellSize * 0.08f).coerceAtLeast(3f)
    val railBottom = bottomSlabY + slabTopPlaneH * 0.52f
    val railHeight = (railBottom - railTop).coerceAtLeast(4f)

    // 1. Subtle drop shadow behind rails
    drawRect(
        color = Color(0xFF040814).copy(alpha = 0.36f),
        topLeft = Offset(railLeft - railRadius + 2f, railTop + 2f),
        size = Size(railWidth, railHeight)
    )
    drawRect(
        color = Color(0xFF040814).copy(alpha = 0.36f),
        topLeft = Offset(railRight - railRadius + 2f, railTop + 2f),
        size = Size(railWidth, railHeight)
    )

    // 2. Metallic rungs with top specular highlight and underside shadow
    val rungCount = (floorDelta * 3).coerceAtLeast(3)
    val rungSpanTop = topSlabY + slabTopPlaneH * 0.85f
    val rungSpanBottom = railBottom - (cellSize * 0.06f).coerceAtLeast(2f)
    val rungStep = (rungSpanBottom - rungSpanTop) / rungCount.coerceAtLeast(1)
    val rungThickness = (cellSize * 0.042f).coerceIn(1.8f, 3.8f)

    for (r in 1 until rungCount) {
        val ry = rungSpanTop + r * rungStep
        drawLine(
            color = Color(0xFF283447),
            start = Offset(railLeft, ry + rungThickness * 0.45f),
            end = Offset(railRight, ry + rungThickness * 0.45f),
            strokeWidth = rungThickness * 0.7f
        )
        drawLine(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFE2ECF8), Color(0xFF7B90AE)),
                startY = ry - rungThickness * 0.5f,
                endY = ry + rungThickness * 0.5f
            ),
            start = Offset(railLeft, ry),
            end = Offset(railRight, ry),
            strokeWidth = rungThickness,
            cap = StrokeCap.Round
        )
    }

    // 3. Cylindrical metallic side rails (horizontal shading across rail thickness)
    listOf(railLeft, railRight).forEach { rx ->
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFDCE7F5), Color(0xFF9CB0C9), Color(0xFF566882)),
                startX = rx - railRadius,
                endX = rx + railRadius
            ),
            topLeft = Offset(rx - railRadius, railTop),
            size = Size(railWidth, railHeight)
        )

        // Floor anchor socket ring on bottom slab
        val socketW = railRadius * 3.6f
        val socketH = railRadius * 1.65f
        drawOval(
            color = Color(0xFF3E4D63),
            topLeft = Offset(rx - socketW / 2f, railBottom - socketH * 0.35f),
            size = Size(socketW, socketH)
        )
        drawOval(
            color = Color(0xFFC8D7EB),
            topLeft = Offset(rx - socketW * 0.42f, railBottom - socketH * 0.52f),
            size = Size(socketW * 0.84f, socketH * 0.72f)
        )

        // Spherical metallic top end-cap knob
        val capR = railRadius * 1.48f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFF8FBFF), Color(0xFF9FB4CE), Color(0xFF4D5F78)),
                center = Offset(rx - capR * 0.28f, railTop - capR * 0.28f),
                radius = capR * 1.4f
            ),
            radius = capR,
            center = Offset(rx, railTop)
        )
    }
}

/**
 * Draws a 3D glowing raised pressure plate seated into its steel slab.
 */
internal fun DrawScope.drawGlowingPressurePlate3D(
    cellLeft: Float,
    cellSize: Float,
    slabTopY: Float,
    slabTopPlaneH: Float,
    isPressed: Boolean,
    isSecondary: Boolean
) {
    val topColor = if (isSecondary) Color(0xFFFFB8F2) else Color(0xFFFFD86B)
    val bodyColor = if (isSecondary) Color(0xFFFF2EC4) else Color(0xFFFF7A00)
    val glowColor = if (isSecondary) Color(0xFFFF2EC4) else Color(0xFFFF8C00)

    val padW = (cellSize * 0.48f).coerceAtLeast(6f)
    val padH = (if (isPressed) cellSize * 0.055f else cellSize * 0.115f).coerceAtLeast(2.2f)
    val padLeft = cellLeft + (cellSize - padW) / 2f
    val padBaseY = slabTopY + slabTopPlaneH * 0.58f
    val padTopY = padBaseY - padH
    val inset = padW * 0.08f

    // Warm/neon radial glow radiating onto the slab
    val glowRadius = cellSize * if (isPressed) 0.52f else 0.38f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                glowColor.copy(alpha = if (isPressed) 0.52f else 0.32f),
                Color.Transparent
            ),
            center = Offset(cellLeft + cellSize * 0.5f, padTopY + padH * 0.5f),
            radius = glowRadius
        ),
        radius = glowRadius,
        center = Offset(cellLeft + cellSize * 0.5f, padTopY + padH * 0.5f)
    )

    // Recessed dark socket rim
    drawRoundRect(
        color = Color(0xFF1F293B),
        topLeft = Offset(padLeft - 2f, padBaseY - padH * 0.3f),
        size = Size(padW + 4f, padH * 0.55f + 2f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // 3D beveled pad body
    val padPath = Path().apply {
        moveTo(padLeft + inset, padTopY)
        lineTo(padLeft + padW - inset, padTopY)
        lineTo(padLeft + padW, padBaseY)
        lineTo(padLeft, padBaseY)
        close()
    }
    drawPath(
        path = padPath,
        brush = Brush.verticalGradient(
            colors = listOf(topColor, bodyColor),
            startY = padTopY,
            endY = padBaseY
        )
    )

    // Bright specular top cap
    drawLine(
        color = Color.White.copy(alpha = 0.85f),
        start = Offset(padLeft + inset + 1f, padTopY + 0.8f),
        end = Offset(padLeft + padW - inset - 1f, padTopY + 0.8f),
        strokeWidth = 1.4f,
        cap = StrokeCap.Round
    )
}

/**
 * Draws the iconic luminous cyan crystal cube Player with blazing white inner core,
 * supporting mid-air tumble rotation and landing squash-and-stretch transforms.
 */
internal fun DrawScope.drawLuminousPlayerCube(
    cellLeft: Float,
    cellSize: Float,
    slabTopY: Float,
    slabTopPlaneH: Float,
    pulsePhase: Float,
    rotationDeg: Float = 0f,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    alpha: Float = 1f
) {
    val cubeSize = (cellSize * 0.60f).coerceAtLeast(8f)
    val left = cellLeft + (cellSize - cubeSize) / 2f
    val bottom = slabTopY + slabTopPlaneH * 0.55f
    val top = bottom - cubeSize
    val center = Offset(left + cubeSize * 0.5f, top + cubeSize * 0.5f)
    val bottomAnchor = Offset(left + cubeSize * 0.5f, bottom)
    val breathe = 0.94f + 0.06f * sin(pulsePhase * 2f * PI).toFloat()

    // 1. Multi-layered soft cyan atmospheric bloom (unrotated ambient glow)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF00F0FF).copy(alpha = 0.44f * breathe * alpha),
                Color(0xFF00C8FF).copy(alpha = 0.14f * breathe * alpha),
                Color.Transparent
            ),
            center = center,
            radius = cubeSize * 1.45f
        ),
        radius = cubeSize * 1.45f,
        center = center
    )

    withTransform({
        if (scaleX != 1f || scaleY != 1f) {
            scale(scaleX = scaleX, scaleY = scaleY, pivot = bottomAnchor)
        }
        if (rotationDeg != 0f) {
            rotate(degrees = rotationDeg, pivot = center)
        }
    }) {
        // 2. Outer translucent cyan crystal cube with subtle 2.5D bevel
        val corner = CornerRadius(cubeSize * 0.12f, cubeSize * 0.12f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF5CF9FF).copy(alpha = alpha),
                    Color(0xFF00DCF5).copy(alpha = alpha),
                    Color(0xFF00A8D6).copy(alpha = alpha)
                ),
                startY = top,
                endY = bottom
            ),
            topLeft = Offset(left, top),
            size = Size(cubeSize, cubeSize),
            cornerRadius = corner
        )

        // 3. Top lighter crystal facet strip (makes rotation clearly visible!)
        drawRoundRect(
            color = Color(0xFFB5FDFF).copy(alpha = 0.62f * alpha),
            topLeft = Offset(left + cubeSize * 0.06f, top + cubeSize * 0.04f),
            size = Size(cubeSize * 0.88f, cubeSize * 0.18f),
            cornerRadius = CornerRadius(cubeSize * 0.08f, cubeSize * 0.08f)
        )

        // 4. Inner blazing pure-white energy core
        val coreMargin = cubeSize * 0.21f
        val coreSize = cubeSize - coreMargin * 2f
        drawRoundRect(
            color = Color(0xFF9DFBFF).copy(alpha = 0.55f * alpha),
            topLeft = Offset(left + coreMargin - 2.5f, top + coreMargin - 2.5f),
            size = Size(coreSize + 5f, coreSize + 5f),
            cornerRadius = CornerRadius(coreSize * 0.22f, coreSize * 0.22f)
        )
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = alpha),
                    Color(0xFFE0FFFF).copy(alpha = alpha),
                    Color(0xFF9CF8FF).copy(alpha = alpha)
                ),
                center = center,
                radius = coreSize * 0.72f
            ),
            topLeft = Offset(left + coreMargin, top + coreMargin),
            size = Size(coreSize, coreSize),
            cornerRadius = CornerRadius(coreSize * 0.16f, coreSize * 0.16f)
        )

        // 5. Crisp luminous outer rim
        drawRoundRect(
            color = Color(0xFFD6FFFF).copy(alpha = 0.82f * alpha),
            topLeft = Offset(left, top),
            size = Size(cubeSize, cubeSize),
            cornerRadius = corner,
            style = Stroke(width = 1.4f)
        )
    }
}

/**
 * Draws the Echo Shadow cube: an obsidian dark mirror of the Player with eerie violet-indigo edge glow,
 * supporting mid-air tumble rotation and landing squash-and-stretch transforms.
 */
internal fun DrawScope.drawObsidianShadowCube(
    cellLeft: Float,
    cellSize: Float,
    slabTopY: Float,
    slabTopPlaneH: Float,
    pulsePhase: Float,
    rotationDeg: Float = 0f,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    alpha: Float = 1f
) {
    val cubeSize = (cellSize * 0.58f).coerceAtLeast(8f)
    val left = cellLeft + (cellSize - cubeSize) / 2f
    val bottom = slabTopY + slabTopPlaneH * 0.55f
    val top = bottom - cubeSize
    val center = Offset(left + cubeSize * 0.5f, top + cubeSize * 0.5f)
    val bottomAnchor = Offset(left + cubeSize * 0.5f, bottom)
    val breathe = 0.88f + 0.12f * cos(pulsePhase * 2f * PI).toFloat()

    // 1. Subtle eerie violet-indigo dark aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF8B5CF6).copy(alpha = 0.34f * breathe * alpha),
                Color(0xFF311B6E).copy(alpha = 0.14f * alpha),
                Color.Transparent
            ),
            center = center,
            radius = cubeSize * 1.28f
        ),
        radius = cubeSize * 1.28f,
        center = center
    )

    withTransform({
        if (scaleX != 1f || scaleY != 1f) {
            scale(scaleX = scaleX, scaleY = scaleY, pivot = bottomAnchor)
        }
        if (rotationDeg != 0f) {
            rotate(degrees = rotationDeg, pivot = center)
        }
    }) {
        // 2. Obsidian dark beveled body
        val corner = CornerRadius(cubeSize * 0.12f, cubeSize * 0.12f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF282F4B).copy(alpha = alpha),
                    Color(0xFF15192B).copy(alpha = alpha),
                    Color(0xFF0C0F1C).copy(alpha = alpha)
                ),
                startY = top,
                endY = bottom
            ),
            topLeft = Offset(left, top),
            size = Size(cubeSize, cubeSize),
            cornerRadius = corner
        )

        // 3. Dim violet echo core inside the obsidian shell
        val coreMargin = cubeSize * 0.25f
        val coreSize = cubeSize - coreMargin * 2f
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFC084FC).copy(alpha = 0.62f * breathe * alpha),
                    Color(0xFF6D28D9).copy(alpha = 0.32f * alpha),
                    Color.Transparent
                ),
                center = center,
                radius = coreSize * 0.85f
            ),
            topLeft = Offset(left + coreMargin, top + coreMargin),
            size = Size(coreSize, coreSize),
            cornerRadius = CornerRadius(coreSize * 0.18f, coreSize * 0.18f)
        )

        // 4. Crisp violet-slate rim so Shadow never vanishes against the dark Noir backdrop
        drawRoundRect(
            color = Color(0xFFA78BFA).copy(alpha = 0.82f * alpha),
            topLeft = Offset(left, top),
            size = Size(cubeSize, cubeSize),
            cornerRadius = corner,
            style = Stroke(width = 1.6f)
        )
    }
}

/**
 * Draws a luminous rotated afterimage ghost along the parabolic drop-tumble trajectory.
 */
internal fun DrawScope.drawEntityTrailGhost(
    cellLeft: Float,
    cellSize: Float,
    slabTopY: Float,
    slabTopPlaneH: Float,
    rotationDeg: Float,
    alpha: Float,
    tint: Color
) {
    val cubeSize = (cellSize * 0.56f).coerceAtLeast(7f)
    val left = cellLeft + (cellSize - cubeSize) / 2f
    val bottom = slabTopY + slabTopPlaneH * 0.55f
    val top = bottom - cubeSize
    val center = Offset(left + cubeSize * 0.5f, top + cubeSize * 0.5f)
    val corner = CornerRadius(cubeSize * 0.12f, cubeSize * 0.12f)

    withTransform({
        rotate(degrees = rotationDeg, pivot = center)
    }) {
        drawRoundRect(
            color = tint.copy(alpha = alpha * 0.55f),
            topLeft = Offset(left, top),
            size = Size(cubeSize, cubeSize),
            cornerRadius = corner
        )
        drawRoundRect(
            color = Color.White.copy(alpha = alpha * 0.72f),
            topLeft = Offset(left, top),
            size = Size(cubeSize, cubeSize),
            cornerRadius = corner,
            style = Stroke(width = 1.3f)
        )
    }
}

/**
 * Draws an expanding elliptical neon shockwave ring & landing sparks on the floor slab at touchdown.
 */
internal fun DrawScope.drawLandingImpactWave(
    cellLeft: Float,
    cellSize: Float,
    slabTopY: Float,
    slabTopPlaneH: Float,
    progress: Float,
    tint: Color
) {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0.01f || p >= 0.99f) return

    val cx = cellLeft + cellSize * 0.5f
    val cy = slabTopY + slabTopPlaneH * 0.52f
    val fade = (1f - p).coerceIn(0f, 1f)
    val ringW = cellSize * (0.36f + 0.78f * p)
    val ringH = slabTopPlaneH * (0.55f + 0.85f * p)

    drawOval(
        color = tint.copy(alpha = 0.68f * fade),
        topLeft = Offset(cx - ringW / 2f, cy - ringH / 2f),
        size = Size(ringW, ringH),
        style = Stroke(width = (2.4f * fade).coerceAtLeast(0.8f))
    )

    // 6 crisp neon dust sparks bursting outward and slightly upward from touchdown
    for (i in 0 until 6) {
        val dirX = if (i % 2 == 0) 1f else -1f
        val spread = 0.25f + (i / 2) * 0.22f
        val sx = cx + dirX * cellSize * spread * (0.25f + 0.85f * p)
        val lift = sin(p * PI).toFloat() * cellSize * (0.14f + (i % 3) * 0.06f)
        val sy = cy - lift
        val radius = (cellSize * 0.032f * fade).coerceIn(1.0f, 3.0f)
        drawCircle(
            color = if (i % 2 == 0) Color.White.copy(alpha = 0.85f * fade) else tint.copy(alpha = 0.9f * fade),
            radius = radius,
            center = Offset(sx, sy)
        )
    }
}

/**
 * Draws the tall faceted 3D Emerald Goal Prism with soft green bloom and rising energy sparks.
 */
internal fun DrawScope.drawEmeraldGoalPrism(
    cellLeft: Float,
    cellSize: Float,
    slabTopY: Float,
    slabTopPlaneH: Float,
    pulsePhase: Float
) {
    val prismW = (cellSize * 0.32f).coerceAtLeast(5f)
    val prismH = (cellSize * 0.72f).coerceAtLeast(10f)
    val cx = cellLeft + cellSize * 0.5f
    val baseY = slabTopY + slabTopPlaneH * 0.55f
    val topY = baseY - prismH
    val halfW = prismW * 0.5f
    val bevelH = (prismW * 0.28f).coerceAtLeast(2.5f)
    val breathe = 0.92f + 0.08f * sin(pulsePhase * 2f * PI).toFloat()

    // 1. Lush emerald atmospheric bloom bathing the crystal and slab
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF10F58A).copy(alpha = 0.42f * breathe),
                Color(0xFF059669).copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = Offset(cx, baseY - prismH * 0.46f),
            radius = cellSize * 0.95f
        ),
        radius = cellSize * 0.95f,
        center = Offset(cx, baseY - prismH * 0.46f)
    )

    // 2. Left lit vertical crystal facet
    val leftFace = Path().apply {
        moveTo(cx - halfW, topY + bevelH)
        lineTo(cx, topY + bevelH * 1.55f)
        lineTo(cx, baseY)
        lineTo(cx - halfW, baseY - bevelH * 0.45f)
        close()
    }
    drawPath(
        path = leftFace,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF6EF9B2), Color(0xFF1AE078)),
            startY = topY,
            endY = baseY
        )
    )

    // 3. Right shaded vertical crystal facet
    val rightFace = Path().apply {
        moveTo(cx, topY + bevelH * 1.55f)
        lineTo(cx + halfW, topY + bevelH)
        lineTo(cx + halfW, baseY - bevelH * 0.45f)
        lineTo(cx, baseY)
        close()
    }
    drawPath(
        path = rightFace,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF28D67E), Color(0xFF047857)),
            startY = topY,
            endY = baseY
        )
    )

    // 4. Diamond-cut bright top facet
    val topDiamond = Path().apply {
        moveTo(cx, topY)
        lineTo(cx + halfW, topY + bevelH)
        lineTo(cx, topY + bevelH * 1.55f)
        lineTo(cx - halfW, topY + bevelH)
        close()
    }
    drawPath(
        path = topDiamond,
        color = Color(0xFFB6FCD9)
    )

    // 5. Crisp central vertical edge glint
    drawLine(
        color = Color(0xFFE6FFF2).copy(alpha = 0.85f),
        start = Offset(cx, topY + bevelH * 1.55f),
        end = Offset(cx, baseY - 1f),
        strokeWidth = 1.2f
    )

    // 6. Rising animated emerald energy particles around the obelisk
    for (i in 0 until 7) {
        val pPhase = ((pulsePhase * 1.3f + i * 0.143f) % 1f)
        val angleOffset = sin((i * 2.3f + pulsePhase * 4f).toDouble()).toFloat()
        val px = cx + angleOffset * prismW * 1.15f
        val py = baseY - prismH * 0.25f - pPhase * (prismH * 1.05f)
        val pAlpha = sin(pPhase * PI).toFloat().coerceIn(0f, 1f) * 0.85f
        val pRadius = (cellSize * 0.028f).coerceIn(1.2f, 2.6f)
        drawCircle(
            color = Color(0xFF6EF9B2).copy(alpha = pAlpha),
            radius = pRadius,
            center = Offset(px, py)
        )
    }
}

/**
 * Draws a World 2 Quantum Teleport Portal ring floating above its beveled pedestal,
 * supporting glowing active rings, dimmed dashed Phantom Portals, and subtle pair-ID dots.
 */
internal fun DrawScope.drawQuantumPortal25D(
    cellLeft: Float,
    cellSize: Float,
    slabTopY: Float,
    slabTotalHeight: Float,
    pairId: Int,
    ringColor: Color,
    coreColor: Color,
    isPhantomInactive: Boolean,
    pulsePhase: Float
) {
    val alphaMul = if (isPhantomInactive) 0.44f else 1f
    val cx = cellLeft + cellSize * 0.5f
    val ringCenterY = slabTopY - cellSize * 0.27f
    val breathe = if (isPhantomInactive) 1f else (0.93f + 0.07f * sin((pulsePhase * 2f * PI + pairId).toDouble()).toFloat())
    val outerRadius = (cellSize * 0.23f).coerceAtLeast(4f) * breathe
    val innerRadius = (cellSize * 0.115f).coerceAtLeast(2.2f)

    // Atmospheric bloom behind active portal
    if (!isPhantomInactive) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ringColor.copy(alpha = 0.36f), Color.Transparent),
                center = Offset(cx, ringCenterY),
                radius = outerRadius * 2.2f
            ),
            radius = outerRadius * 2.2f,
            center = Offset(cx, ringCenterY)
        )
    }

    // Translucent interior disc
    drawCircle(
        color = ringColor.copy(alpha = 0.22f * alphaMul),
        radius = outerRadius,
        center = Offset(cx, ringCenterY)
    )

    // Outer glowing quantum ring (dashed if dormant Phantom Portal)
    drawCircle(
        color = ringColor.copy(alpha = 0.95f * alphaMul),
        radius = outerRadius,
        center = Offset(cx, ringCenterY),
        style = Stroke(
            width = (cellSize * 0.055f).coerceIn(1.6f, 3.2f),
            pathEffect = if (isPhantomInactive) PathEffect.dashPathEffect(floatArrayOf(4f, 3f), 0f) else null
        )
    )

    // Luminous white-tinted orb core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.95f * alphaMul), coreColor.copy(alpha = 0.85f * alphaMul)),
            center = Offset(cx, ringCenterY),
            radius = innerRadius * 1.2f
        ),
        radius = innerRadius,
        center = Offset(cx, ringCenterY)
    )

    // Pair-ID indicator dots neatly centered beneath the slab chamfer
    val dotCount = pairId.coerceIn(1, 3)
    val dotRadius = (cellSize * 0.04f).coerceIn(1.5f, 2.8f)
    val dotSpacing = dotRadius * 2.9f
    val dotStartX = cx - ((dotCount - 1) * dotSpacing) / 2f
    val dotY = slabTopY + slabTotalHeight + (cellSize * 0.09f).coerceAtLeast(4f)
    for (d in 0 until dotCount) {
        drawCircle(
            color = ringColor.copy(alpha = if (isPhantomInactive) 0.55f else 0.95f),
            radius = dotRadius,
            center = Offset(dotStartX + d * dotSpacing, dotY)
        )
    }
}
