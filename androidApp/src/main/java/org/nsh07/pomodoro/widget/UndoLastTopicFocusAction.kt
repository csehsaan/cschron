/*
 * Copyright (c) 2027 CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.nsh07.pomodoro.data.Stat
import org.nsh07.pomodoro.data.StatRepository
import java.time.LocalDate

class UndoLastTopicFocusAction : ActionCallback, KoinComponent {
    private val statRepository: StatRepository by inject()

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val topicId = prefs.getLong(KEY_LAST_TOPIC_ID, -1L)
        val minutes = prefs.getInt(KEY_LAST_MINUTES, 0)
        if (topicId <= 0L || minutes <= 0) return

        val today = LocalDate.now()
        val existing = statRepository.getStatByTopic(today, topicId).first() ?: return

        var toRemove = minutes * 60_000L
        val q = mutableListOf(
            existing.focusTimeQ1,
            existing.focusTimeQ2,
            existing.focusTimeQ3,
            existing.focusTimeQ4
        )
        for (i in 3 downTo 0) {
            if (toRemove <= 0L) break
            val take = minOf(q[i], toRemove)
            q[i] -= take
            toRemove -= take
        }

        statRepository.replaceStat(
            Stat(
                date = today,
                topicId = topicId,
                focusTimeQ1 = q[0],
                focusTimeQ2 = q[1],
                focusTimeQ3 = q[2],
                focusTimeQ4 = q[3],
                breakTime = existing.breakTime
            )
        )

        prefs.edit().remove(KEY_LAST_TOPIC_ID).remove(KEY_LAST_MINUTES).apply()

        TopicTrackerAppWidget().update(context, glanceId)
        QuickFocusAppWidget().updateAll(context)
        TodayAppWidget().updateAll(context)
    }

    companion object {
        const val PREFS_NAME = "cschron_widget_prefs"
        const val KEY_LAST_TOPIC_ID = "last_topic_id"
        const val KEY_LAST_MINUTES = "last_minutes"
    }
}
