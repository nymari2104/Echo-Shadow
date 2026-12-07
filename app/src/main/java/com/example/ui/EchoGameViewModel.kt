package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ads.EchoConsentManager
import com.example.ads.EchoRewardedAdManager
import com.example.ads.RewardedAdUiState
import com.example.audio.EchoSoundEngine
import com.example.core.DefeatReason
import com.example.core.Direction
import com.example.core.GameManager
import com.example.core.GameStateSnapshot
import com.example.core.GameStatus
import com.example.core.HintEconomy
import com.example.core.HintRequestOutcome
import com.example.core.LevelData
import com.example.core.LevelProgression
import com.example.core.LevelRepository
import com.example.core.LevelSolutions
import com.example.data.EchoProgressStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class AppScreen {
    HOME,
    LEVEL_SELECT,
    GAMEPLAY
}

data class EchoUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val returnScreen: AppScreen = AppScreen.HOME,
    val levels: List<LevelData>,
    val currentLevelIndex: Int,
    val gameSnapshot: GameStateSnapshot,
    val completedLevelIds: Set<Int> = emptySet(),
    val bestStepsByLevel: Map<Int, Int> = emptyMap(),
    val isSoundEnabled: Boolean = true,
    val isAmbientEnabled: Boolean = true,
    val hintCount: Int = HintEconomy.DEFAULT_INITIAL_HINTS,
    val isStepHintActive: Boolean = false,
    val showWatchAdDialog: Boolean = false,
    val showDebugTestAdOverlay: Boolean = false,
    val rewardedAdState: RewardedAdUiState = RewardedAdUiState.LOADING,
    val adErrorDetail: String? = null,
    val isPrivacyOptionsRequired: Boolean = false,
    val language: AppLanguage = AppLanguage.fromCodeOrDevice(null),
    val showSettingsDialog: Boolean = false,
    val showInfoDialog: Boolean = false,
    val showJsonDialog: Boolean = false,
    val jsonDraft: String = "",
    val jsonErrorMessage: String? = null,
    val invalidCommandTick: Int = 0
)

class EchoGameViewModel(application: Application) : AndroidViewModel(application) {

    private val progressStore = EchoProgressStore(application.applicationContext)
    private val soundEngine = EchoSoundEngine()
    private val consentManager = EchoConsentManager(application.applicationContext)
    private val rewardedAdManager = EchoRewardedAdManager(application.applicationContext)
    private var consentGatheringStarted = false

    private val allLevels = LevelRepository.defaultLevels.toMutableList()
    private val gameManager = GameManager(allLevels.first())

    private val _uiState = MutableStateFlow(
        EchoUiState(
            currentScreen = AppScreen.HOME,
            returnScreen = AppScreen.HOME,
            levels = allLevels.toList(),
            currentLevelIndex = 0,
            gameSnapshot = gameManager.getSnapshot(),
            rewardedAdState = rewardedAdManager.state.value,
            jsonDraft = allLevels.first().toJsonString(2)
        )
    )
    val uiState: StateFlow<EchoUiState> = _uiState.asStateFlow()

    init {
        soundEngine.setWorld(allLevels.first().worldId)
        viewModelScope.launch {
            rewardedAdManager.state.collect { adState ->
                _uiState.update { it.copy(rewardedAdState = adState) }
            }
        }
        viewModelScope.launch {
            rewardedAdManager.lastErrorDetail.collect { detail ->
                _uiState.update { it.copy(adErrorDetail = detail) }
            }
        }
        viewModelScope.launch {
            consentManager.isPrivacyOptionsRequired.collect { required ->
                _uiState.update { it.copy(isPrivacyOptionsRequired = required) }
            }
        }
        viewModelScope.launch {
            val saved = progressStore.progressFlow.first()
            val requestedIdx = saved.currentLevelIndex.coerceIn(0, allLevels.lastIndex)
            val safeIdx = if (LevelProgression.isLevelUnlocked(requestedIdx, allLevels, saved.completedLevelIds)) {
                requestedIdx
            } else {
                LevelProgression.highestUnlockedIndex(allLevels, saved.completedLevelIds)
            }
            val restoredLevel = allLevels[safeIdx]
            gameManager.loadLevel(restoredLevel)
            soundEngine.isSfxEnabled = saved.isSoundEnabled
            soundEngine.isAmbientEnabled = saved.isAmbientEnabled
            soundEngine.setWorld(restoredLevel.worldId)

            val restoredLanguage = AppLanguage.fromCodeOrDevice(saved.languageCode)

            _uiState.update {
                it.copy(
                    currentLevelIndex = safeIdx,
                    gameSnapshot = gameManager.getSnapshot(),
                    completedLevelIds = saved.completedLevelIds,
                    bestStepsByLevel = saved.bestStepsByLevel,
                    isSoundEnabled = saved.isSoundEnabled,
                    isAmbientEnabled = saved.isAmbientEnabled,
                    hintCount = saved.hintCount,
                    language = restoredLanguage,
                    jsonDraft = restoredLevel.toJsonString(2)
                )
            }
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        soundEngine.setAppForeground(inForeground)
    }

    /**
     * Runs Google UMP consent check once per session and initializes AdMob strictly when
     * consent allows ad requests. Safe on devices without Play Services or offline.
     */
    fun gatherAdConsent(activity: Activity) {
        if (consentGatheringStarted) return
        consentGatheringStarted = true

        if (consentManager.canRequestAds) {
            rewardedAdManager.initializeIfAllowed(true)
        }
        consentManager.gatherConsent(activity) { canRequestAds ->
            rewardedAdManager.initializeIfAllowed(canRequestAds)
        }
    }

    /**
     * Presents the UMP Privacy Options form from Settings when mandated by region (EEA/UK/US).
     */
    fun showPrivacyOptions(activity: Activity) {
        soundEngine.playUiClick()
        consentManager.showPrivacyOptionsForm(activity) { canRequestAds ->
            rewardedAdManager.initializeIfAllowed(canRequestAds)
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }

    fun openHome() {
        soundEngine.playUiClick()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.HOME,
                showSettingsDialog = false,
                showInfoDialog = false
            )
        }
    }

    fun playCurrentLevel() {
        soundEngine.playUiClick()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.GAMEPLAY,
                showSettingsDialog = false,
                showInfoDialog = false
            )
        }
    }

    fun openLevelSelect(fromScreen: AppScreen = _uiState.value.currentScreen) {
        soundEngine.playUiClick()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.LEVEL_SELECT,
                returnScreen = if (fromScreen == AppScreen.LEVEL_SELECT) it.returnScreen else fromScreen,
                showSettingsDialog = false,
                showInfoDialog = false
            )
        }
    }

    fun closeLevelSelect() {
        soundEngine.playUiClick()
        _uiState.update { it.copy(currentScreen = it.returnScreen) }
    }

    fun toggleSound() {
        val nextEnabled = !_uiState.value.isSoundEnabled
        soundEngine.isSfxEnabled = nextEnabled
        if (nextEnabled) soundEngine.playUiClick()
        _uiState.update { it.copy(isSoundEnabled = nextEnabled) }
        viewModelScope.launch {
            progressStore.saveSoundEnabled(nextEnabled)
        }
    }

    fun toggleAmbient() {
        val nextAmbient = !_uiState.value.isAmbientEnabled
        soundEngine.isAmbientEnabled = nextAmbient
        soundEngine.playUiClick()
        _uiState.update { it.copy(isAmbientEnabled = nextAmbient) }
        viewModelScope.launch {
            progressStore.saveAmbientEnabled(nextAmbient)
        }
    }

    fun toggleMasterAudio() {
        val state = _uiState.value
        val nextEnabled = !(state.isSoundEnabled || state.isAmbientEnabled)
        soundEngine.isSfxEnabled = nextEnabled
        soundEngine.isAmbientEnabled = nextEnabled
        if (nextEnabled) soundEngine.playUiClick()
        _uiState.update {
            it.copy(
                isSoundEnabled = nextEnabled,
                isAmbientEnabled = nextEnabled
            )
        }
        viewModelScope.launch {
            progressStore.saveSoundEnabled(nextEnabled)
            progressStore.saveAmbientEnabled(nextEnabled)
        }
    }

    fun setLanguage(language: AppLanguage) {
        if (_uiState.value.language == language) return
        soundEngine.playUiClick()
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch {
            progressStore.saveLanguageCode(language.code)
        }
    }

    fun setShowSettingsDialog(visible: Boolean) {
        soundEngine.playUiClick()
        _uiState.update { it.copy(showSettingsDialog = visible) }
    }

    fun setShowInfoDialog(visible: Boolean) {
        soundEngine.playUiClick()
        _uiState.update { it.copy(showInfoDialog = visible) }
    }

    fun resetProgress() {
        soundEngine.playUiClick()
        val firstLevel = allLevels.first()
        gameManager.loadLevel(firstLevel)
        soundEngine.setWorld(firstLevel.worldId)
        soundEngine.resetPhrase()
        _uiState.update {
            it.copy(
                currentLevelIndex = 0,
                gameSnapshot = gameManager.getSnapshot(),
                completedLevelIds = emptySet(),
                bestStepsByLevel = emptyMap(),
                isStepHintActive = false,
                jsonDraft = firstLevel.toJsonString(2),
                showSettingsDialog = false
            )
        }
        viewModelScope.launch {
            progressStore.clearProgress()
        }
    }

    fun move(direction: Direction) {
        val prevSnapshot = _uiState.value.gameSnapshot
        val prevHint = LevelSolutions.computeStepHint(prevSnapshot.level.id, prevSnapshot.moveHistory)
        val (moved, snapshot) = gameManager.executeTurn(direction)
        if (moved) {
            playTurnSound(prevSnapshot, snapshot)
        }

        var progressChanged = false
        var latestCompleted = _uiState.value.completedLevelIds
        var latestBest = _uiState.value.bestStepsByLevel
        var latestIndex = _uiState.value.currentLevelIndex

        _uiState.update { state ->
            val updatedCompleted = if (snapshot.status == GameStatus.VICTORY) {
                progressChanged = true
                state.completedLevelIds + snapshot.level.id
            } else {
                state.completedLevelIds
            }
            val updatedBest = if (snapshot.status == GameStatus.VICTORY) {
                val prevBest = state.bestStepsByLevel[snapshot.level.id]
                val newBest = if (prevBest == null) snapshot.stepCount else minOf(prevBest, snapshot.stepCount)
                state.bestStepsByLevel + (snapshot.level.id to newBest)
            } else {
                state.bestStepsByLevel
            }
            val nextStepHintActive = HintEconomy.shouldKeepStepHintAfterMove(
                wasActive = state.isStepHintActive,
                moved = moved,
                prevHint = prevHint,
                executedDirection = direction,
                newStatus = snapshot.status
            )

            latestCompleted = updatedCompleted
            latestBest = updatedBest
            latestIndex = state.currentLevelIndex

            state.copy(
                gameSnapshot = snapshot,
                completedLevelIds = updatedCompleted,
                bestStepsByLevel = updatedBest,
                isStepHintActive = nextStepHintActive,
                invalidCommandTick = if (!moved) state.invalidCommandTick + 1 else state.invalidCommandTick
            )
        }

        if (progressChanged) {
            viewModelScope.launch {
                progressStore.saveProgress(
                    currentLevelIndex = latestIndex,
                    completedLevelIds = latestCompleted,
                    bestStepsByLevel = latestBest
                )
            }
        }
    }

    private fun playTurnSound(prev: GameStateSnapshot, next: GameStateSnapshot) {
        val worldId = next.level.worldId
        val levelMaxX = maxOf(
            next.level.start.x,
            next.level.goal.x,
            next.level.roads.maxOfOrNull { it.x } ?: 1,
            next.level.inactiveRoads.maxOfOrNull { it.x } ?: 1,
            next.level.secondaryInactiveRoads.maxOfOrNull { it.x } ?: 1
        ).coerceAtLeast(1)
        val panForX: (Int) -> Float = { x ->
            ((x.toFloat() / levelMaxX.toFloat()) * 2f - 1f) * 0.65f
        }
        val pan = panForX(next.playerPos.x)
        val shadowJustSpawned = prev.shadowPos == null && next.shadowPos != null

        when {
            next.status == GameStatus.VICTORY -> soundEngine.playVictory(worldId)
            next.status == GameStatus.DEFEAT && next.defeatReason == DefeatReason.ABYSS_FALL ->
                soundEngine.playAbyss(pan)
            next.status == GameStatus.DEFEAT &&
                (next.defeatReason == DefeatReason.DIRECT_COLLISION ||
                    next.defeatReason == DefeatReason.SWAP_COLLISION) -> soundEngine.playParadox(pan)
            next.playerWarpEntry != null || next.shadowWarpEntry != null -> {
                val entryCoord = next.playerWarpEntry ?: next.shadowWarpEntry!!
                val exitCoord = if (next.playerWarpEntry != null) {
                    next.playerPos
                } else {
                    next.shadowPos ?: entryCoord
                }
                soundEngine.playTeleport(
                    entryPan = panForX(entryCoord.x),
                    exitPan = panForX(exitCoord.x),
                    worldId = worldId
                )
            }
            (next.pressedPlates - prev.pressedPlates).isNotEmpty() ->
                soundEngine.playPlate(pan, worldId)
            next.playerPos.y < prev.playerPos.y && abs(next.playerPos.x - prev.playerPos.x) == 1 ->
                soundEngine.playDrop(pan, worldId)
            next.playerPos.x == prev.playerPos.x && next.playerPos.y != prev.playerPos.y ->
                soundEngine.playClimb(isUp = next.playerPos.y > prev.playerPos.y, pan = pan, worldId = worldId)
            else -> soundEngine.playStep(pan, worldId)
        }

        if (shadowJustSpawned && next.status == GameStatus.PLAYING) {
            soundEngine.playShadowSpawn(pan, worldId)
        }
    }

    /**
     * Instant zero-delay level restart.
     */
    fun restartLevel() {
        soundEngine.playRestart(gameManager.level.worldId)
        val snapshot = gameManager.restart()
        _uiState.update { it.copy(gameSnapshot = snapshot, isStepHintActive = false) }
    }

    fun undoStep() {
        soundEngine.playUndo(gameManager.level.worldId)
        val snapshot = gameManager.undo()
        _uiState.update { it.copy(gameSnapshot = snapshot) }
    }

    fun playLockedFeedback() {
        soundEngine.playUndo(gameManager.level.worldId)
    }

    fun selectLevel(index: Int, startGameplay: Boolean = true) {
        val target = allLevels.getOrNull(index) ?: return
        if (!LevelProgression.isLevelUnlocked(index, allLevels, _uiState.value.completedLevelIds)) {
            playLockedFeedback()
            return
        }
        soundEngine.playUiClick()
        gameManager.loadLevel(target)
        soundEngine.setWorld(target.worldId)
        soundEngine.resetPhrase()
        _uiState.update {
            it.copy(
                currentLevelIndex = index,
                gameSnapshot = gameManager.getSnapshot(),
                currentScreen = if (startGameplay) AppScreen.GAMEPLAY else it.currentScreen,
                isStepHintActive = false,
                jsonDraft = target.toJsonString(2),
                jsonErrorMessage = null
            )
        }
        viewModelScope.launch {
            progressStore.saveCurrentLevelIndex(index)
        }
    }

    fun prevLevel() {
        val prevIdx = _uiState.value.currentLevelIndex - 1
        if (prevIdx >= 0) {
            selectLevel(prevIdx, startGameplay = true)
        }
    }

    fun nextLevel() {
        val nextIdx = _uiState.value.currentLevelIndex + 1
        if (nextIdx in allLevels.indices &&
            LevelProgression.isLevelUnlocked(nextIdx, allLevels, _uiState.value.completedLevelIds)
        ) {
            selectLevel(nextIdx, startGameplay = true)
        }
    }

    /**
     * In-game 💡 button: consumes 1 hint charge to reveal the single next step in gold,
     * avoids double-charging if the current step is already revealed, or opens the
     * Watch Ad confirmation modal when remaining hints reach 0.
     */
    fun requestStepHint() {
        val state = _uiState.value
        val snapshot = state.gameSnapshot
        val availableHint = LevelSolutions.computeStepHint(snapshot.level.id, snapshot.moveHistory)
        when (
            val outcome = HintEconomy.requestHint(
                hintCount = state.hintCount,
                isStepHintActive = state.isStepHintActive,
                status = snapshot.status,
                availableStepHint = availableHint
            )
        ) {
            HintRequestOutcome.Unavailable -> return
            HintRequestOutcome.AlreadyRevealed -> {
                soundEngine.playUiClick()
            }
            is HintRequestOutcome.Revealed -> {
                soundEngine.playUiClick()
                _uiState.update {
                    it.copy(
                        hintCount = outcome.remainingHints,
                        isStepHintActive = true
                    )
                }
                viewModelScope.launch {
                    progressStore.saveHintCount(outcome.remainingHints)
                }
            }
            HintRequestOutcome.NeedsAdReward -> {
                soundEngine.playUiClick()
                rewardedAdManager.ensureLoaded()
                _uiState.update { it.copy(showWatchAdDialog = true) }
            }
        }
    }

    fun openWatchAdDialog() {
        soundEngine.playUiClick()
        rewardedAdManager.ensureLoaded()
        _uiState.update { it.copy(showWatchAdDialog = true) }
    }

    fun dismissWatchAdDialog() {
        soundEngine.playUiClick()
        _uiState.update { it.copy(showWatchAdDialog = false) }
    }

    fun retryLoadRewardedAd(loadContext: Context? = null) {
        soundEngine.playUiClick()
        if (!consentManager.canRequestAds && loadContext is Activity) {
            consentManager.gatherConsent(loadContext) { canRequestAds ->
                rewardedAdManager.initializeIfAllowed(canRequestAds)
                if (canRequestAds) {
                    rewardedAdManager.preloadAd(force = true, loadContext = loadContext)
                }
            }
        } else {
            rewardedAdManager.initializeIfAllowed(consentManager.canRequestAds)
            rewardedAdManager.preloadAd(force = true, loadContext = loadContext)
        }
    }

    /**
     * Debug-only sandbox fallback so Rewarded Ad flow can be tested end-to-end inside
     * emulators where Google Mobile Ads servers are unreachable or return no-fill.
     * Completely disabled in release builds.
     */
    fun startDebugTestAd() {
        if (!BuildConfig.DEBUG) return
        soundEngine.playUiClick()
        soundEngine.setAppForeground(false)
        _uiState.update {
            it.copy(
                showWatchAdDialog = false,
                showDebugTestAdOverlay = true
            )
        }
    }

    fun completeDebugTestAd(earnedReward: Boolean) {
        if (!BuildConfig.DEBUG) return
        soundEngine.setAppForeground(true)
        if (earnedReward) {
            var updatedCount = HintEconomy.DEFAULT_INITIAL_HINTS
            _uiState.update { state ->
                updatedCount = HintEconomy.applyAdReward(state.hintCount)
                state.copy(
                    hintCount = updatedCount,
                    showDebugTestAdOverlay = false
                )
            }
            soundEngine.playPlate(0f, gameManager.level.worldId)
            viewModelScope.launch {
                progressStore.saveHintCount(updatedCount)
            }
        } else {
            _uiState.update { it.copy(showDebugTestAdOverlay = false) }
        }
    }

    fun watchRewardedAd(activity: Activity) {
        soundEngine.playUiClick()
        rewardedAdManager.showAd(
            activity = activity,
            onAdOpened = {
                soundEngine.setAppForeground(false)
            },
            onRewardEarned = {
                var updatedCount = HintEconomy.DEFAULT_INITIAL_HINTS
                _uiState.update { state ->
                    updatedCount = HintEconomy.applyAdReward(state.hintCount)
                    state.copy(hintCount = updatedCount)
                }
                viewModelScope.launch {
                    progressStore.saveHintCount(updatedCount)
                }
            },
            onAdClosed = { earnedReward ->
                soundEngine.setAppForeground(true)
                if (earnedReward) {
                    soundEngine.playPlate(0f, gameManager.level.worldId)
                    _uiState.update { it.copy(showWatchAdDialog = false) }
                }
            },
            onAdUnavailable = {
                // AdManager automatically triggers preload and updates rewardedAdState
            }
        )
    }

    fun openJsonEditor() {
        soundEngine.playUiClick()
        val currentJson = gameManager.level.toJsonString(2)
        _uiState.update {
            it.copy(
                showSettingsDialog = false,
                showInfoDialog = false,
                showJsonDialog = true,
                jsonDraft = currentJson,
                jsonErrorMessage = null
            )
        }
    }

    fun closeJsonEditor() {
        soundEngine.playUiClick()
        _uiState.update { it.copy(showJsonDialog = false, jsonErrorMessage = null) }
    }

    fun updateJsonDraft(newText: String) {
        _uiState.update { it.copy(jsonDraft = newText, jsonErrorMessage = null) }
    }

    fun loadCustomJsonLevel() {
        val draft = _uiState.value.jsonDraft
        val result = LevelData.fromJsonString(draft)
        result.fold(
            onSuccess = { parsedLevel ->
                soundEngine.playUiClick()
                val existingIndex = allLevels.indexOfFirst { it.id == parsedLevel.id }
                val targetIndex = if (existingIndex >= 0) {
                    allLevels[existingIndex] = parsedLevel
                    existingIndex
                } else {
                    allLevels.add(parsedLevel)
                    allLevels.lastIndex
                }
                gameManager.loadLevel(parsedLevel)
                soundEngine.setWorld(parsedLevel.worldId)
                soundEngine.resetPhrase()
                _uiState.update {
                    it.copy(
                        levels = allLevels.toList(),
                        currentLevelIndex = targetIndex,
                        gameSnapshot = gameManager.getSnapshot(),
                        currentScreen = AppScreen.GAMEPLAY,
                        isStepHintActive = false,
                        showJsonDialog = false,
                        jsonErrorMessage = null
                    )
                }
            },
            onFailure = { err ->
                _uiState.update {
                    it.copy(
                        jsonErrorMessage = "JSON không hợp lệ: ${err.message ?: "Kiểm tra cú pháp các trường toạ độ."}"
                    )
                }
            }
        )
    }
}
