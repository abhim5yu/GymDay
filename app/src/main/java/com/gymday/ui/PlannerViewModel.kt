package com.gymday.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymday.data.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.json.JSONArray
import javax.inject.Inject

@HiltViewModel
class PlannerViewModel @Inject constructor(private val repository: PlannerRepository) : ViewModel() {
    val workouts = repository.workouts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    fun exercises(id: Long) = repository.exercises(id)
    fun scheduledIds(day: Int) = repository.scheduledIds(day)

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    fun addWorkout(name: String) = viewModelScope.launch { runCatching { repository.addWorkout(name) }.onFailure { _message.value = it.message } }
    fun renameWorkout(id: Long, name: String) = viewModelScope.launch { runCatching { repository.renameWorkout(id, name) }.onFailure { _message.value = it.message } }
    fun deleteWorkout(id: Long) = viewModelScope.launch { repository.deleteWorkout(id) }
    fun moveWorkout(id: Long, direction: Int) = viewModelScope.launch { repository.moveWorkout(id, direction) }
    fun reorderWorkouts(orderedIds: List<Long>) = viewModelScope.launch { repository.reorderWorkouts(orderedIds) }
    fun schedule(day: Int, id: Long, enabled: Boolean) = viewModelScope.launch { repository.toggleSchedule(day, id, enabled) }
    fun addExercise(id: Long, name: String, sets: Int, reps: Int, kg: Double, media: String?) =
        viewModelScope.launch { runCatching { repository.addExercise(id, name, sets, reps, kg, media) }.onFailure { _message.value = it.message } }
    fun updateExercise(item: PlannerExerciseEntity) = viewModelScope.launch { repository.updateExercise(item) }
    fun deleteExercise(id: Long) = viewModelScope.launch { repository.deleteExercise(id) }
    fun moveExercise(workoutId: Long, exerciseId: Long, direction: Int) =
        viewModelScope.launch { repository.moveExercise(workoutId, exerciseId, direction) }
    fun reorderExercises(workoutId: Long, orderedIds: List<Long>) =
        viewModelScope.launch { repository.reorderExercises(workoutId, orderedIds) }
    suspend fun importMedia(uri: Uri) = repository.importMedia(uri)

    fun parsePlan(raw: String): List<ParsedPlannerWorkout> {
        val cleaned = raw.trim()
            .replace(Regex("^\\x60\\x60\\x60(?:json)?\\s*", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s*\\x60\\x60\\x60$"), "").trim()
        val startObject = cleaned.indexOf('{')
        val startArray = cleaned.indexOf('[')
        val start = listOf(startObject, startArray).filter { it >= 0 }.minOrNull() ?: -1
        val end = maxOf(cleaned.lastIndexOf('}'), cleaned.lastIndexOf(']'))
        require(start >= 0 && end > start) { "No JSON object or array found." }
        val json = cleaned.substring(start, end + 1)
        val workouts = if (json.startsWith("[")) JSONArray(json) else
            (JSONObject(json).optJSONArray("workouts") ?: error("Missing a workouts array."))
        require(workouts.length() > 0) { "The workouts list is empty." }
        val dayNames = listOf("sun", "mon", "tue", "wed", "thu", "fri", "sat")
        return (0 until workouts.length()).map { index ->
            val item = workouts.getJSONObject(index)
            val name = item.optString("name").trim()
            require(name.isNotBlank()) { "Workout ${index + 1} has no name." }
            val daysJson = item.optJSONArray("days")
            val days = if (daysJson == null) emptyList() else (0 until daysJson.length()).mapNotNull { i ->
                val value = daysJson.optString(i).lowercase()
                dayNames.indexOfFirst { value.startsWith(it) }.takeIf { it >= 0 }
            }
            val exJson = item.optJSONArray("exercises") ?: error("Workout '$name' has no exercises array.")
            val exercises = (0 until exJson.length()).map { j ->
                val ex = exJson.getJSONObject(j)
                val exName = ex.optString("name").trim()
                require(exName.isNotBlank()) { "Exercise ${j + 1} in '$name' has no name." }
                ParsedPlannerExercise(
                    exName, ex.optInt("sets", 3).coerceAtLeast(1),
                    ex.optInt("reps", 10).coerceAtLeast(1),
                    ex.optDouble("weight", ex.optDouble("kg", 0.0)).coerceAtLeast(0.0)
                )
            }
            ParsedPlannerWorkout(name, days, exercises)
        }
    }

    fun importPlan(raw: String, replace: Boolean) = viewModelScope.launch {
        runCatching { repository.importPlan(parsePlan(raw), replace) }
            .onSuccess { _message.value = "Imported successfully." }
            .onFailure { _message.value = it.message ?: "Unable to import this plan." }
    }
}
