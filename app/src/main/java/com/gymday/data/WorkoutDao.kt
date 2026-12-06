package com.gymday.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workouts ORDER BY dayOfWeek")
    fun observeWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE dayOfWeek = :day")
    fun observeWorkout(day: Int): Flow<WorkoutEntity?>

    @Query("SELECT * FROM exercises WHERE dayOfWeek = :day ORDER BY sortOrder, id")
    fun observeExercises(day: Int): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE dayOfWeek = :day ORDER BY sortOrder, id")
    suspend fun getExercises(day: Int): List<ExerciseEntity>

    @Query("SELECT COUNT(*) FROM exercises WHERE dayOfWeek = :day")
    fun observeExerciseCount(day: Int): Flow<Int>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM exercises WHERE dayOfWeek = :day")
    suspend fun maxSortOrder(day: Int): Int

    @Query("SELECT COUNT(*) FROM workouts")
    suspend fun workoutCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkout(workout: WorkoutEntity)

    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Update
    suspend fun updateExercises(exercises: List<ExerciseEntity>)

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteExercise(id: Long)

    @Query("DELETE FROM exercises WHERE dayOfWeek = :day")
    suspend fun deleteExercisesForDay(day: Int)

    @Query("DELETE FROM exercises")
    suspend fun deleteAllExercises()

    @Query("DELETE FROM workouts")
    suspend fun deleteAllWorkouts()
}
