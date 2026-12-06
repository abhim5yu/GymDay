package com.gymday.data

import android.content.Context

/** Body stats collected during onboarding. Stored in SharedPreferences; height is always cm, weight always kg. */
data class UserProfile(
    val age: Int,
    val height: Int,
    val heightUnit: String,
    val weight: Double,
    val weightUnit: String
) {
    companion object {
        private const val PREFS = "gymday_profile"

        fun isOnboarded(context: Context): Boolean =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("onboarded", false)

        fun load(context: Context): UserProfile? {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (!p.getBoolean("onboarded", false)) return null
            return UserProfile(
                age = p.getInt("age", 25),
                height = p.getInt("height", 170),
                heightUnit = p.getString("heightUnit", "cm") ?: "cm",
                weight = p.getFloat("weight", 70f).toDouble(),
                weightUnit = p.getString("weightUnit", "kg") ?: "kg"
            )
        }

        fun save(context: Context, profile: UserProfile) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putInt("age", profile.age)
                .putInt("height", profile.height)
                .putString("heightUnit", profile.heightUnit)
                .putFloat("weight", profile.weight.toFloat())
                .putString("weightUnit", profile.weightUnit)
                .putBoolean("onboarded", true)
                .apply()
        }
    }
}
