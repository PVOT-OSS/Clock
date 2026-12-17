/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.timer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.designsystem.components.button.PvotButton
import com.prauga.pvot.designsystem.components.button.PvotButtonStyle
import com.prauga.pvot.designsystem.components.picker.PvotDurationPicker
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import org.prauga.clock.R
import org.prauga.clock.common.ScreenAction
import org.prauga.clock.common.screenPadding
import org.prauga.clock.timer.data.TimerPreset

@Composable
internal fun TimerSetup(
    presets: List<TimerPreset>,
    draft: TimerDraft,
    onDraftChange: (TimerDraft) -> Unit,
    padding: PaddingValues,
    canCancel: Boolean,
    onCancel: () -> Unit,
    onStart: (Long, String) -> Unit,
    onEvent: (TimerEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val duration = draft.duration
    var actionsFor by rememberSaveable { mutableStateOf<Long?>(null) }
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    val label =
        presets
            .firstOrNull {
                it.id == draft.presetId && it.lengthMillis == duration.inWholeMilliseconds
            }
            ?.name
            .orEmpty()
    if (duration > Duration.ZERO) {
        ScreenAction(R.drawable.ic_t_player_play, R.string.timer_start) {
            onStart(duration.inWholeMilliseconds, label)
        }
    }
    SetupGrid(
        presets = presets,
        draft = draft,
        onDraftChange = onDraftChange,
        padding = padding,
        canCancel = canCancel,
        onCancel = onCancel,
        onPresetLongClick = { actionsFor = it },
        onAddPreset = {
            editing = null
            editorOpen = true
        },
        modifier = modifier,
    )
    PresetDialogs(
        presets = presets,
        actionsFor = actionsFor,
        editing = editing,
        editorOpen = editorOpen,
        onCloseActions = { actionsFor = null },
        onEdit = {
            actionsFor = null
            editing = it
            editorOpen = true
        },
        onCloseEditor = { editorOpen = false },
        onEvent = onEvent,
    )
}

@Composable
private fun SetupGrid(
    presets: List<TimerPreset>,
    draft: TimerDraft,
    onDraftChange: (TimerDraft) -> Unit,
    padding: PaddingValues,
    canCancel: Boolean,
    onCancel: () -> Unit,
    onPresetLongClick: (Long) -> Unit,
    onAddPreset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val duration = draft.duration
    LazyVerticalGrid(
        columns = GridCells.Adaptive(PresetChipSize),
        state = rememberLazyGridState(),
        contentPadding = screenPadding(padding),
        horizontalArrangement = Arrangement.spacedBy(PvotSpacing.M),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
        modifier = modifier.fillMaxSize(),
    ) {
        item(key = KEY_PICKER, span = { GridItemSpan(maxLineSpan) }) {
            PvotDurationPicker(
                duration = duration,
                onDurationChange = { onDraftChange(draft.copy(duration = it)) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (canCancel) {
            item(key = KEY_CANCEL, span = { GridItemSpan(maxLineSpan) }) {
                Box(contentAlignment = Alignment.Center) {
                    PvotButton(
                        text = stringResource(android.R.string.cancel),
                        onClick = onCancel,
                        style = PvotButtonStyle.Text,
                    )
                }
            }
        }
        item(key = KEY_SAVED, span = { GridItemSpan(maxLineSpan) }) {
            Text(
                stringResource(R.string.timer_saved),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = PvotSpacing.M),
            )
        }
        items(presets, key = { it.id }) { preset ->
            PresetChip(
                preset = preset,
                onClick = {
                    onDraftChange(TimerDraft(preset.lengthMillis.milliseconds, preset.id))
                },
                onLongClick = { onPresetLongClick(preset.id) },
            )
        }
        item(key = KEY_ADD) {
            AddPresetChip(onClick = onAddPreset)
        }
    }
}

@Composable
private fun PresetDialogs(
    presets: List<TimerPreset>,
    actionsFor: Long?,
    editing: Long?,
    editorOpen: Boolean,
    onCloseActions: () -> Unit,
    onEdit: (Long) -> Unit,
    onCloseEditor: () -> Unit,
    onEvent: (TimerEvent) -> Unit,
) {
    PresetActionsSheet(
        preset = presets.firstOrNull { it.id == actionsFor },
        onDismiss = onCloseActions,
        onEdit = { onEdit(it.id) },
        onDelete = {
            onCloseActions()
            onEvent(TimerEvent.DeletePreset(it.id))
        },
    )
    PresetEditorDialog(
        preset = presets.firstOrNull { it.id == editing },
        visible = editorOpen,
        onDismiss = onCloseEditor,
        onSave = { name, length ->
            onEvent(TimerEvent.SavePreset(editing, name, length))
            onCloseEditor()
        },
    )
}

private const val KEY_PICKER = "picker"
private const val KEY_CANCEL = "cancel"
private const val KEY_SAVED = "saved"
private const val KEY_ADD = "add"

internal data class TimerDraft(val duration: Duration = Duration.ZERO, val presetId: Long? = null)

internal val DraftSaver =
    Saver<TimerDraft, LongArray>(
        save = { longArrayOf(it.duration.inWholeSeconds, it.presetId ?: NO_PRESET) },
        restore = { TimerDraft(it[0].seconds, it[1].takeIf { id -> id != NO_PRESET }) },
    )

private const val NO_PRESET = -1L
