package com.gymday.data

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Shopping-list quantities and nutrition figures below are calculated from standard
 * per-100g nutrition reference values for each food against the stated daily targets
 * (110-130g protein, 2000-2400 kcal) — see each item's [NutritionItemEntity.basis].
 * No grocery prices are included: the foods and daily targets were given, but no real
 * price data was, so none is invented.
 */
@Singleton
class NutritionRepository @Inject constructor(private val dao: NutritionDao) {
    fun items() = dao.observeItems()

    suspend fun toggle(item: NutritionItemEntity) = dao.update(item.copy(isPurchased = !item.isPurchased))

    suspend fun ensureSeeded() {
        if (dao.itemCount() > 0) return
        seedItems().forEach { dao.insert(it) }
    }

    private fun seedItems() = listOf(
        NutritionItemEntity(
            name = "Eggs", dailyAmountLabel = "4 pcs", weeklyAmountLabel = "28 pcs",
            dailyCalories = 288, dailyProteinG = 25.2,
            basis = "Large egg (~50g): ~72 kcal, 6.3g protein"
        ),
        NutritionItemEntity(
            name = "Milk", dailyAmountLabel = "500 ml", weeklyAmountLabel = "3.5 L",
            dailyCalories = 305, dailyProteinG = 16.0,
            basis = "Whole milk: ~61 kcal, 3.2g protein per 100 ml"
        ),
        NutritionItemEntity(
            name = "Bananas", dailyAmountLabel = "240 g (~2 medium)", weeklyAmountLabel = "1.68 kg",
            dailyCalories = 216, dailyProteinG = 2.6,
            basis = "Banana: ~90 kcal, 1.1g protein per 100g"
        ),
        NutritionItemEntity(
            name = "Chicken Breast", dailyAmountLabel = "150 g raw", weeklyAmountLabel = "1.05 kg",
            dailyCalories = 180, dailyProteinG = 33.8,
            basis = "Raw skinless chicken breast: ~120 kcal, 22.5g protein per 100g"
        ),
        NutritionItemEntity(
            name = "Curd", dailyAmountLabel = "150 g", weeklyAmountLabel = "1.05 kg",
            dailyCalories = 90, dailyProteinG = 5.3,
            basis = "Plain whole-milk curd: ~60 kcal, 3.5g protein per 100g"
        ),
        NutritionItemEntity(
            name = "Rice", dailyAmountLabel = "150 g raw", weeklyAmountLabel = "1.05 kg",
            dailyCalories = 518, dailyProteinG = 10.7,
            basis = "Raw white rice: ~345 kcal, 7.1g protein per 100g"
        ),
        NutritionItemEntity(
            name = "Peanuts", dailyAmountLabel = "40 g", weeklyAmountLabel = "280 g",
            dailyCalories = 227, dailyProteinG = 10.0,
            basis = "Raw peanuts: ~567 kcal, 25g protein per 100g"
        ),
        NutritionItemEntity(
            name = "Dal (Lentils)", dailyAmountLabel = "80 g raw", weeklyAmountLabel = "560 g",
            dailyCalories = 274, dailyProteinG = 20.0,
            basis = "Raw dried lentils: ~343 kcal, 25g protein per 100g"
        )
    )
}
