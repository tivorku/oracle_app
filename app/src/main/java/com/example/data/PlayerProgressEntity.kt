package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.OracleRarityMap
import com.example.domain.PlayerProgress

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: Int = 1,
    val unlockedCharmIdsCsv: String = OracleRarityMap.starterCommonIds.joinToString(","),
    val discoveredComboIdsCsv: String = "",
    val lastVisitDate: String = "",
    val streakDays: Int = 1,
    val lastGiftDate: String = "",
    val rollsUsedToday: Int = 0,
    val lastRollDate: String = "",
    val ritualEnabled: Boolean = true
) {
    fun toModel(): PlayerProgress = PlayerProgress(
        unlockedCharmIds = unlockedCharmIdsCsv
            .split(",")
            .filter { it.isNotBlank() }
            .toSet()
            .ifEmpty { OracleRarityMap.starterCommonIds },
        discoveredComboIds = discoveredComboIdsCsv
            .split(",")
            .filter { it.isNotBlank() }
            .toSet(),
        lastVisitDate = lastVisitDate,
        streakDays = streakDays.coerceAtLeast(1),
        lastGiftDate = lastGiftDate,
        rollsUsedToday = rollsUsedToday.coerceAtLeast(0),
        lastRollDate = lastRollDate,
        ritualEnabled = ritualEnabled
    )

    companion object {
        fun fromModel(model: PlayerProgress): PlayerProgressEntity = PlayerProgressEntity(
            id = 1,
            unlockedCharmIdsCsv = model.unlockedCharmIds.joinToString(","),
            discoveredComboIdsCsv = model.discoveredComboIds.joinToString(","),
            lastVisitDate = model.lastVisitDate,
            streakDays = model.streakDays,
            lastGiftDate = model.lastGiftDate,
            rollsUsedToday = model.rollsUsedToday,
            lastRollDate = model.lastRollDate,
            ritualEnabled = model.ritualEnabled
        )
    }
}
