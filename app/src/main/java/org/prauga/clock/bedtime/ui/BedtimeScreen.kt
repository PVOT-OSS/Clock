/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.bedtime.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prauga.pvot.coreui.UiState
import com.prauga.pvot.designsystem.adaptive.PvotTabletopSplit
import com.prauga.pvot.designsystem.adaptive.PvotTwoPane
import com.prauga.pvot.designsystem.adaptive.rememberPvotWindowLayout
import com.prauga.pvot.designsystem.components.PvotDialog
import com.prauga.pvot.designsystem.components.PvotDialogAction
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.components.picker.PvotTimePickerDialog
import com.prauga.pvot.designsystem.theme.PvotSpacing
import java.time.LocalTime
import org.prauga.clock.R
import org.prauga.clock.alarms.data.AlarmRepository
import org.prauga.clock.bedtime.data.BedtimeRepository
import org.prauga.clock.bedtime.data.WakeUpAlarm
import org.prauga.clock.common.formatTime
import org.prauga.clock.common.screenPadding
import org.prauga.clock.data.Weekdays
import org.prauga.clock.settings.data.SettingsRepository

private val REMINDERS = listOf(0, 15, 30, 45, 60)

@Composable
fun BedtimeScreen(
    padding: PaddingValues,
    listState: LazyListState,
    viewModel: BedtimeViewModel = bedtimeViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        viewModel.onEvent(BedtimeEvent.Refresh)
        onPauseOrDispose {}
    }
    val content = (state as? UiState.Success)?.data ?: return
    BedtimeBody(content, padding, listState, viewModel::onEvent)
}

@Composable
private fun bedtimeViewModel(): BedtimeViewModel {
    val context = LocalContext.current.applicationContext
    return viewModel {
        BedtimeViewModel(
            BedtimeRepository(context, AlarmRepository(context)),
            SettingsRepository(context),
        )
    }
}

@Composable
private fun BedtimeBody(
    content: BedtimeContent,
    padding: PaddingValues,
    listState: LazyListState,
    onEvent: (BedtimeEvent) -> Unit,
) {
    val pickers = rememberSaveable(saver = BedtimePickers.Saver) { BedtimePickers() }
    val chooseWakeUp = {
        onEvent(BedtimeEvent.LoadWakeUpChoices)
        pickers.wakeUp = true
    }
    val actions =
        BedtimeCardActions(
            onStartIntro = {
                pickers.intro = true
                pickers.bedtime = true
            },
            onPickReminder = { pickers.reminder = true },
            onChooseWakeUp = chooseWakeUp,
        )
    val layout = rememberPvotWindowLayout()
    when {
        layout.tabletop -> BedtimeTabletop(content, padding, listState, onEvent, actions, pickers)
        layout.twoPane -> BedtimeTwoPane(content, padding, listState, onEvent, actions, pickers)
        else -> BedtimeColumn(content, padding, listState, onEvent, actions, pickers)
    }
    BedtimeDialogs(content, pickers, onEvent, chooseWakeUp)
}

@Composable
private fun BedtimeTabletop(
    content: BedtimeContent,
    padding: PaddingValues,
    listState: LazyListState,
    onEvent: (BedtimeEvent) -> Unit,
    actions: BedtimeCardActions,
    pickers: BedtimePickers,
) {
    val onPickGoal = { pickers.goal = true }
    val onPickBedtime = { pickers.bedtime = true }
    val chooseWakeUp = actions.onChooseWakeUp
    PvotTabletopSplit(
        top = {
            BedtimeDial(
                content,
                onEvent,
                onPickGoal,
                Modifier.fillMaxSize()
                    .padding(
                        top = padding.calculateTopPadding() + PvotSpacing.S,
                        start = PvotSpacing.L,
                        end = PvotSpacing.L,
                        bottom = PvotSpacing.S,
                    ),
                fitHeight = true,
            )
        },
        bottom = {
            PvotScreen(state = listState, contentPadding = screenPadding(PaddingValues())) {
                item(key = "chips") { BedtimeChips(content, onPickBedtime, chooseWakeUp) }
                bedtimeIntro(content, actions.onStartIntro)
                bedtimeCards(content, onEvent, actions)
            }
        },
    )
}

@Composable
private fun BedtimeTwoPane(
    content: BedtimeContent,
    padding: PaddingValues,
    listState: LazyListState,
    onEvent: (BedtimeEvent) -> Unit,
    actions: BedtimeCardActions,
    pickers: BedtimePickers,
) {
    val onPickGoal = { pickers.goal = true }
    val onPickBedtime = { pickers.bedtime = true }
    val chooseWakeUp = actions.onChooseWakeUp
    PvotTwoPane(
        first = {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val inset = screenPadding(padding)
                val visible =
                    maxHeight - inset.calculateTopPadding() - inset.calculateBottomPadding()
                Column(
                    modifier =
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(inset),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(PvotSpacing.L),
                ) {
                    BedtimeDial(
                        content,
                        onEvent,
                        onPickGoal,
                        Modifier.fillMaxWidth().heightIn(max = maxOf(visible, DialFitMinHeight)),
                        fitHeight = true,
                    )
                    BedtimeChips(content, onPickBedtime, chooseWakeUp)
                }
            }
        },
        second = {
            PvotScreen(state = listState, contentPadding = screenPadding(padding)) {
                bedtimeIntro(content, actions.onStartIntro)
                bedtimeCards(content, onEvent, actions)
            }
        },
    )
}

@Composable
private fun BedtimeColumn(
    content: BedtimeContent,
    padding: PaddingValues,
    listState: LazyListState,
    onEvent: (BedtimeEvent) -> Unit,
    actions: BedtimeCardActions,
    pickers: BedtimePickers,
) {
    val onPickGoal = { pickers.goal = true }
    val onPickBedtime = { pickers.bedtime = true }
    val chooseWakeUp = actions.onChooseWakeUp
    PvotScreen(state = listState, contentPadding = screenPadding(padding)) {
        bedtimeIntro(content, actions.onStartIntro)
        item(key = "dial") {
            BedtimeDial(content, onEvent, onPickGoal, Modifier.fillMaxWidth())
        }
        item(key = "chips") { BedtimeChips(content, onPickBedtime, chooseWakeUp) }
        bedtimeCards(content, onEvent, actions)
    }
}

@Composable
private fun BedtimeDialogs(
    content: BedtimeContent,
    pickers: BedtimePickers,
    onEvent: (BedtimeEvent) -> Unit,
    chooseWakeUp: () -> Unit,
) {
    val bedtime = content.bedtime
    PvotTimePickerDialog(
        visible = pickers.bedtime,
        initial = LocalTime.of(bedtime.hour, bedtime.minute),
        onDismiss = {
            pickers.bedtime = false
            pickers.intro = false
        },
        onConfirm = {
            onEvent(BedtimeEvent.SetTime(it.hour, it.minute))
            pickers.bedtime = false
            if (pickers.intro) {
                pickers.intro = false
                onEvent(BedtimeEvent.FinishIntro)
                chooseWakeUp()
            }
        },
    )
    PvotDialog(
        visible = pickers.reminder,
        onDismissRequest = { pickers.reminder = false },
        title = stringResource(R.string.bedtime_reminder_title),
        actions = {
            REMINDERS.forEach { minutes ->
                PvotDialogAction(
                    label = reminderText(minutes),
                    onClick = {
                        onEvent(BedtimeEvent.SetReminder(minutes))
                        pickers.reminder = false
                    },
                )
            }
        },
    )
    SleepGoalSheet(
        visible = pickers.goal,
        goalMinutes = bedtime.sleepGoalMinutes,
        onDismiss = { pickers.goal = false },
        onSelect = {
            onEvent(BedtimeEvent.SetSleepGoal(it))
            pickers.goal = false
        },
    )
    WakeUpChooser(
        visible = pickers.wakeUp,
        choices = content.wakeUpChoices,
        order = content.weekdayOrder,
        onEvent = onEvent,
        onDone = { pickers.wakeUp = false },
    )
}

@Composable
private fun WakeUpChooser(
    visible: Boolean,
    choices: List<WakeUpAlarm>?,
    order: Weekdays.Order,
    onEvent: (BedtimeEvent) -> Unit,
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    val wakeUpTitle = stringResource(R.string.wakeup_title)
    PvotDialog(
        visible = visible && choices != null,
        onDismissRequest = onDone,
        title = wakeUpTitle,
        actions = {
            choices.orEmpty().forEach { alarm ->
                val days = Weekdays.fromBits(alarm.days)
                val daysText =
                    if (days.isRepeating) days.toString(context, order)
                    else stringResource(R.string.wakeup_once)
                PvotDialogAction(
                    label = "${formatTime(context, alarm.hour, alarm.minute)} · $daysText",
                    onClick = {
                        onEvent(BedtimeEvent.ChooseWakeUp(alarm.id))
                        onDone()
                    },
                )
            }
            PvotDialogAction(
                label = stringResource(R.string.wakeup_new_alarm),
                onClick = {
                    onEvent(BedtimeEvent.AddWakeUpAlarm(wakeUpTitle))
                    onDone()
                },
            )
        },
    )
}

private val DialFitMinHeight: Dp = 320.dp
