package com.example.domain

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmethystMist
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.ParchmentMuted

enum class CharmRarity(
    val titleRu: String,
    val titleEn: String,
    val accent: Color,
    val sortOrder: Int
) {
    COMMON("Обычный", "Common", ParchmentMuted, 0),
    RARE("Редкий", "Rare", CelestialTeal, 1),
    EPIC("Эпический", "Epic", AmethystMist, 2),
    LEGENDARY("Легендарный", "Legendary", BurnishedGold, 3);

    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.RU) titleRu else titleEn

    companion object {
        fun fromName(name: String?): CharmRarity =
            entries.find { it.name == name } ?: COMMON
    }
}

enum class OracleRank(
    val range: IntRange,
    val titleRu: String,
    val titleEn: String
) {
    SEEKER(0..35, "Искатель", "Seeker"),
    WATCHER(36..70, "Наблюдатель", "Watcher"),
    KEEPER(71..105, "Хранитель", "Keeper"),
    MASTER(106..125, "Мастер Оракула", "Oracle Master");

    fun localizedTitle(language: AppLanguage): String =
        if (language == AppLanguage.RU) titleRu else titleEn

    companion object {
        fun forCount(unlockedCount: Int): OracleRank =
            entries.find { unlockedCount in it.range }
                ?: if (unlockedCount > 125) MASTER else SEEKER
    }
}

/**
 * Deterministic rarity mapping across all 125 charms:
 * - COMMON: 30 (6 per category) — unlocked immediately at first launch
 * - RARE: 50 (10 per category)
 * - EPIC: 30 (6 per category)
 * - LEGENDARY: 15 (3 per category)
 */
object OracleRarityMap {

    val starterCommonIds: Set<String> = setOf(
        // ASTRAL (6)
        "crescent", "star", "sun", "ast_cloud", "ast_dawnray", "ast_beacon",
        // ARTIFACT (6)
        "key", "compass", "book", "art_lock", "art_watch", "art_lantern",
        // NATURE (6)
        "lotus", "drop", "forest", "flame", "nat_leaf", "nat_wind",
        // SIGN (6)
        "cup", "bell", "note", "cat", "sig_door", "sig_letter",
        // DESTINY (6)
        "cards", "boat", "heart", "palette", "des_smile", "des_cookie"
    )

    val legendaryIds: Set<String> = setOf(
        // ASTRAL (3)
        "ast_eclipse", "ast_aurora", "ast_constellation",
        // ARTIFACT (3)
        "crystal", "art_masterkey", "art_chest",
        // NATURE (3)
        "nat_volcano", "nat_scarab", "nat_fern",
        // SIGN (3)
        "sig_print", "sig_mind", "sig_flight",
        // DESTINY (3)
        "sparkle", "des_seal", "des_infinity"
    )

    val epicIds: Set<String> = setOf(
        // ASTRAL (6)
        "comet", "globe", "ast_nebula", "ast_fullmoon", "ast_orbit", "ast_rocket",
        // ARTIFACT (6)
        "hourglass", "art_shield", "art_scale", "art_dice", "art_gavel", "art_atlas",
        // NATURE (6)
        "lightning", "nat_snowflake", "nat_mountain", "nat_butterfly", "nat_blossom", "nat_spring",
        // SIGN (6)
        "eye", "sig_pin", "sig_map", "sig_boat2", "sig_wave_sound", "sig_bookmark",
        // DESTINY (6)
        "des_trophy", "des_medal", "des_ticket", "des_mask", "des_castle", "des_festival"
    )

    fun rarityFor(charmId: String): CharmRarity = when (charmId) {
        in starterCommonIds -> CharmRarity.COMMON
        in legendaryIds -> CharmRarity.LEGENDARY
        in epicIds -> CharmRarity.EPIC
        else -> CharmRarity.RARE
    }
}
