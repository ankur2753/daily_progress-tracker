package com.ariseos.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.ariseos.app.MainActivity
import com.ariseos.app.R
import com.ariseos.app.data.db.AriseDatabase
import com.ariseos.app.data.model.OverallStatus
import com.ariseos.app.data.progression.ProgressionCalculator
import com.ariseos.app.data.repository.AriseRepository
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class AriseGlanceWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(COMPACT_SIZE, WIDE_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appContext = context.applicationContext
        val db = AriseDatabase.getInstance(appContext)
        val repository = AriseRepository(appContext, db)
        val initialStatus = runCatching {
            repository.readCurrentStatus()
        }.getOrElse {
            ProgressionCalculator.computeStatus(emptyList(), emptyList(), emptyList())
        }

        val liveStatusFlow = combine(
            db.dailyQuestDao().observeActiveQuests(),
            db.questLogDao().observeAllLogs(),
            db.checkpointDao().observeAllCheckpoints(),
            db.gymDao().observeSessionsWithExercises(),
            db.mealDao().observeAllMeals(),
            repository.proteinTargetFlow
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            val quests = values[0] as List<com.ariseos.app.data.model.DailyQuestEntity>
            @Suppress("UNCHECKED_CAST")
            val logs = values[1] as List<com.ariseos.app.data.model.QuestLogEntity>
            @Suppress("UNCHECKED_CAST")
            val checkpoints = values[2] as List<com.ariseos.app.data.model.CheckpointEntity>
            @Suppress("UNCHECKED_CAST")
            val gymSessions = values[3] as List<com.ariseos.app.data.db.GymSessionWithExercises>
            @Suppress("UNCHECKED_CAST")
            val meals = values[4] as List<com.ariseos.app.data.model.MealLogEntity>
            val proteinTarget = values[5] as Int
            ProgressionCalculator.computeStatus(
                quests = quests,
                logs = logs,
                checkpoints = checkpoints,
                gymSessions = gymSessions.map { it.session },
                meals = meals,
                proteinTargetG = proteinTarget,
                today = LocalDate.now()
            )
        }

        provideContent {
            val prefs = currentState<Preferences>()
            val syncTick = prefs[LastSyncKey] ?: 0L
            val status by remember(syncTick) { liveStatusFlow }
                .collectAsState(initial = initialStatus)
            val size = LocalSize.current
            if (size.width >= WIDE_SIZE.width) {
                WideWidgetContent(status)
            } else {
                CompactWidgetContent(status)
            }
        }
    }

    @Composable
    private fun WideWidgetContent(status: OverallStatus) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_bg))
                .clickable(actionStartActivity<MainActivity>())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = status.rank.label,
                        style = TextStyle(
                            color = PrimaryText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Text(
                        text = "LV.${status.level}  /  ${status.totalXp} XP",
                        style = TextStyle(
                            color = SecondaryText,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }

                Column(horizontalAlignment = Alignment.Horizontal.End) {
                    Text(
                        text = "${status.overallPercent}%",
                        style = TextStyle(
                            color = AccentWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Text(
                        text = "${status.completedToday} / ${status.totalQuestsToday} DONE",
                        style = TextStyle(
                            color = IceAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            LinearProgressIndicator(
                progress = status.overallFraction.coerceIn(0f, 1f),
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = AccentWhite,
                backgroundColor = TrackColor
            )

            Spacer(modifier = GlanceModifier.height(10.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                status.pillarStats.forEachIndexed { index, stat ->
                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .background(ImageProvider(R.drawable.widget_inner_card))
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                    ) {
                        Text(
                            text = stat.pillar.shortCode,
                            style = TextStyle(
                                color = SecondaryText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = "L${stat.level}",
                            style = TextStyle(
                                color = PrimaryText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = stat.levelProgress.coerceIn(0f, 1f),
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .height(3.dp),
                            color = if (stat.completedTodayCount > 0 && stat.completedTodayCount == stat.totalDailyCount) {
                                IceAccent
                            } else {
                                AccentWhite
                            },
                            backgroundColor = TrackColor
                        )
                    }
                    if (index < status.pillarStats.lastIndex) {
                        Spacer(modifier = GlanceModifier.width(5.dp))
                    }
                }
            }
        }
    }

    @Composable
    private fun CompactWidgetContent(status: OverallStatus) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_bg))
                .clickable(actionStartActivity<MainActivity>())
                .padding(12.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = "ARISE OS",
                style = TextStyle(
                    color = SecondaryText,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = status.rank.label,
                style = TextStyle(
                    color = PrimaryText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = "${status.overallPercent}%  /  LV.${status.level}",
                style = TextStyle(
                    color = SecondaryText,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            )
            Spacer(modifier = GlanceModifier.height(8.dp))
            LinearProgressIndicator(
                progress = status.overallFraction.coerceIn(0f, 1f),
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = AccentWhite,
                backgroundColor = TrackColor
            )
            Spacer(modifier = GlanceModifier.height(8.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = "${status.completedToday} / ${status.totalQuestsToday} DONE",
                    style = TextStyle(
                        color = IceAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace
                    )
                )
            }
        }
    }

    companion object {
        val COMPACT_SIZE = DpSize(120.dp, 110.dp)
        val WIDE_SIZE = DpSize(240.dp, 110.dp)
        val LastSyncKey = longPreferencesKey("last_sync_millis")

        private val PrimaryText = ColorProvider(Color(0xFFF5F5F5))
        private val SecondaryText = ColorProvider(Color(0xFF888888))
        private val AccentWhite = ColorProvider(Color(0xFFFFFFFF))
        private val IceAccent = ColorProvider(Color(0xFF60A5FA))
        private val TrackColor = ColorProvider(Color(0xFF262626))
    }
}
