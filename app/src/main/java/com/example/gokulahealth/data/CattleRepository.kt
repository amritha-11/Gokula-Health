package com.example.gokulahealth.data

import com.example.gokulahealth.data.db.dao.CattleDao
import com.example.gokulahealth.data.model.Cattle
import kotlinx.coroutines.flow.Flow

class CattleRepository(private val cattleDao: CattleDao) {

    val allCattle: Flow<List<Cattle>> = cattleDao.getAllCattle()

    suspend fun insertCattle(cattle: Cattle): Long {
        return cattleDao.insertCattle(cattle)
    }

    suspend fun updateCattle(cattle: Cattle) {
        cattleDao.updateCattle(cattle)
    }

    suspend fun deleteCattle(cattle: Cattle) {
        cattleDao.deleteCattle(cattle)
    }

    suspend fun getCattleById(id: Int): Cattle? {
        return cattleDao.getCattleById(id)
    }
}