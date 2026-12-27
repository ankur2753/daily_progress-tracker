package com.ariseos.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ariseos.app.data.model.CheckpointEntity
import com.ariseos.app.data.model.Pillar
import com.ariseos.app.ui.components.AriseCard
import com.ariseos.app.ui.components.MinimalCheckbox
import com.ariseos.app.ui.components.XpBadge
import com.ariseos.app.ui.state.AriseUiState
import com.ariseos.app.ui.state.CheckpointItemUi
import com.ariseos.app.ui.state.CheckpointStage
import com.ariseos.app.ui.theme.AriseColors
import com.ariseos.app.ui.theme.AriseMono
import com.ariseos.app.ui.theme.AriseSans

@Composable
fun CheckpointsScreen(
    uiState: AriseUiState,
    onSelectFilter: (Pillar?) -> Unit,
    onToggleCheckpoint: (CheckpointEntity) -> Unit,
    onEditCheckpoint: (CheckpointEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = if (uiState.selectedPillarFilter == null) {
        uiState.checkpoints
    } else {
        uiState.checkpoints.filter { it.entity.pillar == uiState.selectedPillarFilter }
    }
    val completedCount = filtered.count { it.stage == CheckpointStage.COMPLETED }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CHECKPOINTS",
                    fontFamily = AriseMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.0.sp,
                    color = AriseColors.TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$completedCount / ${filtered.size} CLEARED",
                    fontFamily = AriseMono,
                    fontSize = 11.sp,
                    color = AriseColors.TextMuted
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Horizontal Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipItem(
                    label = "All",
                    selected = uiState.selectedPillarFilter == null,
                    onClick = { onSelectFilter(null) }
                )
                Pillar.entries.sortedBy { it.sortIndex }.forEach { pillar ->
                    FilterChipItem(
                        label = pillar.displayName,
                        selected = uiState.selectedPillarFilter == pillar,
                        onClick = { onSelectFilter(pillar) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        if (filtered.isEmpty()) {
            item {
                AriseCard {
                    Text(
                        text = "No checkpoints for this filter. Tap + to add a sequential milestone.",
                        fontFamily = AriseSans,
                        fontSize = 13.sp,
                        color = AriseColors.TextSecondary
                    )
                }
            }
        } else {
            itemsIndexed(filtered, key = { _, item -> item.entity.id }) { index, item ->
                TimelineCheckpointRow(
                    item = item,
                    showTopLine = index > 0,
                    showBottomLine = index < filtered.lastIndex,
                    showPillarLabel = uiState.selectedPillarFilter == null,
                    onToggle = { onToggleCheckpoint(item.entity) },
                    onEdit = { onEditCheckpoint(item.entity) }
                )
            }
        }
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) AriseColors.AccentWhite else AriseColors.Surface,
        border = BorderStroke(1.dp, if (selected) AriseColors.AccentWhite else AriseColors.Border),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontFamily = AriseSans,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) AriseColors.Background else AriseColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun TimelineCheckpointRow(
    item: CheckpointItemUi,
    showTopLine: Boolean,
    showBottomLine: Boolean,
    showPillarLabel: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {
    val nodeColor = when (item.stage) {
        CheckpointStage.COMPLETED -> AriseColors.AccentWhite
        CheckpointStage.ACTIVE -> AriseColors.AccentIce
        CheckpointStage.UPCOMING -> AriseColors.BorderStrong
    }
    val stageText = when (item.stage) {
        CheckpointStage.COMPLETED -> "CLEARED"
        CheckpointStage.ACTIVE -> "ACTIVE"
        CheckpointStage.UPCOMING -> "UPCOMING"
    }
    val stageTextColor = when (item.stage) {
        CheckpointStage.COMPLETED -> AriseColors.TextPrimary
        CheckpointStage.ACTIVE -> AriseColors.AccentIce
        CheckpointStage.UPCOMING -> AriseColors.TextMuted
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Timeline rail
        Column(
            modifier = Modifier
                .width(24.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(if (showTopLine) AriseColors.Border else Color.Transparent)
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.stage == CheckpointStage.UPCOMING) AriseColors.Background else nodeColor
                    )
                    .border(
                        width = if (item.stage == CheckpointStage.UPCOMING) 1.dp else 0.dp,
                        color = nodeColor,
                        shape = CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .weight(1f)
                    .background(if (showBottomLine) AriseColors.Border else Color.Transparent)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Checkpoint card
        AriseCard(
            contentPadding = 14.dp,
            borderColor = when (item.stage) {
                CheckpointStage.ACTIVE -> AriseColors.AccentIce.copy(alpha = 0.55f)
                CheckpointStage.COMPLETED -> AriseColors.BorderStrong
                CheckpointStage.UPCOMING -> AriseColors.Border
            },
            modifier = Modifier
                .padding(bottom = 10.dp)
                .clickable(onClick = onToggle)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MinimalCheckbox(
                    checked = item.entity.isCompleted,
                    onToggle = onToggle,
                    activeBorderColor = if (item.stage == CheckpointStage.ACTIVE) {
                        AriseColors.AccentIce
                    } else {
                        AriseColors.BorderStrong
                    }
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stageText,
                            fontFamily = AriseMono,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = stageTextColor
                        )
                        if (showPillarLabel) {
                            Text(
                                text = "  /  ${item.entity.pillar.shortCode}",
                                fontFamily = AriseMono,
                                fontSize = 9.sp,
                                letterSpacing = 0.8.sp,
                                color = AriseColors.TextMuted
                            )
                        }
                        if (item.entity.isCompleted && item.entity.completedDate != null) {
                            Text(
                                text = "  /  ${item.entity.completedDate}",
                                fontFamily = AriseMono,
                                fontSize = 9.sp,
                                color = AriseColors.TextMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.entity.title,
                        fontFamily = AriseSans,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (item.entity.isCompleted) AriseColors.TextSecondary else AriseColors.TextPrimary,
                        textDecoration = if (item.entity.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                    if (item.entity.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = item.entity.note,
                            fontFamily = AriseSans,
                            fontSize = 12.sp,
                            color = AriseColors.TextMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    XpBadge(
                        xp = item.entity.xpReward,
                        highlighted = item.stage == CheckpointStage.ACTIVE
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit checkpoint",
                            tint = AriseColors.TextMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}
