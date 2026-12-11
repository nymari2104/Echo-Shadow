package com.example.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private data class CosmicOrbitSpec(
    val rx: Float,
    val ry: Float,
    val offX: Float,
    val offY: Float,
    val color: Color,
    val strokePx: Float
)

/**
 * 2.5D Isometric Architectural Backdrop Renderer for Level Select:
 * - World 1: Composes deep midnight-indigo sky + volumetric cyan chasm mist + the custom isometric
 *   Victorian Clocktower, Steel Truss Scaffolding Tower, and Gothic Belltower Citadel layered with
 *   multi-plane parallax drift and live pulsing clockface/lancet illumination.
 * - World 2: Composes deep cosmic violet nebula sky + subtle astrolabe rings + the custom floating
 *   Quantum Portal Ring Island, Quantum Floor Pad Island (linked by live animated quantum arc VFX),
 *   Ruined Crystal Archway Monolith, and Tall Crystal Spire Monolith with zero-gravity hover & parallax.
 */
internal fun DrawScope.drawIsometricWorldBackdrop(
    worldId: Int,
    world1Assets: World1MapAssets?,
    world2Assets: World2MapAssets?,
    scrollFraction: Float,
    flowPhase: Float,
    backdropAlpha: Float = 1f
) {
    val w = size.width
    val h = size.height
    if (w <= 4f || h <= 4f) return

    if (worldId == 1) {
        drawWorld1ArchitecturalBackdrop(
            w1 = world1Assets,
            scrollFraction = scrollFraction,
            flowPhase = flowPhase,
            revealAlpha = backdropAlpha.coerceIn(0f, 1f)
        )
    } else {
        drawWorld2CosmicBackdrop(
            w2 = world2Assets,
            scrollFraction = scrollFraction,
            flowPhase = flowPhase,
            revealAlpha = backdropAlpha.coerceIn(0f, 1f)
        )
    }
}

private fun DrawScope.drawWorld2CosmicBackdrop(
    w2: World2MapAssets?,
    scrollFraction: Float,
    flowPhase: Float,
    revealAlpha: Float
) {
    val w = size.width
    val h = size.height
    val drift = (0.5f - scrollFraction)
    val pulse = 0.5f + 0.5f * sin((flowPhase * 2f * PI).toDouble()).toFloat()

    // 1. Deep cosmic void-to-amethyst nebula base gradient
    drawRect(
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF04020F),
                0.34f to Color(0xFF0C0626),
                0.68f to Color(0xFF150A36),
                1.00f to Color(0xFF07041A)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        ),
        size = size
    )

    // 2. Soft diagonal cosmic nebula washes behind the floating crystal progression track
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF7B3DF2).copy(alpha = 0.22f + pulse * 0.04f),
                0.45f to Color(0xFF3E1885).copy(alpha = 0.14f),
                1.00f to Color.Transparent
            ),
            center = Offset(w * 0.48f + drift * w * 0.03f, h * 0.52f),
            radius = max(w, h) * 0.54f
        ),
        center = Offset(w * 0.48f + drift * w * 0.03f, h * 0.52f),
        radius = max(w, h) * 0.54f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFFC45BFF).copy(alpha = 0.14f),
                0.50f to Color(0xFF4F1D9E).copy(alpha = 0.07f),
                1.00f to Color.Transparent
            ),
            center = Offset(w * 0.22f + drift * w * 0.02f, h * 0.28f),
            radius = w * 0.34f
        ),
        center = Offset(w * 0.22f + drift * w * 0.02f, h * 0.28f),
        radius = w * 0.34f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF28B8E8).copy(alpha = 0.11f),
                0.55f to Color(0xFF173A6B).copy(alpha = 0.05f),
                1.00f to Color.Transparent
            ),
            center = Offset(w * 0.84f, h * 0.20f),
            radius = w * 0.32f
        ),
        center = Offset(w * 0.84f, h * 0.20f),
        radius = w * 0.32f
    )

    // 2b. Iconic Cosmic Astrolabe Dial, Celestial Crosshairs & Tilted Concentric Orbital Rings
    val px = (w / 1080f).coerceIn(0.85f, 2.4f)
    val astroCenter = Offset(w * 0.50f + drift * w * 0.016f, h * 0.50f)
    val outerDialR = w * 0.445f

    // Delicate celestial coordinate crosshair axes fading cleanly toward screen edges
    drawLine(
        brush = Brush.verticalGradient(
            0.00f to Color(0xFFB596FF).copy(alpha = 0.05f),
            0.22f to Color(0xFFB596FF).copy(alpha = 0.16f),
            0.50f to Color(0xFFD6C2FF).copy(alpha = 0.22f),
            0.78f to Color(0xFFB596FF).copy(alpha = 0.16f),
            1.00f to Color(0xFFB596FF).copy(alpha = 0.05f)
        ),
        start = Offset(astroCenter.x, 0f),
        end = Offset(astroCenter.x, h),
        strokeWidth = 1.15f * px
    )
    drawLine(
        brush = Brush.horizontalGradient(
            0.00f to Color(0xFFB596FF).copy(alpha = 0.05f),
            0.16f to Color(0xFFB596FF).copy(alpha = 0.15f),
            0.50f to Color(0xFFD6C2FF).copy(alpha = 0.21f),
            0.84f to Color(0xFFB596FF).copy(alpha = 0.15f),
            1.00f to Color(0xFFB596FF).copy(alpha = 0.05f)
        ),
        start = Offset(0f, astroCenter.y),
        end = Offset(w, astroCenter.y),
        strokeWidth = 1.15f * px
    )

    // Grand outer circular astrolabe rings framing the cosmos
    drawCircle(
        color = Color(0xFFB896FF).copy(alpha = 0.20f),
        radius = outerDialR,
        center = astroCenter,
        style = Stroke(width = 1.45f * px)
    )
    drawCircle(
        color = Color(0xFF8EB8FF).copy(alpha = 0.10f),
        radius = outerDialR * 0.94f,
        center = astroCenter,
        style = Stroke(width = 1.0f * px)
    )

    // Tilted concentric planetary / quantum orbital ellipses matching the original World 2 celestial motif
    val orbitCenter = Offset(w * 0.51f + drift * w * 0.022f, h * 0.45f)
    val orbits = listOf(
        CosmicOrbitSpec(w * 0.295f, h * 0.255f, 0f, 0f, Color(0xFFA982FF).copy(alpha = 0.30f), 1.65f * px),
        CosmicOrbitSpec(w * 0.252f, h * 0.198f, w * 0.016f, -h * 0.022f, Color(0xFFCBB0FF).copy(alpha = 0.34f), 1.55f * px),
        CosmicOrbitSpec(w * 0.216f, h * 0.168f, w * 0.022f, -h * 0.032f, Color(0xFF9F7EFF).copy(alpha = 0.26f), 1.30f * px),
        CosmicOrbitSpec(w * 0.175f, h * 0.132f, w * 0.018f, -h * 0.036f, Color(0xFF88D4FF).copy(alpha = 0.24f), 1.20f * px)
    )
    rotate(degrees = -13.5f, pivot = orbitCenter) {
        // Soft ethereal halo behind main outer orbital ring
        drawOval(
            color = Color(0xFF8A5CFF).copy(alpha = 0.10f + pulse * 0.04f),
            topLeft = Offset(orbitCenter.x - w * 0.295f, orbitCenter.y - h * 0.255f),
            size = Size(w * 0.590f, h * 0.510f),
            style = Stroke(width = 6.5f * px)
        )
        orbits.forEach { o ->
            drawOval(
                color = o.color,
                topLeft = Offset(orbitCenter.x + o.offX - o.rx, orbitCenter.y + o.offY - o.ry),
                size = Size(o.rx * 2f, o.ry * 2f),
                style = Stroke(width = o.strokePx)
            )
        }
        // Slowly orbiting glowing starlight nodes gliding along two tilted ellipses
        val angle1 = flowPhase * 2.0 * PI
        val node1 = Offset(
            x = orbitCenter.x + (cos(angle1) * w * 0.295f).toFloat(),
            y = orbitCenter.y + (sin(angle1) * h * 0.255f).toFloat()
        )
        drawCircle(Color(0xFFCFA6FF).copy(alpha = 0.42f), radius = 6.0f * px, center = node1)
        drawCircle(Color.White.copy(alpha = 0.92f), radius = 2.2f * px, center = node1)

        val angle2 = -flowPhase * 2.0 * PI + 2.1
        val node2 = Offset(
            x = orbitCenter.x + w * 0.016f + (cos(angle2) * w * 0.252f).toFloat(),
            y = orbitCenter.y - h * 0.022f + (sin(angle2) * h * 0.198f).toFloat()
        )
        drawCircle(Color(0xFF8EE8FF).copy(alpha = 0.38f), radius = 5.2f * px, center = node2)
        drawCircle(Color.White.copy(alpha = 0.90f), radius = 1.9f * px, center = node2)
    }

    // Secondary subtly counter-tilted outer orbital ring for layered depth
    rotate(degrees = -6.0f, pivot = orbitCenter) {
        drawOval(
            color = Color(0xFFA788FF).copy(alpha = 0.20f),
            topLeft = Offset(orbitCenter.x - w * 0.278f, orbitCenter.y - h * 0.198f),
            size = Size(w * 0.556f, h * 0.396f),
            style = Stroke(width = 1.2f * px)
        )
    }

    // Crisp twinkling constellation star points clustered softly around the cosmic rings
    val starAnchors = arrayOf(
        Offset(0.50f, 0.37f), Offset(0.60f, 0.20f), Offset(0.57f, 0.29f),
        Offset(0.63f, 0.62f), Offset(0.51f, 0.57f), Offset(0.49f, 0.60f),
        Offset(0.36f, 0.56f), Offset(0.41f, 0.32f), Offset(0.71f, 0.33f),
        Offset(0.67f, 0.50f), Offset(0.44f, 0.70f), Offset(0.29f, 0.68f)
    )
    starAnchors.forEachIndexed { idx, pt ->
        val twinkle = 0.45f + 0.55f * sin((flowPhase * 2.0 * PI + idx * 1.15)).toFloat()
        val sp = Offset(w * pt.x + drift * w * 0.018f, h * pt.y)
        val starTint = if (idx % 3 == 0) Color(0xFF9BEAFF) else Color(0xFFD9BCFF)
        drawCircle(starTint.copy(alpha = 0.32f * twinkle), radius = (if (idx % 4 == 0) 5.0f else 3.4f) * px, center = sp)
        drawCircle(Color.White.copy(alpha = 0.88f * twinkle), radius = (if (idx % 4 == 0) 1.9f else 1.3f) * px, center = sp)
    }

    // 3. Floating Custom World 2 Cosmic Monoliths & Twin Quantum Portal Islands
    if (w2 != null && revealAlpha > 0.01f) {
        val bobA = sin((flowPhase * 2f * PI).toDouble()).toFloat() * h * 0.009f
        val bobB = sin((flowPhase * 2f * PI + 1.8).toDouble()).toFloat() * h * 0.010f
        val bobC = sin((flowPhase * 2f * PI + 3.4).toDouble()).toFloat() * h * 0.008f

        // 3a. Far distant spire echo in deep upper-right cosmos
        run {
            val img = w2.bgSpireMonolith
            val dstH = h * 0.34f
            val dstW = dstH * (img.width.toFloat() / img.height.toFloat())
            val x = w * 0.885f + drift * w * 0.016f
            val y = h * 0.09f + bobC * 0.6f
            drawImage(
                image = img,
                dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                dstSize = IntSize(dstW.roundToInt(), dstH.roundToInt()),
                alpha = 0.26f * revealAlpha,
                filterQuality = FilterQuality.Medium
            )
        }

        // 3b. Far-left Tall Crystal Spire Monolith floating in deep violet nebula
        run {
            val img = w2.bgSpireMonolith
            val dstH = h * 0.50f
            val dstW = dstH * (img.width.toFloat() / img.height.toFloat())
            val x = w * 0.022f + drift * w * 0.028f
            val y = h * 0.34f - drift * h * 0.020f + bobC

            val spireGlow = Offset(x + dstW * 0.50f, y + dstH * 0.55f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFF9F4DFF).copy(alpha = 0.18f * revealAlpha),
                    1.0f to Color.Transparent,
                    center = spireGlow,
                    radius = dstW * 1.1f
                ),
                center = spireGlow,
                radius = dstW * 1.1f
            )
            drawImage(
                image = img,
                dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                dstSize = IntSize(dstW.roundToInt(), dstH.roundToInt()),
                alpha = 0.72f * revealAlpha,
                filterQuality = FilterQuality.Medium
            )
        }

        // 3c. Twin Quantum Portal Islands (Upper-left Ring Island + Partner Receiver Pad Island)
        val ringImg = w2.bgPortalRing
        val ringH = h * 0.40f
        val ringW = ringH * (ringImg.width.toFloat() / ringImg.height.toFloat())
        val ringX = w * 0.115f + drift * w * 0.042f
        val ringY = h * 0.135f - drift * h * 0.024f + bobA
        val ringPortalCenter = Offset(ringX + ringW * 0.70f, ringY + ringH * 0.27f)

        val padImg = w2.bgPortalPad
        val padH = h * 0.29f
        val padW = padH * (padImg.width.toFloat() / padImg.height.toFloat())
        val padX = w * 0.235f + drift * w * 0.046f
        val padY = h * 0.285f - drift * h * 0.028f + bobB
        val padReceiverCenter = Offset(padX + padW * 0.24f, padY + padH * 0.43f)

        // Pulsing violet glow behind the vertical Portal Ring
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to Color(0xFFE09EFF).copy(alpha = (0.34f + pulse * 0.14f) * revealAlpha),
                    0.45f to Color(0xFF9C47FF).copy(alpha = (0.16f + pulse * 0.06f) * revealAlpha),
                    1.00f to Color.Transparent
                ),
                center = ringPortalCenter,
                radius = ringW * 0.56f
            ),
            center = ringPortalCenter,
            radius = ringW * 0.56f
        )

        drawImage(
            image = ringImg,
            dstOffset = IntOffset(ringX.roundToInt(), ringY.roundToInt()),
            dstSize = IntSize(ringW.roundToInt(), ringH.roundToInt()),
            alpha = 0.90f * revealAlpha,
            filterQuality = FilterQuality.Medium
        )

        drawImage(
            image = padImg,
            dstOffset = IntOffset(padX.roundToInt(), padY.roundToInt()),
            dstSize = IntSize(padW.roundToInt(), padH.roundToInt()),
            alpha = 0.86f * revealAlpha,
            filterQuality = FilterQuality.Medium
        )

        // Live pulsing receiver pad glow + vertical quantum beam shimmer
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to Color(0xFFEBACFF).copy(alpha = (0.36f + (1f - pulse) * 0.14f) * revealAlpha),
                    0.50f to Color(0xFF8B3DFF).copy(alpha = 0.14f * revealAlpha),
                    1.00f to Color.Transparent
                ),
                center = padReceiverCenter,
                radius = padW * 0.36f
            ),
            center = padReceiverCenter,
            radius = padW * 0.36f
        )
        drawRect(
            brush = Brush.verticalGradient(
                0.00f to Color.Transparent,
                0.55f to Color(0xFFCC7CFF).copy(alpha = (0.14f + pulse * 0.08f) * revealAlpha),
                1.00f to Color(0xFFEBB8FF).copy(alpha = 0.32f * revealAlpha)
            ),
            topLeft = Offset(padReceiverCenter.x - padW * 0.11f, padReceiverCenter.y - padH * 0.42f),
            size = androidx.compose.ui.geometry.Size(padW * 0.22f, padH * 0.44f)
        )

        // Flowing cloud of shimmering quantum particles streaming from Portal Ring -> Floor Receiver Pad
        val arcCtrl = Offset(
            x = (ringPortalCenter.x + padReceiverCenter.x) * 0.5f + w * 0.024f,
            y = minOf(ringPortalCenter.y, padReceiverCenter.y) - h * 0.055f
        )
        val arcPath = Path().apply {
            moveTo(ringPortalCenter.x, ringPortalCenter.y)
            quadraticTo(arcCtrl.x, arcCtrl.y, padReceiverCenter.x, padReceiverCenter.y)
        }
        drawPath(
            path = arcPath,
            color = Color(0xFFBA6BFF).copy(alpha = (0.14f + pulse * 0.08f) * revealAlpha),
            style = Stroke(width = 8.0f, cap = StrokeCap.Round)
        )
        for (m in 0 until 14) {
            val mt = (flowPhase + m / 14f) % 1f
            val inv = 1f - mt
            val spread = sin((m * 2.7 + flowPhase * 2.0 * PI)).toFloat() * h * 0.018f * sin((mt * PI)).toFloat()
            val mx = inv * inv * ringPortalCenter.x + 2f * inv * mt * arcCtrl.x + mt * mt * padReceiverCenter.x + spread * 0.55f
            val my = inv * inv * ringPortalCenter.y + 2f * inv * mt * arcCtrl.y + mt * mt * padReceiverCenter.y + spread
            val moteAlpha = sin((mt * PI)).toFloat() * revealAlpha
            val moteColor = when (m % 3) {
                0 -> Color(0xFF9BE8FF)
                1 -> Color(0xFFDC8CFF)
                else -> Color(0xFFF3B8FF)
            }
            val rCore = if (m % 3 == 0) 2.5f else 1.8f
            drawCircle(
                color = moteColor.copy(alpha = 0.52f * moteAlpha),
                radius = rCore * 2.5f,
                center = Offset(mx, my)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.94f * moteAlpha),
                radius = rCore,
                center = Offset(mx, my)
            )
        }

        // 3d. Lower-right Ruined Obsidian Crystal Archway Monolith floating above Play CTA
        run {
            val img = w2.bgArchMonolith
            val dstH = h * 0.54f
            val dstW = dstH * (img.width.toFloat() / img.height.toFloat())
            val x = w * 0.765f + drift * w * 0.048f
            val y = h * 0.34f - drift * h * 0.030f + bobB * 0.9f

            val archHeart = Offset(x + dstW * 0.46f, y + dstH * 0.44f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFA855F7).copy(alpha = (0.24f + (1f - pulse) * 0.10f) * revealAlpha),
                    0.55f to Color(0xFF4C1D95).copy(alpha = 0.10f * revealAlpha),
                    1.0f to Color.Transparent,
                    center = archHeart,
                    radius = dstW * 0.62f
                ),
                center = archHeart,
                radius = dstW * 0.62f
            )
            drawImage(
                image = img,
                dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                dstSize = IntSize(dstW.roundToInt(), dstH.roundToInt()),
                alpha = 0.84f * revealAlpha,
                filterQuality = FilterQuality.Medium
            )
        }
    }

    // 4. Subtle cosmic edge veil for crisp HUD contrast
    drawRect(
        brush = Brush.verticalGradient(
            0.00f to Color(0xFF04020E).copy(alpha = 0.44f),
            0.16f to Color.Transparent,
            0.76f to Color.Transparent,
            1.00f to Color(0xFF09041C).copy(alpha = 0.58f)
        ),
        size = size
    )
}

private fun DrawScope.drawWorld1ArchitecturalBackdrop(
    w1: World1MapAssets?,
    scrollFraction: Float,
    flowPhase: Float,
    revealAlpha: Float
) {
    val w = size.width
    val h = size.height
    val drift = (0.5f - scrollFraction) // +0.5 at Level 1 -> -0.5 at Level 20
    val pulse = 0.5f + 0.5f * sin((flowPhase * 2f * PI).toDouble()).toFloat()

    // 1. Deep nocturnal twilight-indigo sky gradient
    drawRect(
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF040914),
                0.35f to Color(0xFF081428),
                0.70f to Color(0xFF0C203B),
                1.00f to Color(0xFF071529)
            ),
            start = Offset(0f, 0f),
            end = Offset(w * 0.85f, h)
        ),
        size = size
    )

    // 2. Soft diagonal abyssal cyan-blue volumetric glow behind the isometric progression lane
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF1F7FA3).copy(alpha = 0.24f + pulse * 0.04f),
                0.42f to Color(0xFF114469).copy(alpha = 0.16f),
                1.00f to Color.Transparent
            ),
            center = Offset(w * 0.52f + drift * w * 0.03f, h * 0.50f),
            radius = max(w, h) * 0.56f
        ),
        center = Offset(w * 0.52f + drift * w * 0.03f, h * 0.50f),
        radius = max(w, h) * 0.56f
    )

    // Subtle upper-right moonlit horizon haze
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF39C8E8).copy(alpha = 0.14f),
                0.55f to Color(0xFF0E3454).copy(alpha = 0.07f),
                1.00f to Color.Transparent
            ),
            center = Offset(w * 0.86f, h * 0.16f),
            radius = w * 0.36f
        ),
        center = Offset(w * 0.86f, h * 0.16f),
        radius = w * 0.36f
    )

    if (w1 != null && revealAlpha > 0.01f) {
        val mistDrift = sin((flowPhase * 2f * PI).toDouble()).toFloat() * w * 0.028f
        val fogW = (w * 1.16f).roundToInt().coerceAtLeast(1)
        val fogH = (h * 1.04f).roundToInt().coerceAtLeast(1)
        val fogBaseX = -w * 0.08f
        val fogTopY = (h - fogH).roundToInt().coerceAtMost(0)

        // 3a. Upper-left Victorian Gothic Clocktower — monumental scale rising right beneath World 1 header
        run {
            val img = w1.bgClocktower
            val dstH = h * 1.12f
            val dstW = dstH * (img.width.toFloat() / img.height.toFloat())
            val x = w * 0.135f + drift * w * 0.042f
            val y = h * 0.06f - drift * h * 0.024f

            // Soft moonlight halo illuminating the twin clockfaces
            val dialGlowCenter = Offset(x + dstW * 0.49f, y + dstH * 0.34f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFB5F4FF).copy(alpha = (0.20f + pulse * 0.06f) * revealAlpha),
                    0.50f to Color(0xFF4298C8).copy(alpha = 0.08f * revealAlpha),
                    1.0f to Color.Transparent,
                    center = dialGlowCenter,
                    radius = dstW * 0.68f
                ),
                center = dialGlowCenter,
                radius = dstW * 0.68f
            )

            drawImage(
                image = img,
                dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                dstSize = IntSize(dstW.roundToInt(), dstH.roundToInt()),
                alpha = 0.88f * revealAlpha,
                filterQuality = FilterQuality.Medium
            )
        }

        // Mid-depth custom fog texture (fog2) drifting gently between Clocktower and foreground landmarks
        drawImage(
            image = w1.fogLayer2,
            dstOffset = IntOffset((fogBaseX + mistDrift * 0.75f + drift * w * 0.024f).roundToInt(), fogTopY),
            dstSize = IntSize(fogW, fogH),
            alpha = revealAlpha,
            filterQuality = FilterQuality.Medium
        )

        // 3b. Far-left Steel Truss Scaffolding Tower standing boldly in front of the Clocktower skirt
        run {
            val img = w1.bgScaffolding
            val dstH = h * 0.96f
            val dstW = dstH * (img.width.toFloat() / img.height.toFloat())
            val x = w * 0.032f + drift * w * 0.030f
            val y = h * 0.30f - drift * h * 0.020f
            drawImage(
                image = img,
                dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                dstSize = IntSize(dstW.roundToInt(), dstH.roundToInt()),
                alpha = 0.78f * revealAlpha,
                filterQuality = FilterQuality.Medium
            )
        }

        // 3c. Lower-right Gothic Belltower Citadel — grand right-flank silhouette above the Play button
        run {
            val img = w1.bgBelltower
            val dstH = h * 1.08f
            val dstW = dstH * (img.width.toFloat() / img.height.toFloat())
            val x = w * 0.745f + drift * w * 0.048f
            val y = h * 0.27f - drift * h * 0.028f

            // Subtle cyan lantern glow around the citadel's twin lancet windows
            val lancetGlowCenter = Offset(x + dstW * 0.56f, y + dstH * 0.36f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFF5AF8EE).copy(alpha = (0.20f + (1f - pulse) * 0.06f) * revealAlpha),
                    0.55f to Color(0xFF1D6E94).copy(alpha = 0.08f * revealAlpha),
                    1.0f to Color.Transparent,
                    center = lancetGlowCenter,
                    radius = dstW * 0.54f
                ),
                center = lancetGlowCenter,
                radius = dstW * 0.54f
            )

            drawImage(
                image = img,
                dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                dstSize = IntSize(dstW.roundToInt(), dstH.roundToInt()),
                alpha = 0.86f * revealAlpha,
                filterQuality = FilterQuality.Medium
            )
        }

        // 4. Primary custom fog texture (fog1) shrouding the lower halves of all World 1 buildings
        drawImage(
            image = w1.fogLayer1,
            dstOffset = IntOffset((fogBaseX - mistDrift + drift * w * 0.036f).roundToInt(), fogTopY),
            dstSize = IntSize(fogW, fogH),
            alpha = revealAlpha,
            filterQuality = FilterQuality.Medium
        )
    }

    // 5. Crisp top sky vignette for header contrast (preserving the custom fog blanket at the bottom)
    drawRect(
        brush = Brush.verticalGradient(
            0.00f to Color(0xFF030814).copy(alpha = 0.48f),
            0.20f to Color.Transparent,
            1.00f to Color.Transparent
        ),
        size = size
    )
}
