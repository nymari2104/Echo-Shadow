package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.ads.RewardedAdUiState
import com.example.ui.theme.GoalEmerald
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.ParadoxCrimson
import com.example.ui.theme.PlayerCyan
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay

/**
 * Architectural Neon Noir Frosted-Glass Confirmation Modal inviting the player to watch
 * a Google AdMob Rewarded Ad to earn +1 step-by-step hint.
 */
@Composable
fun EchoWatchAdDialog(
    hintCount: Int,
    adState: RewardedAdUiState,
    adErrorDetail: String?,
    onWatchAd: () -> Unit,
    onRetryLoad: () -> Unit,
    onStartDebugTestAd: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalEchoStrings.current
    val cardShape = RoundedCornerShape(14.dp)
    val accentColor = HintStepGold
    val secondaryGlow = HintStepGoldLight
    val isLoading = adState == RewardedAdUiState.LOADING || adState == RewardedAdUiState.SHOWING
    val isUnavailable = adState == RewardedAdUiState.UNAVAILABLE

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .widthIn(min = 350.dp, max = 460.dp)
                .drawBehind {
                    val center = Offset(size.width * 0.5f, size.height * 0.45f)
                    val rx = size.width * 0.66f
                    val ry = size.height * 0.78f
                    val ratioY = (ry / rx.coerceAtLeast(1f)).coerceIn(0.25f, 1.5f)
                    scale(scaleX = 1f, scaleY = ratioY, pivot = center) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.00f to accentColor.copy(alpha = 0.16f),
                                    0.50f to accentColor.copy(alpha = 0.07f),
                                    0.80f to accentColor.copy(alpha = 0.02f),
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
                .clip(cardShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF13223A).copy(alpha = 0.94f),
                            Color(0xFF070E1C).copy(alpha = 0.97f)
                        )
                    )
                )
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(accentColor.copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.width * 0.65f
                        )
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                accentColor.copy(alpha = 0.85f),
                                secondaryGlow.copy(alpha = 0.95f),
                                accentColor.copy(alpha = 0.85f),
                                Color.Transparent
                            )
                        ),
                        topLeft = Offset(0f, 0f),
                        size = Size(size.width, 3.2f)
                    )
                }
                .border(
                    width = 1.1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.72f),
                            Color(0xFF6B92C4).copy(alpha = 0.25f)
                        )
                    ),
                    shape = cardShape
                )
                .padding(horizontal = 22.dp, vertical = 18.dp)
                .testTag("watch_ad_dialog")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.14f))
                            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (hintCount <= 0) strings.outOfHintsTitle else strings.getFreeHintTitle,
                            style = TextStyle(
                                fontFamily = OrbitronFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                letterSpacing = 1.4.sp,
                                color = Color(0xFFFFF7CC),
                                shadow = Shadow(
                                    color = accentColor.copy(alpha = 0.55f),
                                    blurRadius = 12f
                                )
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.watchAdSubtitle,
                            style = TextStyle(
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.5.sp,
                                color = Color(0xFFB5CAE3)
                            ),
                            maxLines = 2
                        )
                    }
                }

                if (isLoading || isUnavailable) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isUnavailable) ParadoxCrimson.copy(alpha = 0.12f)
                                else Color(0xFF13223A).copy(alpha = 0.72f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isUnavailable) ParadoxCrimson.copy(alpha = 0.42f)
                                else accentColor.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = accentColor,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = if (isUnavailable) strings.watchAdUnavailable else strings.watchAdLoading,
                                fontFamily = SpaceGroteskFamily,
                                fontSize = 12.sp,
                                color = if (isUnavailable) Color(0xFFFFC9D3) else Color(0xFFDDE9F8)
                            )
                        }
                        if (BuildConfig.DEBUG && isUnavailable && !adErrorDetail.isNullOrBlank()) {
                            Text(
                                text = adErrorDetail,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = Color(0xFFFFB4C2).copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NoirFrostedActionButton(
                        text = strings.watchAdCancel,
                        accentColor = Color(0xFF8FB4DE),
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                            .testTag("watch_ad_cancel_button")
                    )

                    if (isUnavailable && BuildConfig.DEBUG) {
                        NoirFrostedActionButton(
                            text = strings.watchAdRetry,
                            icon = Icons.Default.Refresh,
                            accentColor = PlayerCyan,
                            onClick = onRetryLoad,
                            modifier = Modifier
                                .weight(1.0f)
                                .height(48.dp)
                                .testTag("watch_ad_retry_button")
                        )
                        ChamferedNeonButton(
                            text = strings.debugTestAdAction,
                            icon = Icons.Default.PlayCircleOutline,
                            accentColor = accentColor,
                            onClick = onStartDebugTestAd,
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                                .testTag("watch_ad_debug_fallback_button")
                        )
                    } else if (isUnavailable) {
                        ChamferedNeonButton(
                            text = strings.watchAdRetry,
                            icon = Icons.Default.Refresh,
                            accentColor = accentColor,
                            onClick = onRetryLoad,
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("watch_ad_retry_button")
                        )
                    } else {
                        ChamferedNeonButton(
                            text = strings.watchAdConfirm,
                            icon = Icons.Default.PlayCircleOutline,
                            accentColor = accentColor,
                            onClick = {
                                if (adState == RewardedAdUiState.READY) {
                                    onWatchAd()
                                } else {
                                    onRetryLoad()
                                }
                            },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("watch_ad_confirm_button")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Debug-only full-screen sandbox preview simulating a 5-second AdMob Rewarded Ad when running
 * inside cloud emulators without AdMob fill. Never compiled/invoked in Release builds.
 */
@Composable
fun EchoDebugTestAdOverlay(
    onComplete: (earnedReward: Boolean) -> Unit
) {
    val strings = LocalEchoStrings.current
    val totalSeconds = 5
    var secondsLeft by remember { mutableIntStateOf(totalSeconds) }
    val rewardUnlocked = secondsLeft <= 0

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val progress = ((totalSeconds - secondsLeft).toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val accent = if (rewardUnlocked) GoalEmerald else HintStepGold

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040812).copy(alpha = 0.96f))
            .padding(24.dp)
            .testTag("debug_test_ad_overlay")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(min = 340.dp, max = 480.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF13223A), Color(0xFF070E1C))
                    )
                )
                .border(1.2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
                .padding(horizontal = 24.dp, vertical = 22.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = strings.debugTestAdBadge,
                    fontFamily = OrbitronFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Text(
                text = strings.debugTestAdTitle,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFFF0F8FF)
            )

            LinearProgressIndicator(
                progress = { progress },
                color = accent,
                trackColor = Color(0xFF1E3252),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Text(
                text = if (rewardUnlocked) strings.debugTestAdClaim else strings.debugTestAdCountdownText(secondsLeft),
                fontFamily = SpaceGroteskFamily,
                fontSize = 14.sp,
                color = Color(0xFFBBD0E8)
            )

            if (rewardUnlocked) {
                ChamferedNeonButton(
                    text = strings.debugTestAdClaim,
                    icon = Icons.Default.CheckCircle,
                    accentColor = GoalEmerald,
                    onClick = { onComplete(true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("debug_test_ad_claim_button")
                )
            } else {
                NoirFrostedActionButton(
                    text = strings.debugTestAdSkip,
                    accentColor = Color(0xFF8FB4DE),
                    onClick = { onComplete(false) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("debug_test_ad_skip_button")
                )
            }
        }
    }
}
