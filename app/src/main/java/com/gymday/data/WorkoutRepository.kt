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
    fun workout(day: Int) = dao.observeWorkout(day)

    suspend fun saveSplit(day: Int, name: String) {
        dao.upsertWorkout(WorkoutEntity(day, name))
        refreshWidget()
    }

    suspend fun addExercise(exercise: ExerciseEntity) {
        dao.insertExercise(exercise)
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

    suspend fun importMedia(uri: Uri): String {
        val mime = context.contentResolver.getType(uri) ?: "image/*"
        val ext = when {
            mime.contains("gif") -> ".gif"
            mime.contains("png") -> ".png"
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

    /**
     * First-run only: seeds the real weekly split (Mon/Thu Upper Body, Tue/Fri Lower Body,
     * Wed/Sat/Sun rest) and the three known Upper Body exercises. Never overwrites existing
     * data, so user edits made after first launch are preserved.
     */
    suspend fun ensureSeeded() {
        if (dao.workoutCount() > 0) return
        val splits = mapOf(
            1 to "Upper Body", 2 to "Lower Body", 3 to "Rest",
            4 to "Upper Body", 5 to "Lower Body", 6 to "Rest / Light Walking", 7 to "Rest"
        )
        splits.forEach { (day, name) -> dao.upsertWorkout(WorkoutEntity(day, name)) }
        val upperBody = listOf(
            ExerciseEntity(
                dayOfWeek = 0, name = "Push-ups", sets = 3, reps = "8-12",
                instructionSteps = "Keep your body straight|Lower your chest toward the floor|Push back up to the start",
                targetMuscles = "Chest, Shoulders, Triceps"
            ),
            ExerciseEntity(
                dayOfWeek = 0, name = "Backpack Rows", sets = 3, reps = "10-12", weight = "Loaded backpack",
                instructionSteps = "Hinge at the hips with a flat back|Row the backpack to your ribs|Lower with control",
                targetMuscles = "Back, Biceps, Rear Delts"
            ),
            ExerciseEntity(
                dayOfWeek = 0, name = "Pike Push-ups", sets = 3, reps = "6-10",
                instructionSteps = "Start in a pike position with hips high|Bend your elbows to lower your head toward the floor|Press back up",
                targetMuscles = "Shoulders, Triceps, Upper Chest"
            )
        )
        listOf(1, 4).forEach { day -> upperBody.forEach { dao.insertExercise(it.copy(dayOfWeek = day)) } }
    }

    /** Applies a plan parsed by [PlanTextParser], replacing that day's exercise list. */
    suspend fun applyParsedPlan(days: List<ParsedDay>) {
        days.forEach { day ->
            dao.upsertWorkout(WorkoutEntity(day.dayOfWeek, if (day.exercises.isEmpty()) "Rest" else "Workout"))
            dao.deleteExercisesForDay(day.dayOfWeek)
            day.exercises.forEach { ex ->
                dao.insertExercise(ExerciseEntity(dayOfWeek = day.dayOfWeek, name = ex.name, sets = ex.sets, reps = ex.reps))
            }
        }
        refreshWidget()
    }

    private suspend fun refreshWidget() {
        GymDayWidget().updateAll(context)
    }
}
