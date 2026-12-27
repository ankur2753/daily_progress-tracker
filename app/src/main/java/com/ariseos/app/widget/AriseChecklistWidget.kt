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
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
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
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.ariseos.app.MainActivity
import com.ariseos.app.R
import com.ariseos.app.data.db.AriseDatabase
import com.ariseos.app.data.repository.AriseRepository
import com.ariseos.app.data.repository.ChecklistWidgetQuestItem
import com.ariseos.app.data.repository.ChecklistWidgetSnapshot
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class AriseChecklistWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(COMPACT_SIZE, EXPANDED_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appContext = context.applicationContext
        val db = AriseDatabase.getInstance(appContext)
        val repository = AriseRepository(appContext, db)
        val initialSnapshot = runCatching {
            repository.readChecklistSnapshot()
        }.getOrElse {
            ChecklistWidgetSnapshot(emptyList(), 0, 0)
        }

        val liveSnapshotFlow = combine(
            db.dailyQuestDao().observeActiveQuests(),
            db.questLogDao().observeAllLogs()
        ) { quests, logs ->
            val todayKey = LocalDate.now().toString()
            val completedIds = logs.asSequence()
                .filter { it.dateKey == todayKey }
                .map { it.questId }
                .toSet()
            val items = quests.map { q ->
                ChecklistWidgetQuestItem(
                    quest = q,
                    isCompletedToday = q.id in completedIds
                )
            }
            ChecklistWidgetSnapshot(
                items = items,
                completedCount = items.count { it.isCompletedToday },
                totalCount = items.size
            )
        }

        provideContent {
            // Observe state pref so explicit widget syncs always trigger recomposition.
            val prefs = currentState<Preferences>()
            val syncTick = prefs[LastSyncKey] ?: 0L
            val snapshot by remember(syncTick) { liveSnapshotFlow }
                .collectAsState(initial = initialSnapshot)
            ChecklistWidgetContent(snapshot)
        }
    }

    @Composable
    private fun ChecklistWidgetContent(snapshot: ChecklistWidgetSnapshot) {
        val progress = if (snapshot.totalCount == 0) 0f else {
            snapshot.completedCount.toFloat() / snapshot.totalCount.toFloat()
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_bg))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Header - tapping opens app
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Text(
                    text = "DAILY QUESTS",
                    style = TextStyle(
                        color = SecondaryText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = "${snapshot.completedCount}/${snapshot.totalCount} DONE",
                    style = TextStyle(
                        color = if (snapshot.totalCount > 0 && snapshot.completedCount == snapshot.totalCount) {
                            IceAccent
                        } else {
                            PrimaryText
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(7.dp))

            LinearProgressIndicator(
                progress = progress.coerceIn(0f, 1f),
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = if (snapshot.totalCount > 0 && snapshot.completedCount == snapshot.totalCount) {
                    IceAccent
                } else {
                    AccentWhite
                },
                backgroundColor = TrackColor
            )

            Spacer(modifier = GlanceModifier.height(8.dp))

            if (snapshot.items.isEmpty()) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .clickable(actionStartActivity<MainActivity>()),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                ) {
                    Text(
                        text = "No daily quests yet. Tap to open.",
                        style = TextStyle(
                            color = SecondaryText,
                            fontSize = 11.sp
                        )
                    )
                }
            } else {
                LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                    // Encode completion state in itemId so launcher RemoteViews
                    // immediately redraws the checkmark and strikethrough on toggle.
                    items(
                        items = snapshot.items,
                        itemId = { item -> (item.quest.id shl 1) or if (item.isCompletedToday) 1L else 0L }
                    ) { item ->
                        QuestChecklistRow(item)
                    }
                }
            }
        }
    }

    @Composable
    private fun QuestChecklistRow(item: ChecklistWidgetQuestItem) {
        Column(modifier = GlanceModifier.fillMaxWidth()) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(ImageProvider(R.drawable.widget_inner_card))
                    .clickable(
                        actionRunCallback<ToggleQuestAction>(
                            actionParametersOf(QuestIdKey to item.quest.id)
                        )
                    )
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Image(
                    provider = ImageProvider(
                        if (item.isCompletedToday) R.drawable.widget_check_on else R.drawable.widget_check_off
                    ),
                    contentDescription = if (item.isCompletedToday) "Done" else "Pending",
                    modifier = GlanceModifier.size(16.dp)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = item.quest.title,
                    maxLines = 1,
                    style = TextStyle(
                        color = if (item.isCompletedToday) SecondaryText else PrimaryText,
                        fontSize = 11.sp,
                        textDecoration = if (item.isCompletedToday) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                Text(
                    text = item.quest.pillar.shortCode,
                    style = TextStyle(
                        color = if (item.isCompletedToday) IceAccent else MutedText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace
                    )
                )
            }
            Spacer(modifier = GlanceModifier.height(5.dp))
        }
    }

    companion object {
        val COMPACT_SIZE = DpSize(160.dp, 120.dp)
        val EXPANDED_SIZE = DpSize(240.dp, 180.dp)
        val QuestIdKey = ActionParameters.Key<Long>("quest_id")
        val LastSyncKey = longPreferencesKey("last_sync_millis")

        private val PrimaryText = ColorProvider(Color(0xFFF5F5F5))
        private val SecondaryText = ColorProvider(Color(0xFF888888))
        private val MutedText = ColorProvider(Color(0xFF666666))
        private val AccentWhite = ColorProvider(Color(0xFFFFFFFF))
        private val IceAccent = ColorProvider(Color(0xFF60A5FA))
        private val TrackColor = ColorProvider(Color(0xFF262626))
    }
}

class ToggleQuestAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val questId = parameters[AriseChecklistWidget.QuestIdKey] ?: return
        val appContext = context.applicationContext
        val db = AriseDatabase.getInstance(appContext)
        val repository = AriseRepository(appContext, db)
        repository.toggleDailyQuestById(questId)
    }
}
