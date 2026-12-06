package com.gymday.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "planner_workouts")
data class PlannerWorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "planner_exercises",
    foreignKeys = [ForeignKey(
        entity = PlannerWorkoutEntity::class,
        parentColumns = ["id"],
        childColumns = ["workoutId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("workoutId")]
)
data class PlannerExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val name: String,
    val sets: Int = 3,
    val reps: Int = 10,
    val weightKg: Double = 0.0,
    val isCompleted: Boolean = false,
    val mediaPath: String? = null,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "planner_schedule",
    primaryKeys = ["dayOfWeek", "workoutId"],
    foreignKeys = [ForeignKey(
        entity = PlannerWorkoutEntity::class,
        parentColumns = ["id"],
        childColumns = ["workoutId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("workoutId")]
)
data class PlannerScheduleEntity(val dayOfWeek: Int, val workoutId: Long)

@Dao
interface PlannerDao {
    @Query("SELECT * FROM planner_workouts ORDER BY sortOrder, id")
    fun observeWorkouts(): Flow<List<PlannerWorkoutEntity>>

    @Query("SELECT * FROM planner_workouts ORDER BY sortOrder, id")
    suspend fun getWorkouts(): List<PlannerWorkoutEntity>

    @Update
    suspend fun updateWorkouts(workouts: List<PlannerWorkoutEntity>)

    @Query("SELECT * FROM planner_exercises WHERE workoutId = :workoutId ORDER BY sortOrder, id")
    fun observeExercises(workoutId: Long): Flow<List<PlannerExerciseEntity>>

    @Query("SELECT * FROM planner_schedule WHERE dayOfWeek = :day ORDER BY workoutId")
    fun observeSchedule(day: Int): Flow<List<PlannerScheduleEntity>>

    @Query("SELECT workoutId FROM planner_schedule WHERE dayOfWeek = :day ORDER BY workoutId")
    fun observeScheduledIds(day: Int): Flow<List<Long>>

    @Insert
    suspend fun insertWorkout(workout: PlannerWorkoutEntity): Long

    @Query("SELECT * FROM planner_workouts WHERE id = :id LIMIT 1")
    suspend fun getWorkout(id: Long): PlannerWorkoutEntity?

    @Query("SELECT * FROM planner_workouts WHERE lower(name) = lower(:name) LIMIT 1")
    suspend fun findWorkoutByName(name: String): PlannerWorkoutEntity?

    @Update
    suspend fun updateWorkout(workout: PlannerWorkoutEntity)

    @Query("DELETE FROM planner_workouts WHERE id = :id")
    suspend fun deleteWorkout(id: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSchedule(schedule: PlannerScheduleEntity)

    @Query("DELETE FROM planner_schedule WHERE dayOfWeek = :day AND workoutId = :workoutId")
    suspend fun removeSchedule(day: Int, workoutId: Long)

    @Insert
    suspend fun insertExercise(exercise: PlannerExerciseEntity): Long

    @Update
    suspend fun updateExercise(exercise: PlannerExerciseEntity)

    @Query("DELETE FROM planner_exercises WHERE id = :id")
    suspend fun deleteExercise(id: Long)

    @Query("SELECT * FROM planner_exercises WHERE workoutId = :workoutId ORDER BY sortOrder, id")
    suspend fun getExercises(workoutId: Long): List<PlannerExerciseEntity>

    @Update
    suspend fun updateExercises(exercises: List<PlannerExerciseEntity>)

    @Query("SELECT COUNT(*) FROM planner_workouts")
    suspend fun workoutCount(): Int

    @Query("SELECT COUNT(*) FROM planner_exercises")
    suspend fun exerciseCount(): Int

    @Query("DELETE FROM planner_workouts")
    suspend fun clearWorkouts()

    @Transaction
    suspend fun replacePlan(workouts: List<PlannerWorkoutEntity>, exercises: List<PlannerExerciseEntity>, schedule: List<PlannerScheduleEntity>) {
        clearWorkouts()
        workouts.forEach { workout ->
            val id = insertWorkout(workout.copy(id = 0))
            exercises.filter { it.workoutId == workout.id }.forEach { insertExercise(it.copy(id = 0, workoutId = id)) }
            schedule.filter { it.workoutId == workout.id }.forEach { addSchedule(it.copy(workoutId = id)) }
        }
    }
}
