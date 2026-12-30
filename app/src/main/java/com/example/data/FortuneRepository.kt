package com.example.data

import com.example.domain.FortuneCardModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FortuneRepository(private val dao: FortuneDao) {
    val archive: Flow<List<FortuneCardModel>> = dao.observeAll().map { list ->
        list.map { it.toModel() }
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

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }
}
