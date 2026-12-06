package com.gymday.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [WorkoutEntity::class, ExerciseEntity::class, NutritionItemEntity::class],
    version = 3,
    exportSchema = false
)
abstract class GymDayDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun nutritionDao(): NutritionDao
}
