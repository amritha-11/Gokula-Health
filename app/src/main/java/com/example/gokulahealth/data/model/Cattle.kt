package com.example.gokulahealth.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cattle")
data class Cattle(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val earTagId: String,
    val name: String,
    val breed: String,
    val photoPath: String? = null,
    val dateOfBirth: Long,
    val gender: String = "Female",
    val purchasePrice: Float = 0f,
    val createdAt: Long = System.currentTimeMillis()
)