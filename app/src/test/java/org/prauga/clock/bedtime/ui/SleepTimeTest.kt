/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.bedtime.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SleepTimeTest {

    @Test
    fun sleepLengthCrossesMidnight() {
        assertEquals(8 * 60, sleepLength(minuteOfDay(22, 30), minuteOfDay(6, 30)))
        assertEquals(60, sleepLength(minuteOfDay(1, 0), minuteOfDay(2, 0)))
    }

    @Test
    fun dialSnapsToFiveMinutesAndWrapsTheDay() {
        assertEquals(0, snapToStep(2.4f))
        assertEquals(5, snapToStep(2.6f))
        assertEquals(0, snapToStep(1439f))
        assertEquals(1435, snapToStep(-5f))
    }

    @Test
    fun goalAllowsAQuarterHourEitherSide() {
        val goal = 8 * 60

        assertEquals(SleepGoalStatus.Below, sleepGoalStatus(goal - 16, goal))
        assertEquals(SleepGoalStatus.Meets, sleepGoalStatus(goal - 15, goal))
        assertEquals(SleepGoalStatus.Meets, sleepGoalStatus(goal + 15, goal))
        assertEquals(SleepGoalStatus.Above, sleepGoalStatus(goal + 16, goal))
    }
}
