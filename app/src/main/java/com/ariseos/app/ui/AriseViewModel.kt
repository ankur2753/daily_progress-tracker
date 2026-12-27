package com.ariseos.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ariseos.app.data.db.GymRoutineWithExercises
import com.ariseos.app.data.db.GymSessionWithExercises
import com.ariseos.app.data.model.CheckpointEntity
import com.ariseos.app.data.model.DailyQuestEntity
import com.ariseos.app.data.model.GymExerciseEntity
import com.ariseos.app.data.model.GymRoutineExerciseEntity
import com.ariseos.app.data.model.MealLogEntity
import com.ariseos.app.data.model.Pillar
import com.ariseos.app.data.model.QuestLogEntity
import com.ariseos.app.data.progression.ProgressionCalculator
import com.ariseos.app.data.repository.AriseRepository
import com.ariseos.app.ui.state.AriseUiState
import com.ariseos.app.ui.state.CheckpointItemUi
import com.ariseos.app.ui.state.CheckpointStage
import com.ariseos.app.ui.state.DailyQuestItemUi
import com.ariseos.app.ui.state.EditorDialogState
import com.ariseos.app.ui.state.EditorKind
import com.ariseos.app.ui.state.ExerciseDraft
import com.ariseos.app.ui.state.GymEditorState
import com.ariseos.app.ui.state.MealEditorState
import com.ariseos.app.ui.state.PhysiqueSection
import com.ariseos.app.ui.state.PhysiqueUiState
import com.ariseos.app.ui.state.RoutineEditorState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.YearMonth

private data class CoreDbSnapshot(
    val quests: List<DailyQuestEntity>,
    val logs: List<QuestLogEntity>,
    val checkpoints: List<CheckpointEntity>,
    val gymSessions: List<GymSessionWithExercises>,
    val meals: List<MealLogEntity>,
    val gymRoutines: List<GymRoutineWithExercises>
)

private data class UiControlSnapshot(
    val filter: Pillar?,
    val today: LocalDate,
    val physiqueSection: PhysiqueSection,
    val selectedMealDate: LocalDate,
    val proteinTargetG: Int
)

private data class DialogControlSnapshot(
    val editor: EditorDialogState?,
    val gymEditor: GymEditorState?,
    val mealEditor: MealEditorState?,
    val showRoutineManager: Boolean,
    val routineEditor: RoutineEditorState?,
    val showProteinTarget: Boolean
)

class AriseViewModel(
    private val repository: AriseRepository
) : ViewModel() {

    private val selectedPillarFilter = MutableStateFlow<Pillar?>(null)
    private val todayFlow = MutableStateFlow(LocalDate.now())
    private val physiqueSectionFlow = MutableStateFlow(PhysiqueSection.GYM)
    private val selectedMealDateFlow = MutableStateFlow(LocalDate.now())

    private val editorDialog = MutableStateFlow<EditorDialogState?>(null)
    private val gymEditor = MutableStateFlow<GymEditorState?>(null)
    private val mealEditor = MutableStateFlow<MealEditorState?>(null)
    private val showRoutineManager = MutableStateFlow(false)
    private val routineEditor = MutableStateFlow<RoutineEditorState?>(null)
    private val showProteinTargetDialog = MutableStateFlow(false)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val dbSnapshotFlow = combine(
        repository.dailyQuestsFlow,
        repository.questLogsFlow,
        repository.checkpointsFlow,
        repository.gymSessionsFlow,
        repository.mealsFlow,
        repository.gymRoutinesFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        CoreDbSnapshot(
            quests = values[0] as List<DailyQuestEntity>,
            logs = values[1] as List<QuestLogEntity>,
            checkpoints = values[2] as List<CheckpointEntity>,
            gymSessions = values[3] as List<GymSessionWithExercises>,
            meals = values[4] as List<MealLogEntity>,
            gymRoutines = values[5] as List<GymRoutineWithExercises>
        )
    }

    private val uiControlsFlow = combine(
        selectedPillarFilter,
        todayFlow,
        physiqueSectionFlow,
        selectedMealDateFlow,
        repository.proteinTargetFlow
    ) { filter, today, section, mealDate, target ->
        UiControlSnapshot(filter, today, section, mealDate, target)
    }

    private val dialogsFlow = combine(
        editorDialog,
        gymEditor,
        mealEditor,
        showRoutineManager,
        routineEditor,
        showProteinTargetDialog
    ) { values ->
        DialogControlSnapshot(
            editor = values[0] as EditorDialogState?,
            gymEditor = values[1] as GymEditorState?,
            mealEditor = values[2] as MealEditorState?,
            showRoutineManager = values[3] as Boolean,
            routineEditor = values[4] as RoutineEditorState?,
            showProteinTarget = values[5] as Boolean
        )
    }

    val uiState: StateFlow<AriseUiState> = combine(
        dbSnapshotFlow,
        uiControlsFlow,
        dialogsFlow
    ) { db, ctrl, dialogs ->
        val today = ctrl.today
        val todayKey = today.toString()
        val thirtyDaysAgo = today.minusDays(29)
        val currentMonth = YearMonth.from(today)

        val sessionEntities = db.gymSessions.map { it.session }

        val completedTodayIds = db.logs.asSequence()
            .filter { it.dateKey == todayKey }
            .map { it.questId }
            .toSet()

        val logsByQuestId = db.logs.groupBy { it.questId }

        val status = ProgressionCalculator.computeStatus(
            quests = db.quests,
            logs = db.logs,
            checkpoints = db.checkpoints,
            gymSessions = sessionEntities,
            meals = db.meals,
            proteinTargetG = ctrl.proteinTargetG,
            today = today
        )

        val questItems = db.quests.map { q ->
            val qLogs = logsByQuestId[q.id].orEmpty()
            val count30 = qLogs.count { log ->
                val d = runCatching { LocalDate.parse(log.dateKey) }.getOrNull()
                d != null && !d.isBefore(thirtyDaysAgo) && !d.isAfter(today)
            }
            DailyQuestItemUi(
                entity = q,
                isCompletedToday = q.id in completedTodayIds,
                countLast30Days = count30,
                countAllTime = qLogs.size
            )
        }

        val firstIncompleteByPillar = mutableMapOf<Pillar, Long>()
        db.checkpoints
            .sortedWith(compareBy({ it.pillar.sortIndex }, { it.sortOrder }, { it.id }))
            .forEach { cp ->
                if (!cp.isCompleted && cp.pillar !in firstIncompleteByPillar) {
                    firstIncompleteByPillar[cp.pillar] = cp.id
                }
            }

        val checkpointItems = db.checkpoints
            .sortedWith(compareBy({ it.pillar.sortIndex }, { it.sortOrder }, { it.id }))
            .map { cp ->
                val stage = when {
                    cp.isCompleted -> CheckpointStage.COMPLETED
                    firstIncompleteByPillar[cp.pillar] == cp.id -> CheckpointStage.ACTIVE
                    else -> CheckpointStage.UPCOMING
                }
                CheckpointItemUi(entity = cp, stage = stage)
            }

        val heatmap = ProgressionCalculator.computeHeatmap30Days(
            logs = db.logs,
            checkpoints = db.checkpoints,
            gymSessions = sessionEntities,
            meals = db.meals,
            proteinTargetG = ctrl.proteinTargetG,
            totalActiveDailies = db.quests.size,
            today = today
        )
        val weekly = ProgressionCalculator.computeWeeklyPillarXp(
            logs = db.logs,
            checkpoints = db.checkpoints,
            gymSessions = sessionEntities,
            meals = db.meals,
            proteinTargetG = ctrl.proteinTargetG,
            today = today
        )

        // Physique summary calculations
        val gym30 = sessionEntities.count { s ->
            val d = runCatching { LocalDate.parse(s.dateKey) }.getOrNull()
            d != null && !d.isBefore(thirtyDaysAgo) && !d.isAfter(today)
        }
        val gymThisMonth = sessionEntities.count { s ->
            val d = runCatching { LocalDate.parse(s.dateKey) }.getOrNull()
            d != null && YearMonth.from(d) == currentMonth
        }
        val latestWeight = sessionEntities.firstOrNull { it.bodyWeightKg != null }?.bodyWeightKg

        val selectedMealDateKey = ctrl.selectedMealDate.toString()
        val mealsSelected = db.meals.filter { it.dateKey == selectedMealDateKey }
        val proteinSelected = mealsSelected.sumOf { it.approxProteinG ?: 0 }
        val caloriesSelected = mealsSelected.sumOf { it.calories ?: 0 }
        val proteinToday = db.meals.filter { it.dateKey == todayKey }.sumOf { it.approxProteinG ?: 0 }

        val physiqueUi = PhysiqueUiState(
            section = ctrl.physiqueSection,
            gymSessions = db.gymSessions,
            gymRoutines = db.gymRoutines,
            gymCountLast30Days = gym30,
            gymCountThisMonth = gymThisMonth,
            gymCountAllTime = sessionEntities.size,
            latestBodyWeightKg = latestWeight,
            selectedMealDateKey = selectedMealDateKey,
            mealsForSelectedDate = mealsSelected,
            proteinSelectedDateG = proteinSelected,
            caloriesSelectedDate = caloriesSelected,
            proteinTodayG = proteinToday,
            proteinTargetG = ctrl.proteinTargetG,
            proteinHitSelectedDate = proteinSelected >= ctrl.proteinTargetG && ctrl.proteinTargetG > 0,
            proteinHitToday = proteinToday >= ctrl.proteinTargetG && ctrl.proteinTargetG > 0
        )

        AriseUiState(
            isLoaded = true,
            todayKey = todayKey,
            status = status,
            dailyQuests = questItems,
            checkpoints = checkpointItems,
            selectedPillarFilter = ctrl.filter,
            heatmap30Days = heatmap,
            weeklyPillarXp = weekly,
            totalActiveDays30 = heatmap.count { it.xpEarned > 0 || it.completedCount > 0 },
            totalCompletedEvents = db.logs.size + db.checkpoints.count { it.isCompleted } + sessionEntities.size,
            weeklyTotalXp = weekly.sumOf { it.xp },
            physique = physiqueUi,
            editorDialog = dialogs.editor,
            gymEditor = dialogs.gymEditor,
            mealEditor = dialogs.mealEditor,
            showRoutineManager = dialogs.showRoutineManager,
            routineEditor = dialogs.routineEditor,
            showProteinTargetDialog = dialogs.showProteinTarget
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AriseUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun refreshToday() {
        val now = LocalDate.now()
        if (todayFlow.value != now) {
            todayFlow.value = now
            if (selectedMealDateFlow.value.isAfter(now)) {
                selectedMealDateFlow.value = now
            }
        }
        viewModelScope.launch {
            repository.syncWidgets()
        }
    }

    fun setPillarFilter(pillar: Pillar?) {
        selectedPillarFilter.value = pillar
    }

    fun setPhysiqueSection(section: PhysiqueSection) {
        physiqueSectionFlow.value = section
    }

    fun shiftMealDate(deltaDays: Int) {
        val candidate = selectedMealDateFlow.value.plusDays(deltaDays.toLong())
        if (!candidate.isAfter(todayFlow.value)) {
            selectedMealDateFlow.value = candidate
        }
    }

    fun toggleDailyQuest(quest: DailyQuestEntity) {
        viewModelScope.launch {
            repository.toggleDailyQuest(quest, todayFlow.value.toString())
        }
    }

    fun toggleCheckpoint(checkpoint: CheckpointEntity) {
        viewModelScope.launch {
            repository.toggleCheckpoint(checkpoint, todayFlow.value.toString())
        }
    }

    // Quest / Checkpoint editor
    fun openAddDialog(defaultKind: EditorKind, defaultPillar: Pillar = selectedPillarFilter.value ?: Pillar.PHYSIQUE) {
        editorDialog.value = EditorDialogState(
            kind = defaultKind,
            existingId = null,
            title = "",
            pillar = defaultPillar,
            xpReward = if (defaultKind == EditorKind.DAILY_QUEST) "25" else "125",
            note = "",
            canDelete = false
        )
    }

    fun openEditQuestDialog(quest: DailyQuestEntity) {
        editorDialog.value = EditorDialogState(
            kind = EditorKind.DAILY_QUEST,
            existingId = quest.id,
            title = quest.title,
            pillar = quest.pillar,
            xpReward = quest.xpReward.toString(),
            note = quest.note,
            canDelete = true
        )
    }

    fun openEditCheckpointDialog(checkpoint: CheckpointEntity) {
        editorDialog.value = EditorDialogState(
            kind = EditorKind.CHECKPOINT,
            existingId = checkpoint.id,
            title = checkpoint.title,
            pillar = checkpoint.pillar,
            xpReward = checkpoint.xpReward.toString(),
            note = checkpoint.note,
            canDelete = true
        )
    }

    fun updateEditorState(transform: (EditorDialogState) -> EditorDialogState) {
        editorDialog.value = editorDialog.value?.let(transform)
    }

    fun dismissEditor() {
        editorDialog.value = null
    }

    fun saveEditor() {
        val state = editorDialog.value ?: return
        val title = state.title.trim()
        if (title.isEmpty()) {
            _messages.tryEmit("Enter a title before saving.")
            return
        }
        val xp = state.xpReward.toIntOrNull() ?: if (state.kind == EditorKind.DAILY_QUEST) 25 else 100
        viewModelScope.launch {
            when (state.kind) {
                EditorKind.DAILY_QUEST -> {
                    repository.saveDailyQuest(state.existingId, title, state.pillar, xp, state.note)
                    _messages.tryEmit(if (state.existingId == null) "Daily quest added." else "Daily quest updated.")
                }

                EditorKind.CHECKPOINT -> {
                    repository.saveCheckpoint(state.existingId, title, state.pillar, xp, state.note)
                    _messages.tryEmit(if (state.existingId == null) "Checkpoint added." else "Checkpoint updated.")
                }
            }
            editorDialog.value = null
        }
    }

    fun deleteFromEditor() {
        val state = editorDialog.value ?: return
        val targetId = state.existingId ?: return
        viewModelScope.launch {
            when (state.kind) {
                EditorKind.DAILY_QUEST -> {
                    uiState.value.dailyQuests.firstOrNull { it.entity.id == targetId }?.entity?.let {
                        repository.deleteDailyQuest(it)
                        _messages.tryEmit("Daily quest deleted.")
                    }
                }

                EditorKind.CHECKPOINT -> {
                    uiState.value.checkpoints.firstOrNull { it.entity.id == targetId }?.entity?.let {
                        repository.deleteCheckpoint(it)
                        _messages.tryEmit("Checkpoint deleted.")
                    }
                }
            }
            editorDialog.value = null
        }
    }

    // Gym session editor
    fun openNewGymSessionDialog() {
        val lastWeight = uiState.value.physique.latestBodyWeightKg?.let { DecimalFormat("0.#").format(it) }.orEmpty()
        gymEditor.value = GymEditorState(
            existingId = null,
            dateKey = todayFlow.value.toString(),
            workoutType = "Push",
            bodyWeightKg = lastWeight,
            exercises = listOf(ExerciseDraft()),
            canDelete = false
        )
    }

    fun openEditGymSessionDialog(entry: GymSessionWithExercises) {
        val s = entry.session
        val fmt = DecimalFormat("0.#")
        val drafts = entry.exercises
            .sortedBy { it.sortOrder }
            .map { ex ->
                ExerciseDraft(
                    name = ex.name,
                    sets = ex.sets.toString(),
                    reps = ex.reps.toString(),
                    weightKg = ex.weightKg?.let { fmt.format(it) }.orEmpty()
                )
            }
            .ifEmpty { listOf(ExerciseDraft()) }
        gymEditor.value = GymEditorState(
            existingId = s.id,
            dateKey = s.dateKey,
            workoutType = s.workoutType,
            durationMinutes = s.durationMinutes?.toString().orEmpty(),
            bodyWeightKg = s.bodyWeightKg?.let { fmt.format(it) }.orEmpty(),
            notes = s.notes,
            xpAwarded = s.xpAwarded.toString(),
            exercises = drafts,
            canDelete = true
        )
    }

    fun updateGymEditor(transform: (GymEditorState) -> GymEditorState) {
        gymEditor.value = gymEditor.value?.let(transform)
    }

    fun dismissGymEditor() {
        gymEditor.value = null
    }

    fun loadLastExercisesForWorkoutType(workoutType: String) {
        viewModelScope.launch {
            val fmt = DecimalFormat("0.#")
            val last = repository.getLatestExercisesForType(workoutType)
            if (last.isEmpty()) {
                _messages.tryEmit("No previous $workoutType session found.")
                return@launch
            }
            gymEditor.value = gymEditor.value?.copy(
                exercises = last.sortedBy { it.sortOrder }.map { ex ->
                    ExerciseDraft(
                        name = ex.name,
                        sets = ex.sets.toString(),
                        reps = ex.reps.toString(),
                        weightKg = ex.weightKg?.let { fmt.format(it) }.orEmpty()
                    )
                }
            )
            _messages.tryEmit("Loaded ${last.size} exercises from last $workoutType session.")
        }
    }

    fun saveGymSession() {
        val state = gymEditor.value ?: return
        val entities = state.exercises
            .filter { it.name.trim().isNotEmpty() }
            .mapIndexed { idx, d ->
                GymExerciseEntity(
                    sessionId = 0L,
                    name = d.name.trim(),
                    sets = d.sets.toIntOrNull()?.coerceIn(1, 50) ?: 3,
                    reps = d.reps.toIntOrNull()?.coerceIn(1, 500) ?: 10,
                    weightKg = d.weightKg.toFloatOrNull(),
                    sortOrder = idx
                )
            }
        viewModelScope.launch {
            val autoTicked = repository.saveGymSession(
                existingId = state.existingId,
                dateKey = state.dateKey.ifBlank { todayFlow.value.toString() },
                workoutType = state.workoutType,
                durationMinutes = state.durationMinutes.toIntOrNull(),
                bodyWeightKg = state.bodyWeightKg.toFloatOrNull(),
                notes = state.notes,
                exercises = entities,
                xpAwarded = state.xpAwarded.toIntOrNull() ?: ProgressionCalculator.DEFAULT_GYM_SESSION_XP
            )
            gymEditor.value = null
            _messages.tryEmit(
                if (autoTicked) "Gym session logged and Physique daily quest checked."
                else "Gym session saved."
            )
        }
    }

    fun deleteGymSessionFromEditor() {
        val state = gymEditor.value ?: return
        val id = state.existingId ?: return
        viewModelScope.launch {
            uiState.value.physique.gymSessions.firstOrNull { it.session.id == id }?.session?.let {
                repository.deleteGymSession(it)
                _messages.tryEmit("Gym session deleted.")
            }
            gymEditor.value = null
        }
    }

    // Meal editor
    fun openNewMealDialog() {
        mealEditor.value = MealEditorState(
            existingId = null,
            dateKey = selectedMealDateFlow.value.toString(),
            slot = "Lunch",
            canDelete = false
        )
    }

    fun openEditMealDialog(meal: MealLogEntity) {
        mealEditor.value = MealEditorState(
            existingId = meal.id,
            dateKey = meal.dateKey,
            slot = meal.slot,
            description = meal.description,
            approxProteinG = meal.approxProteinG?.toString().orEmpty(),
            calories = meal.calories?.toString().orEmpty(),
            photoPath = meal.photoPath,
            note = meal.note,
            canDelete = true
        )
    }

    fun updateMealEditor(transform: (MealEditorState) -> MealEditorState) {
        mealEditor.value = mealEditor.value?.let(transform)
    }

    fun setMealEditorPhotoPath(path: String) {
        mealEditor.value = mealEditor.value?.copy(photoPath = path)
    }

    fun dismissMealEditor() {
        mealEditor.value = null
    }

    fun saveMeal() {
        val state = mealEditor.value ?: return
        if (state.description.isBlank() && state.photoPath.isNullOrBlank() && state.approxProteinG.isBlank()) {
            _messages.tryEmit("Add a photo, meal description, or approx protein.")
            return
        }
        viewModelScope.launch {
            val (hitTarget, autoTicked) = repository.saveMealLog(
                existingId = state.existingId,
                dateKey = state.dateKey.ifBlank { selectedMealDateFlow.value.toString() },
                slot = state.slot,
                description = state.description,
                approxProteinG = state.approxProteinG.toIntOrNull(),
                calories = state.calories.toIntOrNull(),
                photoPath = state.photoPath,
                note = state.note
            )
            mealEditor.value = null
            _messages.tryEmit(
                when {
                    autoTicked -> "Meal saved. Protein target hit and daily quest checked."
                    hitTarget -> "Meal saved. Daily protein target hit (+${ProgressionCalculator.PROTEIN_TARGET_BONUS_XP} XP)."
                    else -> "Meal saved."
                }
            )
        }
    }

    fun deleteMealFromEditor() {
        val state = mealEditor.value ?: return
        val id = state.existingId ?: return
        viewModelScope.launch {
            uiState.value.physique.mealsForSelectedDate.firstOrNull { it.id == id }?.let {
                repository.deleteMealLog(it)
                _messages.tryEmit("Meal deleted.")
            }
            mealEditor.value = null
        }
    }

    // Protein target dialog
    fun openProteinTargetDialog() {
        showProteinTargetDialog.value = true
    }

    fun dismissProteinTargetDialog() {
        showProteinTargetDialog.value = false
    }

    // Workout Routine manager & preset helpers
    fun openRoutineManager() {
        showRoutineManager.value = true
    }

    fun dismissRoutineManager() {
        showRoutineManager.value = false
    }

    fun openNewRoutineEditor() {
        routineEditor.value = RoutineEditorState(
            existingId = null,
            name = "",
            defaultDurationMinutes = "55",
            notes = "",
            exercises = listOf(ExerciseDraft()),
            canDelete = false
        )
    }

    fun openEditRoutineEditor(entry: GymRoutineWithExercises) {
        val fmt = DecimalFormat("0.#")
        val drafts = entry.exercises
            .sortedBy { it.sortOrder }
            .map { ex ->
                ExerciseDraft(
                    name = ex.name,
                    sets = ex.sets.toString(),
                    reps = ex.reps.toString(),
                    weightKg = ex.defaultWeightKg?.let { fmt.format(it) }.orEmpty()
                )
            }
            .ifEmpty { listOf(ExerciseDraft()) }
        routineEditor.value = RoutineEditorState(
            existingId = entry.routine.id,
            name = entry.routine.name,
            defaultDurationMinutes = entry.routine.defaultDurationMinutes?.toString().orEmpty(),
            notes = entry.routine.notes,
            exercises = drafts,
            canDelete = true
        )
    }

    fun updateRoutineEditor(transform: (RoutineEditorState) -> RoutineEditorState) {
        routineEditor.value = routineEditor.value?.let(transform)
    }

    fun dismissRoutineEditor() {
        routineEditor.value = null
    }

    fun saveRoutine() {
        val state = routineEditor.value ?: return
        val name = state.name.trim()
        if (name.isEmpty()) {
            _messages.tryEmit("Enter a routine name.")
            return
        }
        val entities = state.exercises
            .filter { it.name.trim().isNotEmpty() }
            .mapIndexed { idx, d ->
                GymRoutineExerciseEntity(
                    routineId = 0L,
                    name = d.name.trim(),
                    sets = d.sets.toIntOrNull()?.coerceIn(1, 50) ?: 3,
                    reps = d.reps.toIntOrNull()?.coerceIn(1, 500) ?: 10,
                    defaultWeightKg = d.weightKg.toFloatOrNull(),
                    sortOrder = idx
                )
            }
        viewModelScope.launch {
            repository.saveGymRoutine(
                existingId = state.existingId,
                name = name,
                defaultDurationMinutes = state.defaultDurationMinutes.toIntOrNull(),
                notes = state.notes,
                exercises = entities
            )
            routineEditor.value = null
            _messages.tryEmit(if (state.existingId == null) "Routine saved." else "Routine updated.")
        }
    }

    fun deleteRoutineFromEditor() {
        val state = routineEditor.value ?: return
        val id = state.existingId ?: return
        viewModelScope.launch {
            uiState.value.physique.gymRoutines.firstOrNull { it.routine.id == id }?.routine?.let {
                repository.deleteGymRoutine(it)
                _messages.tryEmit("Routine deleted.")
            }
            routineEditor.value = null
        }
    }

    private fun buildExerciseDraftsFromRoutine(preset: GymRoutineWithExercises): List<ExerciseDraft> {
        val fmt = DecimalFormat("0.#")
        // Smartly pre-fill each exercise's last logged weight if found in session history.
        val lastWeightByName = mutableMapOf<String, Float>()
        uiState.value.physique.gymSessions.forEach { sessionEntry ->
            sessionEntry.exercises.forEach { ex ->
                val key = ex.name.trim().lowercase()
                if (ex.weightKg != null && key !in lastWeightByName) {
                    lastWeightByName[key] = ex.weightKg
                }
            }
        }
        return preset.exercises
            .sortedBy { it.sortOrder }
            .map { ex ->
                val weight = lastWeightByName[ex.name.trim().lowercase()] ?: ex.defaultWeightKg
                ExerciseDraft(
                    name = ex.name,
                    sets = ex.sets.toString(),
                    reps = ex.reps.toString(),
                    weightKg = weight?.let { fmt.format(it) }.orEmpty()
                )
            }
            .ifEmpty { listOf(ExerciseDraft()) }
    }

    fun startGymSessionFromRoutine(preset: GymRoutineWithExercises) {
        val lastWeight = uiState.value.physique.latestBodyWeightKg?.let { DecimalFormat("0.#").format(it) }.orEmpty()
        showRoutineManager.value = false
        gymEditor.value = GymEditorState(
            existingId = null,
            dateKey = todayFlow.value.toString(),
            workoutType = preset.routine.name,
            durationMinutes = preset.routine.defaultDurationMinutes?.toString().orEmpty(),
            bodyWeightKg = lastWeight,
            notes = preset.routine.notes,
            exercises = buildExerciseDraftsFromRoutine(preset),
            canDelete = false
        )
    }

    fun applyRoutinePresetToCurrentEditor(preset: GymRoutineWithExercises) {
        val current = gymEditor.value ?: return
        gymEditor.value = current.copy(
            workoutType = preset.routine.name,
            durationMinutes = current.durationMinutes.ifBlank {
                preset.routine.defaultDurationMinutes?.toString().orEmpty()
            },
            notes = current.notes.ifBlank { preset.routine.notes },
            exercises = buildExerciseDraftsFromRoutine(preset)
        )
        _messages.tryEmit("Loaded preset: ${preset.routine.name}")
    }

    fun saveProteinTarget(targetG: Int) {
        viewModelScope.launch {
            repository.setProteinTarget(targetG)
            showProteinTargetDialog.value = false
            _messages.tryEmit("Protein target updated to ${targetG}g/day.")
        }
    }

    suspend fun exportJsonString(): String = repository.exportToJson()

    fun importJsonString(raw: String) {
        viewModelScope.launch {
            runCatching {
                repository.importFromJson(raw)
            }.onSuccess { payload ->
                _messages.tryEmit(
                    "Imported ${payload.dailyQuests.size} quests, ${payload.checkpoints.size} checkpoints, ${payload.gymSessions.size} gym sessions, ${payload.mealLogs.size} meals."
                )
            }.onFailure { err ->
                _messages.tryEmit("Import failed: ${err.message ?: "Invalid JSON format"}")
            }
        }
    }

    fun notifyMessage(message: String) {
        _messages.tryEmit(message)
    }

    class Factory(private val repository: AriseRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AriseViewModel(repository) as T
        }
    }
}
