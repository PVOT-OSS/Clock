/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.stopwatch.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.prauga.pvot.designsystem.adaptive.PvotAdaptiveDefaults
import com.prauga.pvot.designsystem.adaptive.PvotTabletopSplit
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.theme.PvotSpacing
import org.prauga.clock.R
import org.prauga.clock.data.Lap

@Composable
internal fun StopwatchTabletop(
    face: StopwatchFace,
    listState: LazyListState,
    insets: PaddingValues,
) {
    PvotTabletopSplit(
        top = {
            Box(
                Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()),
                Alignment.Center,
            ) {
                face.Ring(Modifier)
            }
        },
        bottom = {
            Column(
                Modifier.fillMaxSize().padding(bottom = insets.calculateBottomPadding()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LazyColumn(
                    state = listState,
                    modifier =
                        Modifier.weight(1f).widthIn(max = PvotAdaptiveDefaults.ContentMaxWidth),
                    contentPadding = PaddingValues(PvotSpacing.L),
                    verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
                ) {
                    lapItems(face.content, face.total)
                }
                face.Controls(Modifier)
            }
        },
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
internal fun StopwatchMainPane(face: StopwatchFace, short: Boolean, insets: PaddingValues) {
    if (short) {
        Row(
            Modifier.fillMaxSize().padding(insets),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f).fillMaxHeight(), Alignment.Center) { face.Ring(Modifier) }
            face.Controls(Modifier)
        }
    } else {
        Column(
            Modifier.fillMaxSize().padding(insets),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) { face.Ring(Modifier) }
            face.Controls(Modifier)
        }
    }
}

@Composable
internal fun StopwatchSidePane(
    face: StopwatchFace,
    listState: LazyListState,
    insets: PaddingValues,
    isExpanded: (Long) -> Boolean,
    toggle: (Long) -> Unit,
) {
    val content = face.content
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                start = PvotSpacing.L,
                end = PvotSpacing.L,
                top = insets.calculateTopPadding() + PvotSpacing.L,
                bottom = insets.calculateBottomPadding(),
            ),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
    ) {
        if (content.laps.isNotEmpty() && !content.stopwatch.isReset) {
            item(key = "lapsHeader") { PaneHeader(R.string.stopwatch_laps) }
            lapItems(content, face.total)
        }
        item(key = "savedHeader") { PaneHeader(R.string.stopwatch_saved) }
        if (content.sessions.isEmpty()) {
            item(key = "noSaved") { NoSavedSessions() }
        }
        items(content.sessions, key = { it.savedAt }) { session ->
            SavedSessionCard(
                session = session,
                expanded = isExpanded(session.savedAt),
                onToggle = { toggle(session.savedAt) },
                onDelete = { face.onEvent(StopwatchEvent.DeleteSession(session.savedAt)) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
internal fun StopwatchColumn(face: StopwatchFace, listState: LazyListState, insets: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(insets),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        face.Ring(Modifier.fillMaxWidth())
        LazyColumn(
            state = listState,
            modifier =
                Modifier.weight(1f)
                    .widthIn(max = PvotAdaptiveDefaults.ContentMaxWidth)
                    .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = PvotSpacing.L),
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
        ) {
            lapItems(face.content, face.total)
        }
        face.Controls(Modifier)
    }
}

private fun LazyListScope.lapItems(content: StopwatchContent, total: Long) {
    val laps = content.laps
    if (laps.isNotEmpty() && !content.stopwatch.isReset) {
        item(key = "current") {
            val current = total - (laps.firstOrNull()?.accumulatedTime ?: 0L)
            LapRow(laps.size + 1, current, total)
        }
    }
    itemsIndexed(laps, key = { _, lap -> lap.lapNumber }) { index, lap ->
        Box(Modifier.pvotReveal(index)) {
            LapRow(lap.lapNumber, lap.lapTime, lap.accumulatedTime, lapColor(lap, laps))
        }
    }
}

@Composable
private fun PaneHeader(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = PvotSpacing.S).semantics { heading() },
    )
}

@Composable
private fun lapColor(lap: Lap, laps: List<Lap>): Color {
    if (laps.size < 2) return Color.Unspecified
    val fastest = laps.minOf { it.lapTime }
    val slowest = laps.maxOf { it.lapTime }
    return when {
        fastest == slowest -> Color.Unspecified
        lap.lapTime == fastest -> MaterialTheme.colorScheme.primary
        lap.lapTime == slowest -> MaterialTheme.colorScheme.error
        else -> Color.Unspecified
    }
}
