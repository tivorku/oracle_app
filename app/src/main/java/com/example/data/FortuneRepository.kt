package com.example.data

import com.example.domain.FortuneCardModel
import com.example.domain.PlayerProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FortuneRepository(
    private val dao: FortuneDao,
    private val progressDao: PlayerProgressDao
) {
    val archive: Flow<List<FortuneCardModel>> = dao.observeAll().map { list ->
        list.map { it.toModel() }
    }

    val progress: Flow<PlayerProgress> = progressDao.observeProgress().map { entity ->
        entity?.toModel() ?: PlayerProgress()
    }

    suspend fun getOrInitProgress(): PlayerProgress {
        val existing = progressDao.getProgressOnce()
        if (existing != null) return existing.toModel()
        val initial = PlayerProgress()
        progressDao.upsert(PlayerProgressEntity.fromModel(initial))
        return initial
    }

    suspend fun saveProgress(progress: PlayerProgress) {
        progressDao.upsert(PlayerProgressEntity.fromModel(progress))
    }

    suspend fun save(model: FortuneCardModel): Long {
        return dao.insert(FortuneEntity.fromModel(model))
    }

    suspend fun update(model: FortuneCardModel) {
        if (model.id > 0L) {
            dao.update(FortuneEntity.fromModel(model))
        }
    }

    suspend fun setFavorite(id: Long, favorite: Boolean) {
        dao.setFavorite(id, favorite)
    }

    suspend fun setFeedback(id: Long, feedback: Int) {
        dao.setFeedback(id, feedback)
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }
}
