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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ariseos.app.data.model.Pillar
import com.ariseos.app.ui.state.EditorDialogState
import com.ariseos.app.ui.state.EditorKind
import com.ariseos.app.ui.theme.AriseColors
import com.ariseos.app.ui.theme.AriseMono
import com.ariseos.app.ui.theme.AriseSans

@Composable
fun QuestCheckpointEditorDialog(
    state: EditorDialogState,
    onUpdate: ((EditorDialogState) -> EditorDialogState) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val isEditing = state.existingId != null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(12.dp),
            color = AriseColors.Surface,
            border = BorderStroke(1.dp, AriseColors.Border)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (isEditing) {
                        if (state.kind == EditorKind.DAILY_QUEST) "EDIT DAILY QUEST" else "EDIT CHECKPOINT"
                    } else {
                        "NEW ENTRY"
                    },
                    fontFamily = AriseMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    color = AriseColors.TextPrimary
                )

                if (!isEditing) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, AriseColors.Border, RoundedCornerShape(8.dp))
                    ) {
                        EditorKind.entries.forEach { kind ->
                            val selected = state.kind == kind
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selected) AriseColors.AccentWhite else AriseColors.Background)
                                    .clickable {
                                        onUpdate {
                                            it.copy(
                                                kind = kind,
                                                xpReward = if (kind == EditorKind.DAILY_QUEST) "25" else "125"
                                            )
                                        }
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (kind == EditorKind.DAILY_QUEST) "DAILY QUEST" else "CHECKPOINT",
                                    fontFamily = AriseMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selected) AriseColors.Background else AriseColors.TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "PILLAR",
                    fontFamily = AriseMono,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = AriseColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Pillar.entries.forEach { pillar ->
                        val selected = state.pillar == pillar
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) AriseColors.SurfaceElevated else AriseColors.Background)
                                .border(
                                    1.dp,
                                    if (selected) AriseColors.AccentIce else AriseColors.Border,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onUpdate { it.copy(pillar = pillar) } }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = pillar.shortCode,
                                fontFamily = AriseMono,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) AriseColors.AccentIce else AriseColors.TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = state.title,
                    onValueChange = { value -> onUpdate { it.copy(title = value) } },
                    label = { Text("Title", fontFamily = AriseSans) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.xpReward,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 4) {
                            onUpdate { it.copy(xpReward = value) }
                        }
                    },
                    label = { Text("XP Reward", fontFamily = AriseSans) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.note,
                    onValueChange = { value -> onUpdate { it.copy(note = value) } },
                    label = { Text("Notes (optional)", fontFamily = AriseSans) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors()
                )

                Spacer(modifier = Modifier.height(20.dp))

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
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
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
