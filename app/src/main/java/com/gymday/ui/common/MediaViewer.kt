package com.gymday.ui.common

import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage

/** True when [path]'s extension marks it as a video file saved by [com.gymday.data.WorkoutRepository.importMedia]. */
fun isVideoPath(path: String?): Boolean {
    if (path == null) return false
    val lower = path.lowercase()
    return lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".3gp") || lower.endsWith(".mov")
}

/**
 * Fullscreen viewer for an exercise's reference photo, GIF or video — mirrors the "tap to
 * expand" behaviour of the reference HTML prototype. Video plays with native transport controls.
 */
@Composable
fun MediaFullscreenDialog(path: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            if (isVideoPath(path)) {
                val context = LocalContext.current
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = {
                        VideoView(context).apply {
                            setVideoPath(path)
                            setMediaController(MediaController(context).also { it.setAnchorView(this) })
                            setOnPreparedListener { player -> player.isLooping = true; start() }
                        }
                    }
                )
            } else {
                AsyncImage(
                    model = path,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).size(44.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }
    }
}
