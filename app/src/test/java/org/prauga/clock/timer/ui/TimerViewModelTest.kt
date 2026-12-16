/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.timer.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.prauga.pvot.coreui.UiState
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
import org.prauga.clock.timer.data.TimerPresetsRepository
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TimerViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private val model = DataModel.getDataModel()
    private val testSubject =
        TimerViewModel(
            model,
            TimerPresetsRepository(
                ApplicationProvider.getApplicationContext<Context>(),
                main.dispatcher,
            ),
        )

    @After
    fun tearDown() {
        model.timers.toList().forEach(model::removeTimer)
    }

    @Test
    fun createStartsATimerWithItsLabel() = runTest {
        testSubject.onEvent(TimerEvent.Create(90_000L, "Eggs"))

        val timer = model.timers.single()
        assertTrue(timer.isRunning)
        assertEquals("Eggs", timer.label)
        assertEquals(listOf(timer.id), shownIds())
    }

    @Test
    fun pauseAndDeleteActOnTheGivenTimer() = runTest {
        testSubject.onEvent(TimerEvent.Create(60_000L, "A"))
        testSubject.onEvent(TimerEvent.Create(60_000L, "B"))
        val (a, b) = listOf("A", "B").map { label -> model.timers.single { it.label == label } }

        testSubject.onEvent(TimerEvent.Pause(a.id))
        testSubject.onEvent(TimerEvent.Delete(b.id))

        assertTrue(model.timers.single().isPaused)
        assertEquals(listOf(a.id), shownIds())
    }

    private suspend fun shownIds() =
        (testSubject.state.first { it is UiState.Success } as UiState.Success).data.timers.map {
            it.id
        }
}
