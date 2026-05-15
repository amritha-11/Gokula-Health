package com.example.gokulahealth.data.db.dao

import androidx.room.*
import com.example.gokulahealth.data.model.HealthNote
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthNoteDao {
    @Query("SELECT * FROM health_note WHERE cattleId = :cattleId ORDER BY date DESC")
    fun getHealthNotesForCattle(cattleId: Int): Flow<List<HealthNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthNote(note: HealthNote)

    @Delete
    suspend fun deleteHealthNote(note: HealthNote)
}