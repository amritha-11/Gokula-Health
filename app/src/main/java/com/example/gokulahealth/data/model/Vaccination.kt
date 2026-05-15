package com.example.gokulahealth.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vaccination",
    foreignKeys = [ForeignKey(
        entity = Cattle::class,
        parentColumns = ["id"],
        childColumns = ["cattleId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("cattleId")]
)
data class Vaccination(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cattleId: Int,
    val vaccineName: String,
    val scheduledDate: Long,
    val administeredDate: Long? = null,
    val isCompleted: Boolean = false,
    val nextDueReminder: String = ""
)