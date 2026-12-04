package com.gymday.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import android.net.Uri
import androidx.glance.appwidget.updateAll
import com.gymday.widget.GymDayWidget
import kotlinx.coroutines.flow.Flow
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

    private suspend fun refreshWidget() {
        GymDayWidget().updateAll(context)
    }
}
