package com.ariseos.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.ariseos.app.data.model.AppMetaEntity
import com.ariseos.app.data.model.CheckpointEntity
import com.ariseos.app.data.model.DailyQuestEntity
import com.ariseos.app.data.model.GymExerciseEntity
import com.ariseos.app.data.model.GymRoutineEntity
import com.ariseos.app.data.model.GymRoutineExerciseEntity
import com.ariseos.app.data.model.GymSessionEntity
import com.ariseos.app.data.model.MealLogEntity
import com.ariseos.app.data.model.QuestLogEntity
import kotlinx.coroutines.flow.Flow

data class GymSessionWithExercises(
    @Embedded val session: GymSessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val exercises: List<GymExerciseEntity>
)

data class GymRoutineWithExercises(
    @Embedded val routine: GymRoutineEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "routineId"
    )
    val exercises: List<GymRoutineExerciseEntity>
)

@Dao
interface DailyQuestDao {
    @Query("SELECT * FROM daily_quests WHERE isActive = 1 ORDER BY id ASC")
    fun observeActiveQuests(): Flow<List<DailyQuestEntity>>

    @Query("SELECT * FROM daily_quests ORDER BY id ASC")
    suspend fun getAllQuests(): List<DailyQuestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quest: DailyQuestEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quests: List<DailyQuestEntity>)

    @Update
    suspend fun update(quest: DailyQuestEntity)

    @Delete
    suspend fun delete(quest: DailyQuestEntity)

    @Query("DELETE FROM daily_quests")
    suspend fun clearAll()
}

@Dao
interface QuestLogDao {
    @Query("SELECT * FROM quest_logs ORDER BY dateKey DESC, completedAtMillis DESC")
    fun observeAllLogs(): Flow<List<QuestLogEntity>>

    @Query("SELECT * FROM quest_logs ORDER BY dateKey ASC, completedAtMillis ASC")
    suspend fun getAllLogs(): List<QuestLogEntity>

    @Query("SELECT * FROM quest_logs WHERE questId = :questId AND dateKey = :dateKey LIMIT 1")
    suspend fun findLog(questId: Long, dateKey: String): QuestLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: QuestLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<QuestLogEntity>)

    @Query("DELETE FROM quest_logs WHERE questId = :questId AND dateKey = :dateKey")
    suspend fun deleteByQuestAndDate(questId: Long, dateKey: String)

    @Query("DELETE FROM quest_logs")
    suspend fun clearAll()
}

@Dao
interface CheckpointDao {
    @Query("SELECT * FROM checkpoints ORDER BY pillar ASC, sortOrder ASC, id ASC")
    fun observeAllCheckpoints(): Flow<List<CheckpointEntity>>

    @Query("SELECT * FROM checkpoints ORDER BY pillar ASC, sortOrder ASC, id ASC")
    suspend fun getAllCheckpoints(): List<CheckpointEntity>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM checkpoints WHERE pillar = :pillar")
    suspend fun nextSortOrderForPillar(pillar: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(checkpoint: CheckpointEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(checkpoints: List<CheckpointEntity>)

    @Update
    suspend fun update(checkpoint: CheckpointEntity)

    @Delete
    suspend fun delete(checkpoint: CheckpointEntity)

    @Query("DELETE FROM checkpoints")
    suspend fun clearAll()
}

@Dao
interface GymDao {
    @Transaction
    @Query("SELECT * FROM gym_sessions ORDER BY dateKey DESC, createdAtMillis DESC")
    fun observeSessionsWithExercises(): Flow<List<GymSessionWithExercises>>

    @Query("SELECT * FROM gym_sessions ORDER BY dateKey DESC, createdAtMillis DESC")
    suspend fun getAllSessions(): List<GymSessionEntity>

    @Query("SELECT * FROM gym_exercises ORDER BY sessionId ASC, sortOrder ASC, id ASC")
    suspend fun getAllExercises(): List<GymExerciseEntity>

    @Transaction
    @Query("SELECT * FROM gym_sessions WHERE workoutType = :workoutType ORDER BY dateKey DESC, createdAtMillis DESC LIMIT 1")
    suspend fun findLatestByType(workoutType: String): GymSessionWithExercises?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: GymSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<GymSessionEntity>)

    @Update
    suspend fun updateSession(session: GymSessionEntity)

    @Delete
    suspend fun deleteSession(session: GymSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<GymExerciseEntity>)

    @Query("DELETE FROM gym_exercises WHERE sessionId = :sessionId")
    suspend fun deleteExercisesForSession(sessionId: Long)

    @Query("DELETE FROM gym_exercises")
    suspend fun clearAllExercises()

    @Query("DELETE FROM gym_sessions")
    suspend fun clearAllSessions()
}

@Dao
interface MealDao {
    @Query("SELECT * FROM meal_logs ORDER BY dateKey DESC, createdAtMillis DESC")
    fun observeAllMeals(): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs ORDER BY dateKey ASC, createdAtMillis ASC")
    suspend fun getAllMeals(): List<MealLogEntity>

    @Query("SELECT * FROM meal_logs WHERE dateKey = :dateKey")
    suspend fun getMealsForDate(dateKey: String): List<MealLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meal: MealLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(meals: List<MealLogEntity>)

    @Update
    suspend fun update(meal: MealLogEntity)

    @Delete
    suspend fun delete(meal: MealLogEntity)

    @Query("DELETE FROM meal_logs")
    suspend fun clearAll()
}

@Dao
interface AppMetaDao {
    @Query("SELECT value FROM app_meta WHERE `key` = :key LIMIT 1")
    fun observeValue(key: String): Flow<String?>

    @Query("SELECT value FROM app_meta WHERE `key` = :key LIMIT 1")
    suspend fun getValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setValue(meta: AppMetaEntity)
}

@Dao
interface GymRoutineDao {
    @Transaction
    @Query("SELECT * FROM gym_routines ORDER BY sortOrder ASC, id ASC")
    fun observeRoutinesWithExercises(): Flow<List<GymRoutineWithExercises>>

    @Query("SELECT * FROM gym_routines ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllRoutines(): List<GymRoutineEntity>

    @Query("SELECT * FROM gym_routine_exercises ORDER BY routineId ASC, sortOrder ASC, id ASC")
    suspend fun getAllRoutineExercises(): List<GymRoutineExerciseEntity>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM gym_routines")
    suspend fun nextSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: GymRoutineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutines(routines: List<GymRoutineEntity>)

    @Update
    suspend fun updateRoutine(routine: GymRoutineEntity)

    @Delete
    suspend fun deleteRoutine(routine: GymRoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(exercises: List<GymRoutineExerciseEntity>)

    @Query("DELETE FROM gym_routine_exercises WHERE routineId = :routineId")
    suspend fun deleteExercisesForRoutine(routineId: Long)

    @Query("DELETE FROM gym_routine_exercises")
    suspend fun clearAllExercises()

    @Query("DELETE FROM gym_routines")
    suspend fun clearAllRoutines()
}
