package com.gymday.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymday.data.NutritionRepository
import com.gymday.data.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DataViewModel @Inject constructor(
    private val workouts: WorkoutRepository,
    private val nutrition: NutritionRepository
) : ViewModel() {
    fun clearAll() = viewModelScope.launch {
        workouts.clearAll()
        nutrition.clearAll()
    }
}
