package com.ariseos.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ariseos.app.data.model.HeatmapDay
import com.ariseos.app.ui.components.AriseCard
import com.ariseos.app.ui.components.MinimalProgressBar
import com.ariseos.app.ui.components.SectionHeader
import com.ariseos.app.ui.state.AriseUiState
import com.ariseos.app.ui.theme.AriseColors
import com.ariseos.app.ui.theme.AriseMono
import com.ariseos.app.ui.theme.AriseSans

@Composable
fun LogScreen(
    uiState: AriseUiState,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val maxWeeklyXp = (uiState.weeklyPillarXp.maxOfOrNull { it.xp } ?: 0).coerceAtLeast(1)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LOG & DATA",
                    fontFamily = AriseMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.0.sp,
                    color = AriseColors.TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "LOCAL ONLY",
                    fontFamily = AriseMono,
                    fontSize = 10.sp,
                    color = AriseColors.TextMuted
                )
            }
        }

        // Key Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    label = "ACTIVE 30D",
                    value = "${uiState.totalActiveDays30}/30",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "BEST STREAK",
                    value = "${uiState.status.bestStreak}D",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "LOGGED OPS",
                    value = "${uiState.totalCompletedEvents}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 30-Day Consistency Heatmap
        item {
            SectionHeader(
                title = "30-Day Consistency",
                trailingMono = "LAST 30 DAYS"
            )
            Spacer(modifier = Modifier.height(10.dp))
            AriseCard(contentPadding = 16.dp) {
                HeatmapGrid30(days = uiState.heatmap30Days)
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LESS",
                        fontFamily = AriseMono,
                        fontSize = 9.sp,
                        color = AriseColors.TextMuted
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    listOf(
                        AriseColors.Track,
                        AriseColors.HeatmapLow,
                        AriseColors.HeatmapMid,
                        AriseColors.HeatmapHigh
                    ).forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(color)
                                .border(0.5.dp, AriseColors.Border, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "MORE",
                        fontFamily = AriseMono,
                        fontSize = 9.sp,
                        color = AriseColors.TextMuted
                    )
                }
            }
        }

        // Weekly XP Breakdown by Pillar
        item {
            SectionHeader(
                title = "Weekly XP by Pillar",
                trailingMono = "${uiState.weeklyTotalXp} XP"
            )
            Spacer(modifier = Modifier.height(10.dp))
            AriseCard(contentPadding = 16.dp) {
                uiState.weeklyPillarXp.forEachIndexed { index, entry ->
                    val fraction = if (entry.xp == 0) 0f else entry.xp.toFloat() / maxWeeklyXp.toFloat()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = entry.pillar.shortCode,
                            fontFamily = AriseMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = AriseColors.TextSecondary,
                            modifier = Modifier.width(38.dp)
                        )
                        MinimalProgressBar(
                            progress = fraction,
                            height = 6.dp,
                            fillColor = if (entry.xp == maxWeeklyXp && entry.xp > 0) {
                                AriseColors.AccentIce
                            } else {
                                AriseColors.AccentWhite
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "${entry.xp} XP",
                            fontFamily = AriseMono,
                            fontSize = 11.sp,
                            textAlign = TextAlign.End,
                            color = if (entry.xp > 0) AriseColors.TextPrimary else AriseColors.TextMuted,
                            modifier = Modifier.width(60.dp)
                        )
                    }
                    if (index < uiState.weeklyPillarXp.lastIndex) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        // Local JSON Backup via Storage Access Framework
        item {
            SectionHeader(
                title = "Offline Backup",
                trailingMono = "JSON / SAF"
            )
            Spacer(modifier = Modifier.height(10.dp))
            AriseCard(contentPadding = 16.dp) {
                Text(
                    text = "Export quests, checkpoints, and historical logs to local JSON or restore from a previous backup. Zero cloud sync.",
                    fontFamily = AriseSans,
                    fontSize = 13.sp,
                    color = AriseColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BackupActionButton(
                        label = "EXPORT JSON",
                        icon = Icons.Outlined.Upload,
                        emphasized = true,
                        onClick = onExportJson,
                        modifier = Modifier.weight(1f)
                    )
                    BackupActionButton(
                        label = "IMPORT JSON",
                        icon = Icons.Outlined.Download,
                        emphasized = false,
                        onClick = onImportJson,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    AriseCard(
        modifier = modifier,
        contentPadding = 12.dp,
        cornerRadius = 10.dp
    ) {
        Text(
            text = label,
            fontFamily = AriseMono,
            fontSize = 9.sp,
            letterSpacing = 0.8.sp,
            color = AriseColors.TextMuted
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            fontFamily = AriseMono,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = AriseColors.TextPrimary
        )
    }
}

@Composable
private fun HeatmapGrid30(days: List<HeatmapDay>) {
    // 6 columns x 5 rows = 30 crisp square cells
    val rows = days.chunked(6)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { rowDays ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowDays.forEach { day ->
                    val fillColor = when (day.intensityLevel) {
                        0 -> AriseColors.Track
                        1 -> AriseColors.HeatmapLow
                        2 -> AriseColors.HeatmapMid
                        else -> AriseColors.HeatmapHigh
                    }
                    val textColor = when (day.intensityLevel) {
                        3 -> AriseColors.Background
                        else -> AriseColors.TextMuted
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.25f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(fillColor)
                            .border(0.5.dp, AriseColors.Border, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.dayOfMonth.toString(),
                            fontFamily = AriseMono,
                            fontSize = 9.sp,
                            color = textColor
                        )
                    }
                }
                repeat(6 - rowDays.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BackupActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    emphasized: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (emphasized) AriseColors.AccentWhite else AriseColors.Background,
        border = BorderStroke(
            1.dp,
            if (emphasized) AriseColors.AccentWhite else AriseColors.BorderStrong
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (emphasized) AriseColors.Background else AriseColors.TextPrimary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = AriseMono,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = if (emphasized) AriseColors.Background else AriseColors.TextPrimary
            )
        }
    }
}
