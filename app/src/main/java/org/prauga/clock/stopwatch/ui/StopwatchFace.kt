/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.stopwatch.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.theme.PvotSpacing

internal class StopwatchFace(
    val content: StopwatchContent,
    val total: Long,
    val onEvent: (StopwatchEvent) -> Unit,
    val onShowSaved: (() -> Unit)?,
    val vertical: Boolean,
)

@Composable
internal fun StopwatchFace.Ring(modifier: Modifier = Modifier) {
    StopwatchRing(
        stopwatch = content.stopwatch,
        total = total,
        modifier = Modifier.padding(PvotSpacing.L).widthIn(max = RingMaxSize).then(modifier),
    )
}

@Composable
internal fun StopwatchFace.Controls(modifier: Modifier = Modifier) {
    StopwatchControls(
        content = content,
        total = total,
        onEvent = onEvent,
        onShowSaved = onShowSaved,
        modifier = modifier.padding(top = PvotSpacing.L),
        vertical = vertical,
    )
}

private val RingMaxSize = 320.dp
