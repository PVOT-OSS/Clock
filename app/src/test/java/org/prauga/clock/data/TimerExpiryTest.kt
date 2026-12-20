/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.data

import android.app.Application
import android.content.Intent
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.prauga.clock.timer.TimerService
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class TimerExpiryTest {

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val model = DataModel.getDataModel()

    @After
    fun tearDown() {
        model.timers.toList().forEach(model::removeTimer)
    }

    @Test
    fun aTimerShorterThanTheAlarmMinimumExpiresOnTime() {
        val timer = model.addTimer(2_000L, "", false)
        model.startTimer(timer)
        val expired = TimerService.createTimerExpiredIntent(context, timer)

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1_999L))
        assertNull(nextExpiry())

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1L))
        val started = nextExpiry()
        assertEquals(expired.component, started?.component)
        assertEquals(timer.id, started?.getIntExtra(TimerService.EXTRA_TIMER_ID, -1))
    }

    private fun nextExpiry(): Intent? {
        val expiredAction = TimerService.createTimerExpiredIntent(context, null).action
        val shadow = shadowOf(context)
        while (true) {
            val intent = shadow.nextStartedService ?: return null
            if (intent.action == expiredAction) return intent
        }
    }
}
