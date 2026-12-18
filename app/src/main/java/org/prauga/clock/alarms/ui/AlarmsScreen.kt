/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.alarms.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prauga.pvot.coreui.UiState
import com.prauga.pvot.designsystem.adaptive.PvotTwoPane
import com.prauga.pvot.designsystem.adaptive.rememberPvotWindowLayout
import org.prauga.clock.R
import org.prauga.clock.alarms.AlarmEditorActivity
import org.prauga.clock.alarms.data.AlarmRepository
import org.prauga.clock.common.ScreenAction
import org.prauga.clock.common.screenPadding
import org.prauga.clock.provider.Alarm
import org.prauga.clock.settings.data.SettingsRepository

@Composable
fun AlarmsScreen(
    padding: PaddingValues,
    listState: LazyListState,
    createRequests: Int,
    shownAlarm: Long,
    viewModel: AlarmsViewModel = alarmsViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val alarms = (state as? UiState.Success)?.data
    val context = LocalContext.current
    val twoPane = rememberPvotWindowLayout().twoPane
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    var session by rememberSaveable { mutableIntStateOf(0) }
    val open: (Long) -> Unit = { id ->
        if (twoPane) {
            selected = id
            session++
        } else {
            context.startActivity(AlarmEditorActivity.intent(context, id))
        }
    }
    var scrollTarget by remember { mutableLongStateOf(Alarm.INVALID_ID) }
    AlarmRequestEffects(
        alarms = alarms,
        createRequests = createRequests,
        shownAlarm = shownAlarm,
        twoPane = twoPane,
        selected = selected,
        isNewCreateRequest = viewModel::isNewCreateRequest,
        isNewShownAlarm = viewModel::isNewShownAlarm,
        open = open,
        onDeselect = { selected = null },
        onScrollTo = { scrollTarget = it },
    )

    ScreenAction(R.drawable.ic_t_plus, R.string.new_alarm) { open(Alarm.INVALID_ID) }

    val groups = rememberSaveable(saver = GroupDialogState.Saver) { GroupDialogState() }

    val actions =
        AlarmListActions(
            selected = selected.takeIf { twoPane },
            onOpen = open,
            onEvent = viewModel::onEvent,
            onGroupLongPress = { id ->
                groups.groupId = id
                groups.dialog = GroupDialog.Actions
            },
        )
    val list =
        @Composable {
            AlarmList(
                alarms = alarms,
                padding = padding,
                listState = listState,
                scrollTarget = scrollTarget,
                onScrolled = { scrollTarget = Alarm.INVALID_ID },
                actions = actions,
            )
        }
    AlarmsPanes(twoPane, selected, session, padding, { selected = null }, list)

    AlarmGroupDialogs(alarms, groups, viewModel::onEvent)
}

@Composable
private fun AlarmRequestEffects(
    alarms: AlarmsContent?,
    createRequests: Int,
    shownAlarm: Long,
    twoPane: Boolean,
    selected: Long?,
    isNewCreateRequest: (Int) -> Boolean,
    isNewShownAlarm: (Long) -> Boolean,
    open: (Long) -> Unit,
    onDeselect: () -> Unit,
    onScrollTo: (Long) -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(createRequests) {
        if (isNewCreateRequest(createRequests)) open(Alarm.INVALID_ID)
    }
    LaunchedEffect(shownAlarm, alarms) {
        val known = alarms?.all?.any { it.id == shownAlarm } == true
        if (known && isNewShownAlarm(shownAlarm)) {
            if (twoPane) open(shownAlarm)
            onScrollTo(shownAlarm)
        }
    }
    LaunchedEffect(twoPane) {
        val id = selected
        if (!twoPane && id != null) {
            onDeselect()
            context.startActivity(AlarmEditorActivity.intent(context, id))
        }
    }
}

@Composable
private fun AlarmsPanes(
    twoPane: Boolean,
    selected: Long?,
    session: Int,
    padding: PaddingValues,
    onCloseEditor: () -> Unit,
    list: @Composable () -> Unit,
) {
    if (twoPane) {
        PvotTwoPane(
            first = list,
            second = {
                val id = selected
                if (id == null) {
                    AlarmEditorPlaceholder(Modifier.fillMaxSize().padding(padding))
                } else {
                    key(session) {
                        AlarmEditorPane(
                            alarmId = id,
                            session = session,
                            contentPadding = screenPadding(padding),
                            onClose = onCloseEditor,
                        )
                    }
                }
            },
        )
    } else {
        list()
    }
}

@Composable
private fun AlarmGroupDialogs(
    alarms: AlarmsContent?,
    state: GroupDialogState,
    onEvent: (AlarmEvent) -> Unit,
) {
    val group = alarms?.groups?.firstOrNull { it.group.id == state.groupId }
    val lastGroup = remember { mutableStateOf<AlarmGroupSection?>(null) }
    if (group != null) lastGroup.value = group
    val shownGroup = lastGroup.value
    val closeGroupDialog = { state.dialog = GroupDialog.None }
    if (shownGroup != null) {
        val id = shownGroup.group.id
        GroupActionsSheet(
            visible = group != null && state.dialog == GroupDialog.Actions,
            name = shownGroup.group.name,
            onDismiss = closeGroupDialog,
            onRename = { state.dialog = GroupDialog.Rename },
            onDelete = { state.dialog = GroupDialog.Delete },
        )
        GroupNameDialog(
            visible = group != null && state.dialog == GroupDialog.Rename,
            title = stringResource(R.string.alarm_group_rename_title),
            initial = shownGroup.group.name,
            onDismiss = closeGroupDialog,
            onSave = {
                onEvent(AlarmEvent.RenameGroup(id, it))
                closeGroupDialog()
            },
        )
        DeleteGroupDialog(
            visible = group != null && state.dialog == GroupDialog.Delete,
            name = shownGroup.group.name,
            alarmCount = shownGroup.alarms.size,
            onDismiss = closeGroupDialog,
            onDelete = {
                onEvent(AlarmEvent.DeleteGroup(id, it))
                closeGroupDialog()
            },
        )
    }
}

internal class GroupDialogState(groupId: Long? = null, dialog: GroupDialog = GroupDialog.None) {
    var groupId by mutableStateOf(groupId)
    var dialog by mutableStateOf(dialog)

    companion object {
        val Saver =
            listSaver<GroupDialogState, Long>(
                save = { listOf(it.groupId ?: NO_GROUP, it.dialog.ordinal.toLong()) },
                restore = {
                    GroupDialogState(
                        it[0].takeIf { id -> id != NO_GROUP },
                        GroupDialog.entries[it[1].toInt()],
                    )
                },
            )
        private const val NO_GROUP = -1L
    }
}

internal enum class GroupDialog {
    None,
    Actions,
    Rename,
    Delete,
}

@Composable
private fun alarmsViewModel(): AlarmsViewModel {
    val context = LocalContext.current.applicationContext
    return viewModel { AlarmsViewModel(AlarmRepository(context), SettingsRepository(context)) }
}
