package com.gymday.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey val dayOfWeek: Int,
    val splitName: String
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: Int,
    val name: String,
    val sets: Int = 3,
    val reps: String = "8-12",
    val weight: String = "",
    val isCompleted: Boolean = false,
    val notes: String = "",
    val mediaPath: String? = null,
    val instructionSteps: String = "",
    val targetMuscles: String = "",
    /** Manual drag/move-to-reorder position within its day; lower sorts first. Ties fall back to [id]. */
    val sortOrder: Int = 0
)
