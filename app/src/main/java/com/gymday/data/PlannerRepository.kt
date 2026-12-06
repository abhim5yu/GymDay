package com.gymday.data

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlannerRepository @Inject constructor(
    private val dao: PlannerDao,
    @ApplicationContext private val context: Context
) {
    fun workouts() = dao.observeWorkouts()
    fun exercises(workoutId: Long) = dao.observeExercises(workoutId)
    fun scheduledIds(day: Int) = dao.observeScheduledIds(day)

    suspend fun addWorkout(name: String): Long {
        require(name.isNotBlank()) { "Workout name is required" }
        return dao.insertWorkout(PlannerWorkoutEntity(name = name.trim(), sortOrder = dao.workoutCount()))
    }

    suspend fun renameWorkout(id: Long, name: String) {
        require(name.isNotBlank()) { "Workout name is required" }
        val current = dao.getWorkout(id) ?: return
        dao.updateWorkout(current.copy(name = name.trim()))
    }

    suspend fun deleteWorkout(id: Long) = dao.deleteWorkout(id)

    suspend fun moveWorkout(id: Long, direction: Int) {
        val items = dao.getWorkouts().toMutableList()
        val from = items.indexOfFirst { it.id == id }
        val to = from + direction
        if (from < 0 || to !in items.indices) return
        val moved = items.removeAt(from)
        items.add(to, moved)
        dao.updateWorkouts(items.mapIndexed { index, workout -> workout.copy(sortOrder = index) })
    }

    /** Saves a full new workout order (used by drag-and-drop). */
    suspend fun reorderWorkouts(orderedIds: List<Long>) {
        val byId = dao.getWorkouts().associateBy { it.id }
        val ids = orderedIds.toSet()
        val ordered = orderedIds.mapNotNull { byId[it] } + byId.values.filter { it.id !in ids }
        dao.updateWorkouts(ordered.mapIndexed { index, workout -> workout.copy(sortOrder = index) })
    }

    suspend fun toggleSchedule(day: Int, workoutId: Long, enabled: Boolean) {
        if (enabled) dao.addSchedule(PlannerScheduleEntity(day, workoutId))
        else dao.removeSchedule(day, workoutId)
    }

    suspend fun addExercise(workoutId: Long, name: String, sets: Int, reps: Int, kg: Double, mediaPath: String?) {
        require(name.isNotBlank()) { "Exercise name is required" }
        val order = dao.getExercises(workoutId).size
        dao.insertExercise(PlannerExerciseEntity(
            workoutId = workoutId, name = name.trim(), sets = sets.coerceAtLeast(1),
            reps = reps.coerceAtLeast(1), weightKg = kg.coerceAtLeast(0.0),
            mediaPath = mediaPath, sortOrder = order
        ))
    }

    suspend fun updateExercise(item: PlannerExerciseEntity) = dao.updateExercise(item)
    suspend fun deleteExercise(id: Long) = dao.deleteExercise(id)

    suspend fun moveExercise(workoutId: Long, exerciseId: Long, direction: Int) {
        val items = dao.getExercises(workoutId).toMutableList()
        val from = items.indexOfFirst { it.id == exerciseId }
        val to = from + direction
        if (from < 0 || to !in items.indices) return
        val moved = items.removeAt(from)
        items.add(to, moved)
        dao.updateExercises(items.mapIndexed { index, exercise -> exercise.copy(sortOrder = index) })
    }

    /** Saves a full new exercise order for one workout (used by drag-and-drop). */
    suspend fun reorderExercises(workoutId: Long, orderedIds: List<Long>) {
        val byId = dao.getExercises(workoutId).associateBy { it.id }
        val ids = orderedIds.toSet()
        val ordered = orderedIds.mapNotNull { byId[it] } + byId.values.filter { it.id !in ids }
        dao.updateExercises(ordered.mapIndexed { index, exercise -> exercise.copy(sortOrder = index) })
    }

    suspend fun importMedia(uri: Uri): String {
        val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
        val ext = when {
            mime.contains("gif") -> ".gif"
            mime.startsWith("video/") -> ".mp4"
            mime.contains("png") -> ".png"
            else -> ".jpg"
        }
        val dir = File(context.filesDir, "planner_media").apply { mkdirs() }
        val target = File(dir, "media_${System.currentTimeMillis()}$ext")
        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "Unable to read selected media" }.copyTo(target.outputStream())
        }
        return target.absolutePath
    }

    suspend fun importPlan(parsed: List<ParsedPlannerWorkout>, replace: Boolean) {
        if (replace) dao.clearWorkouts()
        parsed.forEach { plan ->
            val id = dao.findWorkoutByName(plan.name)?.id ?: addWorkout(plan.name)
            plan.exercises.forEach { exercise ->
                addExercise(id, exercise.name, exercise.sets, exercise.reps, exercise.weightKg, null)
            }
            plan.days.distinct().filter { it in 0..6 }.forEach { day ->
                dao.addSchedule(PlannerScheduleEntity(day, id))
            }
        }
    }
}

data class ParsedPlannerExercise(val name: String, val sets: Int, val reps: Int, val weightKg: Double)
data class ParsedPlannerWorkout(val name: String, val days: List<Int>, val exercises: List<ParsedPlannerExercise>)
