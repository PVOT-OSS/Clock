/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.bedtime.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import org.prauga.clock.R
import org.prauga.clock.common.formatTime

private val DialMaxSize: Dp = 360.dp
private val RingWidth: Dp = 44.dp
internal const val DEGREES = 360f
private const val TOP_DEGREES = -90f

private enum class DialHandle {
    Bedtime,
    WakeUp,
}

@Composable
fun SleepDial(
    bedMinutes: Int,
    wakeMinutes: Int,
    wakeAdjustable: Boolean,
    onBedtimeChange: (Int) -> Unit,
    onWakeUpChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draggedBed by remember { mutableStateOf<Int?>(null) }
    var draggedWake by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(bedMinutes) { draggedBed = null }
    LaunchedEffect(wakeMinutes) { draggedWake = null }
    val bed = draggedBed ?: bedMinutes
    val wake =
        draggedWake
            ?: if (wakeAdjustable) wakeMinutes
            else wrapDay(bed + sleepLength(bedMinutes, wakeMinutes))
    val haptics = LocalHapticFeedback.current
    val currentBed by rememberUpdatedState(bed)
    val currentWake by rememberUpdatedState(wake)
    val bedChange by rememberUpdatedState(onBedtimeChange)
    val wakeChange by rememberUpdatedState(onWakeUpChange)
    val ringWidthPx = with(LocalDensity.current) { RingWidth.toPx() }

    BoxWithConstraints(
        modifier = modifier.widthIn(max = DialMaxSize).aspectRatio(1f),
        contentAlignment = Alignment.Center,
    ) {
        val sizePx = with(LocalDensity.current) { min(maxWidth.toPx(), maxHeight.toPx()) }
        val ringRadius = sizePx / 2 - ringWidthPx / 2

        val gesture =
            Modifier.dialDrag(
                wakeAdjustable = wakeAdjustable,
                ringRadius = ringRadius,
                ringWidthPx = ringWidthPx,
                bed = { currentBed },
                wake = { currentWake },
                onTick = { haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick) },
                onDrag = { handle, minutes ->
                    when (handle) {
                        DialHandle.Bedtime -> draggedBed = minutes
                        DialHandle.WakeUp -> draggedWake = minutes
                    }
                },
                onDrop = { handle, minutes ->
                    when (handle) {
                        DialHandle.Bedtime -> bedChange(minutes)
                        DialHandle.WakeUp -> wakeChange(minutes)
                    }
                },
            )

        DialCanvas(bed, wake, wakeAdjustable, ringWidthPx, Modifier.fillMaxSize().then(gesture))
        Text(
            text = sleepLengthText(sleepLength(bed, wake)),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        listOf(
                Triple(R.string.bedtime_schedule_title, bed, onBedtimeChange),
                Triple(R.string.wakeup_title, wake, onWakeUpChange.takeIf { wakeAdjustable }),
            )
            .forEach { (label, minutes, onChange) ->
                HandleSemantics(stringResource(label), minutes, ringRadius, ringWidthPx, onChange)
            }
    }
}

private fun Modifier.dialDrag(
    wakeAdjustable: Boolean,
    ringRadius: Float,
    ringWidthPx: Float,
    bed: () -> Int,
    wake: () -> Int,
    onTick: () -> Unit,
    onDrag: (DialHandle, Int) -> Unit,
    onDrop: (DialHandle, Int) -> Unit,
): Modifier =
    pointerInput(wakeAdjustable, ringRadius) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val center = Offset(size.width / 2f, size.height / 2f)
            val handle =
                when {
                    near(down.position, center, ringRadius, bed(), ringWidthPx) ->
                        DialHandle.Bedtime
                    wakeAdjustable &&
                        near(down.position, center, ringRadius, wake(), ringWidthPx) ->
                        DialHandle.WakeUp
                    else -> null
                } ?: return@awaitEachGesture
            down.consume()
            val start = if (handle == DialHandle.Bedtime) bed() else wake()
            var last = start
            drag(down.id) { change ->
                change.consume()
                val minutes = minutesAt(change.position - center)
                if (minutes != last) {
                    last = minutes
                    onTick()
                    onDrag(handle, minutes)
                }
            }
            if (last != start) onDrop(handle, last)
        }
    }

@Composable
private fun HandleSemantics(
    label: String,
    minutes: Int,
    ringRadius: Float,
    ringWidthPx: Float,
    onChange: ((Int) -> Unit)?,
) {
    val context = LocalContext.current
    val later = stringResource(R.string.bedtime_dial_later)
    val earlier = stringResource(R.string.bedtime_dial_earlier)
    val time = formatTime(context, minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR)
    val at = handleCenter(Offset.Zero, ringRadius, minutes)
    val sizeDp = with(LocalDensity.current) { ringWidthPx.toDp() }
    Box(
        Modifier.offset { IntOffset(at.x.roundToInt(), at.y.roundToInt()) }
            .size(sizeDp)
            .semantics {
                contentDescription = label
                stateDescription = time
                if (onChange != null) {
                    progressBarRangeInfo =
                        ProgressBarRangeInfo(
                            current = minutes.toFloat(),
                            range = 0f..(MINUTES_PER_DAY - DIAL_STEP_MINUTES).toFloat(),
                            steps = MINUTES_PER_DAY / DIAL_STEP_MINUTES - 2,
                        )
                    setProgress { target ->
                        onChange(snapToStep(target))
                        true
                    }
                    customActions =
                        listOf(
                            CustomAccessibilityAction(later) {
                                onChange(wrapDay(minutes + DIAL_STEP_MINUTES))
                                true
                            },
                            CustomAccessibilityAction(earlier) {
                                onChange(wrapDay(minutes - DIAL_STEP_MINUTES))
                                true
                            },
                        )
                }
            }
    )
}

@Composable
internal fun sleepLengthText(minutes: Int): String {
    val hours = minutes / MINUTES_PER_HOUR
    val rest = minutes % MINUTES_PER_HOUR
    val hoursText = pluralStringResource(R.plurals.bedtime_sleep_hours, hours, hours)
    return if (rest == 0) hoursText
    else
        stringResource(
            R.string.bedtime_sleep_length,
            hoursText,
            pluralStringResource(R.plurals.bedtime_sleep_minutes, rest, rest),
        )
}

internal fun angleOf(minutes: Int): Float = minutes * DEGREES / MINUTES_PER_DAY + TOP_DEGREES

internal fun handleCenter(center: Offset, radius: Float, minutes: Int): Offset {
    val radians = Math.toRadians(angleOf(minutes).toDouble())
    return Offset(
        center.x + radius * cos(radians).toFloat(),
        center.y + radius * sin(radians).toFloat(),
    )
}

private fun near(
    position: Offset,
    center: Offset,
    ringRadius: Float,
    minutes: Int,
    hitRadius: Float,
): Boolean {
    val handle = handleCenter(center, ringRadius, minutes)
    return hypot(position.x - handle.x, position.y - handle.y) <= hitRadius
}

private fun minutesAt(fromCenter: Offset): Int {
    val degrees =
        Math.toDegrees(atan2(fromCenter.y, fromCenter.x).toDouble()).toFloat() - TOP_DEGREES
    return snapToStep(((degrees % DEGREES) + DEGREES) % DEGREES * MINUTES_PER_DAY / DEGREES)
}
