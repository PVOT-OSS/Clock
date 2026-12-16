/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.worldclock.ui

import com.prauga.pvot.coreui.UiState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.prauga.clock.data.City
import org.prauga.clock.data.DataModel
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CitySelectionViewModelTest {

    private val model = DataModel.getDataModel()
    private val testSubject = CitySelectionViewModel(model)

    @After
    fun tearDown() {
        model.setSelectedCities(emptyList())
    }

    @Test
    fun searchIgnoresCaseAndSpacesAround() {
        assertTrue("Tokyo" in search(" toky ").map { it.name })
        assertTrue(search("no such place").isEmpty())
    }

    @Test
    fun tickedCitiesAreStoredOnSave() {
        val tokyo = search("tokyo").single { it.name == "Tokyo" }
        val london = search("london").single { it.name == "London" }
        listOf(tokyo, london, london).forEach {
            testSubject.onEvent(CitySelectionEvent.Toggle(it))
        }
        assertTrue(model.selectedCities.isEmpty())

        testSubject.onEvent(CitySelectionEvent.Save)

        assertEquals(listOf("Tokyo"), model.selectedCities.map { it.name })
    }

    private fun search(text: String): List<City> {
        testSubject.onEvent(CitySelectionEvent.Search(text))
        return (testSubject.state.value as UiState.Success).data.sections.flatMap { it.cities }
    }
}
