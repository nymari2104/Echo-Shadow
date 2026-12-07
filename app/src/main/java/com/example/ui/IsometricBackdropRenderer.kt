package com.example.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import com.example.core.IsometricTrackGenerator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedural 30° Isometric Architectural Scenery Backdrop rendered strictly in the same 2:1
 * (0.56) isometric projection as the foreground level pillars, drifting gently at 0.18x parallax:
 * - World 1 (Genesis): Deep midnight-navy atmosphere + billowing cyan-blue chasm mist + twin
 *   isometric Victorian clocktowers (pitched roofs, angled 30° clock dials with hands, arched
 *   louvered windows) + isometric steel truss scaffolding towers.
 * - World 2 (Observatory): Deep nocturnal cosmos + violet/teal nebula mist + towering isometric
 *   obsidian monolith spires + luminous isometric quantum archway portals.
 */
internal fun DrawScope.drawIsometricWorldBackdrop(
    worldId: Int,
    scrollFraction: Float,
    flowPhase: Float
) {
    val w = size.width
    val h = size.height
    if (w <= 4f || h <= 4f) return

    // 1. Deep Atmospheric Midnight Sky & Chasm Mist Foundation
    if (worldId == 2) {
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF050412),
                0.42f to Color(0xFF0D0A26),
                0.78f to Color(0xFF17113B),
                1.0f to Color(0xFF0A081E)
            ),
            size = size
        )
        drawVolumetricMistCloud(
            center = Offset(w * 0.24f, h * 0.72f),
            radiusX = w * 0.44f,
            radiusY = h * 0.36f,
            tint = Color(0xFF5A32A8),
            alpha = 0.20f
        )
        drawVolumetricMistCloud(
            center = Offset(w * 0.78f, h * 0.32f),
            radiusX = w * 0.38f,
            radiusY = h * 0.34f,
            tint = Color(0xFF2884B8),
            alpha = 0.16f
        )
    } else {
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF050B18),
                0.40f to Color(0xFF0A162D),
                0.78f to Color(0xFF102242),
                1.0f to Color(0xFF071124)
            ),
            size = size
        )
        // Diagonal subtle moonlight corridor behind the progression spine (matching the reference!)
        drawVolumetricMistCloud(
            center = Offset(w * 0.46f, h * 0.62f),
            radiusX = w * 0.50f,
            radiusY = h * 0.38f,
            tint = Color(0xFF1B4573),
            alpha = 0.28f
        )
        drawVolumetricMistCloud(
            center = Offset(w * 0.26f, h * 0.80f),
            radiusX = w * 0.34f,
            radiusY = h * 0.30f,
            tint = Color(0xFF245E8F),
            alpha = 0.24f
        )
    }

    // 2. Parallax Flank Architecture (strict 30° isometric projection, 0.18x drift)
    val parallaxX = (0.5f - scrollFraction) * w * 0.075f
    val parallaxY = (scrollFraction - 0.5f) * h * 0.065f

    if (worldId == 2) {
        drawWorld2IsometricFlanks(w, h, parallaxX, parallaxY, flowPhase)
    } else {
        drawWorld1IsometricFlanks(w, h, parallaxX, parallaxY)
    }

    // 3. Soft Atmospheric Veil & Foreground Mist Floor so background never competes with pillars
    val floorFogColor = if (worldId == 2) Color(0xFF130E30) else Color(0xFF0D1E3A)
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFF040812).copy(alpha = 0.42f),
            0.18f to Color.Transparent,
            0.66f to Color.Transparent,
            1.0f to floorFogColor.copy(alpha = 0.55f)
        ),
        size = size
    )
}

private fun DrawScope.drawVolumetricMistCloud(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    tint: Color,
    alpha: Float
) {
    scale(scaleX = 1f, scaleY = (radiusY / radiusX.coerceAtLeast(1f)), pivot = center) {
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to tint.copy(alpha = alpha),
                0.55f to tint.copy(alpha = alpha * 0.42f),
                1.0f to Color.Transparent,
                center = center,
                radius = radiusX
            ),
            center = center,
            radius = radiusX
        )
    }
}

private fun DrawScope.drawWorld1IsometricFlanks(
    w: Float,
    h: Float,
    parallaxX: Float,
    parallaxY: Float
) {
    val isoRatio = IsometricTrackGenerator.ISO_Y_RATIO
    val strokeUnit = (minOf(w, h) * 0.0022f).coerceAtLeast(1.1f)

    // Left foreground isometric steel scaffolding tower (echoing the reference left flank!)
    drawIsometricScaffoldingTower(
        topCenter = Offset(w * 0.125f + parallaxX * 1.15f, h * 0.54f + parallaxY * 1.15f),
        rx = minOf(w * 0.044f, h * 0.088f),
        isoRatio = isoRatio,
        levels = 4,
        tierHeight = h * 0.082f,
        strokeWidth = strokeUnit,
        tint = Color(0xFF283A59).copy(alpha = 0.62f)
    )

    // Upper-left towering isometric Victorian Clocktower (iconic reference silhouette!)
    drawIsometricClocktower(
        roofBaseCenter = Offset(w * 0.255f + parallaxX * 0.85f, h * 0.295f + parallaxY * 0.85f),
        rx = minOf(w * 0.062f, h * 0.125f),
        isoRatio = isoRatio,
        towerHeight = h * 0.58f,
        leftWallColor = Color(0xFF1B2B47),
        rightWallColor = Color(0xFF101B30),
        roofLeftColor = Color(0xFF17253E),
        roofRightColor = Color(0xFF0C1426),
        detailTint = Color(0xFF3E5882),
        dialGlowAlpha = 0.26f,
        strokeWidth = strokeUnit
    )

    // Distant faint rear scaffolding lattice behind left clocktower
    drawIsometricScaffoldingTower(
        topCenter = Offset(w * 0.345f + parallaxX * 0.55f, h * 0.44f + parallaxY * 0.55f),
        rx = minOf(w * 0.032f, h * 0.065f),
        isoRatio = isoRatio,
        levels = 3,
        tierHeight = h * 0.072f,
        strokeWidth = strokeUnit * 0.85f,
        tint = Color(0xFF1E2F4C).copy(alpha = 0.45f)
    )

    // Lower-right closer isometric Clocktower (framing the bottom-right CTA zone cleanly!)
    drawIsometricClocktower(
        roofBaseCenter = Offset(w * 0.875f + parallaxX * 1.05f, h * 0.575f + parallaxY * 1.05f),
        rx = minOf(w * 0.058f, h * 0.118f),
        isoRatio = isoRatio,
        towerHeight = h * 0.46f,
        leftWallColor = Color(0xFF192842),
        rightWallColor = Color(0xFF0E172A),
        roofLeftColor = Color(0xFF152238),
        roofRightColor = Color(0xFF0B1322),
        detailTint = Color(0xFF385078),
        dialGlowAlpha = 0.22f,
        strokeWidth = strokeUnit
    )

    // Upper-right distant misty spire silhouette
    drawIsometricScaffoldingTower(
        topCenter = Offset(w * 0.91f + parallaxX * 0.65f, h * 0.30f + parallaxY * 0.65f),
        rx = minOf(w * 0.034f, h * 0.068f),
        isoRatio = isoRatio,
        levels = 3,
        tierHeight = h * 0.070f,
        strokeWidth = strokeUnit * 0.85f,
        tint = Color(0xFF1D2E4B).copy(alpha = 0.40f)
    )
}

private fun DrawScope.drawIsometricClocktower(
    roofBaseCenter: Offset,
    rx: Float,
    isoRatio: Float,
    towerHeight: Float,
    leftWallColor: Color,
    rightWallColor: Color,
    roofLeftColor: Color,
    roofRightColor: Color,
    detailTint: Color,
    dialGlowAlpha: Float,
    strokeWidth: Float
) {
    val ry = rx * isoRatio
    val roofPeak = Offset(roofBaseCenter.x, roofBaseCenter.y - ry * 2.55f)
    val leftCorner = Offset(roofBaseCenter.x - rx, roofBaseCenter.y)
    val frontCorner = Offset(roofBaseCenter.x, roofBaseCenter.y + ry)
    val rightCorner = Offset(roofBaseCenter.x + rx, roofBaseCenter.y)
    val bottomY = roofBaseCenter.y + ry + towerHeight

    // 1. Tower Body Left & Right Isometric Walls fading cleanly into chasm mist
    val leftWall = Path().apply {
        moveTo(leftCorner.x, leftCorner.y)
        lineTo(frontCorner.x, frontCorner.y)
        lineTo(frontCorner.x, bottomY)
        lineTo(leftCorner.x, bottomY - ry)
        close()
    }
    drawPath(
        leftWall,
        Brush.verticalGradient(
            0.0f to leftWallColor.copy(alpha = 0.86f),
            0.65f to leftWallColor.copy(alpha = 0.48f),
            1.0f to Color.Transparent,
            startY = leftCorner.y,
            endY = bottomY
        )
    )

    val rightWall = Path().apply {
        moveTo(frontCorner.x, frontCorner.y)
        lineTo(rightCorner.x, rightCorner.y)
        lineTo(rightCorner.x, bottomY - ry)
        lineTo(frontCorner.x, bottomY)
        close()
    }
    drawPath(
        rightWall,
        Brush.verticalGradient(
            0.0f to rightWallColor.copy(alpha = 0.88f),
            0.65f to rightWallColor.copy(alpha = 0.45f),
            1.0f to Color.Transparent,
            startY = rightCorner.y,
            endY = bottomY
        )
    )

    // 2. Pitched 4-Sided Isometric Pyramid Roof + Overhanging Eave Cornice
    val eaveRx = rx * 1.12f
    val eaveRy = ry * 1.12f
    val eaveLeft = Offset(roofBaseCenter.x - eaveRx, roofBaseCenter.y)
    val eaveFront = Offset(roofBaseCenter.x, roofBaseCenter.y + eaveRy)
    val eaveRight = Offset(roofBaseCenter.x + eaveRx, roofBaseCenter.y)

    drawPath(
        Path().apply {
            moveTo(roofPeak.x, roofPeak.y)
            lineTo(eaveLeft.x, eaveLeft.y)
            lineTo(eaveFront.x, eaveFront.y)
            close()
        },
        roofLeftColor.copy(alpha = 0.90f)
    )
    drawPath(
        Path().apply {
            moveTo(roofPeak.x, roofPeak.y)
            lineTo(eaveFront.x, eaveFront.y)
            lineTo(eaveRight.x, eaveRight.y)
            close()
        },
        roofRightColor.copy(alpha = 0.92f)
    )
    // Subtle cornice highlight edge & roof ridge
    drawLine(detailTint.copy(alpha = 0.42f), roofPeak, eaveFront, strokeWidth = strokeWidth)
    drawLine(detailTint.copy(alpha = 0.40f), eaveLeft, eaveFront, strokeWidth = strokeWidth * 1.1f)
    drawLine(detailTint.copy(alpha = 0.25f), eaveFront, eaveRight, strokeWidth = strokeWidth)

    // 3. Skewed Isometric Clock Dials on BOTH Left and Right Walls (exact 30° alignment!)
    val clockDrop = ry * 1.50f
    val dialRadius = rx * 0.34f
    val leftDialCenter = Offset(roofBaseCenter.x - rx * 0.50f, roofBaseCenter.y + ry * 0.50f + clockDrop)
    val rightDialCenter = Offset(roofBaseCenter.x + rx * 0.50f, roofBaseCenter.y + ry * 0.50f + clockDrop)

    drawIsometricClockFace(
        center = leftDialCenter,
        radius = dialRadius,
        isoSlope = isoRatio,
        facingRight = false,
        dialTint = Color(0xFF7CA4D9),
        alpha = dialGlowAlpha,
        strokeWidth = strokeWidth
    )
    drawIsometricClockFace(
        center = rightDialCenter,
        radius = dialRadius,
        isoSlope = isoRatio,
        facingRight = true,
        dialTint = Color(0xFF5D7EB0),
        alpha = dialGlowAlpha * 0.85f,
        strokeWidth = strokeWidth
    )

    // 4. Horizontal Stone Ledge Band + Arched Louvered Belfry Windows below Clock
    val ledgeY = clockDrop + ry * 1.38f
    drawLine(
        detailTint.copy(alpha = 0.35f),
        Offset(leftCorner.x, leftCorner.y + ledgeY),
        Offset(frontCorner.x, frontCorner.y + ledgeY),
        strokeWidth = strokeWidth * 1.15f
    )
    drawLine(
        detailTint.copy(alpha = 0.22f),
        Offset(frontCorner.x, frontCorner.y + ledgeY),
        Offset(rightCorner.x, rightCorner.y + ledgeY),
        strokeWidth = strokeWidth
    )

    for (col in listOf(0.28f, 0.54f, 0.78f)) {
        val wxL = leftCorner.x + (frontCorner.x - leftCorner.x) * col
        val wyL = leftCorner.y + (frontCorner.y - leftCorner.y) * col + ledgeY + ry * 0.45f
        drawLine(
            Color(0xFF081020).copy(alpha = 0.65f),
            Offset(wxL, wyL),
            Offset(wxL, wyL + ry * 1.55f),
            strokeWidth = (rx * 0.10f).coerceAtLeast(2.2f),
            cap = StrokeCap.Round
        )

        val wxR = frontCorner.x + (rightCorner.x - frontCorner.x) * col
        val wyR = frontCorner.y + (rightCorner.y - frontCorner.y) * col + ledgeY + ry * 0.45f
        drawLine(
            Color(0xFF060B16).copy(alpha = 0.62f),
            Offset(wxR, wyR),
            Offset(wxR, wyR + ry * 1.55f),
            strokeWidth = (rx * 0.09f).coerceAtLeast(2.0f),
            cap = StrokeCap.Round
        )
    }

    // Center corner architectural highlight line
    drawLine(
        Brush.verticalGradient(
            listOf(detailTint.copy(alpha = 0.42f), Color.Transparent),
            startY = frontCorner.y,
            endY = bottomY
        ),
        frontCorner,
        Offset(frontCorner.x, bottomY),
        strokeWidth = strokeWidth
    )
}

private fun DrawScope.drawIsometricClockFace(
    center: Offset,
    radius: Float,
    isoSlope: Float,
    facingRight: Boolean,
    dialTint: Color,
    alpha: Float,
    strokeWidth: Float
) {
    val signX = if (facingRight) 1f else -1f
    val segments = 20
    val ovalPath = Path()
    for (s in 0..segments) {
        val angle = (s.toFloat() / segments) * (2.0 * PI)
        val u = cos(angle).toFloat() * radius * 0.82f
        val v = sin(angle).toFloat() * radius * 1.02f
        val px = center.x + u * 0.86f
        val py = center.y - signX * u * isoSlope * 0.86f + v
        if (s == 0) ovalPath.moveTo(px, py) else ovalPath.lineTo(px, py)
    }
    ovalPath.close()

    drawPath(ovalPath, dialTint.copy(alpha = alpha * 0.42f))
    drawPath(ovalPath, dialTint.copy(alpha = alpha * 1.15f), style = Stroke(width = strokeWidth))

    // Clock hands projected onto the isometric wall plane (classic 10:10 silhouette)
    val hand1 = Offset(
        center.x - radius * 0.42f,
        center.y + signX * radius * 0.42f * isoSlope - radius * 0.34f
    )
    val hand2 = Offset(
        center.x + radius * 0.28f,
        center.y - signX * radius * 0.28f * isoSlope - radius * 0.56f
    )
    drawLine(Color(0xFF0A1426).copy(alpha = 0.80f), center, hand1, strokeWidth = strokeWidth * 1.2f, cap = StrokeCap.Round)
    drawLine(Color(0xFF0A1426).copy(alpha = 0.78f), center, hand2, strokeWidth = strokeWidth, cap = StrokeCap.Round)
}

private fun DrawScope.drawIsometricScaffoldingTower(
    topCenter: Offset,
    rx: Float,
    isoRatio: Float,
    levels: Int,
    tierHeight: Float,
    strokeWidth: Float,
    tint: Color
) {
    val ry = rx * isoRatio
    val totalH = levels * tierHeight
    val leftTop = Offset(topCenter.x - rx, topCenter.y)
    val frontTop = Offset(topCenter.x, topCenter.y + ry)
    val rightTop = Offset(topCenter.x + rx, topCenter.y)
    val backTop = Offset(topCenter.x, topCenter.y - ry)

    // 4 Vertical steel masts extending slightly above top platform
    val spireExt = tierHeight * 0.35f
    listOf(leftTop, frontTop, rightTop, backTop).forEachIndexed { idx, p ->
        val postAlpha = if (idx == 3) 0.45f else 1.0f
        drawLine(
            Brush.verticalGradient(
                listOf(tint.copy(alpha = tint.alpha * postAlpha), Color.Transparent),
                startY = p.y - spireExt,
                endY = p.y + totalH
            ),
            Offset(p.x, p.y - spireExt),
            Offset(p.x, p.y + totalH),
            strokeWidth = strokeWidth * 1.15f
        )
    }

    // Horizontal isometric deck beams & X-bracing per tier
    for (lvl in 0..levels) {
        val yOff = lvl * tierHeight
        val fade = (1f - (lvl.toFloat() / (levels + 1f)) * 0.85f).coerceIn(0.1f, 1f)
        val c = tint.copy(alpha = tint.alpha * fade)

        val pL = Offset(leftTop.x, leftTop.y + yOff)
        val pF = Offset(frontTop.x, frontTop.y + yOff)
        val pR = Offset(rightTop.x, rightTop.y + yOff)
        val pB = Offset(backTop.x, backTop.y + yOff)

        drawLine(c, pL, pF, strokeWidth = strokeWidth)
        drawLine(c, pF, pR, strokeWidth = strokeWidth)
        drawLine(c.copy(alpha = c.alpha * 0.45f), pL, pB, strokeWidth = strokeWidth * 0.8f)
        drawLine(c.copy(alpha = c.alpha * 0.45f), pB, pR, strokeWidth = strokeWidth * 0.8f)

        if (lvl < levels) {
            val nL = Offset(leftTop.x, leftTop.y + yOff + tierHeight)
            val nF = Offset(frontTop.x, frontTop.y + yOff + tierHeight)
            val nR = Offset(rightTop.x, rightTop.y + yOff + tierHeight)
            val braceC = c.copy(alpha = c.alpha * 0.65f)
            drawLine(braceC, pL, nF, strokeWidth = strokeWidth * 0.85f)
            drawLine(braceC, pF, nL, strokeWidth = strokeWidth * 0.85f)
            drawLine(braceC, pF, nR, strokeWidth = strokeWidth * 0.85f)
            drawLine(braceC, pR, nF, strokeWidth = strokeWidth * 0.85f)
        }
    }
}

private fun DrawScope.drawWorld2IsometricFlanks(
    w: Float,
    h: Float,
    parallaxX: Float,
    parallaxY: Float,
    flowPhase: Float
) {
    val isoRatio = IsometricTrackGenerator.ISO_Y_RATIO
    val strokeUnit = (minOf(w, h) * 0.0022f).coerceAtLeast(1.1f)
    val hover = sin((flowPhase * 2f * PI).toDouble()).toFloat() * h * 0.012f

    // Left floating isometric Obsidian Quantum Portal Arch
    drawIsometricObsidianPortal(
        center = Offset(w * 0.20f + parallaxX * 0.90f, h * 0.34f + parallaxY * 0.90f + hover),
        rx = minOf(w * 0.064f, h * 0.130f),
        isoRatio = isoRatio,
        glowTint = Color(0xFFB36CFF),
        strokeWidth = strokeUnit
    )

    // Right tall floating isometric Obsidian Monolith Spire
    drawIsometricObsidianMonolith(
        topCenter = Offset(w * 0.86f + parallaxX * 1.05f, h * 0.44f + parallaxY * 1.05f - hover * 0.8f),
        rx = minOf(w * 0.056f, h * 0.115f),
        isoRatio = isoRatio,
        bodyHeight = h * 0.42f,
        runeTint = Color(0xFF42E8FF),
        strokeWidth = strokeUnit
    )

    // Distant smaller floating amethyst shard on left-lower foreground
    drawIsometricObsidianMonolith(
        topCenter = Offset(w * 0.11f + parallaxX * 1.15f, h * 0.64f + parallaxY * 1.15f - hover * 0.6f),
        rx = minOf(w * 0.036f, h * 0.072f),
        isoRatio = isoRatio,
        bodyHeight = h * 0.24f,
        runeTint = Color(0xFFC57BFF),
        strokeWidth = strokeUnit * 0.9f
    )
}

private fun DrawScope.drawIsometricObsidianPortal(
    center: Offset,
    rx: Float,
    isoRatio: Float,
    glowTint: Color,
    strokeWidth: Float
) {
    val ry = rx * isoRatio
    // Luminous portal core halo
    drawCircle(
        brush = Brush.radialGradient(
            0.0f to glowTint.copy(alpha = 0.28f),
            0.45f to glowTint.copy(alpha = 0.10f),
            1.0f to Color.Transparent,
            center = center,
            radius = rx * 1.95f
        ),
        center = center,
        radius = rx * 1.95f
    )

    // Twin isometric obsidian pillars framing the archway
    val pillarRx = rx * 0.24f
    val pillarH = ry * 3.4f
    val leftPillarTop = Offset(center.x - rx * 0.66f, center.y - ry * 1.1f)
    val rightPillarTop = Offset(center.x + rx * 0.66f, center.y - ry * 1.85f)

    listOf(leftPillarTop, rightPillarTop).forEach { p ->
        val pRy = pillarRx * isoRatio
        val leftFace = Path().apply {
            moveTo(p.x - pillarRx, p.y)
            lineTo(p.x, p.y + pRy)
            lineTo(p.x, p.y + pRy + pillarH)
            lineTo(p.x - pillarRx, p.y + pillarH)
            close()
        }
        val rightFace = Path().apply {
            moveTo(p.x, p.y + pRy)
            lineTo(p.x + pillarRx, p.y)
            lineTo(p.x + pillarRx, p.y + pillarH)
            lineTo(p.x, p.y + pRy + pillarH)
            close()
        }
        drawPath(leftFace, Color(0xFF231747).copy(alpha = 0.78f))
        drawPath(rightFace, Color(0xFF130B29).copy(alpha = 0.82f))
        drawLine(glowTint.copy(alpha = 0.40f), Offset(p.x, p.y + pRy), Offset(p.x, p.y + pRy + pillarH * 0.85f), strokeWidth)
    }

    // Isometric lintel beam crowning the portal along +Axis A
    drawLine(
        Color(0xFF2E1E5C).copy(alpha = 0.84f),
        Offset(leftPillarTop.x - pillarRx * 0.4f, leftPillarTop.y),
        Offset(rightPillarTop.x + pillarRx * 0.4f, rightPillarTop.y),
        strokeWidth = ry * 0.55f,
        cap = StrokeCap.Butt
    )
    drawLine(
        glowTint.copy(alpha = 0.50f),
        leftPillarTop,
        rightPillarTop,
        strokeWidth = strokeWidth * 1.2f
    )
}

private fun DrawScope.drawIsometricObsidianMonolith(
    topCenter: Offset,
    rx: Float,
    isoRatio: Float,
    bodyHeight: Float,
    runeTint: Color,
    strokeWidth: Float
) {
    val ry = rx * isoRatio
    val peak = Offset(topCenter.x, topCenter.y - ry * 1.65f)
    val left = Offset(topCenter.x - rx, topCenter.y)
    val front = Offset(topCenter.x, topCenter.y + ry)
    val right = Offset(topCenter.x + rx, topCenter.y)
    val tipBottom = Offset(topCenter.x, topCenter.y + ry + bodyHeight)

    // Faceted spire crown
    drawPath(
        Path().apply { moveTo(peak.x, peak.y); lineTo(left.x, left.y); lineTo(front.x, front.y); close() },
        Color(0xFF231745).copy(alpha = 0.82f)
    )
    drawPath(
        Path().apply { moveTo(peak.x, peak.y); lineTo(front.x, front.y); lineTo(right.x, right.y); close() },
        Color(0xFF130B29).copy(alpha = 0.86f)
    )

    // Tapering inverted crystal monolith body
    drawPath(
        Path().apply { moveTo(left.x, left.y); lineTo(front.x, front.y); lineTo(tipBottom.x, tipBottom.y); close() },
        Brush.verticalGradient(
            listOf(Color(0xFF1E133D).copy(alpha = 0.80f), Color(0xFF0C071E).copy(alpha = 0.25f)),
            startY = left.y,
            endY = tipBottom.y
        )
    )
    drawPath(
        Path().apply { moveTo(front.x, front.y); lineTo(right.x, right.y); lineTo(tipBottom.x, tipBottom.y); close() },
        Brush.verticalGradient(
            listOf(Color(0xFF110A26).copy(alpha = 0.82f), Color(0xFF070414).copy(alpha = 0.20f)),
            startY = right.y,
            endY = tipBottom.y
        )
    )

    // Glowing vertical energy fissure along the central ridge
    drawLine(
        Brush.verticalGradient(
            listOf(runeTint.copy(alpha = 0.55f), runeTint.copy(alpha = 0.12f), Color.Transparent),
            startY = peak.y,
            endY = tipBottom.y
        ),
        peak,
        tipBottom,
        strokeWidth = strokeWidth * 1.15f
    )
}
