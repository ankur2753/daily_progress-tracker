package com.ariseos.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ariseos.app.data.model.AppMetaEntity
import com.ariseos.app.data.model.CheckpointEntity
import com.ariseos.app.data.model.DailyQuestEntity
import com.ariseos.app.data.model.GymExerciseEntity
import com.ariseos.app.data.model.GymRoutineEntity
import com.ariseos.app.data.model.GymRoutineExerciseEntity
import com.ariseos.app.data.model.GymSessionEntity
import com.ariseos.app.data.model.MealLogEntity
import com.ariseos.app.data.model.QuestLogEntity

@Database(
    entities = [
        DailyQuestEntity::class,
        QuestLogEntity::class,
        CheckpointEntity::class,
        GymSessionEntity::class,
        GymExerciseEntity::class,
        GymRoutineEntity::class,
        GymRoutineExerciseEntity::class,
        MealLogEntity::class,
        AppMetaEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AriseDatabase : RoomDatabase() {
    abstract fun dailyQuestDao(): DailyQuestDao
    abstract fun questLogDao(): QuestLogDao
    abstract fun checkpointDao(): CheckpointDao
    abstract fun gymDao(): GymDao
    abstract fun gymRoutineDao(): GymRoutineDao
    abstract fun mealDao(): MealDao
    abstract fun appMetaDao(): AppMetaDao

    companion object {
        const val DB_NAME = "arise_os.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `gym_sessions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `workoutType` TEXT NOT NULL,
                        `durationMinutes` INTEGER,
                        `bodyWeightKg` REAL,
                        `notes` TEXT NOT NULL,
                        `xpAwarded` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_gym_sessions_dateKey` ON `gym_sessions` (`dateKey`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `gym_exercises` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sessionId` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `sets` INTEGER NOT NULL,
                        `reps` INTEGER NOT NULL,
                        `weightKg` REAL,
                        `sortOrder` INTEGER NOT NULL,
                        FOREIGN KEY(`sessionId`) REFERENCES `gym_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_gym_exercises_sessionId` ON `gym_exercises` (`sessionId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `meal_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `slot` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `approxProteinG` INTEGER,
                        `calories` INTEGER,
                        `photoPath` TEXT,
                        `note` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_meal_logs_dateKey` ON `meal_logs` (`dateKey`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `gym_routines` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `defaultDurationMinutes` INTEGER,
                        `notes` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `gym_routine_exercises` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `routineId` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `sets` INTEGER NOT NULL,
                        `reps` INTEGER NOT NULL,
                        `defaultWeightKg` REAL,
                        `sortOrder` INTEGER NOT NULL,
                        FOREIGN KEY(`routineId`) REFERENCES `gym_routines`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_gym_routine_exercises_routineId` ON `gym_routine_exercises` (`routineId`)")
            }
        }

        @Volatile
        private var instance: AriseDatabase? = null

        fun getInstance(context: Context): AriseDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AriseDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
    }
}
