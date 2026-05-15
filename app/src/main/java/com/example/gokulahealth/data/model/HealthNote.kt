package com.example.gokulahealth.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "health_note",
    foreignKeys = [ForeignKey(
        entity = Cattle::class,
        parentColumns = ["id"],
        childColumns = ["cattleId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("cattleId")]
)
data class HealthNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cattleId: Int,
    val date: Long,
    val symptom: String,
    val diagnosis: String = "",
    val treatment: String = "",
    val vetName: String = ""
)