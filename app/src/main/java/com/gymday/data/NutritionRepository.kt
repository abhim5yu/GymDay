package com.gymday.data

import javax.inject.Inject
import javax.inject.Singleton

/** The shopping list starts empty; everything in it is added by the user or imported from a plan. */
@Singleton
class NutritionRepository @Inject constructor(private val dao: NutritionDao) {
    fun items() = dao.observeItems()

    suspend fun toggle(item: NutritionItemEntity) = dao.update(item.copy(isPurchased = !item.isPurchased))
    suspend fun add(item: NutritionItemEntity) = dao.insert(item)
    suspend fun update(item: NutritionItemEntity) = dao.update(item)
    suspend fun delete(id: Long) = dao.delete(id)
    suspend fun clearAll() = dao.deleteAll()

    suspend fun replaceAll(foods: List<ParsedFood>) {
        dao.deleteAll()
        foods.forEach {
            dao.insert(
                NutritionItemEntity(
                    name = it.name,
                    dailyAmountLabel = it.daily,
                    weeklyAmountLabel = it.weekly,
                    dailyCalories = it.calories,
                    dailyProteinG = it.proteinG,
                    basis = it.category
                )
            )
        }
    }

    /** Kept so existing callers still compile. Nothing is seeded any more. */
    suspend fun ensureSeeded() = Unit
}
