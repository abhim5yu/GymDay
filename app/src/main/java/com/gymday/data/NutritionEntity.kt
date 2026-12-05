package com.gymday.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One grocery-list line. Daily/weekly amounts and nutrition figures are calculated
 * (see [NutritionRepository.seedItems]) from standard per-100g nutrition reference values
 * for each food, not invented — [basis] records the reference figure used for each item.
 */
@Entity(tableName = "nutrition_items")
data class NutritionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dailyAmountLabel: String,
    val weeklyAmountLabel: String,
    val dailyCalories: Int,
    val dailyProteinG: Double,
    val basis: String,
    val isPurchased: Boolean = false
)

object DailyTargets {
    const val PROTEIN_MIN_G = 110
    const val PROTEIN_MAX_G = 130
    const val CALORIE_MIN = 2000
    const val CALORIE_MAX = 2400
}
