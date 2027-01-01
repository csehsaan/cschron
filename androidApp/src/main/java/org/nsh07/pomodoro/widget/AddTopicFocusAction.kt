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
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.nsh07.pomodoro.data.StatRepository

class AddTopicFocusAction : ActionCallback, KoinComponent {
    private val statRepository: StatRepository by inject()

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val topicId = parameters[TOPIC_ID_KEY] ?: return
        val minutes = parameters[MINUTES_KEY] ?: return
        if (topicId <= 0L || minutes <= 0) return

        statRepository.addFocusTime(topicId = topicId, focusTime = minutes * 60_000L)

        context.getSharedPreferences(
            UndoLastTopicFocusAction.PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putLong(UndoLastTopicFocusAction.KEY_LAST_TOPIC_ID, topicId)
            .putInt(UndoLastTopicFocusAction.KEY_LAST_MINUTES, minutes)
            .apply()

        TopicTrackerAppWidget().update(context, glanceId)
        QuickFocusAppWidget().updateAll(context)
        TodayAppWidget().updateAll(context)
    }

    companion object {
        val TOPIC_ID_KEY = ActionParameters.Key<Long>("topic_id")
        val MINUTES_KEY = ActionParameters.Key<Int>("minutes")
    }
}
