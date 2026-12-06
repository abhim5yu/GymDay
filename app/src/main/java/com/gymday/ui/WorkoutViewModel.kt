package com.gymday.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymday.data.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkoutViewModel @Inject constructor(private val repository: WorkoutRepository) : ViewModel() {
    private val selectedDay = MutableStateFlow(1)
    val day: StateFlow<Int> = selectedDay.asStateFlow()
    val workout = selectedDay.flatMapLatest { repository.workout(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val exercises = selectedDay.flatMapLatest { repository.exercises(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allWorkouts = repository.workouts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectDay(day: Int) { selectedDay.value = day.coerceIn(1, 7) }
    fun saveSplit(name: String) = viewModelScope.launch { repository.saveSplit(selectedDay.value, name) }
    fun add(
        name: String, sets: Int, reps: String, weight: String, notes: String, mediaPath: String?,
        instructionSteps: String = "", targetMuscles: String = ""
    ) = viewModelScope.launch {
        repository.addExercise(
            ExerciseEntity(
                dayOfWeek = selectedDay.value, name = name, sets = sets, reps = reps, weight = weight,
                notes = notes, mediaPath = mediaPath, instructionSteps = instructionSteps, targetMuscles = targetMuscles
            )
        )
    }
    fun toggle(item: ExerciseEntity) = viewModelScope.launch { repository.updateExercise(item.copy(isCompleted = !item.isCompleted)) }
    fun update(item: ExerciseEntity) = viewModelScope.launch { repository.updateExercise(item) }
    fun delete(id: Long) = viewModelScope.launch { repository.deleteExercise(id) }
    fun reorder(orderedIds: List<Long>) = viewModelScope.launch { repository.reorderExercises(selectedDay.value, orderedIds) }
    suspend fun importMedia(uri: Uri): String = repository.importMedia(uri)

    /** Live exercise count for any day — used by Home's "Tomorrow" tile without disturbing [exercises], which tracks only the selected day. */
    fun exerciseCountFlow(day: Int): Flow<Int> = repository.exerciseCount(day)
}
