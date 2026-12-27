package com.ariseos.app.ui.state

import com.ariseos.app.data.db.GymRoutineWithExercises
import com.ariseos.app.data.db.GymSessionWithExercises
import com.ariseos.app.data.model.CheckpointEntity
import com.ariseos.app.data.model.DailyQuestEntity
import com.ariseos.app.data.model.HeatmapDay
import com.ariseos.app.data.model.MealLogEntity
import com.ariseos.app.data.model.OverallStatus
import com.ariseos.app.data.model.Pillar
import com.ariseos.app.data.model.RankTier
import com.ariseos.app.data.model.WeeklyPillarXp
import com.ariseos.app.data.progression.ProgressionCalculator

data class DailyQuestItemUi(
    val entity: DailyQuestEntity,
    val isCompletedToday: Boolean,
    val countLast30Days: Int = 0,
    val countAllTime: Int = 0
)

enum class CheckpointStage {
    COMPLETED,
    ACTIVE,
    UPCOMING
}

data class CheckpointItemUi(
    val entity: CheckpointEntity,
    val stage: CheckpointStage
)

enum class EditorKind {
    DAILY_QUEST,
    CHECKPOINT
}

data class EditorDialogState(
    val kind: EditorKind,
    val existingId: Long? = null,
    val title: String = "",
    val pillar: Pillar = Pillar.PHYSIQUE,
    val xpReward: String = "25",
    val note: String = "",
    val canDelete: Boolean = false
)

enum class PhysiqueSection {
    GYM,
    MEALS
}

data class ExerciseDraft(
    val name: String = "",
    val sets: String = "3",
    val reps: String = "10",
    val weightKg: String = ""
)

data class GymEditorState(
    val existingId: Long? = null,
    val dateKey: String = "",
    val workoutType: String = "Push",
    val durationMinutes: String = "",
    val bodyWeightKg: String = "",
    val notes: String = "",
    val xpAwarded: String = ProgressionCalculator.DEFAULT_GYM_SESSION_XP.toString(),
    val exercises: List<ExerciseDraft> = listOf(ExerciseDraft()),
    val canDelete: Boolean = false
)

data class MealEditorState(
    val existingId: Long? = null,
    val dateKey: String = "",
    val slot: String = "Lunch",
    val description: String = "",
    val approxProteinG: String = "",
    val calories: String = "",
    val photoPath: String? = null,
    val note: String = "",
    val canDelete: Boolean = false
)

data class RoutineEditorState(
    val existingId: Long? = null,
    val name: String = "",
    val defaultDurationMinutes: String = "",
    val notes: String = "",
    val exercises: List<ExerciseDraft> = listOf(ExerciseDraft()),
    val canDelete: Boolean = false
)

data class PhysiqueUiState(
    val section: PhysiqueSection = PhysiqueSection.GYM,
    val gymSessions: List<GymSessionWithExercises> = emptyList(),
    val gymRoutines: List<GymRoutineWithExercises> = emptyList(),
    val gymCountLast30Days: Int = 0,
    val gymCountThisMonth: Int = 0,
    val gymCountAllTime: Int = 0,
    val latestBodyWeightKg: Float? = null,
    val selectedMealDateKey: String = "",
    val mealsForSelectedDate: List<MealLogEntity> = emptyList(),
    val proteinSelectedDateG: Int = 0,
    val caloriesSelectedDate: Int = 0,
    val proteinTodayG: Int = 0,
    val proteinTargetG: Int = ProgressionCalculator.DEFAULT_PROTEIN_TARGET_G,
    val proteinHitSelectedDate: Boolean = false,
    val proteinHitToday: Boolean = false
)

data class AriseUiState(
    val isLoaded: Boolean = false,
    val todayKey: String = "",
    val status: OverallStatus = OverallStatus(
        totalXp = 0,
        rank = RankTier.E_RANK,
        nextRank = RankTier.D_RANK,
        level = 1,
        rankProgress = 0f,
        overallPercent = 0,
        overallFraction = 0f,
        xpToNextRank = RankTier.D_RANK.minXp,
        currentStreak = 0,
        bestStreak = 0,
        completedToday = 0,
        totalQuestsToday = 0,
        pillarStats = emptyList()
    ),
    val dailyQuests: List<DailyQuestItemUi> = emptyList(),
    val checkpoints: List<CheckpointItemUi> = emptyList(),
    val selectedPillarFilter: Pillar? = null, // null == All
    val heatmap30Days: List<HeatmapDay> = emptyList(),
    val weeklyPillarXp: List<WeeklyPillarXp> = emptyList(),
    val totalActiveDays30: Int = 0,
    val totalCompletedEvents: Int = 0,
    val weeklyTotalXp: Int = 0,
    val physique: PhysiqueUiState = PhysiqueUiState(),
    val editorDialog: EditorDialogState? = null,
    val gymEditor: GymEditorState? = null,
    val mealEditor: MealEditorState? = null,
    val showRoutineManager: Boolean = false,
    val routineEditor: RoutineEditorState? = null,
    val showProteinTargetDialog: Boolean = false
)
