package com.example.gokulahealth.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "breeding_event",
    foreignKeys = [ForeignKey(
        entity = Cattle::class,
        parentColumns = ["id"],
        childColumns = ["cattleId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("cattleId")]
)
data class BreedingEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cattleId: Int,
    val heatCycleDate: Long,
    val breedingDate: Long? = null,
    val expectedCalvingDate: Long? = null,
    val outcome: String = "Pending",
    val notes: String = ""
)