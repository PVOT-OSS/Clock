/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.alarmclock

import android.content.Context
import androidx.core.content.edit
import org.prauga.clock.R

object AnalogFaces {

    enum class Face(val layout: Int, val label: Int) {
        CLASSIC(R.layout.analog_appwidget, R.string.analog_face_classic),
        MATERIAL(R.layout.analog_appwidget_material, R.string.analog_face_material),
        MINIMAL(R.layout.analog_appwidget_minimal, R.string.analog_face_minimal),
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences("analog_widget_faces", Context.MODE_PRIVATE)

    @JvmStatic
    fun layoutFor(context: Context, widgetId: Int): Int =
        Face.entries
            .getOrElse(prefs(context).getInt(widgetId.toString(), 0)) { Face.CLASSIC }
            .layout

    fun set(context: Context, widgetId: Int, face: Face) {
        prefs(context).edit { putInt(widgetId.toString(), face.ordinal) }
    }

    @JvmStatic
    fun forget(context: Context, widgetIds: IntArray) {
        prefs(context).edit { widgetIds.forEach { remove(it.toString()) } }
    }
}
