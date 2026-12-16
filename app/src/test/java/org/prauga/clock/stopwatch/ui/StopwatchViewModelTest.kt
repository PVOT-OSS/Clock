/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.stopwatch.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.time.Duration
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.prauga.clock.MainDispatcherRule
import org.prauga.clock.data.DataModel
import org.prauga.clock.stopwatch.data.StopwatchSessionsRepository
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowSystemClock

@RunWith(RobolectricTestRunner::class)
class StopwatchViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private val model = DataModel.getDataModel()
    private val sessions =
        StopwatchSessionsRepository(
            ApplicationProvider.getApplicationContext<Context>(),
            main.dispatcher,
        )
    private val testSubject = StopwatchViewModel(model, sessions)

    @After
    fun tearDown() {
        model.resetStopwatch()
    }

    @Test
    fun savingKeepsTheLapsInOrderAndResets() = runTest {
        testSubject.onEvent(StopwatchEvent.Start)
        advance(3)
        testSubject.onEvent(StopwatchEvent.Lap)
        advance(5)
        testSubject.onEvent(StopwatchEvent.Lap)
        testSubject.onEvent(StopwatchEvent.Pause)

        testSubject.onEvent(StopwatchEvent.Save)

        val saved = sessions.sessions.first().single()
        assertEquals(8_000L, saved.total)
        assertEquals(listOf(3_000L, 5_000L), saved.laps)
        assertTrue(model.stopwatch.isReset)
    }

    @Test
    fun savingAnUnusedStopwatchStoresNothing() = runTest {
        testSubject.onEvent(StopwatchEvent.Save)

        assertTrue(sessions.sessions.first().isEmpty())
    }

    @Test
    fun deletesOneSavedTime() = runTest {
        testSubject.onEvent(StopwatchEvent.Start)
        advance(1)
        testSubject.onEvent(StopwatchEvent.Save)

        testSubject.onEvent(
            StopwatchEvent.DeleteSession(sessions.sessions.first().single().savedAt)
        )

        assertTrue(sessions.sessions.first().isEmpty())
    }

    private fun advance(seconds: Long) = ShadowSystemClock.advanceBy(Duration.ofSeconds(seconds))
}
