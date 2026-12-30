/*
 * Copyright (c) 2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.ui.statsScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.nsh07.pomodoro.data.Stat
import org.nsh07.pomodoro.ui.statsScreen.viewModel.TopicStatSummary
import org.nsh07.pomodoro.ui.theme.LocalAppFonts
import org.nsh07.pomodoro.ui.theme.SeededTheme
import org.nsh07.pomodoro.utils.millisecondsToHoursMinutes

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TopicCalendarBottomSheet(
    summary: TopicStatSummary,
    calendarData: List<Stat?>,
    minutesFormat: String,
    hoursMinutesFormat: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val daysUsedCount = remember(calendarData) {
        calendarData.count { (it?.totalFocusTime() ?: 0L) > 0L }
    }
    val rankList = remember { listOf(0, 1, 2, 3) }

    SeededTheme(seedColor = summary.topic.color) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() },
            containerColor = colorScheme.surfaceContainerLow,
            shape = shapes.extraLarge
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                color = colorScheme.primary,
                                shape = MaterialShapes.Cookie7Sided.toShape()
                            )
                    ) {
                        Text(
                            text = summary.streakDays.toString(),
                            style = typography.labelLarge,
                            color = colorScheme.onPrimary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.topic.name,
                            style = typography.headlineSmall,
                            fontFamily = LocalAppFonts.current.topBarTitle,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "$daysUsedCount days active • ${millisecondsToHoursMinutes(summary.totalFocusMillis, hoursMinutesFormat)} total",
                            style = typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                FocusHistoryCalendar(
                    data = calendarData,
                    averageRankList = rankList,
                    minutesFormat = minutesFormat,
                    hoursMinutesFormat = hoursMinutesFormat
                )
            }
        }
    }
}
