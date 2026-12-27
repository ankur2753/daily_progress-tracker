package com.ariseos.app.data.repository

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.room.withTransaction
import com.ariseos.app.data.db.AriseDatabase
import com.ariseos.app.data.db.GymRoutineWithExercises
import com.ariseos.app.data.db.GymSessionWithExercises
import com.ariseos.app.data.db.SeedData
import com.ariseos.app.data.model.AppMetaEntity
import com.ariseos.app.data.model.CheckpointEntity
import com.ariseos.app.data.model.DailyQuestEntity
import com.ariseos.app.data.model.GymExerciseEntity
import com.ariseos.app.data.model.GymRoutineEntity
import com.ariseos.app.data.model.GymRoutineExerciseEntity
import com.ariseos.app.data.model.GymSessionEntity
import com.ariseos.app.data.model.MealLogEntity
import com.ariseos.app.data.model.OverallStatus
import com.ariseos.app.data.model.Pillar
import com.ariseos.app.data.model.QuestLogEntity
import com.ariseos.app.data.progression.ProgressionCalculator
import com.ariseos.app.widget.AriseChecklistWidget
import com.ariseos.app.widget.AriseGlanceWidget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

data class ChecklistWidgetQuestItem(
    val quest: DailyQuestEntity,
    val isCompletedToday: Boolean
)

data class ChecklistWidgetSnapshot(
    val items: List<ChecklistWidgetQuestItem>,
    val completedCount: Int,
    val totalCount: Int
)

class AriseRepository(
    private val context: Context,
    private val database: AriseDatabase
) {
    private val dailyQuestDao = database.dailyQuestDao()
    private val questLogDao = database.questLogDao()
    private val checkpointDao = database.checkpointDao()
    private val gymDao = database.gymDao()
    private val gymRoutineDao = database.gymRoutineDao()
    private val mealDao = database.mealDao()
    private val appMetaDao = database.appMetaDao()
    private val seedMutex = Mutex()

    val dailyQuestsFlow: Flow<List<DailyQuestEntity>> = dailyQuestDao.observeActiveQuests()
    val questLogsFlow: Flow<List<QuestLogEntity>> = questLogDao.observeAllLogs()
    val checkpointsFlow: Flow<List<CheckpointEntity>> = checkpointDao.observeAllCheckpoints()
    val gymSessionsFlow: Flow<List<GymSessionWithExercises>> = gymDao.observeSessionsWithExercises()
    val gymRoutinesFlow: Flow<List<GymRoutineWithExercises>> = gymRoutineDao.observeRoutinesWithExercises()
    val mealsFlow: Flow<List<MealLogEntity>> = mealDao.observeAllMeals()
    val proteinTargetFlow: Flow<Int> = appMetaDao.observeValue(KEY_PROTEIN_TARGET_G)
        .map { raw -> raw?.toIntOrNull()?.coerceIn(20, 400) ?: ProgressionCalculator.DEFAULT_PROTEIN_TARGET_G }

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            val seededV1 = appMetaDao.getValue(KEY_SEEDED_V1)
            val seededRoutines = appMetaDao.getValue(KEY_SEEDED_ROUTINES_V1)
            if (seededV1 == "true" && seededRoutines == "true") return

            var didSeedCore = false
            database.withTransaction {
                if (appMetaDao.getValue(KEY_SEEDED_V1) != "true") {
                    if (dailyQuestDao.getAllQuests().isEmpty()) {
                        dailyQuestDao.insertAll(SeedData.initialDailyQuests())
                    }
                    if (checkpointDao.getAllCheckpoints().isEmpty()) {
                        checkpointDao.insertAll(SeedData.initialCheckpoints())
                    }
                    appMetaDao.setValue(AppMetaEntity(KEY_SEEDED_V1, "true"))
                    didSeedCore = true
                }
                if (appMetaDao.getValue(KEY_SEEDED_ROUTINES_V1) != "true") {
                    if (gymRoutineDao.getAllRoutines().isEmpty()) {
                        SeedData.initialGymRoutines().forEach { starter ->
                            val rId = gymRoutineDao.insertRoutine(starter.routine)
                            gymRoutineDao.insertRoutineExercises(
                                starter.exercises.map { it.copy(routineId = rId) }
                            )
                        }
                    }
                    appMetaDao.setValue(AppMetaEntity(KEY_SEEDED_ROUTINES_V1, "true"))
                }
            }
            if (didSeedCore) {
                syncWidgets()
            }
        }
    }

    suspend fun toggleDailyQuest(quest: DailyQuestEntity, dateKey: String = LocalDate.now().toString()) {
        val existing = questLogDao.findLog(quest.id, dateKey)
        if (existing != null) {
            questLogDao.deleteByQuestAndDate(quest.id, dateKey)
        } else {
            questLogDao.insert(
                QuestLogEntity(
                    questId = quest.id,
                    dateKey = dateKey,
                    pillar = quest.pillar,
                    xpEarned = quest.xpReward,
                    completedAtMillis = System.currentTimeMillis()
                )
            )
        }
        syncWidgets()
    }

    suspend fun toggleDailyQuestById(questId: Long, dateKey: String = LocalDate.now().toString()) {
        val quest = dailyQuestDao.getAllQuests().firstOrNull { it.id == questId } ?: return
        toggleDailyQuest(quest, dateKey)
    }

    suspend fun saveDailyQuest(
        existingId: Long?,
        title: String,
        pillar: Pillar,
        xpReward: Int,
        note: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val cleanXp = xpReward.coerceIn(5, 500)
        val cleanNote = note.trim()

        if (existingId == null || existingId == 0L) {
            dailyQuestDao.insert(
                DailyQuestEntity(
                    title = cleanTitle,
                    pillar = pillar,
                    xpReward = cleanXp,
                    note = cleanNote,
                    createdDate = LocalDate.now().toString()
                )
            )
        } else {
            val current = dailyQuestDao.getAllQuests().firstOrNull { it.id == existingId }
            if (current != null) {
                dailyQuestDao.update(
                    current.copy(
                        title = cleanTitle,
                        pillar = pillar,
                        xpReward = cleanXp,
                        note = cleanNote
                    )
                )
            }
        }
        syncWidgets()
    }

    suspend fun deleteDailyQuest(quest: DailyQuestEntity) {
        dailyQuestDao.delete(quest)
        syncWidgets()
    }

    suspend fun toggleCheckpoint(checkpoint: CheckpointEntity, dateKey: String = LocalDate.now().toString()) {
        val nextCompleted = !checkpoint.isCompleted
        checkpointDao.update(
            checkpoint.copy(
                isCompleted = nextCompleted,
                completedDate = if (nextCompleted) dateKey else null,
                completedAtMillis = if (nextCompleted) System.currentTimeMillis() else null
            )
        )
        syncWidgets()
    }

    suspend fun saveCheckpoint(
        existingId: Long?,
        title: String,
        pillar: Pillar,
        xpReward: Int,
        note: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val cleanXp = xpReward.coerceIn(25, 2000)
        val cleanNote = note.trim()

        if (existingId == null || existingId == 0L) {
            val nextOrder = checkpointDao.nextSortOrderForPillar(pillar.name)
            checkpointDao.insert(
                CheckpointEntity(
                    title = cleanTitle,
                    pillar = pillar,
                    xpReward = cleanXp,
                    sortOrder = nextOrder,
                    note = cleanNote
                )
            )
        } else {
            val current = checkpointDao.getAllCheckpoints().firstOrNull { it.id == existingId }
            if (current != null) {
                val sortOrder = if (current.pillar == pillar) {
                    current.sortOrder
                } else {
                    checkpointDao.nextSortOrderForPillar(pillar.name)
                }
                checkpointDao.update(
                    current.copy(
                        title = cleanTitle,
                        pillar = pillar,
                        xpReward = cleanXp,
                        sortOrder = sortOrder,
                        note = cleanNote
                    )
                )
            }
        }
        syncWidgets()
    }

    suspend fun deleteCheckpoint(checkpoint: CheckpointEntity) {
        checkpointDao.delete(checkpoint)
        syncWidgets()
    }

    suspend fun saveGymSession(
        existingId: Long?,
        dateKey: String,
        workoutType: String,
        durationMinutes: Int?,
        bodyWeightKg: Float?,
        notes: String,
        exercises: List<GymExerciseEntity>,
        xpAwarded: Int = ProgressionCalculator.DEFAULT_GYM_SESSION_XP
    ): Boolean {
        val cleanType = workoutType.trim().ifEmpty { "Workout" }
        val cleanNotes = notes.trim()
        var autoTickedQuest = false

        database.withTransaction {
            val sessionId = if (existingId == null || existingId == 0L) {
                gymDao.insertSession(
                    GymSessionEntity(
                        dateKey = dateKey,
                        workoutType = cleanType,
                        durationMinutes = durationMinutes,
                        bodyWeightKg = bodyWeightKg,
                        notes = cleanNotes,
                        xpAwarded = xpAwarded.coerceIn(5, 300),
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
            } else {
                val old = gymDao.getAllSessions().firstOrNull { it.id == existingId }
                if (old != null) {
                    gymDao.updateSession(
                        old.copy(
                            dateKey = dateKey,
                            workoutType = cleanType,
                            durationMinutes = durationMinutes,
                            bodyWeightKg = bodyWeightKg,
                            notes = cleanNotes,
                            xpAwarded = xpAwarded.coerceIn(5, 300)
                        )
                    )
                    gymDao.deleteExercisesForSession(existingId)
                    existingId
                } else {
                    gymDao.insertSession(
                        GymSessionEntity(
                            dateKey = dateKey,
                            workoutType = cleanType,
                            durationMinutes = durationMinutes,
                            bodyWeightKg = bodyWeightKg,
                            notes = cleanNotes,
                            xpAwarded = xpAwarded.coerceIn(5, 300),
                            createdAtMillis = System.currentTimeMillis()
                        )
                    )
                }
            }

            val cleanExercises = exercises
                .filter { it.name.trim().isNotEmpty() }
                .mapIndexed { idx, ex ->
                    ex.copy(
                        id = 0L,
                        sessionId = sessionId,
                        name = ex.name.trim(),
                        sets = ex.sets.coerceIn(1, 50),
                        reps = ex.reps.coerceIn(1, 500),
                        sortOrder = idx
                    )
                }
            if (cleanExercises.isNotEmpty()) {
                gymDao.insertExercises(cleanExercises)
            }

            autoTickedQuest = autoTickPhysiqueQuest(
                dateKey = dateKey,
                keywords = listOf("gym", "strength", "train", "workout", "lift")
            )
        }

        syncWidgets()
        return autoTickedQuest
    }

    suspend fun deleteGymSession(session: GymSessionEntity) {
        gymDao.deleteSession(session)
        syncWidgets()
    }

    suspend fun getLatestExercisesForType(workoutType: String): List<GymExerciseEntity> {
        return gymDao.findLatestByType(workoutType)?.exercises.orEmpty()
    }

    suspend fun saveGymRoutine(
        existingId: Long?,
        name: String,
        defaultDurationMinutes: Int?,
        notes: String,
        exercises: List<GymRoutineExerciseEntity>
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val cleanNotes = notes.trim()

        database.withTransaction {
            val routineId = if (existingId == null || existingId == 0L) {
                val nextOrder = gymRoutineDao.nextSortOrder()
                gymRoutineDao.insertRoutine(
                    GymRoutineEntity(
                        name = cleanName,
                        defaultDurationMinutes = defaultDurationMinutes,
                        notes = cleanNotes,
                        sortOrder = nextOrder
                    )
                )
            } else {
                val old = gymRoutineDao.getAllRoutines().firstOrNull { it.id == existingId }
                if (old != null) {
                    gymRoutineDao.updateRoutine(
                        old.copy(
                            name = cleanName,
                            defaultDurationMinutes = defaultDurationMinutes,
                            notes = cleanNotes
                        )
                    )
                    gymRoutineDao.deleteExercisesForRoutine(existingId)
                    existingId
                } else {
                    gymRoutineDao.insertRoutine(
                        GymRoutineEntity(
                            name = cleanName,
                            defaultDurationMinutes = defaultDurationMinutes,
                            notes = cleanNotes,
                            sortOrder = gymRoutineDao.nextSortOrder()
                        )
                    )
                }
            }

            val cleanExercises = exercises
                .filter { it.name.trim().isNotEmpty() }
                .mapIndexed { idx, ex ->
                    ex.copy(
                        id = 0L,
                        routineId = routineId,
                        name = ex.name.trim(),
                        sets = ex.sets.coerceIn(1, 50),
                        reps = ex.reps.coerceIn(1, 500),
                        sortOrder = idx
                    )
                }
            if (cleanExercises.isNotEmpty()) {
                gymRoutineDao.insertRoutineExercises(cleanExercises)
            }
        }
    }

    suspend fun deleteGymRoutine(routine: GymRoutineEntity) {
        gymRoutineDao.deleteRoutine(routine)
    }

    suspend fun saveMealLog(
        existingId: Long?,
        dateKey: String,
        slot: String,
        description: String,
        approxProteinG: Int?,
        calories: Int?,
        photoPath: String?,
        note: String
    ): Pair<Boolean, Boolean> { // (hitTargetToday, autoTickedQuest)
        val cleanSlot = slot.trim().ifEmpty { "Meal" }
        val cleanDesc = description.trim()
        val cleanNote = note.trim()
        var previousPhotoToDelete: String? = null
        var hitTarget = false
        var autoTickedQuest = false

        database.withTransaction {
            if (existingId == null || existingId == 0L) {
                mealDao.insert(
                    MealLogEntity(
                        dateKey = dateKey,
                        slot = cleanSlot,
                        description = cleanDesc,
                        approxProteinG = approxProteinG?.takeIf { it >= 0 },
                        calories = calories?.takeIf { it >= 0 },
                        photoPath = photoPath?.takeIf { it.isNotBlank() },
                        note = cleanNote,
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
            } else {
                val old = mealDao.getAllMeals().firstOrNull { it.id == existingId }
                if (old != null) {
                    if (old.photoPath != null && old.photoPath != photoPath) {
                        previousPhotoToDelete = old.photoPath
                    }
                    mealDao.update(
                        old.copy(
                            dateKey = dateKey,
                            slot = cleanSlot,
                            description = cleanDesc,
                            approxProteinG = approxProteinG?.takeIf { it >= 0 },
                            calories = calories?.takeIf { it >= 0 },
                            photoPath = photoPath?.takeIf { it.isNotBlank() },
                            note = cleanNote
                        )
                    )
                }
            }

            val target = getProteinTarget()
            val totalProtein = mealDao.getMealsForDate(dateKey).sumOf { it.approxProteinG ?: 0 }
            if (totalProtein >= target) {
                hitTarget = true
                autoTickedQuest = autoTickPhysiqueQuest(
                    dateKey = dateKey,
                    keywords = listOf("protein", "meal", "eat", "nutrition", "strength")
                )
            }
        }

        if (previousPhotoToDelete != null) {
            MealPhotoStorage.deleteIfOwned(context, previousPhotoToDelete)
        }
        syncWidgets()
        return hitTarget to autoTickedQuest
    }

    suspend fun deleteMealLog(meal: MealLogEntity) {
        mealDao.delete(meal)
        MealPhotoStorage.deleteIfOwned(context, meal.photoPath)
        syncWidgets()
    }

    suspend fun setProteinTarget(targetG: Int) {
        val clamped = targetG.coerceIn(20, 400)
        appMetaDao.setValue(AppMetaEntity(KEY_PROTEIN_TARGET_G, clamped.toString()))
        syncWidgets()
    }

    suspend fun getProteinTarget(): Int {
        return appMetaDao.getValue(KEY_PROTEIN_TARGET_G)
            ?.toIntOrNull()
            ?.coerceIn(20, 400)
            ?: ProgressionCalculator.DEFAULT_PROTEIN_TARGET_G
    }

    private suspend fun autoTickPhysiqueQuest(
        dateKey: String,
        keywords: List<String>
    ): Boolean {
        val activePhysiqueQuests = dailyQuestDao.getAllQuests()
            .filter { it.isActive && it.pillar == Pillar.PHYSIQUE }
        val targetQuest = activePhysiqueQuests.firstOrNull { q ->
            val lower = q.title.lowercase()
            keywords.any { kw -> lower.contains(kw) }
        } ?: activePhysiqueQuests.firstOrNull() ?: return false

        val existing = questLogDao.findLog(targetQuest.id, dateKey)
        if (existing != null) return false

        questLogDao.insert(
            QuestLogEntity(
                questId = targetQuest.id,
                dateKey = dateKey,
                pillar = targetQuest.pillar,
                xpEarned = targetQuest.xpReward,
                completedAtMillis = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun exportToJson(): String {
        ensureSeeded()
        val quests = dailyQuestDao.getAllQuests()
        val logs = questLogDao.getAllLogs()
        val checkpoints = checkpointDao.getAllCheckpoints()
        val sessions = gymDao.getAllSessions()
        val exercises = gymDao.getAllExercises()
        val routines = gymRoutineDao.getAllRoutines()
        val routineExercises = gymRoutineDao.getAllRoutineExercises()
        val meals = mealDao.getAllMeals()
        val proteinTarget = getProteinTarget()
        return JsonBackupManager.encode(
            dailyQuests = quests,
            questLogs = logs,
            checkpoints = checkpoints,
            gymSessions = sessions,
            gymExercises = exercises,
            gymRoutines = routines,
            gymRoutineExercises = routineExercises,
            mealLogs = meals,
            proteinTargetG = proteinTarget
        )
    }

    suspend fun importFromJson(rawJson: String): AriseBackupPayload {
        val payload = JsonBackupManager.decode(rawJson)
        database.withTransaction {
            questLogDao.clearAll()
            dailyQuestDao.clearAll()
            checkpointDao.clearAll()
            gymDao.clearAllExercises()
            gymDao.clearAllSessions()
            mealDao.clearAll()

            if (payload.dailyQuests.isNotEmpty()) dailyQuestDao.insertAll(payload.dailyQuests)
            if (payload.questLogs.isNotEmpty()) questLogDao.insertAll(payload.questLogs)
            if (payload.checkpoints.isNotEmpty()) checkpointDao.insertAll(payload.checkpoints)
            if (payload.gymSessions.isNotEmpty()) gymDao.insertSessions(payload.gymSessions)
            if (payload.gymExercises.isNotEmpty()) gymDao.insertExercises(payload.gymExercises)
            if (payload.gymRoutines.isNotEmpty() || payload.schemaVersion >= 3) {
                gymRoutineDao.clearAllExercises()
                gymRoutineDao.clearAllRoutines()
                if (payload.gymRoutines.isNotEmpty()) gymRoutineDao.insertRoutines(payload.gymRoutines)
                if (payload.gymRoutineExercises.isNotEmpty()) gymRoutineDao.insertRoutineExercises(payload.gymRoutineExercises)
                appMetaDao.setValue(AppMetaEntity(KEY_SEEDED_ROUTINES_V1, "true"))
            }
            if (payload.mealLogs.isNotEmpty()) mealDao.insertAll(payload.mealLogs)

            appMetaDao.setValue(AppMetaEntity(KEY_PROTEIN_TARGET_G, payload.proteinTargetG.toString()))
            appMetaDao.setValue(AppMetaEntity(KEY_SEEDED_V1, "true"))
        }
        syncWidgets()
        return payload
    }

    suspend fun readCurrentStatus(): OverallStatus {
        ensureSeeded()
        val quests = dailyQuestDao.getAllQuests().filter { it.isActive }
        val logs = questLogDao.getAllLogs()
        val checkpoints = checkpointDao.getAllCheckpoints()
        val sessions = gymDao.getAllSessions()
        val meals = mealDao.getAllMeals()
        val proteinTarget = getProteinTarget()
        return ProgressionCalculator.computeStatus(
            quests = quests,
            logs = logs,
            checkpoints = checkpoints,
            gymSessions = sessions,
            meals = meals,
            proteinTargetG = proteinTarget,
            today = LocalDate.now()
        )
    }

    suspend fun readChecklistSnapshot(todayKey: String = LocalDate.now().toString()): ChecklistWidgetSnapshot {
        ensureSeeded()
        val quests = dailyQuestDao.getAllQuests().filter { it.isActive }
        val completedIds = questLogDao.getAllLogs()
            .asSequence()
            .filter { it.dateKey == todayKey }
            .map { it.questId }
            .toSet()
        val items = quests.map { q ->
            ChecklistWidgetQuestItem(
                quest = q,
                isCompletedToday = q.id in completedIds
            )
        }
        return ChecklistWidgetSnapshot(
            items = items,
            completedCount = items.count { it.isCompletedToday },
            totalCount = items.size
        )
    }

    suspend fun syncWidgets() {
        val appContext = context.applicationContext
        val now = System.currentTimeMillis()
        runCatching {
            val manager = GlanceAppWidgetManager(appContext)
            manager.getGlanceIds(AriseGlanceWidget::class.java).forEach { id ->
                updateAppWidgetState(appContext, id) { prefs ->
                    prefs[AriseGlanceWidget.LastSyncKey] = now
                }
            }
            AriseGlanceWidget().updateAll(appContext)
        }
        runCatching {
            val manager = GlanceAppWidgetManager(appContext)
            manager.getGlanceIds(AriseChecklistWidget::class.java).forEach { id ->
                updateAppWidgetState(appContext, id) { prefs ->
                    prefs[AriseChecklistWidget.LastSyncKey] = now
                }
            }
            AriseChecklistWidget().updateAll(appContext)
        }
    }

    // Backwards-compatible alias
    suspend fun syncWidget() = syncWidgets()

    companion object {
        private const val KEY_SEEDED_V1 = "seeded_v1"
        private const val KEY_SEEDED_ROUTINES_V1 = "seeded_routines_v1"
        private const val KEY_PROTEIN_TARGET_G = "daily_protein_target_g"
    }
}
