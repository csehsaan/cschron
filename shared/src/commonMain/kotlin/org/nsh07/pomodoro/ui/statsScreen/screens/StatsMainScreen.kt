/*
 * Copyright (c) 2025-2026 Nishant Mishra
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

package org.nsh07.pomodoro.ui.statsScreen.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import com.patrykandpatrick.vico.compose.cartesian.VicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.VicoZoomState
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.nsh07.pomodoro.data.Stat
import org.nsh07.pomodoro.data.Topic
import org.nsh07.pomodoro.di.AppInfo
import org.nsh07.pomodoro.ui.Screen
import org.nsh07.pomodoro.ui.mergePaddingValues
import org.nsh07.pomodoro.ui.statsScreen.components.AggregateTotalCard
import org.nsh07.pomodoro.ui.statsScreen.components.EditStatBottomSheet
import org.nsh07.pomodoro.ui.statsScreen.components.TimeColumnChart
import org.nsh07.pomodoro.ui.statsScreen.components.TimeLineChart
import org.nsh07.pomodoro.ui.statsScreen.components.sharedBoundsReveal
import org.nsh07.pomodoro.ui.statsScreen.viewModel.TopicStatSummary
import org.nsh07.pomodoro.ui.theme.CustomColors.listItemColors
import org.nsh07.pomodoro.ui.theme.CustomColors.topBarColors
import org.nsh07.pomodoro.ui.theme.LocalAppFonts
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.bottomListItemShape
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.cardShape
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.middleListItemShape
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.topListItemShape
import org.nsh07.pomodoro.utils.millisecondsToHoursMinutes
import tomato.shared.generated.resources.Res
import tomato.shared.generated.resources.arrow_down
import tomato.shared.generated.resources.break_
import tomato.shared.generated.resources.edit
import tomato.shared.generated.resources.edit_break_time
import tomato.shared.generated.resources.edit_focus_time
import tomato.shared.generated.resources.focus
import tomato.shared.generated.resources.focus_per_day_avg
import tomato.shared.generated.resources.last_month
import tomato.shared.generated.resources.last_week
import tomato.shared.generated.resources.last_year
import tomato.shared.generated.resources.lifetime
import tomato.shared.generated.resources.query_stats
import tomato.shared.generated.resources.stats
import tomato.shared.generated.resources.today
import tomato.shared.generated.resources.total

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SharedTransitionScope.StatsMainScreen(
    chartsVisible: Boolean,
    contentPadding: PaddingValues,
    goal: Long,
    lastWeekSummaryChartModelProducer: CartesianChartModelProducer,
    lastWeekSummaryChartXLabelKey: ExtraStore.Key<List<String>>,
    lastMonthSummaryChartModelProducer: CartesianChartModelProducer,
    lastMonthSummaryChartXLabelKey: ExtraStore.Key<List<String>>,
    lastYearSummaryChartModelProducer: CartesianChartModelProducer,
    lastYearSummaryChartXLabelKey: ExtraStore.Key<List<String>>,
    todayStat: Stat?,
    allTimeTotalFocus: Long?,
    lastWeekAverageFocusTimes: List<Long>,
    lastMonthAverageFocusTimes: List<Long>,
    lastYearAverageFocusTimes: List<Long>,
    generateSampleData: () -> Unit,
    hoursMinutesFormat: String,
    hoursFormat: String,
    minutesFormat: String,
    zoomStates: List<VicoZoomState>,
    scrollStates: List<VicoScrollState>,
    onNavigate: (Screen.Stats) -> Unit,
    onEditTodayFocus: (Long) -> Unit = {},
    onEditTodayBreak: (Long) -> Unit = {},
    topics: List<Topic> = emptyList(),
    selectedTopic: Topic? = null,
    onSelectTopic: (Topic?) -> Unit = {},
    currentStreakDays: Int = 0,
    overallTodayFocus: Long = 0L,
    topicStatsSummaries: List<TopicStatSummary> = emptyList(),
    onOpenTopicCalendar: (TopicStatSummary) -> Unit = {},
    monochromeTopicPills: Boolean = false,
    monochromeTotalCards: Boolean = false,
    streakCookieAnimation: Boolean = true,
    statsCardOrder: String = "focus,break,streak,this_week,this_month,this_year,lifetime,topic_stats",
    hiddenStatsCards: String = "",
    quickAddPresets: List<Int> = listOf(15, 25, 60),
    modifier: Modifier = Modifier,
    appInfo: AppInfo = koinInject(),
) {
    var showEditFocusSheet by remember { mutableStateOf(false) }
    var showEditBreakSheet by remember { mutableStateOf(false) }
    var topicMenuExpanded by remember { mutableStateOf(false) }
    val hiddenCards = remember(hiddenStatsCards) {
        hiddenStatsCards.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }
    val headingBounce = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val topBarTitleFont = LocalAppFonts.current.topBarTitle

    val widthExpanded = currentWindowAdaptiveInfoV2()
        .windowSizeClass
        .isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = headingBounce.value
                                    scaleY = headingBounce.value
                                }
                                .clip(shapes.large)
                                .clickable { topicMenuExpanded = true }
                                .padding(top = contentPadding.calculateTopPadding())
                                .padding(horizontal = 8.dp, vertical = 14.dp)
                        ) {
                            AnimatedContent(
                                targetState = selectedTopic?.name ?: stringResource(Res.string.stats),
                                transitionSpec = {
                                    (slideInVertically(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        ),
                                        initialOffsetY = { -it / 2 }
                                    ) + fadeIn()).togetherWith(
                                        slideOutVertically(
                                            animationSpec = tween(160),
                                            targetOffsetY = { it / 2 }
                                        ) + fadeOut()
                                    )
                                },
                                label = "statsHeadingShuffle"
                            ) { labelText ->
                                Text(
                                    labelText,
                                    style = LocalTextStyle.current.copy(
                                        fontFamily = topBarTitleFont,
                                        fontSize = 32.sp,
                                        lineHeight = 32.sp
                                    )
                                )
                            }
                            Icon(
                                painter = painterResource(Res.drawable.arrow_down),
                                contentDescription = "Switch topic",
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        DropdownMenuPopup(
                            expanded = topicMenuExpanded,
                            onDismissRequest = { topicMenuExpanded = false }
                        ) {
                            DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                                val filteredTopics = topics.filter { it.id != Topic.DEFAULT_TOPIC_ID }
                                val totalItems = filteredTopics.size + 1
                                val itemColors = MenuDefaults.selectableItemColors()
                                SelectableDropdownMenuItem(
                                    selected = selectedTopic == null || selectedTopic.id == Topic.DEFAULT_TOPIC_ID,
                                    onClick = {
                                        topicMenuExpanded = false
                                        onSelectTopic(null)
                                    },
                                    text = { Text("Overall") },
                                    colors = itemColors,
                                    shapes = MenuDefaults.itemShape(0, totalItems)
                                )
                                filteredTopics.forEachIndexed { index, topic ->
                                    SelectableDropdownMenuItem(
                                        selected = selectedTopic?.id == topic.id,
                                        onClick = {
                                            topicMenuExpanded = false
                                            onSelectTopic(topic)
                                        },
                                        text = { Text(topic.name) },
                                        colors = itemColors,
                                        shapes = MenuDefaults.itemShape(index + 1, totalItems)
                                    )
                                }
                            }
                        }
                    }
                },
                actions = if (appInfo.debug) {
                    {
                        IconButton(
                            onClick = generateSampleData
                        ) {
                            Spacer(Modifier.size(24.dp))
                        }
                    }
                } else {
                    {}
                },
                subtitle = {},
                titleHorizontalAlignment = Alignment.CenterHorizontally,
                scrollBehavior = scrollBehavior,
                colors = topBarColors,
                windowInsets = WindowInsets()
            )
        },
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { innerPadding ->
        val insets = mergePaddingValues(innerPadding, contentPadding)
        PullToRefreshBox(
            isRefreshing = false,
            onRefresh = {
                onSelectTopic(null)
                coroutineScope.launch {
                    headingBounce.snapTo(1f)
                    headingBounce.animateTo(
                        targetValue = 1.07f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                    headingBounce.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
            },
            modifier = Modifier.background(topBarColors.containerColor)
        ) {
        LazyColumn(
            contentPadding = insets,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .background(topBarColors.containerColor)
                .padding(horizontal = 16.dp)
        ) {
            item { Spacer(Modifier.height(14.dp)) }

            item {
                Text(
                    stringResource(Res.string.today),
                    style = typography.titleLarge,
                    fontFamily = topBarTitleFont,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item { Spacer(Modifier.height(12.dp)) }

            item {
                Row {
                    Box(
                        modifier = Modifier
                            .background(
                                colorScheme.primaryContainer,
                                shapes.largeIncreased
                            )
                            .weight(1f)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    stringResource(Res.string.focus),
                                    style = typography.titleMedium,
                                    color = colorScheme.onPrimaryContainer
                                )
                                IconButton(
                                    onClick = { showEditFocusSheet = true },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.edit),
                                        contentDescription = stringResource(Res.string.edit_focus_time),
                                        tint = colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                remember(todayStat) {
                                    millisecondsToHoursMinutes(
                                        todayStat?.totalFocusTime() ?: 0,
                                        hoursMinutesFormat
                                    )
                                },
                                style = typography.displaySmall,
                                color = colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                autoSize = TextAutoSize.StepBased(maxFontSize = typography.displaySmall.fontSize)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                colorScheme.tertiaryContainer,
                                shapes.largeIncreased
                            )
                            .weight(1f)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    stringResource(Res.string.break_),
                                    style = typography.titleMedium,
                                    color = colorScheme.onTertiaryContainer
                                )
                                IconButton(
                                    onClick = { showEditBreakSheet = true },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.edit),
                                        contentDescription = stringResource(Res.string.edit_break_time),
                                        tint = colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                remember(todayStat) {
                                    millisecondsToHoursMinutes(
                                        todayStat?.breakTime ?: 0,
                                        hoursMinutesFormat
                                    )
                                },
                                style = typography.displaySmall,
                                color = colorScheme.onTertiaryContainer,
                                maxLines = 1,
                                autoSize = TextAutoSize.StepBased(maxFontSize = typography.displaySmall.fontSize)
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }

            item {
                val hasGoal = goal > 0L
                val goalProgress = if (hasGoal) (overallTodayFocus.toFloat() / goal.toFloat()).coerceIn(0f, 1f) else 0f
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.largeIncreased)
                        .background(listItemColors.containerColor)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (hasGoal) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { goalProgress },
                                color = colorScheme.primary,
                                trackColor = colorScheme.primaryContainer,
                                strokeWidth = 3.5.dp,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "${millisecondsToHoursMinutes(overallTodayFocus, hoursMinutesFormat)} / ${millisecondsToHoursMinutes(goal, hoursMinutesFormat)}",
                                style = typography.labelLarge,
                                color = colorScheme.onSurface
                            )
                        }
                    } else {
                        Text(
                            text = "Daily streak",
                            style = typography.labelLarge,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "$currentStreakDays day streak",
                        style = typography.labelLarge,
                        color = colorScheme.primary
                    )
                }
            }

            item { Spacer(Modifier.height(12.dp)) }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .then(
                            if (!widthExpanded) {
                                Modifier.sharedBoundsReveal(
                                    sharedTransitionScope = this@StatsMainScreen,
                                    sharedContentState = this@StatsMainScreen.rememberSharedContentState(
                                        "last week card"
                                    ),
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                                    clipShape = topListItemShape
                                )
                            } else Modifier
                        )
                        .clip(topListItemShape)
                        .background(listItemColors.containerColor)
                        .clickable { onNavigate(Screen.Stats.LastWeek) }
                        .padding(
                            start = 20.dp,
                            top = 20.dp,
                            bottom = 20.dp
                        ) // end = 0 to let the chart touch the end
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(Res.string.last_week),
                            style = typography.titleLarge,
                            fontFamily = topBarTitleFont,
                            modifier = if (!widthExpanded) Modifier.sharedElement(
                                sharedContentState = this@StatsMainScreen
                                    .rememberSharedContentState("last week heading"),
                                animatedVisibilityScope = LocalNavAnimatedContentScope.current
                            ) else Modifier
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(
                            painter = painterResource(Res.drawable.query_stats),
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 20.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = if (!widthExpanded) {
                            Modifier
                                .sharedElement(
                                    sharedContentState = this@StatsMainScreen
                                        .rememberSharedContentState("last week average focus timer"),
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                )
                        } else Modifier
                    ) {
                        Text(
                            millisecondsToHoursMinutes(
                                remember(lastWeekAverageFocusTimes) {
                                    lastWeekAverageFocusTimes.sum()
                                },
                                hoursMinutesFormat
                            ),
                            style = typography.displaySmall
                        )
                        Text(
                            stringResource(Res.string.focus_per_day_avg),
                            style = typography.titleSmall,
                            modifier = Modifier.padding(bottom = 5.2.dp)
                        )
                    }

                    if (chartsVisible)
                        TimeColumnChart(
                            modelProducer = lastWeekSummaryChartModelProducer,
                            hoursFormat = hoursFormat,
                            hoursMinutesFormat = hoursMinutesFormat,
                            minutesFormat = minutesFormat,
                            xValueFormatter = remember(lastWeekSummaryChartXLabelKey) {
                                CartesianValueFormatter { context, x, _ ->
                                    context.model.extraStore[lastWeekSummaryChartXLabelKey][x.toInt()]
                                }
                            },
                            goal = goal,
                            zoomState = zoomStates[0],
                            scrollState = scrollStates[0],
                            modifier = if (!widthExpanded) {
                                Modifier
                                    .sharedElement(
                                        sharedContentState = this@StatsMainScreen
                                            .rememberSharedContentState("last week chart"),
                                        animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                    )
                            } else Modifier
                        )
                    else Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(226.dp)
                    ) { LoadingIndicator() }
                }
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .then(
                            if (!widthExpanded) {
                                Modifier.sharedBoundsReveal(
                                    sharedTransitionScope = this@StatsMainScreen,
                                    sharedContentState = this@StatsMainScreen.rememberSharedContentState(
                                        "last month card"
                                    ),
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                                    clipShape = middleListItemShape
                                )
                            } else Modifier
                        )
                        .clip(middleListItemShape)
                        .background(listItemColors.containerColor)
                        .clickable { onNavigate(Screen.Stats.LastMonth) }
                        .padding(
                            start = 20.dp,
                            top = 20.dp,
                            bottom = 20.dp
                        ) // end = 0 to let the chart touch the end
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(Res.string.last_month),
                            style = typography.titleLarge,
                            fontFamily = topBarTitleFont,
                            modifier = if (!widthExpanded) {
                                Modifier.sharedElement(
                                    sharedContentState = this@StatsMainScreen
                                        .rememberSharedContentState("last month heading"),
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                )
                            } else Modifier
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(
                            painter = painterResource(Res.drawable.query_stats),
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 20.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = if (!widthExpanded) {
                            Modifier.sharedElement(
                                sharedContentState = this@StatsMainScreen
                                    .rememberSharedContentState("last month average focus timer"),
                                animatedVisibilityScope = LocalNavAnimatedContentScope.current
                            )
                        } else Modifier
                    ) {
                        Text(
                            millisecondsToHoursMinutes(
                                remember(lastMonthAverageFocusTimes) {
                                    lastMonthAverageFocusTimes.sum()
                                },
                                hoursMinutesFormat
                            ),
                            style = typography.displaySmall
                        )
                        Text(
                            text = stringResource(Res.string.focus_per_day_avg),
                            style = typography.titleSmall,
                            modifier = Modifier.padding(bottom = 5.2.dp)
                        )
                    }

                    if (chartsVisible)
                        TimeColumnChart(
                            modelProducer = lastMonthSummaryChartModelProducer,
                            hoursFormat = hoursFormat,
                            hoursMinutesFormat = hoursMinutesFormat,
                            minutesFormat = minutesFormat,
                            thickness = 8.dp,
                            xValueFormatter = remember(lastMonthSummaryChartXLabelKey) {
                                CartesianValueFormatter { context, x, _ ->
                                    context.model.extraStore[lastMonthSummaryChartXLabelKey][x.toInt()]
                                }
                            },
                            goal = goal,
                            zoomState = zoomStates[1],
                            scrollState = scrollStates[1],
                            modifier = if (!widthExpanded) {
                                Modifier
                                    .sharedElement(
                                        sharedContentState = this@StatsMainScreen
                                            .rememberSharedContentState("last month chart"),
                                        animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                    )
                            } else Modifier
                        )
                    else Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(226.dp)
                    ) { LoadingIndicator() }
                }
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .then(
                            if (!widthExpanded) {
                                Modifier.sharedBoundsReveal(
                                    sharedTransitionScope = this@StatsMainScreen,
                                    sharedContentState = this@StatsMainScreen.rememberSharedContentState(
                                        "last year card"
                                    ),
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                                    clipShape = bottomListItemShape
                                )
                            } else Modifier
                        )
                        .clip(bottomListItemShape)
                        .background(listItemColors.containerColor)
                        .clickable { onNavigate(Screen.Stats.LastYear) }
                        .padding(
                            start = 20.dp,
                            top = 20.dp,
                            bottom = 20.dp
                        ) // end = 0 to let the chart touch the end
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(Res.string.last_year),
                            style = typography.titleLarge,
                            fontFamily = topBarTitleFont,
                            modifier = if (!widthExpanded) {
                                Modifier.sharedElement(
                                    sharedContentState = this@StatsMainScreen
                                        .rememberSharedContentState("last year heading"),
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                )
                            } else Modifier
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(
                            painter = painterResource(Res.drawable.query_stats),
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 20.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = if (!widthExpanded) {
                            Modifier.sharedElement(
                                sharedContentState = this@StatsMainScreen
                                    .rememberSharedContentState("last year average focus timer"),
                                animatedVisibilityScope = LocalNavAnimatedContentScope.current
                            )
                        } else Modifier
                    ) {
                        Text(
                            millisecondsToHoursMinutes(
                                remember(lastYearAverageFocusTimes) {
                                    lastYearAverageFocusTimes.sum()
                                },
                                hoursMinutesFormat
                            ),
                            style = typography.displaySmall
                        )
                        Text(
                            text = stringResource(Res.string.focus_per_day_avg),
                            style = typography.titleSmall,
                            modifier = Modifier.padding(bottom = 5.2.dp)
                        )
                    }

                    if (chartsVisible)
                        TimeLineChart(
                            modelProducer = lastYearSummaryChartModelProducer,
                            hoursFormat = hoursFormat,
                            hoursMinutesFormat = hoursMinutesFormat,
                            minutesFormat = minutesFormat,
                            xValueFormatter = remember(lastYearSummaryChartXLabelKey) {
                                CartesianValueFormatter { context, x, _ ->
                                    context.model.extraStore[lastYearSummaryChartXLabelKey][x.toInt()]
                                }
                            },
                            goal = goal,
                            zoomState = zoomStates[2],
                            scrollState = scrollStates[2],
                            modifier = if (!widthExpanded) {
                                Modifier
                                    .sharedElement(
                                        sharedContentState = this@StatsMainScreen
                                            .rememberSharedContentState("last year chart"),
                                        animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                    )
                            } else Modifier
                        )
                    else Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(226.dp)
                    ) { LoadingIndicator() }
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
            }

            if ("lifetime" !in hiddenCards) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(listItemColors.containerColor)
                            .padding(20.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.lifetime),
                            style = typography.headlineSmall,
                            color = colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = remember(allTimeTotalFocus) {
                                    millisecondsToHoursMinutes(
                                        allTimeTotalFocus ?: 0L,
                                        hoursMinutesFormat
                                    )
                                },
                                style = typography.displaySmall,
                                color = if (monochromeTotalCards) colorScheme.onSurface else colorScheme.primary
                            )
                            Text(
                                text = stringResource(Res.string.total),
                                style = typography.titleSmall,
                                color = colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 5.2.dp)
                            )
                        }
                    }
                }
            }

            val isOverallView = selectedTopic == null || selectedTopic.id == Topic.DEFAULT_TOPIC_ID
            if (isOverallView && topicStatsSummaries.isNotEmpty() && "topic_stats" !in hiddenCards) {
                item { Spacer(Modifier.height(12.dp)) }

                item {
                    val infiniteTransition = rememberInfiniteTransition(label = "cookieRotation")
                    val rotation by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 12000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "cookieAngle"
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(listItemColors.containerColor)
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Topics stats",
                            style = typography.headlineSmall,
                            color = colorScheme.onSurface
                        )

                        topicStatsSummaries.forEach { summary ->
                            val topicColor = if (monochromeTopicPills) colorScheme.onSurfaceVariant else summary.topic.color
                            val pillBackground = if (monochromeTopicPills) colorScheme.surfaceContainerHighest else summary.topic.color.copy(alpha = 0.18f)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shapes.extraLarge)
                                    .background(pillBackground)
                                    .clickable { onOpenTopicCalendar(summary) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = summary.topic.name,
                                    style = typography.titleMedium,
                                    color = colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .graphicsLayer { rotationZ = rotation }
                                            .background(
                                                color = topicColor,
                                                shape = MaterialShapes.Cookie7Sided.toShape()
                                            )
                                    )
                                    Text(
                                        text = summary.streakDays.toString(),
                                        style = typography.labelLarge,
                                        color = colorScheme.onPrimary
                                    )
                                }

                                Text(
                                    text = millisecondsToHoursMinutes(
                                        summary.totalFocusMillis,
                                        hoursMinutesFormat
                                    ),
                                    style = typography.titleMedium,
                                    color = topicColor
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }

    if (showEditFocusSheet) {
        EditStatBottomSheet(
            title = stringResource(Res.string.edit_focus_time),
            initialMillis = todayStat?.totalFocusTime() ?: 0L,
            onDismiss = { showEditFocusSheet = false },
            onSave = onEditTodayFocus,
            quickAddPresets = quickAddPresets
        )
    }

    if (showEditBreakSheet) {
        EditStatBottomSheet(
            title = stringResource(Res.string.edit_break_time),
            initialMillis = todayStat?.breakTime ?: 0L,
            onDismiss = { showEditBreakSheet = false },
            onSave = onEditTodayBreak,
            quickAddPresets = quickAddPresets
        )
    }
}