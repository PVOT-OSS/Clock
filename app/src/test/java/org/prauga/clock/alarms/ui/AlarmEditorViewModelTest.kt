/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.alarms.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.prauga.pvot.coreui.UiState
import java.util.Calendar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.prauga.clock.MainDispatcherRule
import org.prauga.clock.alarms.data.AlarmRepository
import org.prauga.clock.data.DataModel
import org.prauga.clock.data.Weekdays
import org.prauga.clock.provider.Alarm
import org.prauga.clock.provider.AlarmDates
import org.prauga.clock.settings.SettingsActivity
import org.prauga.clock.settings.data.SettingsRepository
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AlarmEditorViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val settings = SettingsRepository(context)
    private val repository = AlarmRepository(context, main.dispatcher)

    @Test
    fun choosingADayDropsTheDate() = runTest {
        val testSubject = editor(Alarm.INVALID_ID)
        testSubject.onEvent(AlarmEditorEvent.SetDate(21_000L))

        testSubject.onEvent(AlarmEditorEvent.SetDay(Calendar.MONDAY, true))

        val draft = testSubject.draft()
        assertTrue(Weekdays.fromBits(draft.days).isBitOn(Calendar.MONDAY))
        assertEquals(AlarmDates.NONE, draft.scheduledDate)
    }

    @Test
    fun clearingTheLastDayDropsThePause() = runTest {
        val testSubject = editor(Alarm.INVALID_ID)
        testSubject.onEvent(AlarmEditorEvent.SetDay(Calendar.MONDAY, true))
        testSubject.onEvent(AlarmEditorEvent.SetPause(21_000L, 21_005L))
        assertEquals(21_005L, testSubject.draft().pauseEnd)

        testSubject.onEvent(AlarmEditorEvent.SetDay(Calendar.MONDAY, false))

        assertEquals(AlarmDates.NONE, testSubject.draft().pauseStart)
        assertEquals(AlarmDates.NONE, testSubject.draft().pauseEnd)
    }

    @Test
    fun aNewGroupIsChosenRightAway() = runTest {
        val id = repository.createGroup("Work")
        val testSubject = editor(Alarm.INVALID_ID)

        testSubject.onEvent(AlarmEditorEvent.SetGroup(id))

        assertEquals(id, testSubject.draft().groupId)
    }

    @Test
    fun aStoredAlarmOpensWithItsValuesAndNoVanishedGroup() = runTest {
        val stored =
            Alarm.addAlarm(
                context.contentResolver,
                Alarm(6, 45).apply {
                    label = "Gym"
                    groupId = 99
                },
            )

        val draft = editor(stored.id).draft()

        assertFalse(draft.isNew)
        assertEquals("Gym", draft.label)
        assertEquals(6 to 45, draft.hour to draft.minute)
        assertEquals(Alarm.NO_GROUP, draft.groupId)
    }

    @Test
    fun theFirstDayOfTheWeekFollowsTheSetting() = runTest {
        val testSubject = editor(Alarm.INVALID_ID)

        settings.putString(SettingsActivity.KEY_WEEK_START, Calendar.SATURDAY.toString())

        val state = testSubject.state.first { it is UiState.Success } as UiState.Success
        assertEquals(Weekdays.Order.SAT_TO_FRI, state.data.weekdayOrder)
    }

    @Test
    fun savingADraftTurnsTheAlarmOnAndKeepsItsSound() {
        val stored = Alarm(6, 45).apply { increasingVolume = true }
        val sound = stored.alert

        AlarmDraft(stored).copy(hour = 8, label = "Late").applyTo(stored)

        assertTrue(stored.enabled)
        assertEquals(8 to "Late", stored.hour to stored.label)
        assertEquals(sound, stored.alert)
        assertTrue(stored.increasingVolume)
    }

    private fun editor(id: Long) =
        AlarmEditorViewModel(
            repository,
            DataModel.getDataModel(),
            settings,
            id,
        )

    private suspend fun AlarmEditorViewModel.draft() =
        (state.first { it is UiState.Success } as UiState.Success).data.draft
}
