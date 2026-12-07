package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlayerCyan
import com.example.ui.theme.SpaceGroteskFamily
import kotlin.math.min

/**
 * Shared chamfered hexagonal geometry used by primary Neon Noir CTAs across Home,
 * Level Select, and Victory/Defeat popups for a unified architectural identity.
 */
internal val SharedChamferHexShape = GenericShape { size, _ ->
    val cut = min(size.height * 0.34f, size.width * 0.085f)
    moveTo(cut, 0f)
    lineTo(size.width - cut, 0f)
    lineTo(size.width, cut)
    lineTo(size.width, size.height - cut)
    lineTo(size.width - cut, size.height)
    lineTo(cut, size.height)
    lineTo(0f, size.height - cut)
    lineTo(0f, cut)
    close()
}

/**
 * Luminous chamfered primary CTA matching Home's signature button,
 * with a softly feathered elliptical outer halo (zero hard rectangular clipping).
 */
@Composable
fun ChamferedNeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PlayerCyan,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    doubleBorderGlow: Boolean = false
) {
    val deepTint = Color(
        red = (accentColor.red * 0.14f).coerceIn(0f, 1f),
        green = (accentColor.green * 0.21f).coerceIn(0f, 1f),
        blue = (accentColor.blue * 0.26f).coerceIn(0f, 1f),
        alpha = if (doubleBorderGlow) 0.92f else 0.88f
    )
    val midTint = Color(
        red = (accentColor.red * 0.26f).coerceIn(0f, 1f),
        green = (accentColor.green * 0.36f).coerceIn(0f, 1f),
        blue = (accentColor.blue * 0.42f).coerceIn(0f, 1f),
        alpha = if (doubleBorderGlow) 0.88f else 0.84f
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .drawBehind {
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                val rx = size.width * 0.72f
                val ry = size.height * 0.96f
                val ratioY = (ry / rx.coerceAtLeast(1f)).coerceIn(0.15f, 1.5f)
                // True elliptical feathered glow: reaches 0 alpha cleanly before any bounding edge
                scale(scaleX = 1f, scaleY = ratioY, pivot = center) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.00f to accentColor.copy(alpha = if (doubleBorderGlow) 0.34f else 0.24f),
                                0.42f to accentColor.copy(alpha = if (doubleBorderGlow) 0.18f else 0.12f),
                                0.74f to accentColor.copy(alpha = 0.04f),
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
            .clip(SharedChamferHexShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(midTint, deepTint)
                )
            )
            .drawBehind {
                val cut = min(size.height * 0.34f, size.width * 0.085f)
                val borderPath = Path().apply {
                    moveTo(cut, 1f)
                    lineTo(size.width - cut, 1f)
                    lineTo(size.width - 1f, cut)
                    lineTo(size.width - 1f, size.height - cut)
                    lineTo(size.width - cut, size.height - 1f)
                    lineTo(cut, size.height - 1f)
                    lineTo(1f, size.height - cut)
                    lineTo(1f, cut)
                    close()
                }
                if (doubleBorderGlow) {
                    drawPath(
                        path = borderPath,
                        color = accentColor.copy(alpha = 0.28f),
                        style = Stroke(width = 6.5f)
                    )
                }
                drawPath(
                    path = borderPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (doubleBorderGlow) 0.84f else 0.68f),
                            Color.White.copy(alpha = if (doubleBorderGlow) 0.94f else 0.82f),
                            accentColor.copy(alpha = if (doubleBorderGlow) 0.84f else 0.68f)
                        )
                    ),
                    style = Stroke(width = if (doubleBorderGlow) 2.7f else 2.4f)
                )
                if (doubleBorderGlow) {
                    val inset = 5.5f
                    val innerCut = (cut * 0.72f).coerceAtLeast(3f)
                    val innerPath = Path().apply {
                        moveTo(inset + innerCut, inset)
                        lineTo(size.width - inset - innerCut, inset)
                        lineTo(size.width - inset, inset + innerCut)
                        lineTo(size.width - inset, size.height - inset - innerCut)
                        lineTo(size.width - inset - innerCut, size.height - inset)
                        lineTo(inset + innerCut, size.height - inset)
                        lineTo(inset, size.height - inset - innerCut)
                        lineTo(inset, inset + innerCut)
                        close()
                    }
                    drawPath(
                        path = innerPath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.25f),
                                Color.White.copy(alpha = 0.55f),
                                accentColor.copy(alpha = 0.25f)
                            )
                        ),
                        style = Stroke(width = 1.2f)
                    )
                    // Subtle corner ember sparks matching reference CTA
                    drawCircle(Color(0xFFFFF4C8).copy(alpha = 0.85f), radius = 2.0f, center = Offset(size.width - cut * 0.6f, cut * 0.5f))
                    drawCircle(accentColor.copy(alpha = 0.65f), radius = 3.2f, center = Offset(cut * 0.65f, size.height - cut * 0.55f))
                }
            }
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFFF0FCFF),
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.1.sp,
                color = if (doubleBorderGlow) Color(0xFFFFF7DC) else Color(0xFFF2FDFF),
                maxLines = 1
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = if (doubleBorderGlow) Color(0xFFFFE59E) else Color(0xFFF0FCFF),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Secondary frosted glass button matching Home's translucent slate-glass action buttons.
 */
@Composable
fun NoirFrostedActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFF8FB4DE),
    icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(7.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1F314D).copy(alpha = 0.72f),
                        Color(0xFF0E182B).copy(alpha = 0.84f)
                    )
                )
            )
            .drawBehind {
                // Delicate top specular edge highlight
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.45f),
                            Color.Transparent
                        )
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, 2f)
                )
            }
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.46f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFFE3F2FF),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                letterSpacing = 0.8.sp,
                color = Color(0xFFEAF5FF),
                maxLines = 1
            )
        }
    }
}
