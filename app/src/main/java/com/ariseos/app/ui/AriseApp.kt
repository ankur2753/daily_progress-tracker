package com.ariseos.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ariseos.app.data.repository.MealPhotoStorage
import com.ariseos.app.ui.components.GymSessionDialog
import com.ariseos.app.ui.components.MealEntryDialog
import com.ariseos.app.ui.components.ProteinTargetDialog
import com.ariseos.app.ui.components.QuestCheckpointEditorDialog
import com.ariseos.app.ui.components.RoutineEditorDialog
import com.ariseos.app.ui.components.RoutineManagerDialog
import com.ariseos.app.ui.screens.CheckpointsScreen
import com.ariseos.app.ui.screens.LogScreen
import com.ariseos.app.ui.screens.PhysiqueScreen
import com.ariseos.app.ui.screens.StatusScreen
import com.ariseos.app.ui.state.EditorKind
import com.ariseos.app.ui.theme.AriseColors
import com.ariseos.app.ui.theme.AriseMono
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

private enum class AriseTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    STATUS("status", "STATUS", Icons.Outlined.GridView),
    PHYSIQUE("physique", "PHYSIQUE", Icons.Outlined.FitnessCenter),
    CHECKPOINTS("checkpoints", "MILESTONES", Icons.Outlined.Flag),
    LOG("log", "LOG", Icons.Outlined.Analytics)
}

@Composable
fun AriseApp(viewModel: AriseViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AriseTab.STATUS.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var pendingCapturePath by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = viewModel.exportJsonString()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open destination file.")
                }
            }.onSuccess {
                viewModel.notifyMessage("Backup exported successfully.")
            }.onFailure { err ->
                viewModel.notifyMessage("Export failed: ${err.message ?: "Unknown error"}")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("Unable to open selected file.")
                }
            }.onSuccess { rawJson ->
                viewModel.importJsonString(rawJson)
            }.onFailure { err ->
                viewModel.notifyMessage("Import failed: ${err.message ?: "Unknown error"}")
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val path = pendingCapturePath
        pendingCapturePath = null
        if (success && path != null && File(path).length() > 0L) {
            viewModel.setMealEditorPhotoPath(path)
        } else {
            MealPhotoStorage.deleteIfOwned(context, path)
        }
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                MealPhotoStorage.importFromUri(context, uri)
            }
            if (savedPath != null) {
                viewModel.setMealEditorPhotoPath(savedPath)
            } else {
                viewModel.notifyMessage("Could not save selected photo.")
            }
        }
    }

    Scaffold(
        containerColor = AriseColors.Background,
        contentColor = AriseColors.TextPrimary,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = AriseColors.SurfaceElevated,
                    contentColor = AriseColors.TextPrimary,
                    shape = RoundedCornerShape(8.dp)
                )
            }
        },
        floatingActionButton = {
            if (currentRoute == AriseTab.CHECKPOINTS.route) {
                FloatingActionButton(
                    onClick = { viewModel.openAddDialog(EditorKind.CHECKPOINT) },
                    containerColor = AriseColors.AccentWhite,
                    contentColor = AriseColors.Background,
                    shape = RoundedCornerShape(12.dp),
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add quest or checkpoint"
                    )
                }
            }
        },
        bottomBar = {
            MinimalBottomBar(
                currentRoute = currentRoute,
                onNavigate = { tab ->
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AriseColors.Background)
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AriseTab.STATUS.route
            ) {
                composable(AriseTab.STATUS.route) {
                    StatusScreen(
                        uiState = uiState,
                        onToggleQuest = viewModel::toggleDailyQuest,
                        onEditQuest = viewModel::openEditQuestDialog,
                        onAddQuest = { viewModel.openAddDialog(EditorKind.DAILY_QUEST) }
                    )
                }
                composable(AriseTab.PHYSIQUE.route) {
                    PhysiqueScreen(
                        uiState = uiState,
                        onSelectSection = viewModel::setPhysiqueSection,
                        onLogGymSession = viewModel::openNewGymSessionDialog,
                        onStartRoutine = viewModel::startGymSessionFromRoutine,
                        onManageRoutines = viewModel::openRoutineManager,
                        onEditGymSession = viewModel::openEditGymSessionDialog,
                        onShiftMealDate = viewModel::shiftMealDate,
                        onLogMeal = viewModel::openNewMealDialog,
                        onEditMeal = viewModel::openEditMealDialog,
                        onEditProteinTarget = viewModel::openProteinTargetDialog
                    )
                }
                composable(AriseTab.CHECKPOINTS.route) {
                    CheckpointsScreen(
                        uiState = uiState,
                        onSelectFilter = viewModel::setPillarFilter,
                        onToggleCheckpoint = viewModel::toggleCheckpoint,
                        onEditCheckpoint = viewModel::openEditCheckpointDialog
                    )
                }
                composable(AriseTab.LOG.route) {
                    LogScreen(
                        uiState = uiState,
                        onExportJson = {
                            exportLauncher.launch("ariseos-backup-${LocalDate.now()}.json")
                        },
                        onImportJson = {
                            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        }
                    )
                }
            }
        }
    }

    uiState.editorDialog?.let { dialogState ->
        QuestCheckpointEditorDialog(
            state = dialogState,
            onUpdate = viewModel::updateEditorState,
            onSave = viewModel::saveEditor,
            onDelete = viewModel::deleteFromEditor,
            onDismiss = viewModel::dismissEditor
        )
    }

    uiState.gymEditor?.let { gymState ->
        GymSessionDialog(
            state = gymState,
            routines = uiState.physique.gymRoutines,
            onSelectRoutine = viewModel::applyRoutinePresetToCurrentEditor,
            onManageRoutines = viewModel::openRoutineManager,
            onUpdate = viewModel::updateGymEditor,
            onLoadLastExercises = viewModel::loadLastExercisesForWorkoutType,
            onSave = viewModel::saveGymSession,
            onDelete = viewModel::deleteGymSessionFromEditor,
            onDismiss = viewModel::dismissGymEditor
        )
    }

    if (uiState.showRoutineManager) {
        RoutineManagerDialog(
            routines = uiState.physique.gymRoutines,
            onStartRoutine = viewModel::startGymSessionFromRoutine,
            onEditRoutine = viewModel::openEditRoutineEditor,
            onCreateRoutine = viewModel::openNewRoutineEditor,
            onDismiss = viewModel::dismissRoutineManager
        )
    }

    uiState.routineEditor?.let { routineState ->
        RoutineEditorDialog(
            state = routineState,
            onUpdate = viewModel::updateRoutineEditor,
            onSave = viewModel::saveRoutine,
            onDelete = viewModel::deleteRoutineFromEditor,
            onDismiss = viewModel::dismissRoutineEditor
        )
    }

    uiState.mealEditor?.let { mealState ->
        MealEntryDialog(
            state = mealState,
            onUpdate = viewModel::updateMealEditor,
            onCapturePhoto = {
                runCatching {
                    val (path, uri) = MealPhotoStorage.createCaptureTarget(context)
                    pendingCapturePath = path
                    takePictureLauncher.launch(uri)
                }.onFailure { err ->
                    pendingCapturePath = null
                    viewModel.notifyMessage("Camera unavailable: ${err.message ?: "Error"}")
                }
            },
            onPickPhoto = {
                pickPhotoLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onSave = viewModel::saveMeal,
            onDelete = viewModel::deleteMealFromEditor,
            onDismiss = viewModel::dismissMealEditor
        )
    }

    if (uiState.showProteinTargetDialog) {
        ProteinTargetDialog(
            currentTargetG = uiState.physique.proteinTargetG,
            onSave = viewModel::saveProteinTarget,
            onDismiss = viewModel::dismissProteinTargetDialog
        )
    }
}

@Composable
private fun MinimalBottomBar(
    currentRoute: String,
    onNavigate: (AriseTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AriseColors.Background)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(color = AriseColors.Border, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AriseTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(tab) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) AriseColors.AccentWhite else AriseColors.TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        fontFamily = AriseMono,
                        fontSize = 9.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        letterSpacing = 0.8.sp,
                        color = if (selected) AriseColors.AccentWhite else AriseColors.TextMuted
                    )
                }
            }
        }
    }
}
