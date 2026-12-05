package com.gymday

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.gymday.data.NutritionRepository
import com.gymday.data.WorkoutRepository
import com.gymday.widget.GymDayWidget
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class GymDayApp : Application(), Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var workoutRepository: WorkoutRepository
    @Inject lateinit var nutritionRepository: NutritionRepository
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            workoutRepository.ensureSeeded()
            nutritionRepository.ensureSeeded()
            // Refresh any placed widgets once data exists, so they never sit empty after install.
            try {
                GymDayWidget().updateAll(this@GymDayApp)
            } catch (_: Exception) {
            }
        }
    }
}
