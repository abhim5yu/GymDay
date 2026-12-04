package com.gymday.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymday.settings.*
import com.gymday.reminders.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: PreferencesRepository,
    private val scheduler: ReminderScheduler
) : ViewModel() {
    val reminder = prefs.reminder.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReminderSettings(false, 18, 0))
    fun save(value: ReminderSettings) = viewModelScope.launch {
        prefs.saveReminder(value)
        if (value.enabled) scheduler.schedule(value.hour, value.minute) else scheduler.cancel()
    }
}
