package com.gymday.update

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class UpdateViewModel @Inject constructor(private val manager: UpdateManager) : ViewModel() {
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state

    val currentBuild: Int get() = manager.currentBuild
    val versionName: String get() = manager.versionName

    fun check() {
        val s = _state.value
        if (s is UpdateState.Checking || s is UpdateState.Downloading) return
        viewModelScope.launch {
            _state.value = UpdateState.Checking
            _state.value = try {
                val latest = manager.fetchLatest()
                when {
                    latest == null -> UpdateState.Error("No release found on GitHub yet.")
                    latest.build > manager.currentBuild -> UpdateState.Available(latest)
                    else -> UpdateState.UpToDate
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                UpdateState.Error(e.message ?: "Couldn't reach GitHub. Check your connection.")
            }
        }
    }

    fun download() {
        val release = (_state.value as? UpdateState.Available)?.release ?: return
        viewModelScope.launch {
            _state.value = UpdateState.Downloading(release, 0f)
            _state.value = try {
                val file = manager.download(release) { p ->
                    _state.value = UpdateState.Downloading(release, p)
                }
                UpdateState.Ready(release, file)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                UpdateState.Error(e.message ?: "Download failed.")
            }
        }
    }

    fun canInstall(): Boolean = manager.canInstall()
    fun installIntent(file: File): Intent = manager.installIntent(file)
    fun unknownSourcesIntent(): Intent = manager.unknownSourcesIntent()
}
