package com.example.domain

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.AmethystMist
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.ChampagneGlow
import com.example.ui.theme.EmeraldBg
import com.example.ui.theme.EmeraldGold
import com.example.ui.theme.EmeraldInk
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LunarAccent
import com.example.ui.theme.LunarBgDeep
import com.example.ui.theme.LunarBgMid
import com.example.ui.theme.LunarSilver
import com.example.ui.theme.MidnightVelvet
import com.example.ui.theme.ObsidianPlum
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentGold
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.RoseQuartz

enum class AppLanguage(val code: String, val label: String) {
    RU("ru", "RU"),
    EN("en", "EN")
}

enum class CharmCategory(
    val titleRu: String,
    val titleEn: String,
    val accent: Color
) {
    ASTRAL("Астрал", "Astral", AmethystMist),
    ARTIFACT("Артефакты", "Artifacts", BurnishedGold),
    NATURE("Природа", "Nature", CelestialTeal),
    SIGN("Знаки", "Signs", RoseQuartz),
    DESTINY("Судьба", "Destiny", ChampagneGlow)
}

enum class CardTheme(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val isDark: Boolean,
    val backgroundColor: Color,
    val secondaryBgColor: Color,
    val textColor: Color,
    val accentColor: Color,
    val mutedTextColor: Color,
    val frameAlpha: Float,
    @DrawableRes val backgroundDrawableRes: Int?,
    val swatchColor: Color
) {
    CELESTIAL(
        id = "celestial",
        nameRu = "Полночь",
        nameEn = "Midnight",
        isDark = true,
        backgroundColor = MidnightVelvet,
        secondaryBgColor = ObsidianPlum,
        textColor = IvoryText,
        accentColor = BurnishedGold,
        mutedTextColor = ChampagneGlow.copy(alpha = 0.72f),
        frameAlpha = 0.65f,
        backgroundDrawableRes = R.drawable.img_card_celestial,
        swatchColor = Color(0xFF1A142E)
    ),
    PARCHMENT(
        id = "parchment",
        nameRu = "Пергамент",
        nameEn = "Parchment",
        isDark = false,
        backgroundColor = ParchmentCream,
        secondaryBgColor = Color(0xFFE9DCC2),
        textColor = ParchmentInk,
        accentColor = ParchmentGold,
        mutedTextColor = Color(0xFF6B5740),
        frameAlpha = 0.55f,
        backgroundDrawableRes = R.drawable.img_card_parchment,
        swatchColor = Color(0xFFEDE0C8)
    ),
    EMERALD(
        id = "emerald",
        nameRu = "Изумруд",
        nameEn = "Emerald",
        isDark = true,
        backgroundColor = EmeraldBg,
        secondaryBgColor = Color(0xFF12302A),
        textColor = EmeraldInk,
        accentColor = EmeraldGold,
        mutedTextColor = Color(0xFFC5BDA8),
        frameAlpha = 0.62f,
        backgroundDrawableRes = R.drawable.img_card_emerald,
        swatchColor = Color(0xFF11302A)
    ),
    LUNAR(
        id = "lunar",
        nameRu = "Аметист",
        nameEn = "Amethyst",
        isDark = true,
        backgroundColor = LunarBgDeep,
        secondaryBgColor = LunarBgMid,
        textColor = LunarSilver,
        accentColor = LunarAccent,
        mutedTextColor = Color(0xFFBBAED9),
        frameAlpha = 0.58f,
        backgroundDrawableRes = null,
        swatchColor = Color(0xFF34225E)
    );

    companion object {
        fun fromId(id: String): CardTheme = entries.find { it.id == id } ?: CELESTIAL
    }
}

data class OracleCharm(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val category: CharmCategory,
    val icon: ImageVector,
    val omenRu: String,
    val omenEn: String,
    val timeRu: String,
    val timeEn: String,
    val eventRu: String,
    val eventEn: String,
    val signRu: String,
    val signEn: String,
    val giftRu: String,
    val giftEn: String,
    val outcomeRu: String,
    val outcomeEn: String,
    val rarity: CharmRarity = OracleRarityMap.rarityFor(id)
) {
    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.RU) nameRu else nameEn
}

data class FortuneCardModel(
    val id: Long = 0L,
    val omenTitleRu: String,
    val omenTitleEn: String,
    val prophecyRu: String,
    val prophecyEn: String,
    val charmIds: List<String>,
    val cardTheme: CardTheme = CardTheme.CELESTIAL,
    val dedication: String = "",
    val showCharms: Boolean = true,
    val showDate: Boolean = true,
    val isFavorite: Boolean = false,
    val feedback: Int = 0, // 0 = unrated, 1 = came true, -1 = missed
    val comboId: String? = null,
    val maxRarity: CharmRarity = CharmRarity.COMMON,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.RU) omenTitleRu else omenTitleEn

    fun localizedProphecy(language: AppLanguage): String =
        if (language == AppLanguage.RU) prophecyRu else prophecyEn

    val combo: OracleCombo?
        get() = OracleCombos.comboById(comboId)
}

data class PlayerProgress(
    val unlockedCharmIds: Set<String> = OracleRarityMap.starterCommonIds,
    val discoveredComboIds: Set<String> = emptySet(),
    val lastVisitDate: String = "",
    val streakDays: Int = 1,
    val lastGiftDate: String = "",
    val rollsUsedToday: Int = 0,
    val lastRollDate: String = "",
    val ritualEnabled: Boolean = true
) {
    val rank: OracleRank
        get() = OracleRank.forCount(unlockedCharmIds.size)

    fun remainingRolls(today: String, dailyLimit: Int = 3): Int {
        val used = if (lastRollDate == today) rollsUsedToday else 0
        return (dailyLimit - used).coerceAtLeast(0)
    }

    fun isGiftAvailable(today: String): Boolean =
        lastGiftDate != today && unlockedCharmIds.size < OracleCatalog.allCharms.size
}

data class ArchiveStats(
    val totalCards: Int = 0,
    val ratedCount: Int = 0,
    val cameTrueCount: Int = 0,
    val matchPercent: Int? = null,
    val luckyCharm: OracleCharm? = null
)
