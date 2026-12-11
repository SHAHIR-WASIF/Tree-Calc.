package com.example.data

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val historyDao: HistoryDao) {
    val allHistory: Flow<List<HistoryItem>> = historyDao.getAllHistory()
    val favorites: Flow<List<HistoryItem>> = historyDao.getFavorites()

    suspend fun insert(item: HistoryItem) {
        historyDao.insert(item)
    }

    suspend fun update(item: HistoryItem) {
        historyDao.update(item)
    }

    suspend fun delete(item: HistoryItem) {
        historyDao.delete(item)
    }

    suspend fun clearAll() {
        historyDao.clearAll()
    }

    suspend fun setFavorite(id: Int, isFav: Boolean) {
        historyDao.setFavorite(id, isFav)
    }
}
