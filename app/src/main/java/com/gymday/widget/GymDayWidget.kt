package com.gymday.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.gymday.MainActivity
import com.gymday.data.WorkoutDao
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

/** Gives the widget the app's single Room database instead of opening a second one. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun workoutDao(): WorkoutDao
}

private val WidgetBg = Color(0xFF17181B)
private val WidgetLime = Color(0xFFB9F229)
private val WidgetWhite = Color(0xFFFFFFFF)
private val WidgetGrey = Color(0xFFA0A0A0)

class GymDayWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val day = ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
        // null = could not read the database; empty = nothing planned for today
        val names: List<String>? = withContext(Dispatchers.IO) {
            try {
                EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
                    .workoutDao()
                    .getExercises(day)
                    .take(3)
                    .map { it.name }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
        }
        provideContent {
            val intent = Intent(context, MainActivity::class.java).apply {
                data = Uri.parse("gymday://workout/$day")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(WidgetBg))
                    .cornerRadius(22.dp)
                    .padding(16.dp)
                    .clickable(actionStartActivity(intent)),
                verticalAlignment = androidx.glance.layout.Alignment.Vertical.CenterVertically
            ) {
                Text(
                    "GYMDAY  •  TODAY",
                    style = TextStyle(color = ColorProvider(WidgetLime), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(GlanceModifier.height(4.dp))
                when {
                    names == null -> Text(
                        "Open GymDay to load your plan",
                        style = TextStyle(color = ColorProvider(WidgetWhite), fontSize = 14.sp)
                    )
                    names.isEmpty() -> Text(
                        "Rest day or no exercises yet",
                        style = TextStyle(color = ColorProvider(WidgetWhite), fontSize = 14.sp)
                    )
                    else -> names.forEach {
                        Text(
                            "•  $it",
                            style = TextStyle(color = ColorProvider(WidgetWhite), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        )
                    }
                }
                Spacer(GlanceModifier.height(6.dp))
                Text(
                    "Tap to open →",
                    style = TextStyle(color = ColorProvider(WidgetGrey), fontSize = 11.sp)
                )
            }
        }
    }
}

class GymDayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GymDayWidget()
}
