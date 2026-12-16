/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.provider

import java.time.LocalDate
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.prauga.clock.data.Weekdays
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AlarmDatesTest {

    private val monday = LocalDate.of(2026, 11, 23)
    private val now = at(monday, 12, 0)

    @Test
    fun oneTimeAlarmRingsOnItsDate() {
        val alarm = Alarm(7, 30).apply { scheduledDate = monday.plusDays(10).toEpochDay() }

        assertNext(at(monday.plusDays(10), 7, 30), alarm)
    }

    @Test
    fun oneTimeAlarmWhoseDatePassedRingsAtTheNextSuchTime() {
        val alarm = Alarm(7, 30).apply { scheduledDate = monday.toEpochDay() }

        assertNext(at(monday.plusDays(1), 7, 30), alarm)
    }

    @Test
    fun pausedAlarmSkipsEveryDayOfThePause() {
        val alarm = daily()
        alarm.pauseStart = monday.toEpochDay()
        alarm.pauseEnd = monday.plusDays(3).toEpochDay()

        assertNext(at(monday.plusDays(4), 7, 30), alarm)
    }

    @Test
    fun alarmRingsBeforeAPauseThatHasNotBegun() {
        val alarm = daily()
        alarm.pauseStart = monday.plusDays(2).toEpochDay()
        alarm.pauseEnd = monday.plusDays(3).toEpochDay()

        assertNext(at(monday.plusDays(1), 7, 30), alarm)
    }

    @Test
    fun pauseEndsAfterItsLastDay() {
        val alarm = daily()
        alarm.pauseStart = monday.minusDays(2).toEpochDay()
        alarm.pauseEnd = monday.toEpochDay()

        assertTrue(AlarmDates.isPaused(alarm, now))
        assertFalse(AlarmDates.isPaused(alarm, at(monday.plusDays(1), 0, 0)))
    }

    private fun daily() = Alarm(7, 30).apply { daysOfWeek = Weekdays.fromBits(EVERY_DAY) }

    private fun assertNext(expected: Calendar, alarm: Alarm) =
        assertEquals(expected.time, AlarmDates.nextAlarmTime(alarm, now).time)

    private fun at(date: LocalDate, hour: Int, minute: Int) =
        AlarmDates.at(date.toEpochDay(), hour, minute, TimeZone.getTimeZone("UTC"))

    private companion object {
        const val EVERY_DAY = 0x7F
    }
}
