package com.ariseos.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ariseos.app.data.db.GymRoutineWithExercises
import com.ariseos.app.data.db.GymSessionWithExercises
import com.ariseos.app.data.model.MealLogEntity
import com.ariseos.app.data.model.Pillar
import com.ariseos.app.data.progression.ProgressionCalculator
import com.ariseos.app.data.repository.MealPhotoStorage
import com.ariseos.app.ui.components.AriseCard
import com.ariseos.app.ui.components.MealPhotoViewerDialog
import com.ariseos.app.ui.components.MinimalProgressBar
import com.ariseos.app.ui.components.SectionHeader
import com.ariseos.app.ui.components.XpBadge
import com.ariseos.app.ui.state.AriseUiState
import com.ariseos.app.ui.state.PhysiqueSection
import com.ariseos.app.ui.theme.AriseColors
import com.ariseos.app.ui.theme.AriseMono
import com.ariseos.app.ui.theme.AriseSans
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DecimalFormat

@Composable
fun PhysiqueScreen(
    uiState: AriseUiState,
    onSelectSection: (PhysiqueSection) -> Unit,
    onLogGymSession: () -> Unit,
    onStartRoutine: (GymRoutineWithExercises) -> Unit,
    onManageRoutines: () -> Unit,
    onEditGymSession: (GymSessionWithExercises) -> Unit,
    onShiftMealDate: (Int) -> Unit,
    onLogMeal: () -> Unit,
    onEditMeal: (MealLogEntity) -> Unit,
    onEditProteinTarget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val physique = uiState.physique
    val phyStat = uiState.status.pillarStats.firstOrNull { it.pillar == Pillar.PHYSIQUE }
    var photoPreview by remember { mutableStateOf<Pair<String, String>?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PHYSIQUE",
                    fontFamily = AriseMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.0.sp,
                    color = AriseColors.TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                if (phyStat != null) {
                    Text(
                        text = "LV.${phyStat.level}  /  ${phyStat.totalXp} XP",
                        fontFamily = AriseMono,
                        fontSize = 11.sp,
                        color = AriseColors.TextMuted
                    )
                }
            }
        }

        // Top Summary Card
        item {
            val weightText = physique.latestBodyWeightKg?.let { "${DecimalFormat("0.#").format(it)}KG" } ?: "--"
            val proteinProgress = (physique.proteinTodayG.toFloat() / physique.proteinTargetG.coerceAtLeast(1).toFloat())
                .coerceIn(0f, 1f)

            AriseCard(contentPadding = 16.dp) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    CompactMetric("GYM 30D", "${physique.gymCountLast30Days}", Modifier.weight(1f))
                    CompactMetric("MONTH", "${physique.gymCountThisMonth}", Modifier.weight(1f))
                    CompactMetric("TOTAL", "${physique.gymCountAllTime}", Modifier.weight(1f))
                    CompactMetric("WEIGHT", weightText, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = AriseColors.Border, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PROTEIN TODAY",
                        fontFamily = AriseMono,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = AriseColors.TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (physique.proteinHitToday) {
                            "${physique.proteinTodayG}/${physique.proteinTargetG}G  /  +${ProgressionCalculator.PROTEIN_TARGET_BONUS_XP} XP"
                        } else {
                            "${physique.proteinTodayG} / ${physique.proteinTargetG}G"
                        },
                        fontFamily = AriseMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (physique.proteinHitToday) AriseColors.AccentIce else AriseColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onEditProteinTarget,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Edit protein target",
                            tint = AriseColors.TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                MinimalProgressBar(
                    progress = proteinProgress,
                    height = 4.dp,
                    fillColor = if (physique.proteinHitToday) AriseColors.AccentIce else AriseColors.AccentWhite
                )
            }
        }

        // Segmented Toggle: GYM | MEALS
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, AriseColors.Border, RoundedCornerShape(8.dp))
            ) {
                PhysiqueSection.entries.forEach { section ->
                    val selected = physique.section == section
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (selected) AriseColors.AccentWhite else AriseColors.Surface)
                            .clickable { onSelectSection(section) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (section == PhysiqueSection.GYM) "GYM SESSIONS" else "MEALS & PROTEIN",
                            fontFamily = AriseMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = if (selected) AriseColors.Background else AriseColors.TextSecondary
                        )
                    }
                }
            }
        }

        if (physique.section == PhysiqueSection.GYM) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onLogGymSession,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AriseColors.AccentWhite,
                            contentColor = AriseColors.Background
                        ),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Log gym session",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LOG SESSION",
                            fontFamily = AriseMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onManageRoutines,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AriseColors.BorderStrong),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ListAlt,
                            contentDescription = "Manage routines",
                            tint = AriseColors.TextPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ROUTINES (${physique.gymRoutines.size})",
                            fontFamily = AriseMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = AriseColors.TextPrimary
                        )
                    }
                }
            }

            if (physique.gymRoutines.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Quick Start Routine",
                        trailingMono = "ONE TAP"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        physique.gymRoutines.forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AriseColors.Surface,
                                border = BorderStroke(1.dp, AriseColors.BorderStrong),
                                modifier = Modifier.clickable { onStartRoutine(preset) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PlayArrow,
                                        contentDescription = "Start ${preset.routine.name}",
                                        tint = AriseColors.AccentIce,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = preset.routine.name,
                                        fontFamily = AriseSans,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = AriseColors.TextPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${preset.exercises.size}EX",
                                        fontFamily = AriseMono,
                                        fontSize = 9.sp,
                                        color = AriseColors.TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Session History",
                    trailingMono = "${physique.gymSessions.size} LOGGED"
                )
            }

            if (physique.gymSessions.isEmpty()) {
                item {
                    AriseCard {
                        Text(
                            text = "No gym sessions logged yet. Log your first workout to track frequency, exercises, and progress.",
                            fontFamily = AriseSans,
                            fontSize = 13.sp,
                            color = AriseColors.TextSecondary
                        )
                    }
                }
            } else {
                items(physique.gymSessions, key = { it.session.id }) { entry ->
                    GymSessionCard(
                        entry = entry,
                        onEdit = { onEditGymSession(entry) }
                    )
                }
            }
        } else {
            // MEALS SECTION
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(AriseColors.Surface)
                        .border(1.dp, AriseColors.Border, RoundedCornerShape(8.dp))
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onShiftMealDate(-1) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChevronLeft,
                            contentDescription = "Previous day",
                            tint = AriseColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (physique.selectedMealDateKey == uiState.todayKey) {
                                "TODAY  /  ${physique.selectedMealDateKey}"
                            } else {
                                physique.selectedMealDateKey
                            },
                            fontFamily = AriseMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AriseColors.TextPrimary
                        )
                        val kcalPart = if (physique.caloriesSelectedDate > 0) "  /  ${physique.caloriesSelectedDate} KCAL" else ""
                        Text(
                            text = "${physique.proteinSelectedDateG} / ${physique.proteinTargetG}G PROTEIN$kcalPart",
                            fontFamily = AriseMono,
                            fontSize = 9.sp,
                            color = if (physique.proteinHitSelectedDate) AriseColors.AccentIce else AriseColors.TextMuted
                        )
                    }
                    IconButton(
                        onClick = { onShiftMealDate(1) },
                        enabled = physique.selectedMealDateKey < uiState.todayKey,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "Next day",
                            tint = if (physique.selectedMealDateKey < uiState.todayKey) {
                                AriseColors.TextPrimary
                            } else {
                                AriseColors.TextMuted.copy(alpha = 0.35f)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = onLogMeal,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AriseColors.AccentWhite,
                        contentColor = AriseColors.Background
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = "Log meal",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LOG MEAL / PHOTO",
                        fontFamily = AriseMono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            item {
                SectionHeader(
                    title = "Logged Meals",
                    trailingMono = "${physique.mealsForSelectedDate.size} ITEMS"
                )
            }

            if (physique.mealsForSelectedDate.isEmpty()) {
                item {
                    AriseCard {
                        Text(
                            text = "No meals logged for this day. Snap a photo, describe the meal, or enter approximate protein grams.",
                            fontFamily = AriseSans,
                            fontSize = 13.sp,
                            color = AriseColors.TextSecondary
                        )
                    }
                }
            } else {
                items(physique.mealsForSelectedDate, key = { it.id }) { meal ->
                    MealLogCard(
                        meal = meal,
                        onEdit = { onEditMeal(meal) },
                        onViewPhoto = { path, title -> photoPreview = path to title }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }

    photoPreview?.let { (path, title) ->
        MealPhotoViewerDialog(
            photoPath = path,
            title = title,
            onDismiss = { photoPreview = null }
        )
    }
}

@Composable
private fun CompactMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontFamily = AriseMono,
            fontSize = 9.sp,
            letterSpacing = 0.8.sp,
            color = AriseColors.TextMuted
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            fontFamily = AriseMono,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = AriseColors.TextPrimary
        )
    }
}

@Composable
private fun GymSessionCard(
    entry: GymSessionWithExercises,
    onEdit: () -> Unit
) {
    val s = entry.session
    val sortedExercises = entry.exercises.sortedBy { it.sortOrder }
    val fmt = remember { DecimalFormat("0.#") }

    AriseCard(
        contentPadding = 14.dp,
        modifier = Modifier.clickable(onClick = onEdit)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.dateKey,
                    fontFamily = AriseMono,
                    fontSize = 10.sp,
                    color = AriseColors.TextMuted
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = s.workoutType,
                    fontFamily = AriseSans,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AriseColors.TextPrimary
                )
            }
            XpBadge(xp = s.xpAwarded, highlighted = true)
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit session",
                    tint = AriseColors.TextMuted,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        val metaParts = buildList {
            s.durationMinutes?.let { add("${it} MIN") }
            s.bodyWeightKg?.let { add("BW ${fmt.format(it)} KG") }
            if (sortedExercises.isNotEmpty()) add("${sortedExercises.size} EX")
        }
        if (metaParts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = metaParts.joinToString("  /  "),
                fontFamily = AriseMono,
                fontSize = 10.sp,
                color = AriseColors.TextSecondary
            )
        }

        if (sortedExercises.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = AriseColors.Border, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                sortedExercises.forEach { ex ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = ex.name,
                            fontFamily = AriseSans,
                            fontSize = 12.sp,
                            color = AriseColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        val wt = ex.weightKg?.let { " @ ${fmt.format(it)}kg" } ?: ""
                        Text(
                            text = "${ex.sets}x${ex.reps}$wt",
                            fontFamily = AriseMono,
                            fontSize = 11.sp,
                            color = AriseColors.TextSecondary
                        )
                    }
                }
            }
        }

        if (s.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s.notes,
                fontFamily = AriseSans,
                fontSize = 12.sp,
                color = AriseColors.TextMuted
            )
        }
    }
}

@Composable
private fun MealLogCard(
    meal: MealLogEntity,
    onEdit: () -> Unit,
    onViewPhoto: (String, String) -> Unit
) {
    val thumb by produceState<android.graphics.Bitmap?>(initialValue = null, meal.photoPath) {
        value = withContext(Dispatchers.IO) {
            MealPhotoStorage.decodeSampledBitmap(meal.photoPath, maxDimensionPx = 280)
        }
    }

    AriseCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (meal.photoPath != null) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AriseColors.Background)
                        .border(1.dp, AriseColors.Border, RoundedCornerShape(8.dp))
                        .clickable {
                            onViewPhoto(meal.photoPath, meal.description.ifBlank { meal.slot })
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (thumb != null) {
                        Image(
                            bitmap = thumb!!.asImageBitmap(),
                            contentDescription = "Meal photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = "Photo path saved",
                            tint = AriseColors.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meal.slot.uppercase(),
                    fontFamily = AriseMono,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = AriseColors.AccentIce
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = meal.description.ifBlank {
                        if (meal.photoPath != null) "Photo meal (pending text/analysis)" else "Quick protein entry"
                    },
                    fontFamily = AriseSans,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = AriseColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                val meta = buildList {
                    if (meal.approxProteinG != null) {
                        add("~${meal.approxProteinG}G PROTEIN")
                    } else if (meal.photoPath != null) {
                        add("EST. PENDING")
                    }
                    meal.calories?.let { add("$it KCAL") }
                }
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta.joinToString("  /  "),
                        fontFamily = AriseMono,
                        fontSize = 10.sp,
                        color = AriseColors.TextSecondary
                    )
                }
                if (meal.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = meal.note,
                        fontFamily = AriseSans,
                        fontSize = 11.sp,
                        color = AriseColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit meal",
                    tint = AriseColors.TextMuted,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
