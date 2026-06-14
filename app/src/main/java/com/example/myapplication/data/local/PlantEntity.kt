package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String = "", // Added to separate users
    val name: String,
    val scientificName: String = "",
    val nickname: String = "",
    val description: String,
    val imageUrl: String,
    val water: String,
    val fertilize: String,
    val light: String,
    val pruning: String,
    val healthHistory: String = "",
    val dateAdded: Long = System.currentTimeMillis()
)
