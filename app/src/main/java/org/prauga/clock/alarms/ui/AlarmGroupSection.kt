/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.alarms.ui

import org.prauga.clock.provider.AlarmGroup

data class AlarmGroupSection(val group: AlarmGroup, val alarms: List<AlarmItem>) {
    val enabledCount: Int
        get() = alarms.count { it.enabled }

    val anyOn: Boolean
        get() = enabledCount > 0
}
