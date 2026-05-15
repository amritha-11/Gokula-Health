package com.example.gokulahealth.data.db.dao

import androidx.room.*
import com.example.gokulahealth.data.model.Cattle
import kotlinx.coroutines.flow.Flow

@Dao
interface CattleDao {
    @Query("SELECT * FROM cattle ORDER BY name ASC")
    fun getAllCattle(): Flow<List<Cattle>>

    @Query("SELECT * FROM cattle WHERE id = :id")
    suspend fun getCattleById(id: Int): Cattle?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCattle(cattle: Cattle): Long

    @Update
    suspend fun updateCattle(cattle: Cattle)

    @Delete
    suspend fun deleteCattle(cattle: Cattle)
}