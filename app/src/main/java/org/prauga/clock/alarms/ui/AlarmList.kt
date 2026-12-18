/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.alarms.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.prauga.pvot.coreui.PvotEmptyContent
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.components.button.PvotIconButtonDefaults
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.theme.PvotSpacing
import org.prauga.clock.R
import org.prauga.clock.common.screenPadding
import org.prauga.clock.data.Weekdays
import org.prauga.clock.provider.Alarm

@Composable
internal fun AlarmList(
    alarms: AlarmsContent?,
    padding: PaddingValues,
    listState: LazyListState,
    scrollTarget: Long,
    onScrolled: () -> Unit,
    actions: AlarmListActions,
) {
    when {
        alarms == null -> Unit
        alarms.isEmpty -> NoAlarms(padding)
        else ->
            BoxWithConstraints {
                val width = maxWidth - PvotScreenDefaults.HorizontalPadding * 2
                val columns =
                    ((width + CardGap) / (CardMinWidth + CardGap)).toInt().coerceAtLeast(1)
                val entries = alarmListEntries(alarms, columns)
                LaunchedEffect(scrollTarget, columns) {
                    if (scrollTarget == Alarm.INVALID_ID) return@LaunchedEffect
                    val index = entries.indexOfAlarm(scrollTarget)
                    if (index >= 0) listState.animateScrollToItem(index)
                    onScrolled()
                }
                PvotScreen(
                    state = listState,
                    contentPadding = screenPadding(padding),
                    horizontalAlignment = Alignment.Start,
                ) {
                    itemsIndexed(entries, key = { _, entry -> entry.key }) { index, entry ->
                        AlarmEntryRow(
                            entry,
                            columns,
                            alarms.weekdayOrder,
                            actions,
                            Modifier.pvotReveal(index),
                        )
                    }
                }
            }
    }
}

@Composable
private fun NoAlarms(padding: PaddingValues) {
    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        PvotEmptyContent(
            message = stringResource(R.string.no_alarms),
            icon = {
                Icon(
                    painterResource(R.drawable.ic_t_alarm),
                    contentDescription = null,
                    modifier = Modifier.size(PvotIconButtonDefaults.Size),
                )
            },
        )
    }
}

@Composable
private fun AlarmEntryRow(
    entry: AlarmListEntry,
    columns: Int,
    weekdayOrder: Weekdays.Order,
    actions: AlarmListActions,
    modifier: Modifier = Modifier,
) {
    when (entry) {
        is AlarmListEntry.Title ->
            SectionTitle(
                stringResource(
                    when (entry.section) {
                        AlarmListSection.WakeUp -> R.string.alarm_section_wake_up
                        AlarmListSection.Others -> R.string.alarm_section_others
                    }
                )
            )
        is AlarmListEntry.WakeUp -> ListCard(entry.item, true, weekdayOrder, actions, modifier)
        is AlarmListEntry.GroupHeader ->
            AlarmGroupHeader(
                section = entry.section,
                onEvent = actions.onEvent,
                onLongPress = { actions.onGroupLongPress(entry.section.group.id) },
                modifier = modifier,
            )
        is AlarmListEntry.Cards ->
            Row(horizontalArrangement = Arrangement.spacedBy(CardGap), modifier = modifier) {
                entry.items.forEach {
                    ListCard(it, false, weekdayOrder, actions, Modifier.weight(1f))
                }
                repeat(columns - entry.items.size) { Spacer(Modifier.weight(1f)) }
            }
    }
}

@Composable
private fun ListCard(
    item: AlarmItem,
    large: Boolean,
    weekdayOrder: Weekdays.Order,
    actions: AlarmListActions,
    modifier: Modifier = Modifier,
) {
    AlarmCard(
        item = item,
        weekdayOrder = weekdayOrder,
        large = large,
        selected = item.id == actions.selected,
        onClick = { actions.onOpen(item.id) },
        onEvent = actions.onEvent,
        modifier = modifier,
    )
}

@Composable
internal fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = PvotSpacing.L).semantics { heading() },
    )
}

private val CardMinWidth = 160.dp
private val CardGap = PvotSpacing.M
