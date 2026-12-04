package com.gymday.settings

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsStore by preferencesDataStore("gymday_settings")

@Singleton
class PreferencesRepository @Inject constructor(@ApplicationContext private val context: Context) {
    private val enabled = booleanPreferencesKey("reminder_enabled")
    private val hour = intPreferencesKey("reminder_hour")
    private val minute = intPreferencesKey("reminder_minute")

    val reminder = context.settingsStore.data.map {
        ReminderSettings(it[enabled] ?: false, it[hour] ?: 18, it[minute] ?: 0)
    }

    suspend fun saveReminder(settings: ReminderSettings) {
        context.settingsStore.edit {
            it[enabled] = settings.enabled
            it[hour] = settings.hour
            it[minute] = settings.minute
        }
    }
}

data class ReminderSettings(val enabled: Boolean, val hour: Int, val minute: Int)
