package com.gymday.ui.importplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymday.data.ParsedDay
import com.gymday.data.ParsedFood
import com.gymday.data.PlanTextParser
import com.gymday.data.WorkoutRepository
import com.gymday.data.NutritionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImportPlanViewModel @Inject constructor(
    private val repository: WorkoutRepository,
    private val nutritionRepository: NutritionRepository
) : ViewModel() {
    private val _preview = MutableStateFlow<List<ParsedDay>>(emptyList())
    val preview: StateFlow<List<ParsedDay>> = _preview.asStateFlow()

    private val _nutritionPreview = MutableStateFlow<List<ParsedFood>>(emptyList())
    val nutritionPreview: StateFlow<List<ParsedFood>> = _nutritionPreview.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun analyze(text: String) {
        _error.value = null
        _saved.value = false
        try {
            val parsed = PlanTextParser.parsePlan(text)
            if (parsed.days.isEmpty() && parsed.foods.isEmpty()) {
                _preview.value = emptyList()
                _nutritionPreview.value = emptyList()
                _error.value = "No workouts or shopping-list items found. Check the JSON structure."
                return
            }
            _preview.value = parsed.days
            _nutritionPreview.value = parsed.foods
        } catch (e: Exception) {
            _preview.value = emptyList()
            _nutritionPreview.value = emptyList()
            _error.value = e.message ?: "Unable to read this plan. Check the JSON."
        }
    }

    fun save() = viewModelScope.launch {
        _error.value = null
        try {
            if (_preview.value.isNotEmpty()) repository.applyParsedPlan(_preview.value)
            if (_nutritionPreview.value.isNotEmpty()) nutritionRepository.replaceAll(_nutritionPreview.value)
            _saved.value = true
        } catch (e: Exception) {
            _error.value = e.message ?: "Unable to save this plan."
        }
    }
}
