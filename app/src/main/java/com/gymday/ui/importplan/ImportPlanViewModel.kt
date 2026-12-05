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

    fun analyze(text: String) {
        val parsed = PlanTextParser.parsePlan(text)
        _preview.value = parsed.days
        _nutritionPreview.value = parsed.foods
        _saved.value = false
    }

    fun save() = viewModelScope.launch {
        repository.applyParsedPlan(_preview.value)
        if (_nutritionPreview.value.isNotEmpty()) {
            nutritionRepository.replaceAll(_nutritionPreview.value)
        }
        _saved.value = true
    }
}
