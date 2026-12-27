package com.ariseos.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ariseos.app.data.db.GymRoutineWithExercises
import com.ariseos.app.ui.state.ExerciseDraft
import com.ariseos.app.ui.state.RoutineEditorState
import com.ariseos.app.ui.theme.AriseColors
import com.ariseos.app.ui.theme.AriseMono
import com.ariseos.app.ui.theme.AriseSans

@Composable
fun RoutineManagerDialog(
    routines: List<GymRoutineWithExercises>,
    onStartRoutine: (GymRoutineWithExercises) -> Unit,
    onEditRoutine: (GymRoutineWithExercises) -> Unit,
    onCreateRoutine: () -> Unit,
    onDismiss: () -> Unit
) {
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
                    .heightIn(max = 640.dp)
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WORKOUT ROUTINES",
                        fontFamily = AriseMono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = AriseColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = AriseColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Save reusable workout templates so logging takes seconds.",
                    fontFamily = AriseSans,
                    fontSize = 12.sp,
                    color = AriseColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (routines.isEmpty()) {
                        AriseCard(
                            backgroundColor = AriseColors.Background,
                            contentPadding = 14.dp
                        ) {
                            Text(
                                text = "No routines yet. Tap NEW ROUTINE to create your first preset.",
                                fontFamily = AriseSans,
                                fontSize = 12.sp,
                                color = AriseColors.TextSecondary
                            )
                        }
                    } else {
                        routines.forEach { entry ->
                            val exSorted = entry.exercises.sortedBy { it.sortOrder }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AriseColors.Background)
                                    .border(1.dp, AriseColors.Border, RoundedCornerShape(10.dp))
                                    .clickable { onEditRoutine(entry) }
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.routine.name,
                                            fontFamily = AriseSans,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AriseColors.TextPrimary
                                        )
                                        val meta = buildList {
                                            add("${exSorted.size} EX")
                                            entry.routine.defaultDurationMinutes?.let { add("${it} MIN") }
                                        }.joinToString("  /  ")
                                        Text(
                                            text = meta,
                                            fontFamily = AriseMono,
                                            fontSize = 9.sp,
                                            color = AriseColors.TextMuted
                                        )
                                    }
                                    IconButton(
                                        onClick = { onStartRoutine(entry) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PlayArrow,
                                            contentDescription = "Start routine",
                                            tint = AriseColors.AccentIce,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onEditRoutine(entry) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Edit routine",
                                            tint = AriseColors.TextMuted,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                if (exSorted.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = exSorted.joinToString(", ") { it.name },
                                        fontFamily = AriseSans,
                                        fontSize = 11.sp,
                                        color = AriseColors.TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onCreateRoutine,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AriseColors.AccentWhite,
                        contentColor = AriseColors.Background
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "New routine",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "NEW ROUTINE",
                        fontFamily = AriseMono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
    }
}

@Composable
fun RoutineEditorDialog(
    state: RoutineEditorState,
    onUpdate: ((RoutineEditorState) -> RoutineEditorState) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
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
                Text(
                    text = if (state.existingId == null) "NEW ROUTINE" else "EDIT ROUTINE",
                    fontFamily = AriseMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    color = AriseColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = state.name,
                            onValueChange = { v -> onUpdate { it.copy(name = v) } },
                            label = { Text("Routine name", fontFamily = AriseSans) },
                            singleLine = true,
                            modifier = Modifier.weight(1.6f),
                            colors = routineFieldColors()
                        )
                        OutlinedTextField(
                            value = state.defaultDurationMinutes,
                            onValueChange = { v ->
                                if (v.all { it.isDigit() } && v.length <= 3) {
                                    onUpdate { it.copy(defaultDurationMinutes = v) }
                                }
                            },
                            label = { Text("Min", fontFamily = AriseSans) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.7f),
                            colors = routineFieldColors()
                        )
                    }

                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = { v -> onUpdate { it.copy(notes = v) } },
                        label = { Text("Notes (optional)", fontFamily = AriseSans) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = routineFieldColors()
                    )

                    HorizontalDivider(color = AriseColors.Border, thickness = 1.dp)

                    Text(
                        text = "PRESET EXERCISES",
                        fontFamily = AriseMono,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = AriseColors.TextSecondary
                    )

                    state.exercises.forEachIndexed { index, ex ->
                        RoutineExerciseDraftRow(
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
private fun RoutineExerciseDraftRow(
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
                colors = routineFieldColors()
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
                colors = routineFieldColors()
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
                colors = routineFieldColors()
            )
            OutlinedTextField(
                value = draft.weightKg,
                onValueChange = { v ->
                    if (v.matches(Regex("^\\d{0,3}(\\.\\d{0,1})?$"))) onChange(draft.copy(weightKg = v))
                },
                label = { Text("kg (opt.)", fontFamily = AriseSans) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1.1f),
                colors = routineFieldColors()
            )
        }
    }
}

@Composable
private fun routineFieldColors() = OutlinedTextFieldDefaults.colors(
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
