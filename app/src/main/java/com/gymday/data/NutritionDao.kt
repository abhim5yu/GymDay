package com.gymday.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionDao {
    @Query("SELECT * FROM nutrition_items ORDER BY id")
    fun observeItems(): Flow<List<NutritionItemEntity>>

    @Query("SELECT COUNT(*) FROM nutrition_items")
    suspend fun itemCount(): Int

    @Insert
    suspend fun insert(item: NutritionItemEntity)

    @Update
    suspend fun update(item: NutritionItemEntity)

    @Query("DELETE FROM nutrition_items WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM nutrition_items")
    suspend fun deleteAll()
}
