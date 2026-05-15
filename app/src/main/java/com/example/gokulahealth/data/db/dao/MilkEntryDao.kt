package com.example.gokulahealth.data.db.dao

import androidx.room.*
import com.example.gokulahealth.data.model.MilkEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface MilkEntryDao {
    @Query("SELECT * FROM milk_entry WHERE cattleId = :cattleId ORDER BY date DESC")
    fun getMilkEntriesForCattle(cattleId: Int): Flow<List<MilkEntry>>

    @Query("""
        SELECT * FROM milk_entry 
        WHERE cattleId = :cattleId AND date >= :startDate 
        ORDER BY date ASC
    """)
    fun getLast30DaysEntries(cattleId: Int, startDate: Long): Flow<List<MilkEntry>>

    @Query("""
        SELECT AVG(totalLiters) FROM milk_entry 
        WHERE cattleId = :cattleId AND date >= :startOfMonth
    """)
    suspend fun getMonthlyAverage(cattleId: Int, startOfMonth: Long): Float?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilkEntry(entry: MilkEntry)

    @Delete
    suspend fun deleteMilkEntry(entry: MilkEntry)
}