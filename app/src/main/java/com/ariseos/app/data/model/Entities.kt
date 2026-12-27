package com.ariseos.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "daily_quests")
data class DailyQuestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val pillar: Pillar,
    val xpReward: Int,
    val note: String = "",
    val createdDate: String,
    val isActive: Boolean = true
)

@Entity(
    tableName = "quest_logs",
    indices = [
        Index(value = ["questId", "dateKey"], unique = true),
        Index(value = ["dateKey"])
    ]
)
data class QuestLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val questId: Long,
    val dateKey: String, // ISO yyyy-MM-dd
    val pillar: Pillar,
    val xpEarned: Int,
    val completedAtMillis: Long
)

@Entity(
    tableName = "checkpoints",
    indices = [Index(value = ["pillar", "sortOrder"])]
)
data class CheckpointEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val pillar: Pillar,
    val xpReward: Int,
    val sortOrder: Int,
    val note: String = "",
    val isCompleted: Boolean = false,
    val completedDate: String? = null,
    val completedAtMillis: Long? = null
)

@Entity(
    tableName = "gym_sessions",
    indices = [Index(value = ["dateKey"])]
)
data class GymSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateKey: String, // ISO yyyy-MM-dd
    val workoutType: String,
    val durationMinutes: Int? = null,
    val bodyWeightKg: Float? = null,
    val notes: String = "",
    val xpAwarded: Int = 30,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "gym_exercises",
    foreignKeys = [
        ForeignKey(
            entity = GymSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessionId"])]
)
data class GymExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sessionId: Long,
    val name: String,
    val sets: Int,
    val reps: Int,
    val weightKg: Float? = null,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "meal_logs",
    indices = [Index(value = ["dateKey"])]
)
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateKey: String, // ISO yyyy-MM-dd
    val slot: String, // Breakfast, Lunch, Dinner, Snack
    val description: String = "",
    val approxProteinG: Int? = null,
    val calories: Int? = null,
    val photoPath: String? = null,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_meta")
data class AppMetaEntity(
    @PrimaryKey
    val key: String,
    val value: String
)

@Entity(tableName = "gym_routines")
data class GymRoutineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val defaultDurationMinutes: Int? = null,
    val notes: String = "",
    val sortOrder: Int = 0
)

@Entity(
    tableName = "gym_routine_exercises",
    foreignKeys = [
        ForeignKey(
            entity = GymRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["routineId"])]
)
data class GymRoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val routineId: Long,
    val name: String,
    val sets: Int,
    val reps: Int,
    val defaultWeightKg: Float? = null,
    val sortOrder: Int = 0
)
