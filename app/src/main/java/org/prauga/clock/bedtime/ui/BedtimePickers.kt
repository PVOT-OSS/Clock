/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.bedtime.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue

class BedtimePickers(
    bedtime: Boolean = false,
    reminder: Boolean = false,
    wakeUp: Boolean = false,
    intro: Boolean = false,
    goal: Boolean = false,
) {
    var bedtime by mutableStateOf(bedtime)
    var reminder by mutableStateOf(reminder)
    var wakeUp by mutableStateOf(wakeUp)
    var intro by mutableStateOf(intro)
    var goal by mutableStateOf(goal)

    companion object {
        val Saver =
            listSaver<BedtimePickers, Boolean>(
                save = { listOf(it.bedtime, it.reminder, it.wakeUp, it.intro, it.goal) },
                restore = { BedtimePickers(it[0], it[1], it[2], it[3], it[4]) },
            )
    }
}
