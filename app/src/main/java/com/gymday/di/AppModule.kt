package com.gymday.di

import android.content.Context
import androidx.room.Room
import com.gymday.data.GymDayDatabase
import com.gymday.data.NutritionDao
import com.gymday.data.PlannerDao
import com.gymday.data.WorkoutDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun database(@ApplicationContext context: Context): GymDayDatabase =
        Room.databaseBuilder(context, GymDayDatabase::class.java, "gymday.db")
            .addMigrations(GymDayDatabase.MIGRATION_3_4)
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides fun dao(db: GymDayDatabase): WorkoutDao = db.workoutDao()
    @Provides fun nutritionDao(db: GymDayDatabase): NutritionDao = db.nutritionDao()
    @Provides fun plannerDao(db: GymDayDatabase): PlannerDao = db.plannerDao()
}
