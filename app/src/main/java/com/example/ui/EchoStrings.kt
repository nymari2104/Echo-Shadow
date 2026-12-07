package com.example.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.core.DefeatReason
import java.util.Locale

enum class AppLanguage(val code: String) {
    VI("vi"),
    EN("en");

    companion object {
        fun fromCodeOrDevice(code: String?): AppLanguage {
            return when (code?.lowercase(Locale.ROOT)) {
                "vi" -> VI
                "en" -> EN
                else -> if (Locale.getDefault().language.lowercase(Locale.ROOT) == "vi") VI else EN
            }
        }
    }
}

data class EchoStrings(
    val language: AppLanguage,
    // Home Screen
    val homeContinuePrefix: String,
    val homeLevels: String,
    val homeSettings: String,
    val muteAudioCd: String,
    val unmuteAudioCd: String,
    val infoCd: String,
    // Level Select (Illustrated 2D Progression Map)
    val playNow: String,
    val world1Name: String,
    val world2Name: String,
    val levelsUnitLabel: String,
    val chapterPrevCd: String,
    val chapterNextCd: String,
    val world2LockedCta: String,
    val lockedLevelHint: String,
    val goHomeCd: String,
    val closeMenuCd: String,
    val completedLevelCd: String,
    // Settings Dialog
    val settingsTitle: String,
    val languageTitle: String,
    val languageSubtitle: String,
    val sfxTitle: String,
    val sfxSubtitle: String,
    val ambientTitle: String,
    val ambientSubtitle: String,
    val hintsBalanceTitle: String,
    val hintsBalanceSubtitle: String,
    val watchAdChipLabel: String,
    val privacyOptionsTitle: String,
    val privacyOptionsSubtitle: String,
    val privacyOptionsButton: String,
    val resetProgressLabel: String,
    val closeButton: String,
    val privacyFooterSuffix: String,
    // Watch Ad Confirmation Modal
    val outOfHintsTitle: String,
    val getFreeHintTitle: String,
    val watchAdSubtitle: String,
    val watchAdConfirm: String,
    val watchAdLoading: String,
    val watchAdUnavailable: String,
    val watchAdRetry: String,
    val watchAdCancel: String,
    val debugTestAdAction: String,
    val debugTestAdBadge: String,
    val debugTestAdTitle: String,
    val debugTestAdClaim: String,
    val debugTestAdSkip: String,
    // Info / How to Play Dialog
    val infoTitle: String,
    val infoBullet1: String,
    val infoBullet2: String,
    val infoBullet3: String,
    val infoBullet4: String,
    val infoConfirm: String,
    // Gameplay HUD & Popups
    val dpadUpCd: String,
    val dpadDownCd: String,
    val dpadLeftCd: String,
    val dpadRightCd: String,
    val hintCd: String,
    val undoCd: String,
    val restartCd: String,
    val menuCd: String,
    val victoryTitle: String,
    val replayAction: String,
    val nextLevelAction: String,
    val undoAction: String,
    val retryAction: String
) {
    fun hintsRemainingText(count: Int): String = "$hintsBalanceTitle: $count"

    fun debugTestAdCountdownText(secondsLeft: Int): String = when (language) {
        AppLanguage.VI -> "Phần thưởng +1 gợi ý sau ${secondsLeft}s..."
        AppLanguage.EN -> "Reward (+1 hint) in ${secondsLeft}s..."
    }
    fun homeContinueLabel(worldId: Int, levelInWorld: Int): String =
        "$homeContinuePrefix • $worldId-$levelInWorld"

    fun playLevelCta(levelInWorld: Int): String = when (language) {
        AppLanguage.VI -> "CHƠI MÀN $levelInWorld"
        AppLanguage.EN -> "PLAY LEVEL $levelInWorld"
    }

    fun worldHeaderTitle(worldId: Int): String =
        if (worldId == 2) world2Name else world1Name

    fun levelNodeCd(worldId: Int, levelInWorld: Int, completed: Boolean, unlocked: Boolean = true): String = when (language) {
        AppLanguage.VI -> when {
            !unlocked -> "Màn $worldId-$levelInWorld, đang khóa"
            completed -> "Màn $worldId-$levelInWorld, đã hoàn thành"
            else -> "Màn $worldId-$levelInWorld"
        }
        AppLanguage.EN -> when {
            !unlocked -> "Level $worldId-$levelInWorld, locked"
            completed -> "Level $worldId-$levelInWorld, completed"
            else -> "Level $worldId-$levelInWorld"
        }
    }

    fun lockedLevelDetailHint(prevWorldId: Int, prevLevelInWorld: Int): String = when (language) {
        AppLanguage.VI -> "Hoàn thành Màn $prevWorldId-$prevLevelInWorld để mở khóa"
        AppLanguage.EN -> "Complete Level $prevWorldId-$prevLevelInWorld to unlock"
    }

    fun chapterLabel(chapterIndex: Int): String = if (chapterIndex == 0) "I · 1–10" else "II · 11–20"

    fun resetProgressText(completed: Int, total: Int): String =
        "$resetProgressLabel ($completed/$total)"

    fun privacyFooter(versionName: String): String =
        "Echo Shadow v$versionName • $privacyFooterSuffix"

    fun victorySubtitle(worldId: Int, levelInWorld: Int, steps: Int): String = when (language) {
        AppLanguage.VI -> "Vượt qua màn $worldId-$levelInWorld sau $steps bước."
        AppLanguage.EN -> "Level $worldId-$levelInWorld cleared in $steps steps."
    }

    fun defeatTitle(reason: DefeatReason?): String = when (language) {
        AppLanguage.VI -> when (reason) {
            DefeatReason.ABYSS_FALL -> "RƠI VÀO HƯ KHÔNG"
            DefeatReason.DIRECT_COLLISION -> "NGHỊCH LÝ THỜI GIAN"
            DefeatReason.SWAP_COLLISION -> "DÒNG THỜI GIAN RẠN VỠ"
            DefeatReason.TRAPPED_BY_ONE_WAY -> "LỐI ĐI ĐÃ KHÓA"
            null -> "NGHỊCH LÝ THỜI GIAN"
        }
        AppLanguage.EN -> when (reason) {
            DefeatReason.ABYSS_FALL -> "LOST IN THE VOID"
            DefeatReason.DIRECT_COLLISION -> "TIME PARADOX"
            DefeatReason.SWAP_COLLISION -> "TIMELINE FRACTURED"
            DefeatReason.TRAPPED_BY_ONE_WAY -> "PATH LOCKED"
            null -> "TIME PARADOX"
        }
    }

    fun defeatSubtitle(reason: DefeatReason?): String = when (language) {
        AppLanguage.VI -> when (reason) {
            DefeatReason.ABYSS_FALL -> "Bước chân đã trượt khỏi rìa kiến trúc."
            DefeatReason.DIRECT_COLLISION -> "Bạn đã va chạm trực tiếp với Cái Bóng."
            DefeatReason.SWAP_COLLISION -> "Bạn và Cái Bóng đã bước xuyên qua nhau."
            DefeatReason.TRAPPED_BY_ONE_WAY -> "Không còn hướng di chuyển hợp lệ phía trước."
            null -> "Dòng thời gian đã bị phá vỡ."
        }
        AppLanguage.EN -> when (reason) {
            DefeatReason.ABYSS_FALL -> "You stepped beyond the edge into darkness."
            DefeatReason.DIRECT_COLLISION -> "You collided with your own shadow."
            DefeatReason.SWAP_COLLISION -> "You crossed paths with your shadow."
            DefeatReason.TRAPPED_BY_ONE_WAY -> "No valid moves remain ahead."
            null -> "The timeline has collapsed."
        }
    }
}

private val VietnameseStrings = EchoStrings(
    language = AppLanguage.VI,
    homeContinuePrefix = "CHƠI TIẾP",
    homeLevels = "CHỌN MÀN",
    homeSettings = "CÀI ĐẶT",
    muteAudioCd = "Tắt âm thanh",
    unmuteAudioCd = "Bật âm thanh",
    infoCd = "Hướng dẫn chơi",
    playNow = "CHƠI NGAY",
    world1Name = "KHỞI NGUYÊN",
    world2Name = "DỊCH CHUYỂN",
    levelsUnitLabel = "MÀN",
    chapterPrevCd = "Chương trước (1–10)",
    chapterNextCd = "Chương sau (11–20)",
    world2LockedCta = "HOÀN THÀNH 1-20",
    lockedLevelHint = "Hoàn thành màn trước để mở khóa",
    goHomeCd = "Về màn hình chính",
    closeMenuCd = "Đóng menu chọn màn",
    completedLevelCd = "Đã hoàn thành",
    settingsTitle = "CÀI ĐẶT",
    languageTitle = "Ngôn ngữ",
    languageSubtitle = "Chuyển nhanh Tiếng Việt / English",
    sfxTitle = "Hiệu ứng âm thanh (SFX)",
    sfxSubtitle = "Đá, pha lê, bước đi stereo & rung phản hồi",
    ambientTitle = "Không gian nền (Ambient)",
    ambientSubtitle = "Âm nền tối giản tự đổi sắc thái World 1 & 2",
    hintsBalanceTitle = "Lượt gợi ý",
    hintsBalanceSubtitle = "Dùng 1 lượt để tô vàng bước tiếp theo • Xem QC nhận +1",
    watchAdChipLabel = "+1 QC",
    privacyOptionsTitle = "Quyền riêng tư quảng cáo",
    privacyOptionsSubtitle = "Quản lý tùy chọn đồng ý quảng cáo (UMP / GDPR)",
    privacyOptionsButton = "TÙY CHỌN",
    resetProgressLabel = "Đặt lại",
    closeButton = "ĐÓNG",
    privacyFooterSuffix = "Hỗ trợ quảng cáo",
    outOfHintsTitle = "HẾT LƯỢT GỢI Ý",
    getFreeHintTitle = "NHẬN THÊM GỢI Ý",
    watchAdSubtitle = "Xem một quảng cáo ngắn để nhận ngay +1 lượt gợi ý bước tiếp theo.",
    watchAdConfirm = "XEM QC (+1)",
    watchAdLoading = "Đang tải quảng cáo...",
    watchAdUnavailable = "Chưa tải được quảng cáo. Kiểm tra kết nối mạng rồi thử lại.",
    watchAdRetry = "TẢI LẠI QC",
    watchAdCancel = "ĐỂ SAU",
    debugTestAdAction = "TEST QC (+1)",
    debugTestAdBadge = "DEBUG TEST AD • EMULATOR SANDBOX",
    debugTestAdTitle = "Quảng Cáo Thử Nghiệm AdMob",
    debugTestAdClaim = "NHẬN +1 GỢI Ý",
    debugTestAdSkip = "ĐÓNG (KHÔNG THƯỞNG)",
    infoTitle = "CÁCH CHƠI • ECHO SHADOW",
    infoBullet1 = "• K bước đầu tiên được ghi lại ở hàng ô đỏ phía trên. Khi đủ K bước, Cái Bóng xuất hiện tại điểm xuất phát và lặp lại đúng chuỗi bước đó.",
    infoBullet2 = "• Phối hợp cùng Cái Bóng kích hoạt Công tắc Cam/Hồng để mở cầu năng lượng dẫn tới Khối Lục Bảo.",
    infoBullet3 = "• Tránh va chạm hoặc bước xuyên qua Cái Bóng (Nghịch lý Thời gian) và đừng trượt chân xuống vực!",
    infoBullet4 = "• World 2 (Cổng Lượng Tử): Bước hoặc rơi vào cổng sẽ dịch chuyển hai chiều tức thời sang cổng cùng màu.",
    infoConfirm = "ĐÃ HIỂU",
    dpadUpCd = "Leo lên",
    dpadDownCd = "Leo xuống",
    dpadLeftCd = "Sang trái",
    dpadRightCd = "Sang phải",
    hintCd = "Gợi ý",
    undoCd = "Lùi 1 bước",
    restartCd = "Chơi lại",
    menuCd = "Chọn màn",
    victoryTitle = "ĐỒNG BỘ HOÀN TẤT",
    replayAction = "CHƠI LẠI",
    nextLevelAction = "MÀN TIẾP",
    undoAction = "LÙI 1 BƯỚC",
    retryAction = "THỬ LẠI"
)

private val EnglishStrings = EchoStrings(
    language = AppLanguage.EN,
    homeContinuePrefix = "CONTINUE",
    homeLevels = "LEVELS",
    homeSettings = "SETTINGS",
    muteAudioCd = "Mute audio",
    unmuteAudioCd = "Unmute audio",
    infoCd = "How to play",
    playNow = "PLAY",
    world1Name = "GENESIS",
    world2Name = "QUANTUM WARP",
    levelsUnitLabel = "LEVELS",
    chapterPrevCd = "Previous chapter (1–10)",
    chapterNextCd = "Next chapter (11–20)",
    world2LockedCta = "CLEAR 1-20",
    lockedLevelHint = "Clear previous level to unlock",
    goHomeCd = "Return to Home",
    closeMenuCd = "Close level menu",
    completedLevelCd = "Completed",
    settingsTitle = "SETTINGS",
    languageTitle = "Language",
    languageSubtitle = "Switch instantly between English & Tiếng Việt",
    sfxTitle = "Sound Effects (SFX)",
    sfxSubtitle = "Stone, crystal acoustics, stereo steps & haptics",
    ambientTitle = "Ambient Soundscape",
    ambientSubtitle = "Minimalist atmosphere shifting between World 1 & 2",
    hintsBalanceTitle = "Step Hints",
    hintsBalanceSubtitle = "Spend 1 hint to reveal the next step • Watch Ad for +1",
    watchAdChipLabel = "+1 AD",
    privacyOptionsTitle = "Ad Privacy Options",
    privacyOptionsSubtitle = "Manage your ad consent preferences (UMP / GDPR)",
    privacyOptionsButton = "MANAGE",
    resetProgressLabel = "Reset",
    closeButton = "CLOSE",
    privacyFooterSuffix = "Ad-Supported",
    outOfHintsTitle = "OUT OF HINTS",
    getFreeHintTitle = "EARN FREE HINT",
    watchAdSubtitle = "Watch a short rewarded ad to earn +1 step-by-step hint.",
    watchAdConfirm = "WATCH AD (+1)",
    watchAdLoading = "Loading ad...",
    watchAdUnavailable = "Ad unavailable right now. Check your connection and retry.",
    watchAdRetry = "RETRY AD",
    watchAdCancel = "LATER",
    debugTestAdAction = "TEST AD (+1)",
    debugTestAdBadge = "DEBUG TEST AD • EMULATOR SANDBOX",
    debugTestAdTitle = "AdMob Rewarded Test Preview",
    debugTestAdClaim = "CLAIM +1 HINT",
    debugTestAdSkip = "CLOSE (NO REWARD)",
    infoTitle = "HOW TO PLAY • ECHO SHADOW",
    infoBullet1 = "• Your first K moves are recorded in the crimson slots above. Once filled, your Obsidian Shadow spawns at the start and replays them.",
    infoBullet2 = "• Coordinate with your Shadow to hold Amber/Magenta switches and materialize energy bridges to the Emerald Goal.",
    infoBullet3 = "• Never collide or cross paths with your Shadow (Time Paradox), and stay off the abyss edge.",
    infoBullet4 = "• World 2 (Quantum Portals): Stepping or dropping into a portal warps bidirectionally to its paired color gate.",
    infoConfirm = "GOT IT",
    dpadUpCd = "Climb Up",
    dpadDownCd = "Climb Down",
    dpadLeftCd = "Move Left",
    dpadRightCd = "Move Right",
    hintCd = "Hint",
    undoCd = "Undo Step",
    restartCd = "Restart",
    menuCd = "Levels",
    victoryTitle = "ECHO SYNCHRONIZED",
    replayAction = "REPLAY",
    nextLevelAction = "NEXT LEVEL",
    undoAction = "UNDO",
    retryAction = "RETRY"
)

fun echoStringsFor(language: AppLanguage): EchoStrings = when (language) {
    AppLanguage.VI -> VietnameseStrings
    AppLanguage.EN -> EnglishStrings
}

val LocalEchoStrings = staticCompositionLocalOf<EchoStrings> { EnglishStrings }
