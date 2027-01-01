/*
 * Copyright (c) 2027 CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.nsh07.pomodoro.MainActivity
import org.nsh07.pomodoro.data.StatRepository
import org.nsh07.pomodoro.data.Topic
import org.nsh07.pomodoro.data.TopicRepository

private data class TopicTrackerRowData(
    val topicId: Long,
    val name: String,
    val color: androidx.compose.ui.graphics.Color,
    val todayMinutes: Long
)

class TopicTrackerAppWidget : GlanceAppWidget(), KoinComponent {
    private val topicRepository: TopicRepository by inject()
    private val statRepository: StatRepository by inject()

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(180.dp, 180.dp),
            DpSize(280.dp, 120.dp),
            DpSize(360.dp, 180.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val topics = topicRepository.getAllTopics().first()
            .filter { it.id != Topic.DEFAULT_TOPIC_ID }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        val todayStats = statRepository.getTodayStatsByTopic().first()
            .associateBy({ it.topicId }, { it.totalFocusTime() / 60_000L })

        val rows = topics.map { topic ->
            TopicTrackerRowData(
                topicId = topic.id,
                name = topic.name,
                color = topic.color,
                todayMinutes = todayStats[topic.id] ?: 0L
            )
        }

        provideContent {
            GlanceTheme {
                TopicTrackerContent(rows = rows)
            }
        }
    }
}

@Composable
private fun TopicTrackerContent(rows: List<TopicTrackerRowData>) {
    val size = LocalSize.current
    val isWide = size.width >= 260.dp

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(GlanceTheme.colors.surface)
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = GlanceModifier.fillMaxWidth()
        ) {
            Text(
                text = if (isWide) "Topic Tracker (Today)" else "Topic Tracker",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.defaultWeight()
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = GlanceModifier
                    .cornerRadius(10.dp)
                    .background(GlanceTheme.colors.secondaryContainer)
                    .clickable(actionRunCallback<UndoLastTopicFocusAction>())
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Undo",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        Spacer(GlanceModifier.height(8.dp))

        if (rows.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = GlanceModifier.fillMaxSize()
            ) {
                Text(
                    text = "Add a topic in CSchron",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                )
            }
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                items(rows) { row ->
                    if (isWide) {
                        WideTopicRow(row)
                    } else {
                        CompactTopicRow(row)
                    }
                    Spacer(GlanceModifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun WideTopicRow(row: TopicTrackerRowData) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(14.dp)
            .background(GlanceTheme.colors.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Box(
            modifier = GlanceModifier
                .width(10.dp)
                .height(10.dp)
                .cornerRadius(5.dp)
                .background(ColorProvider(row.color))
        ) {}
        Spacer(GlanceModifier.width(8.dp))
        Text(
            text = row.name,
            maxLines = 1,
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            ),
            modifier = GlanceModifier
                .defaultWeight()
                .clickable(actionStartActivity<MainActivity>())
        )
        Spacer(GlanceModifier.width(6.dp))
        Text(
            text = formatMinutes(row.todayMinutes),
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(GlanceModifier.width(8.dp))
        QuickAddChip(row.topicId, 15)
        Spacer(GlanceModifier.width(4.dp))
        QuickAddChip(row.topicId, 25)
        Spacer(GlanceModifier.width(4.dp))
        QuickAddChip(row.topicId, 30)
    }
}

@Composable
private fun CompactTopicRow(row: TopicTrackerRowData) {
    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(14.dp)
            .background(GlanceTheme.colors.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = GlanceModifier.fillMaxWidth()
        ) {
            Box(
                modifier = GlanceModifier
                    .width(9.dp)
                    .height(9.dp)
                    .cornerRadius(5.dp)
                    .background(ColorProvider(row.color))
            ) {}
            Spacer(GlanceModifier.width(6.dp))
            Text(
                text = row.name,
                maxLines = 1,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity<MainActivity>())
            )
            Text(
                text = formatMinutes(row.todayMinutes),
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(GlanceModifier.height(6.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            QuickAddChip(row.topicId, 15, GlanceModifier.defaultWeight())
            Spacer(GlanceModifier.width(4.dp))
            QuickAddChip(row.topicId, 25, GlanceModifier.defaultWeight())
            Spacer(GlanceModifier.width(4.dp))
            QuickAddChip(row.topicId, 30, GlanceModifier.defaultWeight())
        }
    }
}

@Composable
private fun QuickAddChip(
    topicId: Long,
    minutes: Int,
    modifier: GlanceModifier = GlanceModifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .cornerRadius(10.dp)
            .background(GlanceTheme.colors.primaryContainer)
            .clickable(
                actionRunCallback<AddTopicFocusAction>(
                    actionParametersOf(
                        AddTopicFocusAction.TOPIC_ID_KEY to topicId,
                        AddTopicFocusAction.MINUTES_KEY to minutes
                    )
                )
            )
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(
            text = "+$minutes",
            style = TextStyle(
                color = GlanceTheme.colors.onPrimaryContainer,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

private fun formatMinutes(totalMinutes: Long): String {
    val h = totalMinutes / 60L
    val m = totalMinutes % 60L
    return "${h}h ${m}m"
}
