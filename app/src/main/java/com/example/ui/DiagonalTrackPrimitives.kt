package com.example.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import com.example.core.IsometricTrackGenerator
import com.example.core.ProjectedTrackPoint
import com.example.core.TrackAxis
import com.example.core.TrackLinkStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

internal enum class MapNodeVisualState {
    COMPLETED,
    SELECTED,
    UNLOCKED,
    LOCKED
}

internal data class RenderedTrackNode(
    val indexInWorld: Int,
    val levelId: Int,
    val state: MapNodeVisualState,
    val stepAxisFromPrev: TrackAxis,
    val linkFromPrev: TrackLinkStyle,
    val hasVerticalLadder: Boolean,
    val projected: ProjectedTrackPoint
)

private data class AmbientDustSpec(
    val xFraction: Float,
    val yFraction: Float,
    val radiusScale: Float,
    val alpha: Float,
    val phase: Float
)

private val TrackAmbientDust = List(34) { i ->
    AmbientDustSpec(
        xFraction = 0.05f + (((i * 31 + 17) % 100) / 100f) * 0.90f,
        yFraction = 0.08f + (((i * 53 + 13) % 100) / 100f) * 0.84f,
        radiusScale = 0.015f + (i % 3) * 0.009f,
        alpha = 0.16f + (i % 4) * 0.065f,
        phase = i * 0.81f
    )
}

internal fun createIsoDiamond(center: Offset, rx: Float, ry: Float): Path = Path().apply {
    moveTo(center.x, center.y - ry)
    lineTo(center.x + rx, center.y)
    lineTo(center.x, center.y + ry)
    lineTo(center.x - rx, center.y)
    close()
}

internal fun evalQuadBezier(p0: Offset, p1: Offset, p2: Offset, t: Float): Offset {
    val u = 1f - t
    return Offset(
        u * u * p0.x + 2f * u * t * p1.x + t * t * p2.x,
        u * u * p0.y + 2f * u * t * p1.y + t * t * p2.y
    )
}

/**
 * Exact diamond face edge midpoint for clean edge-to-edge architectural attachments
 * (never cutting across diamond centers or level numerals).
 */
internal fun diamondEdgeMidpoint(
    center: Offset,
    rx: Float,
    ry: Float,
    axis: TrackAxis,
    outgoing: Boolean
): Offset = when (axis) {
    TrackAxis.AXIS_A_UP_RIGHT -> if (outgoing) {
        Offset(center.x + rx * 0.48f, center.y - ry * 0.48f)
    } else {
        Offset(center.x - rx * 0.48f, center.y + ry * 0.48f)
    }
    TrackAxis.AXIS_B_UP_LEFT -> if (outgoing) {
        Offset(center.x - rx * 0.48f, center.y - ry * 0.48f)
    } else {
        Offset(center.x + rx * 0.48f, center.y + ry * 0.48f)
    }
    TrackAxis.AXIS_B_DOWN_RIGHT -> if (outgoing) {
        Offset(center.x + rx * 0.48f, center.y + ry * 0.48f)
    } else {
        Offset(center.x - rx * 0.48f, center.y - ry * 0.48f)
    }
    TrackAxis.NONE -> center
}

/**
 * Returns the half-width vector strictly parallel to the diamond face edge for a given isometric axis.
 * Using this vector ensures every stair tread and holographic bridge rib stays 100% aligned with
 * the 30° isometric architecture.
 */
internal fun diamondEdgeHalfVector(
    rx: Float,
    ry: Float,
    axis: TrackAxis,
    widthRatio: Float = 0.34f
): Offset = when (axis) {
    TrackAxis.AXIS_A_UP_RIGHT -> Offset(rx * widthRatio, ry * widthRatio)
    TrackAxis.AXIS_B_UP_LEFT, TrackAxis.AXIS_B_DOWN_RIGHT -> Offset(rx * widthRatio, -ry * widthRatio)
    TrackAxis.NONE -> Offset(rx * widthRatio, 0f)
}

internal fun DrawScope.drawTrackAmbientParticles(
    w: Float,
    h: Float,
    baseRx: Float,
    flowPhase: Float,
    tint: Color
) {
    TrackAmbientDust.forEach { mote ->
        val progress = ((mote.yFraction - flowPhase * 0.18f) % 1f + 1f) % 1f
        val sway = sin((flowPhase * 2f * PI + mote.phase).toDouble()).toFloat() * (baseRx * 0.14f)
        val cx = w * mote.xFraction + sway
        val cy = h * progress
        val edgeFade = sin(progress * PI).toFloat().coerceIn(0f, 1f)
        val a = mote.alpha * edgeFade
        if (a > 0.01f) {
            val r = (baseRx * mote.radiusScale).coerceAtLeast(1.1f)
            drawCircle(tint.copy(alpha = a * 0.40f), radius = r * 2.5f, center = Offset(cx, cy))
            drawCircle(Color.White.copy(alpha = a), radius = r, center = Offset(cx, cy))
        }
    }
}

internal fun DrawScope.drawBeveledCapAlpha(
    center: Offset,
    rx: Float,
    ry: Float,
    capDepth: Float,
    topColorStart: Color,
    topColorEnd: Color,
    leftLipColor: Color,
    rightLipColor: Color,
    rimColor: Color,
    rimWidth: Float,
    alpha: Float,
    innerSpecular: Boolean = false
) {
    if (alpha <= 0.01f) return

    // Deep front-left & front-right chamfered slab lips
    val leftLip = Path().apply {
        moveTo(center.x - rx, center.y)
        lineTo(center.x, center.y + ry)
        lineTo(center.x, center.y + ry + capDepth)
        lineTo(center.x - rx, center.y + capDepth)
        close()
    }
    val rightLip = Path().apply {
        moveTo(center.x + rx, center.y)
        lineTo(center.x, center.y + ry)
        lineTo(center.x, center.y + ry + capDepth)
        lineTo(center.x + rx, center.y + capDepth)
        close()
    }
    drawPath(leftLip, leftLipColor.copy(alpha = leftLipColor.alpha * alpha))
    drawPath(rightLip, rightLipColor.copy(alpha = rightLipColor.alpha * alpha))

    // Crisp bottom lip corner highlight ridge
    drawLine(
        color = rimColor.copy(alpha = rimColor.alpha * 0.65f * alpha),
        start = Offset(center.x, center.y + ry),
        end = Offset(center.x, center.y + ry + capDepth),
        strokeWidth = (rimWidth * 0.72f).coerceAtLeast(1.2f)
    )

    // Luminous beveled top diamond face
    val topDiamond = createIsoDiamond(center, rx, ry)
    drawPath(
        path = topDiamond,
        brush = Brush.linearGradient(
            colors = listOf(
                topColorStart.copy(alpha = topColorStart.alpha * alpha),
                topColorEnd.copy(alpha = topColorEnd.alpha * alpha)
            ),
            start = Offset(center.x - rx * 0.85f, center.y - ry * 0.85f),
            end = Offset(center.x + rx * 0.85f, center.y + ry * 0.85f)
        )
    )

    // Subtle inset architectural bezel ring inside top diamond
    drawPath(
        path = createIsoDiamond(center, rx * 0.80f, ry * 0.80f),
        color = if (innerSpecular) {
            Color.White.copy(alpha = 0.34f * alpha)
        } else {
            rimColor.copy(alpha = 0.20f * alpha)
        },
        style = Stroke(width = (rx * 0.022f).coerceAtLeast(1.0f))
    )

    drawPath(
        path = topDiamond,
        color = rimColor.copy(alpha = rimColor.alpha * alpha),
        style = Stroke(width = rimWidth, join = StrokeJoin.Round)
    )
}

/**
 * True 3D extruded isometric staircase aligned strictly to the diamond face edges:
 * renders an angled structural side-stringer shadow wall, recessed deck, individual extruded
 * dark risers + lit horizontal treads, and twin isometric handrails.
 */
internal fun DrawScope.drawIsoStaircase3DAlpha(
    p1: Offset,
    p2: Offset,
    edgeHalf: Offset,
    avgRx: Float,
    treadColor: Color,
    riserColor: Color,
    railColor: Color,
    stringerColor: Color,
    alpha: Float,
    glowTint: Color? = null
) {
    if (alpha <= 0.01f) return
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val stringerDepth = avgRx * 0.24f

    // Pick whichever rail sits lower on screen for the visible 3D front structural side wall
    val frontSign = if (edgeHalf.y >= 0f) 1f else -1f
    val f1 = Offset(p1.x + edgeHalf.x * frontSign, p1.y + edgeHalf.y * frontSign)
    val f2 = Offset(p2.x + edgeHalf.x * frontSign, p2.y + edgeHalf.y * frontSign)
    val b1 = Offset(p1.x - edgeHalf.x * frontSign, p1.y - edgeHalf.y * frontSign)
    val b2 = Offset(p2.x - edgeHalf.x * frontSign, p2.y - edgeHalf.y * frontSign)

    // 1. Thick 3D Underside Structural Side Wall
    val sideWall = Path().apply {
        moveTo(f1.x, f1.y)
        lineTo(f2.x, f2.y)
        lineTo(f2.x, f2.y + stringerDepth)
        lineTo(f1.x, f1.y + stringerDepth)
        close()
    }
    drawPath(sideWall, stringerColor.copy(alpha = 0.94f * alpha))

    // 2. Dark Stair Bed Deck
    val deck = Path().apply {
        moveTo(f1.x, f1.y)
        lineTo(f2.x, f2.y)
        lineTo(b2.x, b2.y)
        lineTo(b1.x, b1.y)
        close()
    }
    drawPath(deck, riserColor.copy(alpha = 0.92f * alpha))

    // 3. Individual Extruded 3D Steps (parallel to exact diamond edge!)
    val steps = 10
    val treadStroke = (avgRx * 0.048f).coerceAtLeast(1.8f)
    val riserDrop = (avgRx * 0.042f).coerceAtLeast(1.6f)
    for (s in 1 until steps) {
        val t = s.toFloat() / steps
        val cx = p1.x + dx * t
        val cy = p1.y + dy * t
        val leftPt = Offset(cx - edgeHalf.x * 0.90f, cy - edgeHalf.y * 0.90f)
        val rightPt = Offset(cx + edgeHalf.x * 0.90f, cy + edgeHalf.y * 0.90f)

        // Vertical front riser shadow just below tread
        drawLine(
            color = stringerColor.copy(alpha = 0.85f * alpha),
            start = Offset(leftPt.x, leftPt.y + riserDrop),
            end = Offset(rightPt.x, rightPt.y + riserDrop),
            strokeWidth = treadStroke * 0.85f,
            cap = StrokeCap.Butt
        )
        // Lit horizontal top tread face
        drawLine(
            color = treadColor.copy(alpha = treadColor.alpha * alpha),
            start = leftPt,
            end = rightPt,
            strokeWidth = treadStroke,
            cap = StrokeCap.Round
        )
    }

    // 4. Twin Isometric Handrails with Bright Upper Specular Edge
    val railStroke = (avgRx * 0.046f).coerceAtLeast(1.8f)
    drawLine(
        color = railColor.copy(alpha = 0.92f * alpha),
        start = b1,
        end = b2,
        strokeWidth = railStroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = railColor.copy(alpha = 0.98f * alpha),
        start = f1,
        end = f2,
        strokeWidth = railStroke * 1.12f,
        cap = StrokeCap.Round
    )
    // Lower stringer edge accent
    drawLine(
        color = Color(0xFF070D19).copy(alpha = 0.85f * alpha),
        start = Offset(f1.x, f1.y + stringerDepth),
        end = Offset(f2.x, f2.y + stringerDepth),
        strokeWidth = (avgRx * 0.025f).coerceAtLeast(1.0f)
    )

    if (glowTint != null) {
        drawLine(
            color = glowTint.copy(alpha = 0.24f * alpha),
            start = p1,
            end = p2,
            strokeWidth = avgRx * 0.42f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Glowing translucent isometric holographic bridge spanning edge-to-edge between diamond faces
 * with luminous outer force-beams, isometric cross-mesh ribs, and animated light pulse.
 */
internal fun DrawScope.drawHoloBridge3DAlpha(
    p1: Offset,
    p2: Offset,
    edgeHalf: Offset,
    avgRx: Float,
    color: Color,
    flowPhase: Float,
    alpha: Float
) {
    if (alpha <= 0.01f) return
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y

    val s1 = Offset(p1.x + edgeHalf.x, p1.y + edgeHalf.y)
    val s2 = Offset(p2.x + edgeHalf.x, p2.y + edgeHalf.y)
    val t1 = Offset(p1.x - edgeHalf.x, p1.y - edgeHalf.y)
    val t2 = Offset(p2.x - edgeHalf.x, p2.y - edgeHalf.y)

    // Wide ambient holographic bloom beneath bridge
    drawLine(
        color = color.copy(alpha = 0.24f * alpha),
        start = p1,
        end = p2,
        strokeWidth = avgRx * 0.95f,
        cap = StrokeCap.Round
    )

    // Translucent energy bridge deck
    val poly = Path().apply {
        moveTo(s1.x, s1.y)
        lineTo(s2.x, s2.y)
        lineTo(t2.x, t2.y)
        lineTo(t1.x, t1.y)
        close()
    }
    drawPath(
        path = poly,
        brush = Brush.linearGradient(
            colors = listOf(
                color.copy(alpha = 0.22f * alpha),
                color.copy(alpha = 0.52f * alpha),
                color.copy(alpha = 0.24f * alpha)
            ),
            start = p1,
            end = p2
        )
    )

    // Holographic lattice cross-ribs aligned strictly to diamond edge
    val ribStroke = (avgRx * 0.028f).coerceAtLeast(1.2f)
    val ribs = 8
    for (r in 1 until ribs) {
        val frac = r.toFloat() / ribs
        val cx = p1.x + dx * frac
        val cy = p1.y + dy * frac
        val pulseBoost = (1f - abs(frac - flowPhase) * 3.0f).coerceIn(0f, 1f)
        drawLine(
            color = lerp(color, Color.White, pulseBoost * 0.78f).copy(alpha = (0.48f + pulseBoost * 0.45f) * alpha),
            start = Offset(cx + edgeHalf.x, cy + edgeHalf.y),
            end = Offset(cx - edgeHalf.x, cy - edgeHalf.y),
            strokeWidth = ribStroke
        )
    }

    // Subtle longitudinal holographic center energy rails
    val railStroke = (avgRx * 0.042f).coerceAtLeast(1.8f)
    drawLine(Color.White.copy(alpha = 0.82f * alpha), s1, s2, strokeWidth = railStroke, cap = StrokeCap.Round)
    drawLine(color.copy(alpha = 0.95f * alpha), t1, t2, strokeWidth = railStroke, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.42f * alpha), p1, p2, strokeWidth = ribStroke * 0.9f)
}

/**
 * Tall pale-stone Echo Beacon Side-Monument crowned with a luminous glowing Cyan Cube
 * (matching the iconic hero side pillar in the reference artwork).
 */
internal fun DrawScope.drawEchoBeaconPillarAlpha(
    center: Offset,
    canvasHeight: Float,
    rx: Float,
    floatPhase: Float,
    alpha: Float
) {
    if (alpha <= 0.02f) return
    val ry = rx * IsometricTrackGenerator.ISO_Y_RATIO
    val capDepth = ry * 0.46f
    val collarH = ry * 0.30f
    val shaftInset = rx * 0.20f
    val bottomY = (center.y + ry + capDepth + canvasHeight * 0.50f).coerceAtMost(canvasHeight + 8f)

    val leftTop = Offset(center.x - rx + shaftInset, center.y + capDepth + collarH * 0.4f)
    val midTop = Offset(center.x, center.y + ry + capDepth + collarH)
    val rightTop = Offset(center.x + rx - shaftInset, center.y + capDepth + collarH * 0.4f)

    // Left lit white-marble shaft face
    drawPath(
        Path().apply {
            moveTo(leftTop.x, leftTop.y)
            lineTo(midTop.x, midTop.y)
            lineTo(midTop.x, bottomY)
            lineTo(leftTop.x, bottomY)
            close()
        },
        Brush.verticalGradient(
            0.0f to Color(0xFFDBEAF8).copy(alpha = 0.96f * alpha),
            0.55f to Color(0xFF708CAD).copy(alpha = 0.72f * alpha),
            1.0f to Color.Transparent,
            startY = midTop.y,
            endY = bottomY
        )
    )
    // Right shaded cool-slate marble face
    drawPath(
        Path().apply {
            moveTo(midTop.x, midTop.y)
            lineTo(rightTop.x, rightTop.y)
            lineTo(rightTop.x, bottomY)
            lineTo(midTop.x, bottomY)
            close()
        },
        Brush.verticalGradient(
            0.0f to Color(0xFF7B95B5).copy(alpha = 0.94f * alpha),
            0.55f to Color(0xFF2C4261).copy(alpha = 0.65f * alpha),
            1.0f to Color.Transparent,
            startY = midTop.y,
            endY = bottomY
        )
    )
    // Recessed vertical flute grooves
    val fluteW = (rx * 0.042f).coerceAtLeast(1.4f)
    for (f in listOf(0.36f, 0.68f)) {
        val lx = leftTop.x + (midTop.x - leftTop.x) * f
        val ly = leftTop.y + (midTop.y - leftTop.y) * f
        drawLine(
            Brush.verticalGradient(listOf(Color(0xFF476385).copy(alpha = 0.45f * alpha), Color.Transparent), ly, bottomY),
            Offset(lx, ly),
            Offset(lx, bottomY),
            strokeWidth = fluteW
        )
        val rxP = midTop.x + (rightTop.x - midTop.x) * f
        val ryP = midTop.y + (rightTop.y - midTop.y) * f
        drawLine(
            Brush.verticalGradient(listOf(Color(0xFF132238).copy(alpha = 0.50f * alpha), Color.Transparent), ryP, bottomY),
            Offset(rxP, ryP),
            Offset(rxP, bottomY),
            strokeWidth = fluteW
        )
    }

    // Overhanging capital collar + deep under-cap cast shadow
    val collarRx = rx * 0.90f
    val collarRy = ry * 0.90f
    val collarC = Offset(center.x, center.y + capDepth * 0.86f)
    drawPath(
        Path().apply {
            moveTo(collarC.x - collarRx, collarC.y)
            lineTo(collarC.x, collarC.y + collarRy)
            lineTo(collarC.x, collarC.y + collarRy + collarH)
            lineTo(collarC.x - collarRx, collarC.y + collarH)
            close()
        },
        Color(0xFF536E8F).copy(alpha = 0.95f * alpha)
    )
    drawPath(
        Path().apply {
            moveTo(collarC.x + collarRx, collarC.y)
            lineTo(collarC.x, collarC.y + collarRy)
            lineTo(collarC.x, collarC.y + collarRy + collarH)
            lineTo(collarC.x + collarRx, collarC.y + collarH)
            close()
        },
        Color(0xFF283C59).copy(alpha = 0.95f * alpha)
    )

    drawBeveledCapAlpha(
        center = center,
        rx = rx,
        ry = ry,
        capDepth = capDepth,
        topColorStart = Color(0xFFF2FAFF),
        topColorEnd = Color(0xFFB3D2EB),
        leftLipColor = Color(0xFFA9C4DE),
        rightLipColor = Color(0xFF607B9C),
        rimColor = Color.White.copy(alpha = 0.92f),
        rimWidth = (rx * 0.040f).coerceAtLeast(1.6f),
        alpha = alpha,
        innerSpecular = true
    )

    // Large Luminous Cyan Echo Beacon Cube floating above the white pedestal
    val bob = sin((floatPhase * 2f * PI).toDouble()).toFloat() * (ry * 0.14f)
    val cubeCenter = Offset(center.x, center.y - ry * 1.12f + bob)
    drawCircle(
        brush = Brush.radialGradient(
            0.0f to Color(0xFF3EF2FF).copy(alpha = 0.62f * alpha),
            0.42f to Color(0xFF22D4FF).copy(alpha = 0.22f * alpha),
            1.0f to Color.Transparent,
            center = cubeCenter,
            radius = rx * 2.25f
        ),
        center = cubeCenter,
        radius = rx * 2.25f
    )
    drawIsoCubeAlpha(
        center = cubeCenter,
        radius = rx * 0.52f,
        topColor = Color(0xFFF0FFFF),
        leftColor = Color(0xFF54F4FF),
        rightColor = Color(0xFF0AA8D6),
        edgeColor = Color.White,
        alpha = alpha,
        coreGlowColor = Color.White
    )
}

/**
 * Complementary lower foreground white terrace pillar descending from milestone pillars
 * with a crisp vertical steel ladder (matching the lower-right white terrace in the reference).
 */
internal fun DrawScope.drawLowerTerracePillarAlpha(
    center: Offset,
    canvasHeight: Float,
    rx: Float,
    alpha: Float
) {
    if (alpha <= 0.02f) return
    val ry = rx * IsometricTrackGenerator.ISO_Y_RATIO
    val capDepth = ry * 0.48f
    val shaftInset = rx * 0.18f
    val bottomY = (center.y + ry + capDepth + canvasHeight * 0.36f).coerceAtMost(canvasHeight + 8f)

    val leftTop = Offset(center.x - rx + shaftInset, center.y + capDepth * 0.8f)
    val midTop = Offset(center.x, center.y + ry + capDepth)
    val rightTop = Offset(center.x + rx - shaftInset, center.y + capDepth * 0.8f)

    drawPath(
        Path().apply {
            moveTo(leftTop.x, leftTop.y)
            lineTo(midTop.x, midTop.y)
            lineTo(midTop.x, bottomY)
            lineTo(leftTop.x, bottomY)
            close()
        },
        Brush.verticalGradient(
            listOf(Color(0xFF8CA3BF).copy(alpha = 0.92f * alpha), Color(0xFF2C3F59).copy(alpha = 0.55f * alpha), Color.Transparent),
            startY = midTop.y,
            endY = bottomY
        )
    )
    drawPath(
        Path().apply {
            moveTo(midTop.x, midTop.y)
            lineTo(rightTop.x, rightTop.y)
            lineTo(rightTop.x, bottomY)
            lineTo(midTop.x, bottomY)
            close()
        },
        Brush.verticalGradient(
            listOf(Color(0xFF4E6582).copy(alpha = 0.92f * alpha), Color(0xFF19263B).copy(alpha = 0.45f * alpha), Color.Transparent),
            startY = midTop.y,
            endY = bottomY
        )
    )

    // Crisp vertical steel ladder hugging left face
    drawColumnVerticalLadderAlpha(
        center = center,
        rx = rx,
        ry = ry,
        canvasHeight = canvasHeight,
        tint = Color(0xFF7D9AC2),
        alpha = alpha
    )

    drawBeveledCapAlpha(
        center = center,
        rx = rx,
        ry = ry,
        capDepth = capDepth,
        topColorStart = Color(0xFFE6F0FA),
        topColorEnd = Color(0xFFB3C7DE),
        leftLipColor = Color(0xFF93ABC7),
        rightLipColor = Color(0xFF536A87),
        rimColor = Color.White.copy(alpha = 0.82f),
        rimWidth = (rx * 0.036f).coerceAtLeast(1.4f),
        alpha = alpha
    )
}

internal fun DrawScope.drawColumnVerticalLadderAlpha(
    center: Offset,
    rx: Float,
    ry: Float,
    canvasHeight: Float,
    tint: Color,
    alpha: Float
) {
    val railStroke = (rx * 0.040f).coerceAtLeast(1.5f)
    val rungStroke = (rx * 0.032f).coerceAtLeast(1.2f)
    val ladderX = center.x - rx * 0.62f
    val ladderW = rx * 0.28f
    val ladderTop = center.y + ry * 0.72f
    val ladderBot = (ladderTop + rx * 3.1f).coerceAtMost(canvasHeight + 4f)
    val isoDropY = ladderW * IsometricTrackGenerator.ISO_Y_RATIO

    // Subtle dark drop shadow behind ladder rails
    drawLine(Color(0xFF040914).copy(alpha = 0.55f * alpha), Offset(ladderX + 2f, ladderTop), Offset(ladderX + 2f, ladderBot), railStroke * 1.3f)
    drawLine(Color(0xFF040914).copy(alpha = 0.55f * alpha), Offset(ladderX + ladderW + 2f, ladderTop + isoDropY), Offset(ladderX + ladderW + 2f, ladderBot + isoDropY), railStroke * 1.3f)

    // Twin steel rails
    val col = tint.copy(alpha = 0.88f * alpha)
    drawLine(col, Offset(ladderX, ladderTop), Offset(ladderX, ladderBot), railStroke)
    drawLine(col, Offset(ladderX + ladderW, ladderTop + isoDropY), Offset(ladderX + ladderW, ladderBot + isoDropY), railStroke)

    val rungs = 9
    val step = (ladderBot - ladderTop) / rungs
    for (r in 1 until rungs) {
        val y = ladderTop + r * step
        val fade = (1f - (r.toFloat() / rungs) * 0.72f).coerceIn(0.15f, 1f)
        drawLine(col.copy(alpha = col.alpha * fade), Offset(ladderX, y), Offset(ladderX + ladderW, y + isoDropY), rungStroke)
    }
}

internal fun DrawScope.drawHeroCubesAlpha(
    center: Offset,
    rx: Float,
    ry: Float,
    hoverOffset: Float,
    worldId: Int,
    alpha: Float
) {
    if (alpha <= 0.01f) return
    val playerSize = rx * 0.34f
    val shadowSize = rx * 0.30f
    val playerBase = Offset(center.x - rx * 0.16f, center.y - ry * 0.26f)
    val shadowBase = Offset(center.x + rx * 0.30f, center.y - ry * 0.52f)

    scale(scaleX = 1f, scaleY = 0.55f, pivot = playerBase) {
        drawCircle(Color(0xFF030812).copy(alpha = 0.40f * alpha), radius = playerSize * 0.85f, center = playerBase)
    }
    scale(scaleX = 1f, scaleY = 0.55f, pivot = shadowBase) {
        drawCircle(Color(0xFF060312).copy(alpha = 0.42f * alpha), radius = shadowSize * 0.85f, center = shadowBase)
    }

    val playerPos = Offset(playerBase.x, center.y - ry * 1.04f + hoverOffset)
    val shadowPos = Offset(shadowBase.x, center.y - ry * 1.34f - hoverOffset * 0.72f)
    val auraTint = if (worldId == 2) Color(0xFFFFD166) else Color(0xFF3BF4FF)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(auraTint.copy(alpha = 0.44f * alpha), Color.Transparent),
            center = Offset(center.x, center.y - ry * 1.15f),
            radius = rx * 1.35f
        ),
        center = Offset(center.x, center.y - ry * 1.15f),
        radius = rx * 1.35f
    )

    drawIsoCubeAlpha(
        center = shadowPos,
        radius = shadowSize,
        topColor = Color(0xFF48297A),
        leftColor = Color(0xFF26144A),
        rightColor = Color(0xFF120826),
        edgeColor = Color(0xFFD28CFF),
        alpha = alpha,
        coreGlowColor = Color(0xFFA855F7)
    )
    drawIsoCubeAlpha(
        center = playerPos,
        radius = playerSize,
        topColor = Color(0xFFE6FFFF),
        leftColor = Color(0xFF42F0FF),
        rightColor = Color(0xFF00A2D4),
        edgeColor = Color(0xFFF6FFFF),
        alpha = alpha,
        coreGlowColor = Color.White
    )
}

internal fun DrawScope.drawIsoCubeAlpha(
    center: Offset,
    radius: Float,
    topColor: Color,
    leftColor: Color,
    rightColor: Color,
    edgeColor: Color,
    alpha: Float,
    coreGlowColor: Color? = null
) {
    val dx = radius * 0.90f
    val dy = radius * IsometricTrackGenerator.ISO_Y_RATIO * 0.90f
    val h = radius * 1.00f
    val edgeW = (radius * 0.085f).coerceAtLeast(1.2f)

    val topFace = Path().apply {
        moveTo(center.x, center.y - dy - h * 0.45f)
        lineTo(center.x + dx, center.y - h * 0.45f)
        lineTo(center.x, center.y + dy - h * 0.45f)
        lineTo(center.x - dx, center.y - h * 0.45f)
        close()
    }
    val leftFace = Path().apply {
        moveTo(center.x - dx, center.y - h * 0.45f)
        lineTo(center.x, center.y + dy - h * 0.45f)
        lineTo(center.x, center.y + dy + h * 0.55f)
        lineTo(center.x - dx, center.y + h * 0.55f)
        close()
    }
    val rightFace = Path().apply {
        moveTo(center.x + dx, center.y - h * 0.45f)
        lineTo(center.x, center.y + dy - h * 0.45f)
        lineTo(center.x, center.y + dy + h * 0.55f)
        lineTo(center.x + dx, center.y + h * 0.55f)
        close()
    }

    drawPath(leftFace, leftColor.copy(alpha = leftColor.alpha * alpha))
    drawPath(rightFace, rightColor.copy(alpha = rightColor.alpha * alpha))
    drawPath(topFace, topColor.copy(alpha = topColor.alpha * alpha))

    if (coreGlowColor != null) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(coreGlowColor.copy(alpha = 0.45f * alpha), Color.Transparent),
                center = Offset(center.x, center.y - h * 0.05f),
                radius = radius * 0.78f
            ),
            center = Offset(center.x, center.y - h * 0.05f),
            radius = radius * 0.78f
        )
    }

    drawPath(topFace, edgeColor.copy(alpha = 0.94f * alpha), style = Stroke(width = edgeW, join = StrokeJoin.Round))
    drawPath(leftFace, edgeColor.copy(alpha = 0.56f * alpha), style = Stroke(width = edgeW * 0.78f, join = StrokeJoin.Round))
    drawPath(rightFace, edgeColor.copy(alpha = 0.56f * alpha), style = Stroke(width = edgeW * 0.78f, join = StrokeJoin.Round))
}

internal fun DrawScope.drawCheckmarkAlpha(
    center: Offset,
    scalePx: Float,
    tint: Color,
    alpha: Float
) {
    if (alpha <= 0.01f) return
    val path = Path().apply {
        moveTo(center.x - scalePx * 0.76f, center.y - scalePx * 0.02f)
        lineTo(center.x - scalePx * 0.16f, center.y + scalePx * 0.58f)
        lineTo(center.x + scalePx * 0.88f, center.y - scalePx * 0.66f)
    }
    drawPath(
        path = path,
        color = tint.copy(alpha = 0.40f * alpha),
        style = Stroke(width = (scalePx * 0.72f).coerceAtLeast(4.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = path,
        color = lerp(tint, Color.White, 0.25f).copy(alpha = alpha),
        style = Stroke(width = (scalePx * 0.30f).coerceAtLeast(2.2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/**
 * Luminous violet/magenta neon padlock matching the reference artwork's glowing purple locks.
 */
internal fun DrawScope.drawNeonPadlockAlpha(
    center: Offset,
    scalePx: Float,
    tint: Color,
    alpha: Float
) {
    if (alpha <= 0.01f) return
    val bodyW = scalePx * 1.48f
    val bodyH = scalePx * 1.12f
    val bodyTop = center.y - bodyH * 0.16f
    val shackleR = bodyW * 0.31f
    val strokeW = (scalePx * 0.19f).coerceAtLeast(1.6f)

    // Soft neon bloom aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(tint.copy(alpha = 0.42f * alpha), tint.copy(alpha = 0.12f * alpha), Color.Transparent),
            center = center,
            radius = scalePx * 1.95f
        ),
        center = center,
        radius = scalePx * 1.95f
    )

    val shacklePath = Path().apply {
        moveTo(center.x - shackleR, bodyTop + 1f)
        lineTo(center.x - shackleR, bodyTop - shackleR * 0.68f)
        arcTo(
            rect = Rect(
                left = center.x - shackleR,
                top = bodyTop - shackleR * 1.68f,
                right = center.x + shackleR,
                bottom = bodyTop + shackleR * 0.32f
            ),
            startAngleDegrees = 180f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false
        )
        lineTo(center.x + shackleR, bodyTop + 1f)
    }
    drawPath(shacklePath, tint.copy(alpha = 0.94f * alpha), style = Stroke(width = strokeW * 1.05f, cap = StrokeCap.Round))

    drawRoundRect(
        color = Color(0xFF140D29).copy(alpha = 0.92f * alpha),
        topLeft = Offset(center.x - bodyW * 0.5f, bodyTop),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(scalePx * 0.28f, scalePx * 0.28f)
    )
    drawRoundRect(
        color = lerp(tint, Color.White, 0.20f).copy(alpha = 0.95f * alpha),
        topLeft = Offset(center.x - bodyW * 0.5f, bodyTop),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(scalePx * 0.28f, scalePx * 0.28f),
        style = Stroke(width = strokeW)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.95f * alpha),
        radius = (scalePx * 0.17f).coerceAtLeast(1.8f),
        center = Offset(center.x, bodyTop + bodyH * 0.48f)
    )
}
