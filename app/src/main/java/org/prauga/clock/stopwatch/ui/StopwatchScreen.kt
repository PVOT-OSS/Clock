/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.stopwatch.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prauga.pvot.coreui.UiState
import com.prauga.pvot.designsystem.adaptive.PvotTwoPane
import com.prauga.pvot.designsystem.adaptive.PvotWindowHeight
import com.prauga.pvot.designsystem.adaptive.rememberPvotWindowLayout
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.components.button.PvotButton
import com.prauga.pvot.designsystem.components.button.PvotButtonStyle
import com.prauga.pvot.designsystem.components.button.PvotIconButton
import com.prauga.pvot.designsystem.navigation.LocalPvotNavBarSizes
import com.prauga.pvot.designsystem.theme.PvotSpacing
import org.prauga.clock.R
import org.prauga.clock.common.ClockSnackbars
import org.prauga.clock.common.ScreenAction
import org.prauga.clock.data.DataModel
import org.prauga.clock.data.Lap
import org.prauga.clock.data.Stopwatch
import org.prauga.clock.stopwatch.data.StopwatchSessionsRepository

@Composable
fun StopwatchScreen(
    padding: PaddingValues,
    listState: LazyListState,
    viewModel: StopwatchViewModel = stopwatchViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val content = (state as? UiState.Success)?.data ?: return
    StopwatchBody(content, padding, listState, viewModel::onEvent)
}

@Composable
private fun stopwatchViewModel(): StopwatchViewModel {
    val context = LocalContext.current.applicationContext
    return viewModel {
        StopwatchViewModel(DataModel.getDataModel(), StopwatchSessionsRepository(context))
    }
}

@Composable
private fun StopwatchBody(
    content: StopwatchContent,
    padding: PaddingValues,
    listState: LazyListState,
    onEvent: (StopwatchEvent) -> Unit,
) {
    val stopwatch = content.stopwatch
    val total = rememberTotal(stopwatch)
    StopwatchAction(stopwatch, onEvent)
    var showSaved by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(emptyList<Long>()) }
    val toggle: (Long) -> Unit = { id ->
        expanded = if (id in expanded) expanded - id else expanded + id
    }

    val layout = rememberPvotWindowLayout()
    val savedInPane = layout.twoPane && !layout.tabletop
    val insets = PaddingValues(top = padding.calculateTopPadding(), bottom = bottomInset())
    val short = layout.height == PvotWindowHeight.Compact
    val face =
        StopwatchFace(
            content = content,
            total = total,
            onEvent = onEvent,
            onShowSaved = if (savedInPane) null else ({ showSaved = true }),
            vertical = short && layout.twoPane && !layout.tabletop,
        )

    when {
        layout.tabletop -> StopwatchTabletop(face, listState, insets)
        layout.twoPane ->
            PvotTwoPane(
                first = { StopwatchMainPane(face, short, insets) },
                second = {
                    StopwatchSidePane(face, listState, insets, expanded::contains, toggle)
                },
                modifier = Modifier.fillMaxSize(),
            )
        else -> StopwatchColumn(face, listState, insets)
    }
    SavedSessionsSheet(
        visible = showSaved && !savedInPane,
        sessions = content.sessions,
        expanded = expanded,
        onToggle = toggle,
        onDelete = { onEvent(StopwatchEvent.DeleteSession(it)) },
        onDismiss = { showSaved = false },
    )
}

@Composable
private fun rememberTotal(stopwatch: Stopwatch): Long {
    var total by remember { mutableLongStateOf(stopwatch.totalTime) }
    LaunchedEffect(stopwatch) {
        total = stopwatch.totalTime
        while (stopwatch.isRunning) {
            withFrameMillis { total = stopwatch.totalTime }
        }
    }
    return total
}

@Composable
private fun StopwatchAction(stopwatch: Stopwatch, onEvent: (StopwatchEvent) -> Unit) {
    ScreenAction(
        icon =
            if (stopwatch.isRunning) R.drawable.ic_t_player_pause else R.drawable.ic_t_player_play,
        label =
            when {
                stopwatch.isRunning -> R.string.sw_pause_button
                stopwatch.isPaused -> R.string.sw_resume_button
                else -> R.string.sw_start_button
            },
    ) {
        onEvent(if (stopwatch.isRunning) StopwatchEvent.Pause else StopwatchEvent.Start)
    }
}

@Composable
internal fun StopwatchControls(
    content: StopwatchContent,
    total: Long,
    onEvent: (StopwatchEvent) -> Unit,
    onShowSaved: (() -> Unit)?,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
) {
    if (vertical) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StopwatchButtons(content, total, onEvent, onShowSaved)
        }
    } else {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.L),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StopwatchButtons(content, total, onEvent, onShowSaved)
        }
    }
}

@Composable
private fun StopwatchButtons(
    content: StopwatchContent,
    total: Long,
    onEvent: (StopwatchEvent) -> Unit,
    onShowSaved: (() -> Unit)?,
) {
    val context = LocalContext.current
    val stopwatch = content.stopwatch
    val savedMessage = stringResource(R.string.stopwatch_saved_toast)
    if (onShowSaved != null) {
        PvotIconButton(
            icon = painterResource(R.drawable.ic_t_history),
            contentDescription = stringResource(R.string.stopwatch_saved),
            onClick = onShowSaved,
        )
    }
    if (stopwatch.isPaused) {
        PvotButton(
            text = stringResource(R.string.sw_reset_button),
            icon = painterResource(R.drawable.ic_t_refresh),
            style = PvotButtonStyle.Tonal,
            onClick = { onEvent(StopwatchEvent.Reset) },
        )
    } else {
        PvotButton(
            text = stringResource(R.string.sw_lap_button),
            icon = painterResource(R.drawable.ic_t_flag),
            style = PvotButtonStyle.Tonal,
            enabled = stopwatch.isRunning && content.canAddLap,
            onClick = { onEvent(StopwatchEvent.Lap) },
        )
    }
    PvotButton(
        text = stringResource(R.string.stopwatch_save),
        icon = painterResource(R.drawable.ic_t_device_floppy),
        style = PvotButtonStyle.Tonal,
        enabled = !stopwatch.isReset,
        onClick = {
            onEvent(StopwatchEvent.Save)
            ClockSnackbars.show(savedMessage)
        },
    )
    if (stopwatch.isPaused) {
        val shareTitle = stringResource(R.string.sw_share_button)
        PvotIconButton(
            icon = painterResource(R.drawable.ic_t_share),
            contentDescription = shareTitle,
            onClick = { share(context, shareTitle, total, content.laps) },
        )
    }
}

@Composable
fun LapRow(number: Int, lapTime: Long, total: Long, color: Color = Color.Unspecified) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "# $number",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            formatStopwatch(lapTime),
            style = MaterialTheme.typography.bodyLarge,
            color = color,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
        )
        Text(
            formatStopwatch(total),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun bottomInset(): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
        LocalPvotNavBarSizes.current.barHeight +
        PvotScreenDefaults.BottomSpacing

private fun share(context: Context, title: String, total: Long, laps: List<Lap>) {
    val text = buildString {
        append(formatStopwatch(total))
        laps.reversed().forEach { append("\n#${it.lapNumber}  ${formatStopwatch(it.lapTime)}") }
    }
    context.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text),
            title,
        )
    )
}
