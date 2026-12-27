package com.ariseos.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ariseos.app.data.repository.MealPhotoStorage
import com.ariseos.app.ui.state.MealEditorState
import com.ariseos.app.ui.theme.AriseColors
import com.ariseos.app.ui.theme.AriseMono
import com.ariseos.app.ui.theme.AriseSans
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private val MealSlots = listOf("Breakfast", "Lunch", "Dinner", "Snack")

@Composable
fun MealEntryDialog(
    state: MealEditorState,
    onUpdate: ((MealEditorState) -> MealEditorState) -> Unit,
    onCapturePhoto: () -> Unit,
    onPickPhoto: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val previewBitmap by produceState<android.graphics.Bitmap?>(initialValue = null, state.photoPath) {
        value = withContext(Dispatchers.IO) {
            MealPhotoStorage.decodeSampledBitmap(state.photoPath, maxDimensionPx = 720)
        }
    }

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
                        text = if (state.existingId == null) "LOG MEAL" else "EDIT MEAL",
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
                    Text(
                        text = "SLOT",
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
                        MealSlots.forEach { slot ->
                            val selected = state.slot.equals(slot, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) AriseColors.AccentWhite else AriseColors.Background)
                                    .border(
                                        1.dp,
                                        if (selected) AriseColors.AccentWhite else AriseColors.Border,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onUpdate { it.copy(slot = slot) } }
                                    .padding(horizontal = 11.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = slot.uppercase(),
                                    fontFamily = AriseMono,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) AriseColors.Background else AriseColors.TextSecondary
                                )
                            }
                        }
                    }

                    // Photo Capture / Pick (path stored in Room, file kept locally)
                    Text(
                        text = "PHOTO (PATH STORED LOCALLY FOR LATER AI ANALYSIS)",
                        fontFamily = AriseMono,
                        fontSize = 9.sp,
                        letterSpacing = 0.8.sp,
                        color = AriseColors.TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCapturePhoto,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AriseColors.BorderStrong),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = "Take meal photo",
                                tint = AriseColors.TextPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CAMERA",
                                fontFamily = AriseMono,
                                fontSize = 10.sp,
                                color = AriseColors.TextPrimary
                            )
                        }
                        OutlinedButton(
                            onClick = onPickPhoto,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AriseColors.BorderStrong),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoLibrary,
                                contentDescription = "Pick meal photo",
                                tint = AriseColors.TextPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GALLERY",
                                fontFamily = AriseMono,
                                fontSize = 10.sp,
                                color = AriseColors.TextPrimary
                            )
                        }
                    }

                    if (state.photoPath != null) {
                        val fileName = remember(state.photoPath) { File(state.photoPath).name }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(AriseColors.Background)
                                .border(1.dp, AriseColors.Border, RoundedCornerShape(8.dp))
                        ) {
                            Column {
                                if (previewBitmap != null) {
                                    Image(
                                        bitmap = previewBitmap!!.asImageBitmap(),
                                        contentDescription = "Meal preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = fileName,
                                        fontFamily = AriseMono,
                                        fontSize = 9.sp,
                                        color = AriseColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onUpdate { it.copy(photoPath = null) } },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Remove photo",
                                            tint = AriseColors.TextMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.description,
                        onValueChange = { v -> onUpdate { it.copy(description = v) } },
                        label = { Text("What did you eat? (optional if photo attached)", fontFamily = AriseSans) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = mealFieldColors()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = state.approxProteinG,
                            onValueChange = { v ->
                                if (v.all { it.isDigit() } && v.length <= 3) {
                                    onUpdate { it.copy(approxProteinG = v) }
                                }
                            },
                            label = { Text("Approx protein (g)", fontFamily = AriseSans) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = mealFieldColors()
                        )
                        OutlinedTextField(
                            value = state.calories,
                            onValueChange = { v ->
                                if (v.all { it.isDigit() } && v.length <= 4) {
                                    onUpdate { it.copy(calories = v) }
                                }
                            },
                            label = { Text("kcal (opt.)", fontFamily = AriseSans) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = mealFieldColors()
                        )
                    }

                    OutlinedTextField(
                        value = state.note,
                        onValueChange = { v -> onUpdate { it.copy(note = v) } },
                        label = { Text("Notes (optional)", fontFamily = AriseSans) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = mealFieldColors()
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
fun MealPhotoViewerDialog(
    photoPath: String,
    title: String,
    onDismiss: () -> Unit
) {
    val bitmap by produceState<android.graphics.Bitmap?>(initialValue = null, photoPath) {
        value = withContext(Dispatchers.IO) {
            MealPhotoStorage.decodeSampledBitmap(photoPath, maxDimensionPx = 1280)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            color = AriseColors.Surface,
            border = BorderStroke(1.dp, AriseColors.Border)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title.uppercase(),
                        fontFamily = AriseMono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AriseColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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
                Spacer(modifier = Modifier.height(8.dp))
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap!!.asImageBitmap(),
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = 460.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AriseColors.Background)
                    )
                } else {
                    Text(
                        text = "Photo file not found at path.",
                        fontFamily = AriseSans,
                        fontSize = 12.sp,
                        color = AriseColors.TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = photoPath,
                    fontFamily = AriseMono,
                    fontSize = 9.sp,
                    color = AriseColors.TextMuted
                )
            }
        }
    }
}

@Composable
fun ProteinTargetDialog(
    currentTargetG: Int,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val input = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(currentTargetG.toString())
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = AriseColors.Surface,
            border = BorderStroke(1.dp, AriseColors.Border)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "DAILY PROTEIN TARGET",
                    fontFamily = AriseMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = AriseColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = input.value,
                    onValueChange = { v ->
                        if (v.all { it.isDigit() } && v.length <= 3) input.value = v
                    },
                    label = { Text("Target grams / day", fontFamily = AriseSans) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = mealFieldColors()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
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
                        onClick = {
                            val parsed = input.value.toIntOrNull()?.coerceIn(20, 400) ?: currentTargetG
                            onSave(parsed)
                        },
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
private fun mealFieldColors() = OutlinedTextFieldDefaults.colors(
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
