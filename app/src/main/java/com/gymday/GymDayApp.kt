package com.gymday

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.gif.GifDecoder
import coil3.video.VideoFrameDecoder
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
class GymDayApp : Application(), Configuration.Provider, SingletonImageLoader.Factory {
    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var workoutRepository: WorkoutRepository
    @Inject lateinit var nutritionRepository: NutritionRepository
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    /**
     * Registers the GIF and video-frame decoders on the app-wide singleton [ImageLoader].
     * `coil-gif` and (as of this session) `coil-video` were already gradle dependencies, but
     * Coil 3 does not auto-register decoders from the classpath alone — without this override
     * every `AsyncImage(model = File(...))` call for a GIF or video demo falls back to a plain
     * (non-animated / non-decodable) image attempt. This is what actually makes exercise demo
     * GIFs animate and exercise demo videos show a decoded frame as their thumbnail.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(GifDecoder.Factory())
                add(VideoFrameDecoder.Factory())
            }
            .build()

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
