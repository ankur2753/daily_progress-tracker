package com.ariseos.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ariseos.app.data.model.DailyQuestEntity
import com.ariseos.app.data.model.PillarStat
import com.ariseos.app.ui.components.AriseCard
import com.ariseos.app.ui.components.MinimalCheckbox
import com.ariseos.app.ui.components.MinimalProgressBar
import com.ariseos.app.ui.components.SectionHeader
import com.ariseos.app.ui.components.XpBadge
import com.ariseos.app.ui.components.pillarIcon
import com.ariseos.app.ui.state.AriseUiState
import com.ariseos.app.ui.state.DailyQuestItemUi
import com.ariseos.app.ui.theme.AriseColors
import com.ariseos.app.ui.theme.AriseMono
import com.ariseos.app.ui.theme.AriseSans

@Composable
fun StatusScreen(
    uiState: AriseUiState,
    onToggleQuest: (DailyQuestEntity) -> Unit,
    onEditQuest: (DailyQuestEntity) -> Unit,
    onAddQuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = uiState.status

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
                    text = "ARISE OS",
                    fontFamily = AriseMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.2.sp,
                    color = AriseColors.TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = uiState.todayKey,
                    fontFamily = AriseMono,
                    fontSize = 11.sp,
                    color = AriseColors.TextMuted
                )
            }
        }

        // Hero Status Card
        item {
            AriseCard(contentPadding = 20.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CURRENT RANK",
                            fontFamily = AriseMono,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            color = AriseColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = status.rank.label,
                            fontFamily = AriseMono,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = AriseColors.TextPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "OVERALL",
                            fontFamily = AriseMono,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            color = AriseColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${status.overallPercent}%",
                            fontFamily = AriseMono,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = AriseColors.AccentWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                MinimalProgressBar(
                    progress = status.rankProgress,
                    height = 5.dp,
                    fillColor = AriseColors.AccentIce
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (status.nextRank != null) {
                            "${status.xpToNextRank} XP TO ${status.nextRank.label}"
                        } else {
                            "MAX RANK REACHED"
                        },
                        fontFamily = AriseMono,
                        fontSize = 10.sp,
                        color = AriseColors.TextSecondary
                    )
                    Text(
                        text = "${status.totalXp} XP",
                        fontFamily = AriseMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = AriseColors.TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = AriseColors.Border, thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    MetricBlock(
                        label = "LEVEL",
                        value = "LV.${status.level}",
                        modifier = Modifier.weight(1f)
                    )
                    MetricBlock(
                        label = "STREAK",
                        value = "${status.currentStreak}D",
                        modifier = Modifier.weight(1f)
                    )
                    MetricBlock(
                        label = "TODAY",
                        value = "${status.completedToday}/${status.totalQuestsToday}",
                        valueColor = if (status.totalQuestsToday > 0 && status.completedToday == status.totalQuestsToday) {
                            AriseColors.AccentIce
                        } else {
                            AriseColors.TextPrimary
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5 Pillars Section
        item {
            SectionHeader(
                title = "Core Pillars",
                trailingMono = "5 STATS"
            )
            Spacer(modifier = Modifier.height(10.dp))
            AriseCard(contentPadding = 14.dp) {
                status.pillarStats.forEachIndexed { index, stat ->
                    PillarRow(stat = stat)
                    if (index < status.pillarStats.lastIndex) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        // Today's Quests Header
        item {
            SectionHeader(
                title = "Today's Quests",
                trailingContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable(onClick = onAddQuest)
                            .padding(vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Add daily quest",
                            tint = AriseColors.AccentIce,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "ADD",
                            fontFamily = AriseMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = AriseColors.AccentIce
                        )
                    }
                }
            )
        }

        if (uiState.dailyQuests.isEmpty()) {
            item {
                AriseCard {
                    Text(
                        text = "No daily quests yet. Tap ADD to create your first recurring habit.",
                        fontFamily = AriseSans,
                        fontSize = 13.sp,
                        color = AriseColors.TextSecondary
                    )
                }
            }
        } else {
            items(uiState.dailyQuests, key = { it.entity.id }) { item ->
                DailyQuestRowCard(
                    item = item,
                    onToggle = { onToggleQuest(item.entity) },
                    onEdit = { onEditQuest(item.entity) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MetricBlock(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = AriseColors.TextPrimary
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontFamily = AriseMono,
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            color = AriseColors.TextMuted
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            fontFamily = AriseMono,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
private fun PillarRow(stat: PillarStat) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = pillarIcon(stat.pillar),
                contentDescription = stat.pillar.displayName,
                tint = AriseColors.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stat.pillar.displayName,
                fontFamily = AriseSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = AriseColors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "LV.${stat.level}",
                fontFamily = AriseMono,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AriseColors.TextPrimary
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "${stat.totalXp} XP",
                fontFamily = AriseMono,
                fontSize = 11.sp,
                color = AriseColors.TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        MinimalProgressBar(
            progress = stat.levelProgress,
            height = 4.dp,
            fillColor = if (stat.completedTodayCount > 0 && stat.completedTodayCount == stat.totalDailyCount) {
                AriseColors.AccentIce
            } else {
                AriseColors.AccentWhite
            }
        )
    }
}

@Composable
private fun DailyQuestRowCard(
    item: DailyQuestItemUi,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {
    AriseCard(
        contentPadding = 14.dp,
        borderColor = if (item.isCompletedToday) AriseColors.BorderStrong else AriseColors.Border,
        modifier = Modifier.clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MinimalCheckbox(
                checked = item.isCompletedToday,
                onToggle = onToggle,
                activeBorderColor = AriseColors.BorderStrong
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.entity.title,
                    fontFamily = AriseSans,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (item.isCompletedToday) AriseColors.TextSecondary else AriseColors.TextPrimary,
                    textDecoration = if (item.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${item.entity.pillar.shortCode}  /  ${item.countLast30Days}/30D",
                        fontFamily = AriseMono,
                        fontSize = 10.sp,
                        letterSpacing = 0.6.sp,
                        color = AriseColors.TextMuted
                    )
                    if (item.entity.note.isNotBlank()) {
                        Text(
                            text = "  /  ",
                            fontFamily = AriseMono,
                            fontSize = 10.sp,
                            color = AriseColors.TextMuted
                        )
                        Text(
                            text = item.entity.note,
                            fontFamily = AriseSans,
                            fontSize = 11.sp,
                            color = AriseColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            XpBadge(
                xp = item.entity.xpReward,
                highlighted = item.isCompletedToday
            )
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit quest",
                    tint = AriseColors.TextMuted,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
