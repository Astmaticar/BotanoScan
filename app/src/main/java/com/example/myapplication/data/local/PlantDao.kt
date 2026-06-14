package com.example.myapplication.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {
    @Query("SELECT * FROM plants WHERE userId = :userId ORDER BY dateAdded DESC")
    fun getAllPlants(userId: String): Flow<List<PlantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlant(plant: PlantEntity)

    @Delete
    suspend fun deletePlant(plant: PlantEntity)

    @Query("SELECT * FROM plants WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getPlantById(id: Int, userId: String): PlantEntity?

    @Query("SELECT * FROM plants WHERE (name = :name OR nickname = :name) AND userId = :userId LIMIT 1")
    suspend fun getPlantByName(name: String, userId: String): PlantEntity?
}
