package com.example.gokulahealth.data.db.dao

import androidx.room.*
import com.example.gokulahealth.data.model.Vaccination
import kotlinx.coroutines.flow.Flow

@Dao
interface VaccinationDao {
    @Query("SELECT * FROM vaccination WHERE cattleId = :cattleId ORDER BY scheduledDate ASC")
    fun getVaccinationsForCattle(cattleId: Int): Flow<List<Vaccination>>

    @Query("SELECT * FROM vaccination WHERE isCompleted = 0 AND scheduledDate >= :now")
    suspend fun getUpcomingVaccinations(now: Long): List<Vaccination>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaccination(vaccination: Vaccination): Long

    @Update
    suspend fun updateVaccination(vaccination: Vaccination)
}