package com.example.gokulahealth.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "milk_entry",
    foreignKeys = [ForeignKey(
        entity = Cattle::class,
        parentColumns = ["id"],
        childColumns = ["cattleId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("cattleId")]
)
data class MilkEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cattleId: Int,
    val date: Long,
    val morningLiters: Float,
    val eveningLiters: Float,
    val totalLiters: Float,
    val notes: String = ""
)