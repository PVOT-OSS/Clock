/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.bedtime.ui

import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import org.prauga.clock.R

@Composable
internal fun DialCanvas(
    bed: Int,
    wake: Int,
    wakeAdjustable: Boolean,
    ringWidthPx: Float,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val labels = hourLabels()
    val labelStyle = MaterialTheme.typography.labelMedium.copy(color = colors.onSurfaceVariant)
    val moon = painterResource(R.drawable.ic_t_moon)
    val alarm = painterResource(R.drawable.ic_t_alarm)
    val iconSizePx = with(LocalDensity.current) { HandleIconSize.toPx() }
    val tickPx = with(LocalDensity.current) { TickRadius.toPx() }

    Canvas(modifier) {
        val ringRadius = size.minDimension / 2 - ringWidthPx / 2
        val ringTopLeft = Offset(center.x - ringRadius, center.y - ringRadius)
        val ringSize = Size(ringRadius * 2, ringRadius * 2)
        drawCircle(
            color = colors.surfaceContainerHigh,
            radius = ringRadius,
            style = Stroke(ringWidthPx),
        )
        drawHours(
            measurer,
            labels,
            labelStyle,
            ringRadius - ringWidthPx,
            tickPx,
            colors.outlineVariant,
        )
        drawArc(
            color = colors.primary,
            startAngle = angleOf(bed),
            sweepAngle = sleepLength(bed, wake) * DEGREES / MINUTES_PER_DAY,
            useCenter = false,
            topLeft = ringTopLeft,
            size = ringSize,
            style = Stroke(ringWidthPx, cap = StrokeCap.Round),
        )
        drawHandle(
            moon,
            handleCenter(center, ringRadius, bed),
            ringWidthPx,
            iconSizePx,
            colors.onPrimary,
            colors.primaryContainer,
        )
        drawHandle(
            alarm,
            handleCenter(center, ringRadius, wake),
            ringWidthPx,
            iconSizePx,
            if (wakeAdjustable) colors.onPrimary else colors.onSurfaceVariant,
            colors.primaryContainer,
        )
    }
}

private fun DrawScope.drawHours(
    measurer: TextMeasurer,
    labels: List<String>,
    labelStyle: TextStyle,
    tickRadius: Float,
    tickPx: Float,
    tickColor: Color,
) {
    for (hour in 0 until HOURS_PER_DAY) {
        if (hour % LABEL_HOURS_APART == 0) {
            val layout = measurer.measure(labels[hour / LABEL_HOURS_APART], labelStyle)
            val at = handleCenter(center, tickRadius, hour * MINUTES_PER_HOUR)
            drawText(
                layout,
                topLeft = Offset(at.x - layout.size.width / 2f, at.y - layout.size.height / 2f),
            )
        } else {
            drawCircle(
                color = tickColor,
                radius = tickPx,
                center = handleCenter(center, tickRadius, hour * MINUTES_PER_HOUR),
            )
        }
    }
}

private fun DrawScope.drawHandle(
    icon: Painter,
    at: Offset,
    ringWidthPx: Float,
    iconSizePx: Float,
    tint: Color,
    fill: Color,
) {
    drawCircle(color = fill, radius = ringWidthPx / 2 - ringWidthPx / 10, center = at)
    translate(at.x - iconSizePx / 2, at.y - iconSizePx / 2) {
        with(icon) { draw(Size(iconSizePx, iconSizePx), colorFilter = ColorFilter.tint(tint)) }
    }
}

@Composable
private fun hourLabels(): List<String> {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val pattern =
        DateFormat.getBestDateTimePattern(
            locale,
            if (DateFormat.is24HourFormat(context)) "H" else "ha",
        )
    return remember(pattern, locale) {
        val formatter = DateTimeFormatter.ofPattern(pattern, locale)
        (0 until HOURS_PER_DAY step LABEL_HOURS_APART).map { LocalTime.of(it, 0).format(formatter) }
    }
}

private val HandleIconSize: Dp = 20.dp
private val TickRadius: Dp = 1.5.dp
private const val LABEL_HOURS_APART = 6
private const val HOURS_PER_DAY = 24
