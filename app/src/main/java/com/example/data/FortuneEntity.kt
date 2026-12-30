package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.CardTheme
import com.example.domain.FortuneCardModel

@Entity(tableName = "fortunes")
data class FortuneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val omenTitleRu: String,
    val omenTitleEn: String,
    val prophecyRu: String,
    val prophecyEn: String,
    val charmIdsCsv: String,
    val cardThemeId: String,
    val dedication: String,
    val showCharms: Boolean,
    val showDate: Boolean,
    val isFavorite: Boolean,
    val createdAt: Long
) {
    fun toModel(): FortuneCardModel = FortuneCardModel(
        id = id,
        omenTitleRu = omenTitleRu,
        omenTitleEn = omenTitleEn,
        prophecyRu = prophecyRu,
        prophecyEn = prophecyEn,
        charmIds = charmIdsCsv.split(",").filter { it.isNotBlank() },
        cardTheme = CardTheme.fromId(cardThemeId),
        dedication = dedication,
        showCharms = showCharms,
        showDate = showDate,
        isFavorite = isFavorite,
        createdAt = createdAt
    )

    companion object {
        fun fromModel(model: FortuneCardModel): FortuneEntity = FortuneEntity(
            id = model.id,
            omenTitleRu = model.omenTitleRu,
            omenTitleEn = model.omenTitleEn,
            prophecyRu = model.prophecyRu,
            prophecyEn = model.prophecyEn,
            charmIdsCsv = model.charmIds.joinToString(","),
            cardThemeId = model.cardTheme.id,
            dedication = model.dedication,
            showCharms = model.showCharms,
            showDate = model.showDate,
            isFavorite = model.isFavorite,
            createdAt = model.createdAt
        )
    }
}
