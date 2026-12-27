package com.ariseos.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ariseos.app.data.db.GymRoutineWithExercises
import com.ariseos.app.ui.state.ExerciseDraft
import com.ariseos.app.ui.state.GymEditorState
import com.ariseos.app.ui.theme.AriseColors
import com.ariseos.app.ui.theme.AriseMono
import com.ariseos.app.ui.theme.AriseSans

private val WorkoutTypes = listOf("Push", "Pull", "Legs", "Upper", "Lower", "Full Body", "Cardio", "Mobility")

@Composable
fun GymSessionDialog(
    state: GymEditorState,
    routines: List<GymRoutineWithExercises>,
    onSelectRoutine: (GymRoutineWithExercises) -> Unit,
    onManageRoutines: () -> Unit,
    onUpdate: ((GymEditorState) -> GymEditorState) -> Unit,
    onLoadLastExercises: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var presetMenuExpanded by remember { mutableStateOf(false) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(12.dp),
            color = AriseColors.Surface,
            border = BorderStroke(1.dp, AriseColors.Border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 680.dp)
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.existingId == null) "LOG GYM SESSION" else "EDIT GYM SESSION",
                        fontFamily = AriseMono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = AriseColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = state.dateKey,
                        fontFamily = AriseMono,
                        fontSize = 10.sp,
                        color = AriseColors.TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Preset Routine Dropdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PRESET ROUTINE",
                            fontFamily = AriseMono,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            color = AriseColors.TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "MANAGE",
                            fontFamily = AriseMono,
                            fontSize = 10.sp,
                            color = AriseColors.AccentIce,
                            modifier = Modifier
                                .clickable(onClick = onManageRoutines)
                                .padding(vertical = 2.dp)
                        )
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(AriseColors.Background)
                                .border(1.dp, AriseColors.BorderStrong, RoundedCornerShape(8.dp))
                                .clickable { presetMenuExpanded = true }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (routines.isEmpty()) {
                                    "No saved routines yet (tap MANAGE)"
                                } else {
                                    "Select routine preset (${state.workoutType})"
                                },
                                fontFamily = AriseSans,
                                fontSize = 13.sp,
                                color = if (routines.isEmpty()) AriseColors.TextMuted else AriseColors.TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.ArrowDropDown,
                                contentDescription = "Select preset routine",
                                tint = AriseColors.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = presetMenuExpanded,
                            onDismissRequest = { presetMenuExpanded = false },
                            containerColor = AriseColors.SurfaceElevated
                        ) {
                            if (routines.isEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Create a routine...",
                                            fontFamily = AriseSans,
                                            color = AriseColors.AccentIce
                                        )
                                    },
                                    onClick = {
                                        presetMenuExpanded = false
                                        onManageRoutines()
                                    }
                                )
                            } else {
                                routines.forEach { preset ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = preset.routine.name,
                                                    fontFamily = AriseSans,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = AriseColors.TextPrimary
                                                )
                                                Text(
                                                    text = "${preset.exercises.size} exercises",
                                                    fontFamily = AriseMono,
                                                    fontSize = 9.sp,
                                                    color = AriseColors.TextSecondary
                                                )
                                            }
                                        },
                                        onClick = {
                                            presetMenuExpanded = false
                                            onSelectRoutine(preset)
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Manage routines...",
                                            fontFamily = AriseMono,
                                            fontSize = 10.sp,
                                            color = AriseColors.AccentIce
                                        )
                                    },
                                    onClick = {
                                        presetMenuExpanded = false
                                        onManageRoutines()
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "WORKOUT SPLIT",
                        fontFamily = AriseMono,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = AriseColors.TextSecondary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WorkoutTypes.forEach { type ->
                            val selected = state.workoutType.equals(type, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) AriseColors.AccentWhite else AriseColors.Background)
                                    .border(
                                        1.dp,
                                        if (selected) AriseColors.AccentWhite else AriseColors.Border,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onUpdate { it.copy(workoutType = type) } }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = type.uppercase(),
                                    fontFamily = AriseMono,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) AriseColors.Background else AriseColors.TextSecondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = state.durationMinutes,
                            onValueChange = { v ->
                                if (v.all { it.isDigit() } && v.length <= 3) {
                                    onUpdate { it.copy(durationMinutes = v) }
                                }
                            },
                            label = { Text("Min", fontFamily = AriseSans) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = gymFieldColors()
                        )
                        OutlinedTextField(
                            value = state.bodyWeightKg,
                            onValueChange = { v ->
                                if (v.matches(Regex("^\\d{0,3}(\\.\\d{0,1})?$"))) {
                                    onUpdate { it.copy(bodyWeightKg = v) }
                                }
                            },
                            label = { Text("BW (kg)", fontFamily = AriseSans) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = gymFieldColors()
                        )
                        OutlinedTextField(
                            value = state.xpAwarded,
                            onValueChange = { v ->
                                if (v.all { it.isDigit() } && v.length <= 3) {
                                    onUpdate { it.copy(xpAwarded = v) }
                                }
                            },
                            label = { Text("XP", fontFamily = AriseSans) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f),
                            colors = gymFieldColors()
                        )
                    }

                    HorizontalDivider(color = AriseColors.Border, thickness = 1.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EXERCISES",
                            fontFamily = AriseMono,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            color = AriseColors.TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { onLoadLastExercises(state.workoutType) }
                                .padding(vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "Load last session",
                                tint = AriseColors.AccentIce,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "LOAD LAST",
                                fontFamily = AriseMono,
                                fontSize = 10.sp,
                                color = AriseColors.AccentIce
                            )
                        }
                    }

                    state.exercises.forEachIndexed { index, ex ->
                        ExerciseDraftRow(
                            draft = ex,
                            canRemove = state.exercises.size > 1,
                            onChange = { updated ->
                                onUpdate { s ->
                                    val copy = s.exercises.toMutableList()
                                    copy[index] = updated
                                    s.copy(exercises = copy)
                                }
                            },
                            onRemove = {
                                onUpdate { s ->
                                    val copy = s.exercises.toMutableList()
                                    if (copy.size > 1) copy.removeAt(index)
                                    s.copy(exercises = copy)
                                }
                            }
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onUpdate { s -> s.copy(exercises = s.exercises + ExerciseDraft()) }
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AriseColors.BorderStrong),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Add exercise",
                            tint = AriseColors.TextPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ADD EXERCISE",
                            fontFamily = AriseMono,
                            fontSize = 10.sp,
                            color = AriseColors.TextPrimary
                        )
                    }

                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = { v -> onUpdate { it.copy(notes = v) } },
                        label = { Text("Session notes (optional)", fontFamily = AriseSans) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = gymFieldColors()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.canDelete) {
                        TextButton(onClick = onDelete) {
                            Text(
                                text = "DELETE",
                                fontFamily = AriseMono,
                                fontSize = 11.sp,
                                color = AriseColors.TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AriseColors.Border)
                    ) {
                        Text(
                            text = "CANCEL",
                            fontFamily = AriseMono,
                            fontSize = 11.sp,
                            color = AriseColors.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onSave,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AriseColors.AccentWhite,
                            contentColor = AriseColors.Background
                        )
                    ) {
                        Text(
                            text = "SAVE",
                            fontFamily = AriseMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseDraftRow(
    draft: ExerciseDraft,
    canRemove: Boolean,
    onChange: (ExerciseDraft) -> Unit,
    onRemove: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(AriseColors.Background)
            .border(1.dp, AriseColors.Border, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft.name,
                onValueChange = { onChange(draft.copy(name = it)) },
                label = { Text("Exercise", fontFamily = AriseSans) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = gymFieldColors()
            )
            if (canRemove) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Remove exercise",
                        tint = AriseColors.TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft.sets,
                onValueChange = { v ->
                    if (v.all { it.isDigit() } && v.length <= 2) onChange(draft.copy(sets = v))
                },
                label = { Text("Sets", fontFamily = AriseSans) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = gymFieldColors()
            )
            OutlinedTextField(
                value = draft.reps,
                onValueChange = { v ->
                    if (v.all { it.isDigit() } && v.length <= 3) onChange(draft.copy(reps = v))
                },
                label = { Text("Reps", fontFamily = AriseSans) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = gymFieldColors()
            )
            OutlinedTextField(
                value = draft.weightKg,
                onValueChange = { v ->
                    if (v.matches(Regex("^\\d{0,3}(\\.\\d{0,1})?$"))) onChange(draft.copy(weightKg = v))
                },
                label = { Text("kg", fontFamily = AriseSans) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1.1f),
                colors = gymFieldColors()
            )
        }
    }
}

@Composable
private fun gymFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = AriseColors.TextPrimary,
    unfocusedTextColor = AriseColors.TextPrimary,
    focusedBorderColor = AriseColors.AccentWhite,
    unfocusedBorderColor = AriseColors.Border,
    focusedLabelColor = AriseColors.TextSecondary,
    unfocusedLabelColor = AriseColors.TextMuted,
    cursorColor = AriseColors.AccentWhite,
    focusedContainerColor = AriseColors.Background,
    unfocusedContainerColor = AriseColors.Background
)
