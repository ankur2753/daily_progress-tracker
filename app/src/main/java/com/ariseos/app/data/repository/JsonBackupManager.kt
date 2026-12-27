package com.ariseos.app.data.repository

import com.ariseos.app.data.model.CheckpointEntity
import com.ariseos.app.data.model.DailyQuestEntity
import com.ariseos.app.data.model.GymExerciseEntity
import com.ariseos.app.data.model.GymRoutineEntity
import com.ariseos.app.data.model.GymRoutineExerciseEntity
import com.ariseos.app.data.model.GymSessionEntity
import com.ariseos.app.data.model.MealLogEntity
import com.ariseos.app.data.model.Pillar
import com.ariseos.app.data.model.QuestLogEntity
import com.ariseos.app.data.progression.ProgressionCalculator
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate

data class AriseBackupPayload(
    val schemaVersion: Int,
    val exportedAt: String,
    val dailyQuests: List<DailyQuestEntity>,
    val questLogs: List<QuestLogEntity>,
    val checkpoints: List<CheckpointEntity>,
    val gymSessions: List<GymSessionEntity>,
    val gymExercises: List<GymExerciseEntity>,
    val gymRoutines: List<GymRoutineEntity>,
    val gymRoutineExercises: List<GymRoutineExerciseEntity>,
    val mealLogs: List<MealLogEntity>,
    val proteinTargetG: Int
)

object JsonBackupManager {
    private const val SCHEMA_VERSION = 3

    fun encode(
        dailyQuests: List<DailyQuestEntity>,
        questLogs: List<QuestLogEntity>,
        checkpoints: List<CheckpointEntity>,
        gymSessions: List<GymSessionEntity>,
        gymExercises: List<GymExerciseEntity>,
        gymRoutines: List<GymRoutineEntity>,
        gymRoutineExercises: List<GymRoutineExerciseEntity>,
        mealLogs: List<MealLogEntity>,
        proteinTargetG: Int
    ): String {
        val root = JSONObject().apply {
            put("app", "AriseOS")
            put("schemaVersion", SCHEMA_VERSION)
            put("exportedAt", Instant.now().toString())
            put("proteinTargetG", proteinTargetG)

            put("dailyQuests", JSONArray().apply {
                dailyQuests.forEach { q ->
                    put(JSONObject().apply {
                        put("id", q.id)
                        put("title", q.title)
                        put("pillar", q.pillar.name)
                        put("xpReward", q.xpReward)
                        put("note", q.note)
                        put("createdDate", q.createdDate)
                        put("isActive", q.isActive)
                    })
                }
            })

            put("questLogs", JSONArray().apply {
                questLogs.forEach { l ->
                    put(JSONObject().apply {
                        put("id", l.id)
                        put("questId", l.questId)
                        put("dateKey", l.dateKey)
                        put("pillar", l.pillar.name)
                        put("xpEarned", l.xpEarned)
                        put("completedAtMillis", l.completedAtMillis)
                    })
                }
            })

            put("checkpoints", JSONArray().apply {
                checkpoints.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("title", c.title)
                        put("pillar", c.pillar.name)
                        put("xpReward", c.xpReward)
                        put("sortOrder", c.sortOrder)
                        put("note", c.note)
                        put("isCompleted", c.isCompleted)
                        put("completedDate", c.completedDate ?: JSONObject.NULL)
                        put("completedAtMillis", c.completedAtMillis ?: JSONObject.NULL)
                    })
                }
            })

            put("gymSessions", JSONArray().apply {
                gymSessions.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("dateKey", s.dateKey)
                        put("workoutType", s.workoutType)
                        put("durationMinutes", s.durationMinutes ?: JSONObject.NULL)
                        put("bodyWeightKg", s.bodyWeightKg?.toDouble() ?: JSONObject.NULL)
                        put("notes", s.notes)
                        put("xpAwarded", s.xpAwarded)
                        put("createdAtMillis", s.createdAtMillis)
                    })
                }
            })

            put("gymExercises", JSONArray().apply {
                gymExercises.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        put("sessionId", e.sessionId)
                        put("name", e.name)
                        put("sets", e.sets)
                        put("reps", e.reps)
                        put("weightKg", e.weightKg?.toDouble() ?: JSONObject.NULL)
                        put("sortOrder", e.sortOrder)
                    })
                }
            })

            put("gymRoutines", JSONArray().apply {
                gymRoutines.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("name", r.name)
                        put("defaultDurationMinutes", r.defaultDurationMinutes ?: JSONObject.NULL)
                        put("notes", r.notes)
                        put("sortOrder", r.sortOrder)
                    })
                }
            })

            put("gymRoutineExercises", JSONArray().apply {
                gymRoutineExercises.forEach { re ->
                    put(JSONObject().apply {
                        put("id", re.id)
                        put("routineId", re.routineId)
                        put("name", re.name)
                        put("sets", re.sets)
                        put("reps", re.reps)
                        put("defaultWeightKg", re.defaultWeightKg?.toDouble() ?: JSONObject.NULL)
                        put("sortOrder", re.sortOrder)
                    })
                }
            })

            put("mealLogs", JSONArray().apply {
                mealLogs.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id)
                        put("dateKey", m.dateKey)
                        put("slot", m.slot)
                        put("description", m.description)
                        put("approxProteinG", m.approxProteinG ?: JSONObject.NULL)
                        put("calories", m.calories ?: JSONObject.NULL)
                        put("photoPath", m.photoPath ?: JSONObject.NULL)
                        put("note", m.note)
                        put("createdAtMillis", m.createdAtMillis)
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun decode(jsonString: String): AriseBackupPayload {
        val root = JSONObject(jsonString)
        val version = root.optInt("schemaVersion", 1)
        val exportedAt = root.optString("exportedAt", "")
        val proteinTarget = root.optInt("proteinTargetG", ProgressionCalculator.DEFAULT_PROTEIN_TARGET_G)
            .coerceIn(20, 400)

        val questsJson = root.getJSONArray("dailyQuests")
        val quests = buildList {
            for (i in 0 until questsJson.length()) {
                val obj = questsJson.getJSONObject(i)
                val title = obj.getString("title").trim()
                if (title.isEmpty()) continue
                add(
                    DailyQuestEntity(
                        id = obj.optLong("id", 0L),
                        title = title,
                        pillar = Pillar.fromName(obj.optString("pillar", Pillar.FOUNDATION.name)),
                        xpReward = obj.optInt("xpReward", 20).coerceIn(1, 500),
                        note = obj.optString("note", ""),
                        createdDate = obj.optString("createdDate", LocalDate.now().toString()),
                        isActive = obj.optBoolean("isActive", true)
                    )
                )
            }
        }

        val logsJson = root.optJSONArray("questLogs") ?: JSONArray()
        val logs = buildList {
            for (i in 0 until logsJson.length()) {
                val obj = logsJson.getJSONObject(i)
                val dateKey = obj.optString("dateKey", "")
                if (dateKey.isBlank()) continue
                add(
                    QuestLogEntity(
                        id = obj.optLong("id", 0L),
                        questId = obj.getLong("questId"),
                        dateKey = dateKey,
                        pillar = Pillar.fromName(obj.optString("pillar", Pillar.FOUNDATION.name)),
                        xpEarned = obj.optInt("xpEarned", 20).coerceIn(0, 1000),
                        completedAtMillis = obj.optLong("completedAtMillis", System.currentTimeMillis())
                    )
                )
            }
        }

        val checkpointsJson = root.getJSONArray("checkpoints")
        val checkpoints = buildList {
            for (i in 0 until checkpointsJson.length()) {
                val obj = checkpointsJson.getJSONObject(i)
                val title = obj.getString("title").trim()
                if (title.isEmpty()) continue
                val completedDateRaw = if (obj.isNull("completedDate")) null else obj.optString("completedDate")
                val completedMillisRaw = if (obj.isNull("completedAtMillis")) null else obj.optLong("completedAtMillis")
                add(
                    CheckpointEntity(
                        id = obj.optLong("id", 0L),
                        title = title,
                        pillar = Pillar.fromName(obj.optString("pillar", Pillar.FOUNDATION.name)),
                        xpReward = obj.optInt("xpReward", 100).coerceIn(1, 2000),
                        sortOrder = obj.optInt("sortOrder", i),
                        note = obj.optString("note", ""),
                        isCompleted = obj.optBoolean("isCompleted", false),
                        completedDate = completedDateRaw,
                        completedAtMillis = completedMillisRaw
                    )
                )
            }
        }

        val gymSessionsJson = root.optJSONArray("gymSessions") ?: JSONArray()
        val gymSessions = buildList {
            for (i in 0 until gymSessionsJson.length()) {
                val obj = gymSessionsJson.getJSONObject(i)
                add(
                    GymSessionEntity(
                        id = obj.optLong("id", 0L),
                        dateKey = obj.optString("dateKey", LocalDate.now().toString()),
                        workoutType = obj.optString("workoutType", "Workout"),
                        durationMinutes = if (obj.isNull("durationMinutes")) null else obj.optInt("durationMinutes"),
                        bodyWeightKg = if (obj.isNull("bodyWeightKg")) null else obj.optDouble("bodyWeightKg").toFloat(),
                        notes = obj.optString("notes", ""),
                        xpAwarded = obj.optInt("xpAwarded", ProgressionCalculator.DEFAULT_GYM_SESSION_XP),
                        createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }
        }

        val gymExercisesJson = root.optJSONArray("gymExercises") ?: JSONArray()
        val gymExercises = buildList {
            for (i in 0 until gymExercisesJson.length()) {
                val obj = gymExercisesJson.getJSONObject(i)
                val name = obj.optString("name", "").trim()
                if (name.isEmpty()) continue
                add(
                    GymExerciseEntity(
                        id = obj.optLong("id", 0L),
                        sessionId = obj.getLong("sessionId"),
                        name = name,
                        sets = obj.optInt("sets", 3).coerceIn(1, 50),
                        reps = obj.optInt("reps", 10).coerceIn(1, 500),
                        weightKg = if (obj.isNull("weightKg")) null else obj.optDouble("weightKg").toFloat(),
                        sortOrder = obj.optInt("sortOrder", i)
                    )
                )
            }
        }

        val mealLogsJson = root.optJSONArray("mealLogs") ?: JSONArray()
        val mealLogs = buildList {
            for (i in 0 until mealLogsJson.length()) {
                val obj = mealLogsJson.getJSONObject(i)
                add(
                    MealLogEntity(
                        id = obj.optLong("id", 0L),
                        dateKey = obj.optString("dateKey", LocalDate.now().toString()),
                        slot = obj.optString("slot", "Meal"),
                        description = obj.optString("description", ""),
                        approxProteinG = if (obj.isNull("approxProteinG")) null else obj.optInt("approxProteinG"),
                        calories = if (obj.isNull("calories")) null else obj.optInt("calories"),
                        photoPath = if (obj.isNull("photoPath")) null else obj.optString("photoPath"),
                        note = obj.optString("note", ""),
                        createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }
        }

        val routinesJson = root.optJSONArray("gymRoutines") ?: JSONArray()
        val gymRoutines = buildList {
            for (i in 0 until routinesJson.length()) {
                val obj = routinesJson.getJSONObject(i)
                val name = obj.optString("name", "").trim()
                if (name.isEmpty()) continue
                add(
                    GymRoutineEntity(
                        id = obj.optLong("id", 0L),
                        name = name,
                        defaultDurationMinutes = if (obj.isNull("defaultDurationMinutes")) null else obj.optInt("defaultDurationMinutes"),
                        notes = obj.optString("notes", ""),
                        sortOrder = obj.optInt("sortOrder", i)
                    )
                )
            }
        }

        val routineExJson = root.optJSONArray("gymRoutineExercises") ?: JSONArray()
        val gymRoutineExercises = buildList {
            for (i in 0 until routineExJson.length()) {
                val obj = routineExJson.getJSONObject(i)
                val name = obj.optString("name", "").trim()
                if (name.isEmpty()) continue
                add(
                    GymRoutineExerciseEntity(
                        id = obj.optLong("id", 0L),
                        routineId = obj.getLong("routineId"),
                        name = name,
                        sets = obj.optInt("sets", 3).coerceIn(1, 50),
                        reps = obj.optInt("reps", 10).coerceIn(1, 500),
                        defaultWeightKg = if (obj.isNull("defaultWeightKg")) null else obj.optDouble("defaultWeightKg").toFloat(),
                        sortOrder = obj.optInt("sortOrder", i)
                    )
                )
            }
        }

        return AriseBackupPayload(
            schemaVersion = version,
            exportedAt = exportedAt,
            dailyQuests = quests,
            questLogs = logs,
            checkpoints = checkpoints,
            gymSessions = gymSessions,
            gymExercises = gymExercises,
            gymRoutines = gymRoutines,
            gymRoutineExercises = gymRoutineExercises,
            mealLogs = mealLogs,
            proteinTargetG = proteinTarget
        )
    }
}
