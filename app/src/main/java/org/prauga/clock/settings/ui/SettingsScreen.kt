/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.settings.ui

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prauga.pvot.coreui.UiState
import com.prauga.pvot.designsystem.components.PvotChoiceSheet
import com.prauga.pvot.designsystem.components.PvotDialog
import com.prauga.pvot.designsystem.components.PvotDialogAction
import com.prauga.pvot.designsystem.components.PvotDialogActionStyle
import com.prauga.pvot.designsystem.components.PvotSubScreen
import org.prauga.clock.R
import org.prauga.clock.data.DataModel
import org.prauga.clock.settings.data.SettingsRepository

@Composable
fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = settingsViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        viewModel.onEvent(SettingsEvent.Refresh)
        onPauseOrDispose {}
    }
    val content = (state as? UiState.Success)?.data ?: return
    SettingsBody(content, onBack, viewModel::onEvent)
}

@Composable
internal fun settingsViewModel(): SettingsViewModel {
    val context = LocalContext.current.applicationContext
    return viewModel { SettingsViewModel(SettingsRepository(context), DataModel.getDataModel()) }
}

@Composable
private fun SettingsBody(
    content: SettingsContent,
    onBack: () -> Unit,
    onEvent: (SettingsEvent) -> Unit,
) {
    var open by remember { mutableStateOf<ListSetting?>(null) }
    var shown by remember { mutableStateOf<ListSetting?>(null) }
    var confirmOff by remember { mutableStateOf(false) }
    val choose = { setting: ListSetting ->
        open = setting
        shown = setting
    }

    PvotSubScreen(stringResource(R.string.settings), onBack) {
        item { ClockGroup(content, choose, onEvent) }
        item { ScreensaverGroup() }
        item { AlarmGroup(content, choose, { confirmOff = true }, onEvent) }
        item { TimerGroup(content, choose, onEvent) }
    }

    val sheet = shown
    if (sheet != null) {
        PvotChoiceSheet(
            visible = open != null,
            title = stringResource(sheet.title),
            entries = sheet.entries,
            selected = sheet.values.indexOf(content.value(sheet)),
            onDismiss = { open = null },
            onSelect = { index ->
                onEvent(SettingsEvent.SetString(sheet.key, sheet.values[index]))
                open = null
            },
        )
    }
    TurnOffAllAlarmsDialog(
        visible = confirmOff,
        onConfirm = {
            onEvent(SettingsEvent.TurnOffAllAlarms)
            confirmOff = false
        },
        onDismiss = { confirmOff = false },
    )
}

@Composable
private fun TurnOffAllAlarmsDialog(visible: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    PvotDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.turn_off_all_alarms),
        message = stringResource(R.string.turn_off_all_alarms_message),
        actions = {
            PvotDialogAction(
                label = stringResource(R.string.turn_off_all_alarms_confirm),
                onClick = onConfirm,
                style = PvotDialogActionStyle.Destructive,
            )
            PvotDialogAction(label = stringResource(android.R.string.cancel), onClick = onDismiss)
        },
    )
}

@Composable
internal fun list(
    key: String,
    @StringRes title: Int,
    @ArrayRes entries: Int,
    @ArrayRes values: Int,
    default: String,
): ListSetting {
    val entryList = stringArrayResource(entries).toList()
    val valueList = stringArrayResource(values).toList()
    return remember(key, entryList, valueList, default) {
        ListSetting(key, title, entryList, valueList, default)
    }
}
