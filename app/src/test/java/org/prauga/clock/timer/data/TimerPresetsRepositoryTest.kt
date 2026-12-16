/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.timer.data

import android.content.Context
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class TimerPresetsRepositoryTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val testSubject = TimerPresetsRepository(context, UnconfinedTestDispatcher())

    @Test
    fun startsWithTheFourDefaults() = runTest {
        assertEquals(listOf(5L, 10L, 30L, 45L), minutes())
    }

    @Test
    fun savesEditsAndDeletes() = runTest {
        testSubject.save(null, "Tea", 3 * MINUTE)
        val tea = testSubject.presets.first().last()
        assertEquals("Tea", tea.name)

        testSubject.save(tea.id, "Green tea", 2 * MINUTE)
        assertEquals(tea.copy(name = "Green tea", lengthMillis = 2 * MINUTE), presets().last())

        testSubject.delete(tea.id)
        assertEquals(listOf(5L, 10L, 30L, 45L), minutes())
    }

    @Test
    fun unreadableDataGivesAnEmptyList() = runTest {
        context
            .createDeviceProtectedStorageContext()
            .getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
            .edit { putString("timer_presets", "[{") }

        assertEquals(emptyList<TimerPreset>(), presets())
    }

    private suspend fun presets() = testSubject.presets.first()

    private suspend fun minutes() = presets().map { it.lengthMillis / MINUTE }

    private companion object {
        const val MINUTE = 60_000L
    }
}
