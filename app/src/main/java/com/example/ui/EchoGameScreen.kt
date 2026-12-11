package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.ads.findActivity
import com.example.core.DefeatReason
import com.example.core.Direction
import com.example.core.GameStatus
import com.example.core.LevelProgression
import com.example.core.LevelSolutions
import kotlinx.coroutines.delay

private val NoirVoidFallback = Color(0xFF050914)

@Composable
fun EchoGameScreen(
    viewModel: EchoGameViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snapshot = uiState.gameSnapshot
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        context.findActivity()?.let { activity ->
            viewModel.gatherAdConsent(activity)
        }
        delay(350L)
        LevelMapAssetCache.prewarmWorld1(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.setAppForeground(true)
                Lifecycle.Event.ON_STOP -> viewModel.setAppForeground(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val currentWorldLevels = remember(uiState.levels, snapshot.level.worldId) {
        uiState.levels.filter { it.worldId == snapshot.level.worldId }
    }
    val currentIndexInWorld = remember(currentWorldLevels, snapshot.level.id) {
        currentWorldLevels.indexOfFirst { it.id == snapshot.level.id }.coerceAtLeast(0)
    }

    val performMove: (Direction) -> Unit = { dir ->
        if (uiState.isSoundEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        viewModel.move(dir)
    }

    val strings = remember(uiState.language) { echoStringsFor(uiState.language) }

    CompositionLocalProvider(LocalEchoStrings provides strings) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NoirVoidFallback)
        ) {
            Crossfade(
                targetState = uiState.currentScreen,
                animationSpec = tween(durationMillis = 260),
                label = "screenCrossfade"
            ) { screen ->
                when (screen) {
                    AppScreen.HOME -> {
                        EchoHomeScreen(
                            currentWorldId = snapshot.level.worldId,
                            currentLevelNumberInWorld = currentIndexInWorld + 1,
                            isSoundEnabled = uiState.isSoundEnabled,
                            isAmbientEnabled = uiState.isAmbientEnabled,
                            hintCount = uiState.hintCount,
                            isPrivacyOptionsRequired = uiState.isPrivacyOptionsRequired,
                            language = uiState.language,
                            completedCount = uiState.completedLevelIds.size,
                            totalLevelsCount = uiState.levels.size,
                            showSettingsDialog = uiState.showSettingsDialog,
                            showInfoDialog = uiState.showInfoDialog,
                            onContinuePlay = viewModel::playCurrentLevel,
                            onOpenLevelSelect = { viewModel.openLevelSelect(AppScreen.HOME) },
                            onToggleSound = viewModel::toggleSound,
                            onToggleAmbient = viewModel::toggleAmbient,
                            onToggleMasterAudio = viewModel::toggleMasterAudio,
                            onOpenWatchAd = viewModel::openWatchAdDialog,
                            onOpenPrivacyOptions = {
                                context.findActivity()?.let { activity ->
                                    viewModel.showPrivacyOptions(activity)
                                }
                            },
                            onSelectLanguage = viewModel::setLanguage,
                            onOpenSettings = { viewModel.setShowSettingsDialog(true) },
                            onDismissSettings = { viewModel.setShowSettingsDialog(false) },
                            onOpenInfo = { viewModel.setShowInfoDialog(true) },
                            onDismissInfo = { viewModel.setShowInfoDialog(false) },
                            onOpenJsonEditor = viewModel::openJsonEditor,
                            onResetProgress = viewModel::resetProgress,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    AppScreen.LEVEL_SELECT -> {
                        EchoLevelSelectScreen(
                            levels = uiState.levels,
                            currentLevelIndex = uiState.currentLevelIndex,
                            completedLevelIds = uiState.completedLevelIds,
                            showHomeShortcut = uiState.returnScreen == AppScreen.GAMEPLAY,
                            onLaunchLevel = { idx -> viewModel.selectLevel(idx, startGameplay = true) },
                            onLockedLevelTap = viewModel::playLockedFeedback,
                            onOpenHome = viewModel::openHome,
                            onClose = viewModel::closeLevelSelect,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    AppScreen.GAMEPLAY -> {
                        EchoGameplayView(
                            uiState = uiState,
                            indexInWorld = currentIndexInWorld,
                            worldTotalLevels = currentWorldLevels.size,
                            onMove = performMove,
                            onRestart = viewModel::restartLevel,
                            onUndo = viewModel::undoStep,
                            onPrevLevel = viewModel::prevLevel,
                            onNextLevel = viewModel::nextLevel,
                            onRequestHint = viewModel::requestStepHint,
                            onOpenLevelSelect = { viewModel.openLevelSelect(AppScreen.GAMEPLAY) },
                            onNavigateHome = viewModel::openHome,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            if (uiState.showJsonDialog) {
                BackHandler { viewModel.closeJsonEditor() }
                JsonLevelEditorDialog(
                    jsonDraft = uiState.jsonDraft,
                    errorMessage = uiState.jsonErrorMessage,
                    onJsonDraftChange = viewModel::updateJsonDraft,
                    onApplyJson = viewModel::loadCustomJsonLevel,
                    onDismiss = viewModel::closeJsonEditor
                )
            }

            if (uiState.showWatchAdDialog) {
                BackHandler { viewModel.dismissWatchAdDialog() }
                EchoWatchAdDialog(
                    hintCount = uiState.hintCount,
                    adState = uiState.rewardedAdState,
                    adErrorDetail = uiState.adErrorDetail,
                    onWatchAd = {
                        val activity = context.findActivity()
                        if (activity != null) {
                            viewModel.watchRewardedAd(activity)
                        } else {
                            viewModel.retryLoadRewardedAd()
                        }
                    },
                    onRetryLoad = { viewModel.retryLoadRewardedAd(context.findActivity()) },
                    onStartDebugTestAd = viewModel::startDebugTestAd,
                    onDismiss = viewModel::dismissWatchAdDialog
                )
            }

            if (BuildConfig.DEBUG && uiState.showDebugTestAdOverlay) {
                BackHandler { viewModel.completeDebugTestAd(earnedReward = false) }
                EchoDebugTestAdOverlay(
                    onComplete = viewModel::completeDebugTestAd
                )
            }
        }
    }
}

@Composable
private fun EchoGameplayView(
    uiState: EchoUiState,
    indexInWorld: Int,
    worldTotalLevels: Int,
    onMove: (Direction) -> Unit,
    onRestart: () -> Unit,
    onUndo: () -> Unit,
    onPrevLevel: () -> Unit,
    onNextLevel: () -> Unit,
    onRequestHint: () -> Unit,
    onOpenLevelSelect: () -> Unit,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = uiState.gameSnapshot
    val focusRequester = remember { FocusRequester() }
    var showOutcomeOverlay by remember { mutableStateOf(false) }

    val isHintVisible = uiState.isStepHintActive && snapshot.status == GameStatus.PLAYING
    val activeStepHint = remember(isHintVisible, snapshot.level.id, snapshot.moveHistory) {
        if (isHintVisible) {
            LevelSolutions.computeStepHint(snapshot.level.id, snapshot.moveHistory)
        } else {
            null
        }
    }

    BackHandler(enabled = !uiState.showJsonDialog) {
        onNavigateHome()
    }

    LaunchedEffect(snapshot.status, snapshot.defeatReason, snapshot.level.id, snapshot.stepCount) {
        if (snapshot.status == GameStatus.PLAYING) {
            showOutcomeOverlay = false
        } else if (snapshot.status == GameStatus.VICTORY) {
            showOutcomeOverlay = false
            val prev = snapshot.prevPlayerPos
            val goal = snapshot.level.goal
            val victoryPopupDelayMs = when {
                snapshot.playerWarpEntry != null -> 1250L
                prev != null && prev.y > goal.y && kotlin.math.abs(prev.x - goal.x) <= 1 -> 1200L
                else -> 1050L
            }
            delay(victoryPopupDelayMs)
            showOutcomeOverlay = true
        } else if (snapshot.status == GameStatus.DEFEAT && snapshot.defeatReason == DefeatReason.ABYSS_FALL) {
            showOutcomeOverlay = false
            delay(1000L)
            showOutcomeOverlay = true
        } else if (snapshot.status == GameStatus.DEFEAT &&
            (snapshot.defeatReason == DefeatReason.DIRECT_COLLISION ||
                snapshot.defeatReason == DefeatReason.SWAP_COLLISION)
        ) {
            showOutcomeOverlay = false
            delay(950L)
            showOutcomeOverlay = true
        } else {
            showOutcomeOverlay = true
        }
    }

    LaunchedEffect(uiState.showJsonDialog) {
        if (!uiState.showJsonDialog) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NoirVoidFallback)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (uiState.showJsonDialog) return@onPreviewKeyEvent false
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionLeft, Key.A -> {
                            onMove(Direction.LEFT)
                            true
                        }
                        Key.DirectionRight, Key.D -> {
                            onMove(Direction.RIGHT)
                            true
                        }
                        Key.DirectionUp, Key.W -> {
                            onMove(Direction.UP)
                            true
                        }
                        Key.DirectionDown, Key.S -> {
                            onMove(Direction.DOWN)
                            true
                        }
                        Key.R -> {
                            onRestart()
                            true
                        }
                        Key.Z, Key.U -> {
                            onUndo()
                            true
                        }
                        Key.H -> {
                            onRequestHint()
                            true
                        }
                        Key.Enter, Key.Spacebar -> {
                            if (snapshot.status == GameStatus.VICTORY) {
                                onNextLevel()
                                true
                            } else if (snapshot.status == GameStatus.DEFEAT) {
                                onRestart()
                                true
                            } else {
                                false
                            }
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        // 0. Full-bleed Architectural Neon Noir cityscape & drifting dust atmosphere
        NoirAtmosphereBackdrop(
            worldId = snapshot.level.worldId,
            modifier = Modifier.fillMaxSize()
        )

        // Safe-area container for board & HUD controls
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // 1. Full-screen 2.5D Side-View Grid Board in the center
            EchoGridBoard(
                snapshot = snapshot,
                onDirectionSwipe = onMove,
                modifier = Modifier.fillMaxSize()
            )

            // 2. Top-Center Step Squares (`shadowMaxSteps`) with Golden Step-by-Step Hint + World Indicator
            val canPrevLevel = uiState.currentLevelIndex > 0
            val canNextLevel = LevelProgression.isLevelUnlocked(
                globalIndex = uiState.currentLevelIndex + 1,
                levels = uiState.levels,
                completedLevelIds = uiState.completedLevelIds
            )
            EchoStepSquaresTopCenter(
                snapshot = snapshot,
                worldId = snapshot.level.worldId,
                indexInWorld = indexInWorld,
                worldTotalLevels = worldTotalLevels,
                canPrevLevel = canPrevLevel,
                canNextLevel = canNextLevel,
                stepHint = activeStepHint,
                onPrevLevel = onPrevLevel,
                onNextLevel = onNextLevel,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            )

            // 3. Top-Right Action Buttons (`💡` Step Hint + Count Badge, `↶` Undo, `↻` Restart, `☰` Level Select)
            EchoTopRightButtons(
                canUndo = snapshot.canUndo,
                hintCount = uiState.hintCount,
                isHintActive = activeStepHint != null,
                highlightUndo = activeStepHint?.needsUndo == true,
                onRestart = onRestart,
                onUndo = onUndo,
                onToggleHint = onRequestHint,
                onOpenMenu = onOpenLevelSelect,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 16.dp)
            )

            // 4. Bottom-Left Cross-Shaped 4-Way D-Pad (`▲`, `◀`, `▶`, `▼`) with Golden Next-Step Glow
            EchoCrossDpad(
                enabled = snapshot.status == GameStatus.PLAYING,
                hintDirection = if (activeStepHint != null && !activeStepHint.needsUndo) {
                    activeStepHint.direction
                } else {
                    null
                },
                onMove = onMove,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 24.dp, bottom = 20.dp)
            )

            // 5. Centered Neon Noir Frosted-Glass Victory / Defeat Overlay
            AnimatedVisibility(
                visible = showOutcomeOverlay && snapshot.status != GameStatus.PLAYING,
                enter = fadeIn(animationSpec = tween(240)) + scaleIn(
                    initialScale = 0.92f,
                    animationSpec = tween(260)
                ),
                exit = fadeOut(animationSpec = tween(150)) + scaleOut(
                    targetScale = 0.96f,
                    animationSpec = tween(150)
                ),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF040812).copy(alpha = 0.56f))
                        .padding(horizontal = 24.dp)
                ) {
                    EchoOutcomeOverlay(
                        snapshot = snapshot,
                        levelNumberInWorld = indexInWorld + 1,
                        onInstantRestart = onRestart,
                        onUndoStep = onUndo,
                        onNextLevel = onNextLevel
                    )
                }
            }
        }
    }
}
