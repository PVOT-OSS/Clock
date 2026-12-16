/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class SunriseReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmTime = intent.getLongExtra(Sunrise.EXTRA_ALARM_TIME, 0L)
        if (alarmTime > System.currentTimeMillis()) {
            Sunrise.show(context, alarmTime)
        }
    }
}
