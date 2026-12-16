/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.bedtime

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

private val RESCHEDULE_ACTIONS =
    setOf(
        Intent.ACTION_BOOT_COMPLETED,
        Intent.ACTION_MY_PACKAGE_REPLACED,
        Intent.ACTION_TIME_CHANGED,
        Intent.ACTION_TIMEZONE_CHANGED,
    )

class BedtimeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (BedtimeScheduler.isModeAlarm(intent)) {
            BedtimeScheduler.onModeAlarm(context, intent)
            return
        }
        if (BedtimeScheduler.isReminder(intent)) {
            BedtimeScheduler.showReminder(context)
        } else if (intent.action !in RESCHEDULE_ACTIONS) {
            return
        }
        BedtimeScheduler.schedule(context)
    }
}
