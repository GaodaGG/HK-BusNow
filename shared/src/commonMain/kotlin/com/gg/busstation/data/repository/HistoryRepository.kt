package com.gg.busstation.data.repository

import com.gg.busstation.data.dao.HistoryDao
import com.gg.busstation.data.entity.HistoryEntity

class HistoryRepository(private val dao: HistoryDao) {
    suspend fun insert(history: HistoryEntity) = dao.insert(history)

    suspend fun delete(routeId: Int, routeSeq: Int) = dao.delete(routeId, routeSeq)

    suspend fun getAllHistory(): List<HistoryEntity> = dao.getAllHistory()

    suspend fun getMaxPinnedIndex(): Int = dao.getMaxPinnedIndex() ?: 0

    suspend fun getPinnedIndex(routeId: Int, routeSeq: Int): Int = dao.getPinnedIndex(routeId, routeSeq) ?: 0

    suspend fun pinHistory(routeId: Int, routeSeq: Int) {
        val nextIndex = getMaxPinnedIndex() + 1
        insert(HistoryEntity(routeId, routeSeq, nextIndex, System.currentTimeMillis()))
    }

    suspend fun unpinHistory(routeId: Int, routeSeq: Int) {
        insert(HistoryEntity(routeId, routeSeq, 0, System.currentTimeMillis()))
    }
}
