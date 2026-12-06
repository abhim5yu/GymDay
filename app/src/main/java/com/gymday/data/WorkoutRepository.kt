package com.gymday.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import android.net.Uri
import androidx.glance.appwidget.updateAll
import com.gymday.widget.GymDayWidget
import java.io.File
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutRepository @Inject constructor(
    private val dao: WorkoutDao,
    @ApplicationContext private val context: Context
) {
    fun workouts() = dao.observeWorkouts()
    fun exercises(day: Int) = dao.observeExercises(day)
    fun exerciseCount(day: Int) = dao.observeExerciseCount(day)
    fun workout(day: Int) = dao.observeWorkout(day)

    suspend fun saveSplit(day: Int, name: String) {
        dao.upsertWorkout(WorkoutEntity(day, name))
        refreshWidget()
    }

    suspend fun addExercise(exercise: ExerciseEntity) {
        val next = dao.maxSortOrder(exercise.dayOfWeek) + 1
        dao.insertExercise(exercise.copy(sortOrder = next))
        refreshWidget()
    }

    suspend fun updateExercise(exercise: ExerciseEntity) {
        dao.updateExercise(exercise)
        refreshWidget()
    }

    suspend fun deleteExercise(id: Long) {
        dao.deleteExercise(id)
        refreshWidget()
    }

    /** Persists a new move-up/down position for every exercise in [orderedIds], in that order. */
    suspend fun reorderExercises(day: Int, orderedIds: List<Long>) {
        val current = dao.getExercises(day).associateBy { it.id }
        val reordered = orderedIds.mapIndexedNotNull { index, id -> current[id]?.copy(sortOrder = index) }
        if (reordered.isNotEmpty()) dao.updateExercises(reordered)
        refreshWidget()
    }

    suspend fun importMedia(uri: Uri): String {
        val mime = context.contentResolver.getType(uri) ?: "image/*"
        val ext = when {
            mime.contains("gif") -> ".gif"
            mime.contains("png") -> ".png"
            mime == "video/webm" -> ".webm"
            mime == "video/3gpp" -> ".3gp"
            mime.contains("quicktime") -> ".mov"
            mime.startsWith("video/") -> ".mp4"
            else -> ".jpg"
        }
        val dir = File(context.filesDir, "exercise_media").apply { mkdirs() }
        val target = File(dir, "exercise_${System.currentTimeMillis()}$ext")
        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "Unable to open selected media" }.copyTo(target.outputStream())
        }
        return target.absolutePath
    }

    suspend fun todayDay(): Int = ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1

    /** Kept so existing callers still compile. The app now starts empty; nothing is seeded. */
    suspend fun ensureSeeded() = Unit

    /** Removes every workout day and exercise. */
    suspend fun clearAll() {
        dao.deleteAllExercises()
        dao.deleteAllWorkouts()
        refreshWidget()
    }

    /** Applies a plan parsed by [PlanTextParser], replacing each listed day's split and exercises. */
    suspend fun applyParsedPlan(days: List<ParsedDay>) {
        days.forEach { day ->
            dao.upsertWorkout(WorkoutEntity(day.dayOfWeek, day.splitName))
            dao.deleteExercisesForDay(day.dayOfWeek)
            day.exercises.forEachIndexed { index, ex ->
                dao.insertExercise(
                    ExerciseEntity(
                        dayOfWeek = day.dayOfWeek, name = ex.name, sets = ex.sets, reps = ex.reps,
                        weight = ex.weight, notes = ex.notes, mediaPath = ex.mediaUrl,
                        instructionSteps = ex.steps, targetMuscles = ex.muscles, sortOrder = index
                    )
                )
            }
        }
        refreshWidget()
    }

    private suspend fun refreshWidget() {
        GymDayWidget().updateAll(context)
    }
}
