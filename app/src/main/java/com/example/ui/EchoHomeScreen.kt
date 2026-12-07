package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.GoalEmerald
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.ParadoxCrimson
import com.example.ui.theme.PlateAmber
import com.example.ui.theme.PlayerCyan
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.min

private val HomeVoidBg = Color(0xFF050914)

private val ChamferHexShape = GenericShape { size, _ ->
    val cut = min(size.height * 0.34f, size.width * 0.08f)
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

private val HomeShadowSlabPalette = SlabPalette25D(
    topLight = Color(0xFFD0C4F8),
    topShade = Color(0xFF8C74C9),
    frontTop = Color(0xFF635094),
    frontBottom = Color(0xFF473770),
    chamferTop = Color(0xFF2E234A),
    chamferBottom = Color(0xFF1D1533),
    edgeHighlight = Color(0xFFE5DBFF),
    glowColor = Color(0xFF8B5CF6)
)

/**
 * Architectural Neon Noir 2.5D Home Screen featuring the glowing ECHO SHADOW title,
 * chamfered neon cyan Play CTA, frosted glass Menu/Settings actions, and a live animated
 * 2.5D sculptural diorama on the right half.
 */
@Composable
fun EchoHomeScreen(
    currentWorldId: Int,
    currentLevelNumberInWorld: Int,
    isSoundEnabled: Boolean,
    isAmbientEnabled: Boolean,
    hintCount: Int,
    isPrivacyOptionsRequired: Boolean,
    language: AppLanguage,
    completedCount: Int,
    totalLevelsCount: Int,
    showSettingsDialog: Boolean,
    showInfoDialog: Boolean,
    onContinuePlay: () -> Unit,
    onOpenLevelSelect: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleAmbient: () -> Unit,
    onToggleMasterAudio: () -> Unit,
    onOpenWatchAd: () -> Unit,
    onOpenPrivacyOptions: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenSettings: () -> Unit,
    onDismissSettings: () -> Unit,
    onOpenInfo: () -> Unit,
    onDismissInfo: () -> Unit,
    onOpenJsonEditor: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalEchoStrings.current
    val infiniteTransition = rememberInfiniteTransition(label = "homePulse")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "homePulsePhase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HomeVoidBg)
    ) {
        // Full-bleed nocturnal cityscape & drifting dust atmosphere
        NoirAtmosphereBackdrop(
            worldId = currentWorldId,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT COLUMN: Glowing Logo + Chamfered Cyan CTA + Secondary Glass Buttons
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Glowing ECHO SHADOW Wordmark
                    Text(
                        text = "ECHO",
                        style = TextStyle(
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 44.sp,
                            letterSpacing = 3.sp,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFD6FFFF), Color(0xFF6CF4FF), Color(0xFF28D6F5))
                            ),
                            shadow = Shadow(
                                color = Color(0xFF00E5FF).copy(alpha = 0.72f),
                                offset = Offset(0f, 0f),
                                blurRadius = 28f
                            )
                        ),
                        maxLines = 1
                    )

                    Text(
                        text = "SHADOW",
                        style = TextStyle(
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 31.sp,
                            letterSpacing = 2.5.sp,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFFFFF), Color(0xFFD6ECFF), Color(0xFF9AC2E4))
                            ),
                            shadow = Shadow(
                                color = Color(0xFF66D9FF).copy(alpha = 0.55f),
                                offset = Offset(0f, 0f),
                                blurRadius = 20f
                            )
                        ),
                        modifier = Modifier.offset(y = (-6).dp),
                        maxLines = 1
                    )

                    Text(
                        text = "Your Shadow Is Late",
                        style = TextStyle(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            letterSpacing = 0.9.sp,
                            color = Color(0xFF9AB2D1)
                        ),
                        modifier = Modifier.offset(y = (-2).dp)
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Primary Chamfered Hexagonal Neon Cyan CTA
                    val ctaLabel = strings.homeContinueLabel(currentWorldId, currentLevelNumberInWorld)
                    ChamferedNeonButton(
                        text = ctaLabel,
                        onClick = onContinuePlay,
                        accentColor = PlayerCyan,
                        modifier = Modifier
                            .widthIn(min = 240.dp, max = 292.dp)
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("home_continue_button")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Secondary Frosted Glass Action Row (LEVELS | SETTINGS)
                    Row(
                        modifier = Modifier
                            .widthIn(min = 240.dp, max = 292.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NoirFrostedActionButton(
                            text = strings.homeLevels,
                            onClick = onOpenLevelSelect,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_level_select_button")
                        )
                        NoirFrostedActionButton(
                            text = strings.homeSettings,
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_settings_button")
                        )
                    }
                }

                // RIGHT COLUMN: Live Animated 2.5D Architectural Noir Diorama
                HomeArchitecturalDiorama(
                    pulsePhase = pulsePhase,
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                )
            }

            // Top-Right Floating Circular Frosted Glass Buttons (Sound + Info)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val anyAudioEnabled = isSoundEnabled || isAmbientEnabled
                CircularNoirGlassButton(
                    onClick = onToggleMasterAudio,
                    testTag = "home_sound_button"
                ) {
                    Icon(
                        imageVector = if (anyAudioEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = if (anyAudioEnabled) strings.muteAudioCd else strings.unmuteAudioCd,
                        tint = if (anyAudioEnabled) Color(0xFFD6F3FF) else Color(0xFF7B93B3),
                        modifier = Modifier.size(21.dp)
                    )
                }

                CircularNoirGlassButton(
                    onClick = onOpenInfo,
                    testTag = "home_info_button"
                ) {
                    Text(
                        text = "i",
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 20.sp,
                        color = Color(0xFFD6F3FF)
                    )
                }
            }
        }

        if (showSettingsDialog) {
            EchoSettingsDialog(
                isSoundEnabled = isSoundEnabled,
                isAmbientEnabled = isAmbientEnabled,
                hintCount = hintCount,
                isPrivacyOptionsRequired = isPrivacyOptionsRequired,
                language = language,
                completedCount = completedCount,
                totalLevelsCount = totalLevelsCount,
                onToggleSound = onToggleSound,
                onToggleAmbient = onToggleAmbient,
                onOpenWatchAd = onOpenWatchAd,
                onOpenPrivacyOptions = onOpenPrivacyOptions,
                onSelectLanguage = onSelectLanguage,
                onOpenJsonEditor = onOpenJsonEditor,
                onResetProgress = onResetProgress,
                onDismiss = onDismissSettings
            )
        }

        if (showInfoDialog) {
            EchoInfoDialog(onDismiss = onDismissInfo)
        }
    }
}

@Composable
private fun ChamferedNeonCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .drawBehind {
                // Soft outer neon cyan atmospheric halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00F0FF).copy(alpha = 0.36f),
                            Color(0xFF00C2FF).copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.width * 0.62f
                    ),
                    radius = size.width * 0.62f,
                    center = Offset(size.width * 0.5f, size.height * 0.5f)
                )
            }
            .clip(ChamferHexShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF7CFFFF), Color(0xFF1EE4FA), Color(0xFF06B8DE))
                )
            )
            .drawBehind {
                val cut = min(size.height * 0.34f, size.width * 0.08f)
                val outline = Path().apply {
                    moveTo(cut, 1.5f)
                    lineTo(size.width - cut, 1.5f)
                    lineTo(size.width - 1.5f, cut)
                    lineTo(size.width - 1.5f, size.height - cut)
                    lineTo(size.width - cut, size.height - 1.5f)
                    lineTo(cut, size.height - 1.5f)
                    lineTo(1.5f, size.height - cut)
                    lineTo(1.5f, cut)
                    close()
                }
                drawPath(
                    path = outline,
                    color = Color(0xFFDFFFFF).copy(alpha = 0.85f),
                    style = Stroke(width = 2.2f)
                )
            }
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    ) {
        Text(
            text = text,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            letterSpacing = 0.7.sp,
            color = Color(0xFF041729),
            maxLines = 1
        )
    }
}

@Composable
private fun HomeGlassActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF233654).copy(alpha = 0.68f),
                        Color(0xFF101C31).copy(alpha = 0.78f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color(0xFF8CB6E8).copy(alpha = 0.34f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    ) {
        Text(
            text = text,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFFEAF4FF),
            maxLines = 1
        )
    }
}

@Composable
internal fun CircularNoirGlassButton(
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    accentBorder: Color = Color(0xFF9AC5F4),
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentBorder.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.maxDimension * 0.78f
                    )
                )
            }
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF273E63).copy(alpha = 0.74f),
                        Color(0xFF0E1A2E).copy(alpha = 0.82f)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                color = accentBorder.copy(alpha = 0.45f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        content()
    }
}

/**
 * Live 2.5D Architectural Noir Diorama matching the Home Screen concept mockup:
 * Cyan Player perched on upper start tier, Obsidian Echo Shadow on lower tier beside an amber
 * pressure plate, 3D metallic ladders, layered steel platforms, and glowing Emerald Goal Prism.
 */
@Composable
private fun HomeArchitecturalDiorama(
    pulsePhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (size.width <= 32f || size.height <= 32f) return@Canvas

        val cols = 6f
        val cellSize = min(size.width / (cols + 0.35f), size.height / 4.85f).coerceAtLeast(16f)
        val rowPitch = cellSize * 0.86f
        val slabTotalH = cellSize * 0.32f
        val slabTopPlaneH = slabTotalH * 0.34f
        val slabGap = cellSize * 0.045f
        val slabW = cellSize - slabGap * 2f
        val slabOffsetY = cellSize - slabTotalH

        val originX = (size.width - cols * cellSize) * 0.52f
        val originY = (size.height - 4.0f * rowPitch) * 0.46f

        fun cellTl(col: Float, tierFromTop: Float): Offset = Offset(
            x = originX + col * cellSize,
            y = originY + tierFromTop * rowPitch
        )

        // Subtle architectural support columns descending into darkness beneath bottom tier
        val bottomTierY = cellTl(0f, 3.3f).y + slabOffsetY + slabTotalH * 0.8f
        listOf(0.5f, 1.5f, 2.5f, 3.5f, 4.5f).forEach { col ->
            val cx = originX + col * cellSize
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1D2C45).copy(alpha = 0.42f), Color.Transparent),
                    startY = bottomTierY,
                    endY = size.height
                ),
                topLeft = Offset(cx - cellSize * 0.28f, bottomTierY),
                size = Size(cellSize * 0.56f, (size.height - bottomTierY).coerceAtLeast(0f))
            )
        }

        // Background depth layer: dim recessed steel slabs & shadow switch at mid-left
        listOf(1f, 2f).forEach { col ->
            val tl = cellTl(col, 2.62f)
            drawBeveledSlab25D(
                left = tl.x + slabGap,
                top = tl.y + slabOffsetY,
                width = slabW,
                totalHeight = slabTotalH,
                palette = SteelSlabPalette,
                alpha = 0.52f
            )
        }
        val bgPlateTl = cellTl(2f, 2.62f)
        drawGlowingPressurePlate3D(
            cellLeft = bgPlateTl.x,
            cellSize = cellSize,
            slabTopY = bgPlateTl.y + slabOffsetY,
            slabTopPlaneH = slabTopPlaneH,
            isPressed = true,
            isSecondary = false
        )

        // Tier 0 (Top): 3 normal architectural slabs at cols 0, 1, 2
        for (c in 0..2) {
            val tl = cellTl(c.toFloat(), 0f)
            drawBeveledSlab25D(
                left = tl.x + slabGap,
                top = tl.y + slabOffsetY,
                width = slabW,
                totalHeight = slabTotalH,
                palette = NormalSlabPalette
            )
        }

        // Tier 1 (Upper-mid): Cyan start slab at col 0 + normal slabs at cols 1, 2
        for (c in 0..2) {
            val tl = cellTl(c.toFloat(), 1.38f)
            drawBeveledSlab25D(
                left = tl.x + slabGap,
                top = tl.y + slabOffsetY,
                width = slabW,
                totalHeight = slabTotalH,
                palette = if (c == 0) StartSlabPalette else NormalSlabPalette
            )
        }

        // Upper 3D Metallic Ladder connecting Tier 0 -> Tier 1 at col 1
        drawMetallicLadder3D(
            cellLeft = cellTl(1f, 0f).x,
            cellSize = cellSize,
            topSlabY = cellTl(1f, 0f).y + slabOffsetY,
            bottomSlabY = cellTl(1f, 1.38f).y + slabOffsetY,
            slabTopPlaneH = slabTopPlaneH,
            floorDelta = 2
        )

        // Tier 2 (Mid-right): normal slabs at cols 3, 4 + Goal pedestal at col 5
        for (c in 3..5) {
            val tl = cellTl(c.toFloat(), 2.22f)
            drawBeveledSlab25D(
                left = tl.x + slabGap,
                top = tl.y + slabOffsetY,
                width = slabW,
                totalHeight = slabTotalH,
                palette = if (c == 5) SteelSlabPalette else NormalSlabPalette
            )
        }

        // Tier 3 (Bottom): Shadow slab at col 0, normal col 1, Steel Plate col 2, normal cols 3, 4
        for (c in 0..4) {
            val tl = cellTl(c.toFloat(), 3.30f)
            val palette = when (c) {
                0 -> HomeShadowSlabPalette
                2 -> SteelSlabPalette
                else -> NormalSlabPalette
            }
            drawBeveledSlab25D(
                left = tl.x + slabGap,
                top = tl.y + slabOffsetY,
                width = slabW,
                totalHeight = slabTotalH,
                palette = palette
            )
        }

        // Right 3D Metallic Ladder descending from Tier 2 col 4 down past Tier 3 into the mist
        drawMetallicLadder3D(
            cellLeft = cellTl(4f, 2.22f).x,
            cellSize = cellSize,
            topSlabY = cellTl(4f, 2.22f).y + slabOffsetY,
            bottomSlabY = cellTl(4f, 4.15f).y + slabOffsetY,
            slabTopPlaneH = slabTopPlaneH,
            floorDelta = 3
        )

        // Glowing 3D Amber Pressure Plate on bottom Tier col 2
        val plateTl = cellTl(2f, 3.30f)
        drawGlowingPressurePlate3D(
            cellLeft = plateTl.x,
            cellSize = cellSize,
            slabTopY = plateTl.y + slabOffsetY,
            slabTopPlaneH = slabTopPlaneH,
            isPressed = false,
            isSecondary = false
        )

        // Tall Faceted Emerald Goal Prism on Tier 2 col 5 with rising sparkles
        val goalTl = cellTl(5f, 2.22f)
        drawEmeraldGoalPrism(
            cellLeft = goalTl.x,
            cellSize = cellSize,
            slabTopY = goalTl.y + slabOffsetY,
            slabTopPlaneH = slabTopPlaneH,
            pulsePhase = pulsePhase
        )

        // Obsidian Echo Shadow Cube on bottom Tier col 0
        val shadowTl = cellTl(0f, 3.30f)
        drawObsidianShadowCube(
            cellLeft = shadowTl.x,
            cellSize = cellSize,
            slabTopY = shadowTl.y + slabOffsetY,
            slabTopPlaneH = slabTopPlaneH,
            pulsePhase = pulsePhase
        )

        // Luminous Cyan Player Cube on Tier 1 col 0
        val playerTl = cellTl(0f, 1.38f)
        drawLuminousPlayerCube(
            cellLeft = playerTl.x,
            cellSize = cellSize,
            slabTopY = playerTl.y + slabOffsetY,
            slabTopPlaneH = slabTopPlaneH,
            pulsePhase = pulsePhase
        )
    }
}

@Composable
private fun EchoSettingsDialog(
    isSoundEnabled: Boolean,
    isAmbientEnabled: Boolean,
    hintCount: Int,
    isPrivacyOptionsRequired: Boolean,
    language: AppLanguage,
    completedCount: Int,
    totalLevelsCount: Int,
    onToggleSound: () -> Unit,
    onToggleAmbient: () -> Unit,
    onOpenWatchAd: () -> Unit,
    onOpenPrivacyOptions: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenJsonEditor: () -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalEchoStrings.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DeepSlateSurface.copy(alpha = 0.96f)),
            modifier = Modifier
                .widthIn(min = 350.dp, max = 480.dp)
                .border(1.2.dp, PlayerCyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .testTag("settings_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.settingsTitle,
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 1.5.sp,
                    color = PlayerCyan
                )

                // Bilingual Language Selector (VI | EN)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(strings.languageTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(strings.languageSubtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LanguageSegmentChip(
                            label = "VI",
                            selected = language == AppLanguage.VI,
                            onClick = { onSelectLanguage(AppLanguage.VI) },
                            modifier = Modifier.testTag("settings_lang_vi")
                        )
                        LanguageSegmentChip(
                            label = "EN",
                            selected = language == AppLanguage.EN,
                            onClick = { onSelectLanguage(AppLanguage.EN) },
                            modifier = Modifier.testTag("settings_lang_en")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(strings.sfxTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(strings.sfxSubtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Switch(
                        checked = isSoundEnabled,
                        onCheckedChange = { onToggleSound() },
                        colors = SwitchDefaults.colors(checkedThumbColor = DarkSlateBg, checkedTrackColor = PlayerCyan),
                        modifier = Modifier.testTag("settings_sfx_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(strings.ambientTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(strings.ambientSubtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Switch(
                        checked = isAmbientEnabled,
                        onCheckedChange = { onToggleAmbient() },
                        colors = SwitchDefaults.colors(checkedThumbColor = DarkSlateBg, checkedTrackColor = GoalEmerald),
                        modifier = Modifier.testTag("settings_ambient_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = strings.hintsRemainingText(hintCount),
                            style = MaterialTheme.typography.titleMedium,
                            color = HintStepGoldLight
                        )
                        Text(
                            text = strings.hintsBalanceSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    ChamferedNeonButton(
                        text = strings.watchAdChipLabel,
                        icon = Icons.Default.PlayCircleOutline,
                        accentColor = HintStepGold,
                        onClick = onOpenWatchAd,
                        modifier = Modifier
                            .height(42.dp)
                            .testTag("settings_watch_ad_button")
                    )
                }

                if (isPrivacyOptionsRequired) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(
                                text = strings.privacyOptionsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = strings.privacyOptionsSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        NoirFrostedActionButton(
                            text = strings.privacyOptionsButton,
                            accentColor = PlayerCyan,
                            onClick = onOpenPrivacyOptions,
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("settings_privacy_options_button")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (BuildConfig.DEBUG) {
                        OutlinedButton(
                            onClick = onOpenJsonEditor,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PlateAmber),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_json_button")
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("JSON Sandbox", maxLines = 1)
                        }
                    }

                    OutlinedButton(
                        onClick = onResetProgress,
                        enabled = completedCount > 0,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ParadoxCrimson),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_reset_progress_button")
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.resetProgressText(completedCount, totalLevelsCount), maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.privacyFooter(BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary.copy(alpha = 0.8f),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                            .testTag("settings_privacy_version")
                    )
                    ChamferedNeonButton(
                        text = strings.closeButton,
                        accentColor = PlayerCyan,
                        onClick = onDismiss,
                        modifier = Modifier.height(42.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageSegmentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(7.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .width(54.dp)
            .height(38.dp)
            .clip(shape)
            .background(
                if (selected) PlayerCyan.copy(alpha = 0.24f) else Color(0xFF142136).copy(alpha = 0.72f)
            )
            .border(
                width = if (selected) 1.4.dp else 1.dp,
                color = if (selected) PlayerCyan else Color(0xFF5D7BA6).copy(alpha = 0.35f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    ) {
        Text(
            text = label,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp,
            color = if (selected) Color(0xFFF0FCFF) else TextSecondary
        )
    }
}

@Composable
private fun EchoInfoDialog(
    onDismiss: () -> Unit
) {
    val strings = LocalEchoStrings.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DeepSlateSurface.copy(alpha = 0.96f)),
            modifier = Modifier
                .widthIn(min = 360.dp, max = 500.dp)
                .border(1.2.dp, PlayerCyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .testTag("info_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.infoTitle,
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    letterSpacing = 1.2.sp,
                    color = PlayerCyan
                )
                Text(
                    text = strings.infoBullet1,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Text(
                    text = strings.infoBullet2,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Text(
                    text = strings.infoBullet3,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParadoxCrimson
                )
                Text(
                    text = strings.infoBullet4,
                    style = MaterialTheme.typography.bodyMedium,
                    color = World2AccentGold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    ChamferedNeonButton(
                        text = strings.infoConfirm,
                        accentColor = GoalEmerald,
                        onClick = onDismiss,
                        modifier = Modifier.height(44.dp)
                    )
                }
            }
        }
    }
}
