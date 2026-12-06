package com.gymday.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WorkoutEntity::class, ExerciseEntity::class, NutritionItemEntity::class,
        PlannerWorkoutEntity::class, PlannerExerciseEntity::class, PlannerScheduleEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class GymDayDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun plannerDao(): PlannerDao

    companion object {
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS planner_workouts (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, sortOrder INTEGER NOT NULL DEFAULT 0)")
                db.execSQL("CREATE TABLE IF NOT EXISTS planner_exercises (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, workoutId INTEGER NOT NULL, name TEXT NOT NULL, sets INTEGER NOT NULL DEFAULT 3, reps INTEGER NOT NULL DEFAULT 10, weightKg REAL NOT NULL DEFAULT 0, isCompleted INTEGER NOT NULL DEFAULT 0, mediaPath TEXT, sortOrder INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(workoutId) REFERENCES planner_workouts(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_planner_exercises_workoutId ON planner_exercises(workoutId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS planner_schedule (dayOfWeek INTEGER NOT NULL, workoutId INTEGER NOT NULL, PRIMARY KEY(dayOfWeek, workoutId), FOREIGN KEY(workoutId) REFERENCES planner_workouts(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_planner_schedule_workoutId ON planner_schedule(workoutId)")
                db.execSQL("INSERT INTO planner_workouts(name, sortOrder) SELECT splitName, MIN(dayOfWeek) FROM workouts WHERE trim(splitName) != '' GROUP BY splitName ORDER BY MIN(dayOfWeek)")
                db.execSQL("INSERT INTO planner_exercises(workoutId, name, sets, reps, weightKg, isCompleted, mediaPath, sortOrder) SELECT p.id, e.name, e.sets, CASE WHEN e.reps GLOB '[0-9]*' THEN CAST(e.reps AS INTEGER) ELSE 10 END, CAST(e.weight AS REAL), e.isCompleted, e.mediaPath, e.sortOrder FROM exercises e INNER JOIN workouts w ON w.dayOfWeek = e.dayOfWeek INNER JOIN planner_workouts p ON p.name = w.splitName")
                db.execSQL("INSERT OR IGNORE INTO planner_schedule(dayOfWeek, workoutId) SELECT CASE w.dayOfWeek WHEN 7 THEN 0 ELSE w.dayOfWeek END, p.id FROM workouts w INNER JOIN planner_workouts p ON p.name = w.splitName")
            }
        }
    }
}
