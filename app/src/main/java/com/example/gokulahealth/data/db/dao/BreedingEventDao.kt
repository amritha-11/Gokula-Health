package com.example.gokulahealth.data.db.dao

import androidx.room.*
import com.example.gokulahealth.data.model.BreedingEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface BreedingEventDao {
    @Query("SELECT * FROM breeding_event WHERE cattleId = :cattleId ORDER BY heatCycleDate DESC")
    fun getBreedingEventsForCattle(cattleId: Int): Flow<List<BreedingEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreedingEvent(event: BreedingEvent)

    @Update
    suspend fun updateBreedingEvent(event: BreedingEvent)
}