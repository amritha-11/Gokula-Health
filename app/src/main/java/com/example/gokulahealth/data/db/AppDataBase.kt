package com.example.gokulahealth.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.gokulahealth.data.db.dao.*
import com.example.gokulahealth.data.model.*

@Database(
    entities = [
        Cattle::class,
        MilkEntry::class,
        Vaccination::class,
        BreedingEvent::class,
        HealthNote::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cattleDao(): CattleDao
    abstract fun milkEntryDao(): MilkEntryDao
    abstract fun vaccinationDao(): VaccinationDao
    abstract fun breedingEventDao(): BreedingEventDao
    abstract fun healthNoteDao(): HealthNoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gokula_health.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}