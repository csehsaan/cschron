/*
 * Copyright (c) 2026 Nishant Mishra
 *
 * This file is part of Tomato - a minimalist pomodoro timer for Android.
 *
 * Tomato is free software: you can redistribute it and/or modify it under the terms of the GNU
 * General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * Tomato is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even
 * the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General
 * Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with Tomato.
 * If not, see <https://www.gnu.org/licenses/>.
 */

package org.nsh07.pomodoro.ui.statsScreen.viewModel

import androidx.compose.animation.core.spring
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.util.fastMaxBy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patrykandpatrick.vico.compose.cartesian.AutoScrollCondition
import com.patrykandpatrick.vico.compose.cartesian.Scroll
import com.patrykandpatrick.vico.compose.cartesian.VicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.VicoZoomState
import com.patrykandpatrick.vico.compose.cartesian.Zoom
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.columnModel
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.nsh07.pomodoro.data.Stat
import org.nsh07.pomodoro.data.StatRepository
import org.nsh07.pomodoro.data.StateRepository
import org.nsh07.pomodoro.data.Topic
import org.nsh07.pomodoro.data.TopicRepository
import org.nsh07.pomodoro.di.AppInfo
import org.nsh07.pomodoro.ui.Screen
import org.nsh07.pomodoro.ui.settingsScreen.screens.sampleTopics
import org.nsh07.pomodoro.utils.OS
import org.nsh07.pomodoro.utils.currentOS
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** A chart's scroll offset, as a fraction of its maximum, and its zoom factor. */
data class ChartViewport(val scrollFraction: Float = 1f, val zoom: Float = 0f)

/** Per-topic summary displayed in the "Topics stats" card on the Overall stats page. */
data class TopicStatSummary(
    val topic: Topic,
    val totalFocusMillis: Long,
    val streakDays: Int
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val statRepository: StatRepository,
    private val topicRepository: TopicRepository,
    private val stateRepository: StateRepository,
    private val appInfo: AppInfo,
) : ViewModel() {
    val backStack = mutableStateListOf<Screen.Stats>(Screen.Stats.Main)

    val allTopics: StateFlow<List<Topic>> = topicRepository
        .getAllTopics()
        .map { it.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { t -> t.name }) }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTopic = MutableStateFlow<Topic?>(null)
    val selectedTopic: StateFlow<Topic?> = _selectedTopic.asStateFlow()

    fun selectTopic(topic: Topic?) {
        _selectedTopic.value = topic
        // Two-way sync: also switch the active timer topic when no session is running
        if (!stateRepository.timerState.value.sessionActive) {
            val targetTopic = topic ?: allTopics.value.firstOrNull { it.id == Topic.DEFAULT_TOPIC_ID }
                ?: Topic.defaultTopic
            viewModelScope.launch {
                stateRepository.setTopic(targetTopic)
            }
        }
    }

    init {
        // Sync active timer topic to Stats automatically when the user switches topics on the home screen
        viewModelScope.launch {
            stateRepository.currentTopic.collect { activeTopic ->
                _selectedTopic.value = if (activeTopic.id == Topic.DEFAULT_TOPIC_ID) null else activeTopic
            }
        }
    }

    /**
     * For the main screen only, the detail screens build their own. Two `CartesianChartHost`s
     * sharing one state object invalidate each other every frame for as long as both are composed,
     * as each writes width-derived values into it from its draw phase and reads them back there.
     */
    val summaryChartScrollStates = List(3) {
        VicoScrollState(
            scrollEnabled = true,
            initialScroll = Scroll.Absolute.End,
            autoScroll = Scroll.Absolute.End,
            autoScrollCondition = AutoScrollCondition.OnModelGrowth,
            autoScrollAnimationSpec = spring(0.8f, 380f)
        )
    }

    val summaryChartZoomStates = List(3) {
        VicoZoomState(
            zoomEnabled = currentOS == OS.ANDROID,
            initialZoom = Zoom.fixed(),
            minZoom = Zoom.min(Zoom.Content, Zoom.fixed()),
            maxZoom = Zoom.max(Zoom.fixed(10f), Zoom.Content)
        )
    }

    var summaryChartViewport = ChartViewport()
        private set

    fun captureSummaryChartViewport(screen: Screen.Stats) {
        val index = when (screen) {
            Screen.Stats.LastWeek -> 0
            Screen.Stats.LastMonth -> 1
            Screen.Stats.LastYear -> 2
            Screen.Stats.Main -> return
        }
        val scrollState = summaryChartScrollStates[index]
        val maxValue = scrollState.maxValue
        summaryChartViewport = ChartViewport(
            // A fraction because the detail chart is a different width
            scrollFraction = if (maxValue > 0f) (scrollState.value / maxValue).coerceIn(0f, 1f)
            else 1f,
            zoom = summaryChartZoomStates[index].value
        )
    }

    val lastWeekChartProducer = CartesianChartModelProducer()
    val lastWeekXLabelKey = ExtraStore.Key<List<String>>()

    val lastMonthChartProducer = CartesianChartModelProducer()
    val lastMonthXLabelKey = ExtraStore.Key<List<String>>()

    val lastYearChartProducer = CartesianChartModelProducer()
    val lastYearXLabelKey = ExtraStore.Key<List<String>>()

    private val yearDayFormatter = DateTimeFormatter.ofPattern("d MMM")

    val overallTodayFocus: StateFlow<Long> = statRepository
        .getTodayStat()
        .map { it?.totalFocusTime() ?: 0L }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )

    val todayStat = _selectedTopic
        .flatMapLatest { topic ->
            if (topic == null || topic.id == Topic.DEFAULT_TOPIC_ID) {
                statRepository.getTodayStat()
            } else {
                statRepository.getStatByTopic(LocalDate.now(), topic.id)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allTimeTotalFocus = _selectedTopic
        .flatMapLatest { topic ->
            if (topic == null || topic.id == Topic.DEFAULT_TOPIC_ID) {
                statRepository.getAllTimeTotalFocusTime()
            } else {
                statRepository.getAllTimeTotalFocusTimeByTopic(topic.id)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val lastWeekStatsFlow = _selectedTopic
        .flatMapLatest { topic ->
            if (topic == null || topic.id == Topic.DEFAULT_TOPIC_ID) {
                statRepository.getLastNDaysStats(7)
            } else {
                statRepository.getLastNDaysStatsByTopic(7, topic.id)
            }
        }
        .filter { it.isNotEmpty() }
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5000), replay = 1)
    private val lastMonthStatsFlow = _selectedTopic
        .flatMapLatest { topic ->
            if (topic == null || topic.id == Topic.DEFAULT_TOPIC_ID) {
                statRepository.getLastNDaysStats(31)
            } else {
                statRepository.getLastNDaysStatsByTopic(31, topic.id)
            }
        }
        .filter { it.isNotEmpty() }
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5000), replay = 1)
    private val lastYearStatsFlow = _selectedTopic
        .flatMapLatest { topic ->
            if (topic == null || topic.id == Topic.DEFAULT_TOPIC_ID) {
                statRepository.getLastNDaysStats(365)
            } else {
                statRepository.getLastNDaysStatsByTopic(365, topic.id)
            }
        }
        .filter { it.isNotEmpty() }
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    val lastWeekTotalFocus: StateFlow<Long> = lastWeekStatsFlow
        .map { list -> list.sumOf { it.totalFocusTime() } }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val lastMonthTotalFocus: StateFlow<Long> = lastMonthStatsFlow
        .map { list -> list.sumOf { it.totalFocusTime() } }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val lastYearTotalFocus: StateFlow<Long> = lastYearStatsFlow
        .map { list -> list.sumOf { it.totalFocusTime() } }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    init {
        viewModelScope.launch(Dispatchers.Default) {
            lastWeekStatsFlow.collect { list ->
                val reversed = list.reversed()
                val keys = reversed.map {
                    it.date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())
                }
                val values = reversed.map { it.totalFocusTime() }

                lastWeekChartProducer.runTransaction {
                    columnModel { series(values) }
                    extras { it[lastWeekXLabelKey] = keys }
                }
            }
        }

        viewModelScope.launch(Dispatchers.Default) {
            lastMonthStatsFlow.collect { list ->
                val reversed = list.reversed()
                val keys = reversed.map { it.date.dayOfMonth.toString() }
                val values = reversed.map { it.totalFocusTime() }

                lastMonthChartProducer.runTransaction {
                    columnModel { series(values) }
                    extras { it[lastMonthXLabelKey] = keys }
                }
            }
        }

        viewModelScope.launch(Dispatchers.Default) {
            lastYearStatsFlow.collect { list ->
                val reversed = list.reversed()
                val keys = reversed.map { it.date.format(yearDayFormatter) }
                val values = reversed.map { it.totalFocusTime() }

                lastYearChartProducer.runTransaction {
                    lineModel { series(values) }
                    extras { it[lastYearXLabelKey] = keys }
                }
            }
        }
    }

    val lastYearMaxFocus: StateFlow<Long> = lastYearStatsFlow
        .map { list ->
            list.fastMaxBy { it.totalFocusTime() }?.totalFocusTime() ?: Long.MAX_VALUE
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Long.MAX_VALUE
        )

    val currentStreakDays: StateFlow<Int> = lastYearStatsFlow
        .map { list ->
            val activeDates = list
                .filter { it.totalFocusTime() > 0L }
                .map { it.date }
                .toSet()
            var streak = 0
            var cursor = LocalDate.now()
            if (cursor !in activeDates) {
                cursor = cursor.minusDays(1)
            }
            while (cursor in activeDates) {
                streak++
                cursor = cursor.minusDays(1)
            }
            streak
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val topicStatsSummaries: StateFlow<List<TopicStatSummary>> = combine(
        allTopics,
        statRepository.getAllTimeFocusTimeByTopic(),
        statRepository.getLastNDaysTopicStats(365)
    ) { topics, totals, dailyTopicStats ->
        val totalsByTopic = totals.associateBy({ it.topicId }, { it.focusTime })
        val statsByTopic = dailyTopicStats.groupBy { it.topicId }
        val today = LocalDate.now()

        topics
            .filter { it.id != Topic.DEFAULT_TOPIC_ID }
            .map { topic ->
                val activeDates = statsByTopic[topic.id]
                    .orEmpty()
                    .filter { it.totalFocusTime() > 0L }
                    .map { it.date }
                    .toSet()
                var streak = 0
                var cursor = today
                if (cursor !in activeDates) {
                    cursor = cursor.minusDays(1)
                }
                while (cursor in activeDates) {
                    streak++
                    cursor = cursor.minusDays(1)
                }
                TopicStatSummary(
                    topic = topic,
                    totalFocusMillis = totalsByTopic[topic.id] ?: 0L,
                    streakDays = streak
                )
            }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getTopicCalendarData(topicId: Long) =
        statRepository.getLastNDaysStatsByTopic(31, topicId)
            .map { list ->
                if (list.isEmpty()) emptyList()
                else {
                    val reversedList = list.reversed()
                    buildList {
                        repeat(reversedList.first().date.dayOfWeek.value - DayOfWeek.MONDAY.value) {
                            add(null)
                        }
                        addAll(reversedList)
                    }
                }
            }
            .flowOn(Dispatchers.Default)

    val lastWeekFocusHistoryValues: StateFlow<List<Pair<String, List<Long>>>> =
        lastWeekStatsFlow
            .map { value ->
                value.reversed().map {
                    Pair(
                        it.date.dayOfWeek.getDisplayName(
                            TextStyle.NARROW,
                            Locale.getDefault()
                        ),
                        listOf(it.focusTimeQ1, it.focusTimeQ2, it.focusTimeQ3, it.focusTimeQ4)
                    )
                }
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val lastWeekFocusBreakdownValues: StateFlow<Pair<List<Long>, Long>> =
        _selectedTopic
            .flatMapLatest { topic ->
                if (topic == null || topic.id == Topic.DEFAULT_TOPIC_ID) {
                    statRepository.getLastNDaysAverageFocusTimes(7)
                } else {
                    statRepository.getLastNDaysAvgStatsByTopic(7, topic.id)
                }
            }
            .map {
                Pair(
                    listOf(
                        it?.focusTimeQ1 ?: 0L,
                        it?.focusTimeQ2 ?: 0L,
                        it?.focusTimeQ3 ?: 0L,
                        it?.focusTimeQ4 ?: 0L
                    ),
                    it?.breakTime ?: 0L
                )
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = Pair(listOf(0L, 0L, 0L, 0L), 0L)
            )

    val lastMonthCalendarData: StateFlow<List<Stat?>> =
        lastMonthStatsFlow
            .map { list ->
                val reversedList = list.reversed()
                buildList {
                    repeat(reversedList.first().date.dayOfWeek.value - DayOfWeek.MONDAY.value) {
                        add(null)
                    }
                    addAll(reversedList)
                }
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val lastMonthFocusBreakdownValues: StateFlow<Pair<List<Long>, Long>> =
        _selectedTopic
            .flatMapLatest { topic ->
                if (topic == null || topic.id == Topic.DEFAULT_TOPIC_ID) {
                    statRepository.getLastNDaysAverageFocusTimes(30)
                } else {
                    statRepository.getLastNDaysAvgStatsByTopic(30, topic.id)
                }
            }
            .map {
                Pair(
                    listOf(
                        it?.focusTimeQ1 ?: 0L,
                        it?.focusTimeQ2 ?: 0L,
                        it?.focusTimeQ3 ?: 0L,
                        it?.focusTimeQ4 ?: 0L
                    ),
                    it?.breakTime ?: 0L
                )
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = Pair(listOf(0L, 0L, 0L, 0L), 0L)
            )

    val lastYearFocusHeatmapData: StateFlow<List<Stat?>> =
        lastYearStatsFlow
            .map { list ->
                val reversedList = list.reversed()
                buildList {
                    repeat(reversedList.first().date.dayOfWeek.value - DayOfWeek.MONDAY.value) {
                        add(null)
                    }
                    reversedList.indices.forEach {
                        if (it > 0 && reversedList[it].date.month != reversedList[it - 1].date.month) {
                            repeat(7) { add(null) }
                        }
                        add(reversedList[it])
                    }
                }
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val lastYearFocusBreakdownValues: StateFlow<Pair<List<Long>, Long>> =
        _selectedTopic
            .flatMapLatest { topic ->
                if (topic == null || topic.id == Topic.DEFAULT_TOPIC_ID) {
                    statRepository.getLastNDaysAverageFocusTimes(365)
                } else {
                    statRepository.getLastNDaysAvgStatsByTopic(365, topic.id)
                }
            }
            .map {
                Pair(
                    listOf(
                        it?.focusTimeQ1 ?: 0L,
                        it?.focusTimeQ2 ?: 0L,
                        it?.focusTimeQ3 ?: 0L,
                        it?.focusTimeQ4 ?: 0L
                    ),
                    it?.breakTime ?: 0L
                )
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = Pair(listOf(0L, 0L, 0L, 0L), 0L)
            )

    private fun currentQuarterOfDay(): Int {
        val currentSecond = LocalTime.now().toSecondOfDay()
        val secondsInDay = 24 * 60 * 60
        return when (currentSecond) {
            in 0 until (secondsInDay / 4) -> 1
            in (secondsInDay / 4) until (secondsInDay / 2) -> 2
            in (secondsInDay / 2) until (3 * secondsInDay / 4) -> 3
            else -> 4
        }
    }

    /**
     * Applies a manual focus edit so it behaves just like real timer data:
     * - Added time is recorded into the current quarter of the day (Q1: 00-06, Q2: 06-12, Q3: 12-18, Q4: 18-24).
     * - Earlier quarters' real recorded timestamps remain intact.
     * - Reduced time is subtracted from the latest active quarters down to 0.
     */
    private fun applyFocusToQuarters(existing: Stat?, newTotalMillis: Long): List<Long> {
        val target = newTotalMillis.coerceAtLeast(0L)
        val q = mutableListOf(
            existing?.focusTimeQ1 ?: 0L,
            existing?.focusTimeQ2 ?: 0L,
            existing?.focusTimeQ3 ?: 0L,
            existing?.focusTimeQ4 ?: 0L
        )
        val currentTotal = q.sum()
        val delta = target - currentTotal
        val quarterIdx = (currentQuarterOfDay() - 1).coerceIn(0, 3)

        when {
            target == 0L -> return listOf(0L, 0L, 0L, 0L)
            delta > 0L -> {
                q[quarterIdx] = q[quarterIdx] + delta
            }
            delta < 0L -> {
                var toRemove = -delta
                // Remove from current quarter first, then newest -> oldest
                val order = listOf(quarterIdx, 3, 2, 1, 0).distinct()
                for (i in order) {
                    if (toRemove <= 0L) break
                    val take = minOf(q[i], toRemove)
                    q[i] -= take
                    toRemove -= take
                }
            }
        }
        return q
    }

    fun addTodayFocusTime(deltaMillis: Long, targetQuarter: Int? = null) {
        if (deltaMillis <= 0L) return
        viewModelScope.launch(Dispatchers.IO) {
            val validTopicId = _selectedTopic.value?.id?.takeIf { it > 0L }
                ?: Topic.DEFAULT_TOPIC_ID
            if (targetQuarter in 1..4) {
                val current = todayStat.value
                val q1 = (current?.focusTimeQ1 ?: 0L) + if (targetQuarter == 1) deltaMillis else 0L
                val q2 = (current?.focusTimeQ2 ?: 0L) + if (targetQuarter == 2) deltaMillis else 0L
                val q3 = (current?.focusTimeQ3 ?: 0L) + if (targetQuarter == 3) deltaMillis else 0L
                val q4 = (current?.focusTimeQ4 ?: 0L) + if (targetQuarter == 4) deltaMillis else 0L
                statRepository.replaceStat(
                    Stat(
                        date = LocalDate.now(),
                        topicId = validTopicId,
                        focusTimeQ1 = q1,
                        focusTimeQ2 = q2,
                        focusTimeQ3 = q3,
                        focusTimeQ4 = q4,
                        breakTime = current?.breakTime ?: 0L
                    )
                )
            } else {
                statRepository.addFocusTime(topicId = validTopicId, focusTime = deltaMillis)
            }
        }
    }

    fun updateTodayFocusTime(totalMillis: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = todayStat.value
            val validTopicId = _selectedTopic.value?.id?.takeIf { it > 0L }
                ?: current?.topicId?.takeIf { it > 0L }
                ?: Topic.DEFAULT_TOPIC_ID
            val quarters = applyFocusToQuarters(current, totalMillis)
            statRepository.replaceStat(
                Stat(
                    date = LocalDate.now(),
                    topicId = validTopicId,
                    focusTimeQ1 = quarters[0],
                    focusTimeQ2 = quarters[1],
                    focusTimeQ3 = quarters[2],
                    focusTimeQ4 = quarters[3],
                    breakTime = current?.breakTime ?: 0L
                )
            )
        }
    }

    fun updateTodayBreakTime(totalMillis: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = todayStat.value
            val validTopicId = _selectedTopic.value?.id?.takeIf { it > 0L }
                ?: current?.topicId?.takeIf { it > 0L }
                ?: Topic.DEFAULT_TOPIC_ID
            statRepository.replaceStat(
                Stat(
                    date = LocalDate.now(),
                    topicId = validTopicId,
                    focusTimeQ1 = current?.focusTimeQ1 ?: 0L,
                    focusTimeQ2 = current?.focusTimeQ2 ?: 0L,
                    focusTimeQ3 = current?.focusTimeQ3 ?: 0L,
                    focusTimeQ4 = current?.focusTimeQ4 ?: 0L,
                    breakTime = totalMillis
                )
            )
        }
    }

    fun updateDateFocusTime(date: LocalDate, existingStat: Stat?, totalMillis: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val validTopicId = _selectedTopic.value?.id?.takeIf { it > 0L }
                ?: existingStat?.topicId?.takeIf { it > 0L }
                ?: Topic.DEFAULT_TOPIC_ID
            val quarters = applyFocusToQuarters(existingStat, totalMillis)
            statRepository.replaceStat(
                Stat(
                    date = date,
                    topicId = validTopicId,
                    focusTimeQ1 = quarters[0],
                    focusTimeQ2 = quarters[1],
                    focusTimeQ3 = quarters[2],
                    focusTimeQ4 = quarters[3],
                    breakTime = existingStat?.breakTime ?: 0L
                )
            )
        }
    }

    fun generateSampleData() {
        if (appInfo.debug) {
            viewModelScope.launch {
                sampleTopics.take(5).forEach { topic ->
                    topicRepository.insertTopic(topic)

                    val today = LocalDate.now().plusDays(1)
                    var it = today.minusDays(365)

                    while (it.isBefore(today)) {
                        if ((0..10).random() > 2) {
                            statRepository.replaceStat(
                                Stat(
                                    it,
                                    topic.id,
                                    (0..30 * 60 * 1000L).random(),
                                    (1 * 60 * 60 * 1000L..3 * 60 * 60 * 1000L).random(),
                                    (0..3 * 60 * 60 * 1000L).random(),
                                    (0..1 * 60 * 60 * 1000L).random(),
                                    (0..100 * 60 * 1000L).random()
                                )
                            )
                        }
                        it = it.plusDays(1)
                    }
                }
            }
        }
    }
}