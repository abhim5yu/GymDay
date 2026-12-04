package com.gymday.widget

import android.content.Context
import androidx.glance.*
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.net.Uri
import com.gymday.MainActivity
import com.gymday.data.GymDayDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class GymDayWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val day = ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
        val content = withContext(Dispatchers.IO) {
            val db = androidx.room.Room.databaseBuilder(context, GymDayDatabase::class.java, "gymday.db").build()
            val exercises = db.workoutDao().getExercises(day)
            exercises.take(3).map { it.name }
        }
        provideContent {
            val intent = Intent(context, MainActivity::class.java).apply {
                data = Uri.parse("gymday://workout/$day")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            Column(
                modifier = GlanceModifier.fillMaxSize().background(ColorProvider(android.graphics.Color.rgb(250, 247, 239)))
                    .cornerRadius(18.dp).padding(14.dp).clickable(actionStartActivity(intent)),
                verticalAlignment = androidx.glance.layout.Alignment.Vertical.CenterVertically
            ) {
                Text("GYMDAY  •  TODAY", style = TextStyle(color = ColorProvider(android.graphics.Color.DKGRAY)))
                Text("Your workout", style = TextStyle(color = ColorProvider(android.graphics.Color.BLACK)))
                if (content.isEmpty()) Text("No exercises added yet")
                else content.forEach { Text("• $it") }
                Text("Tap to open →", style = TextStyle(color = ColorProvider(android.graphics.Color.DKGRAY)))
            }
        }
    }
}

class GymDayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GymDayWidget()
}
