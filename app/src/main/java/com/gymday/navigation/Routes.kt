package com.gymday.navigation

import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data class WorkoutRoute(val day: Int)
@Serializable data object SettingsRoute
