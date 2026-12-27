/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.actionbar.ActionBar
import com.davils.kiro.ui.components.bottomnavigation.BottomNavigation
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.calendar.Calendar
import com.davils.kiro.ui.components.calendar.CalendarSelection
import com.davils.kiro.ui.components.calendar.LocalClock
import com.davils.kiro.ui.components.calendar.LocalTimeZone
import com.davils.kiro.ui.components.calendar.fixture.FixedClock
import com.davils.kiro.ui.components.calendar.fixture.fixedDay
import com.davils.kiro.ui.components.dock.Dock
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.listbox.Listbox
import com.davils.kiro.ui.components.minicalendar.MiniCalendar
import com.davils.kiro.ui.components.numberinput.NumberInput
import com.davils.kiro.ui.components.radiogroup.RadioGroup
import com.davils.kiro.ui.components.radiogroup.RadioGroupItem
import com.davils.kiro.ui.components.segmentgroup.SegmentGroup
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.maps.shouldContainExactly
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

private const val PUMP: String = "Pump"
private const val VALVE: String = "Valve"
private const val TYPED: Double = 55.0
private const val UNTOUCHED: Double = 7.0
private const val VALVE_DAY: Int = 11
private const val VALVE_DATE: String = "Wednesday, November 11, 2026"

private val devices: List<String> = listOf(PUMP, VALVE)

private val afterwards: Map<String, Double> = mapOf(PUMP to TYPED, VALVE to UNTOUCHED)

private val valveDay: LocalDate = LocalDate(year = 2026, month = 11, day = VALVE_DAY)

private fun deviceOn(date: LocalDate?): String = VALVE.takeIf { date == valveDay } ?: PUMP

private fun dayOf(device: String): LocalDate = valveDay.takeIf { device == VALVE } ?: fixedDay

private val pickers: Map<String, Picker> = mapOf(
    "a listbox" to Picker(VALVE) { chosen, onChoose ->
        Listbox(selected = setOf(chosen), onSelectedChange = { next -> onChoose(next.first()) }) {
            devices.forEach { device -> option(value = device, label = device) }
        }
    },
    "tabs" to Picker(VALVE) { chosen, onChoose ->
        Tabs(selected = chosen, onSelectedChange = onChoose) {
            devices.forEach { device -> tab(value = device) { Text(device) } }
        }
    },
    "a segment group" to Picker(VALVE) { chosen, onChoose ->
        SegmentGroup(selected = chosen, onSelectedChange = onChoose) {
            devices.forEach { device -> segment(value = device) { Text(device) } }
        }
    },
    "a radio group" to Picker(VALVE) { chosen, onChoose ->
        RadioGroup(selected = chosen, onSelectedChange = onChoose) {
            devices.forEach { device ->
                RadioGroupItem(value = device, modifier = Modifier.semantics { contentDescription = device })
            }
        }
    },
    "a bottom navigation" to Picker(VALVE) { chosen, onChoose ->
        BottomNavigation(selected = chosen, onSelectedChange = onChoose) {
            devices.forEach { device -> item(value = device, label = device) {} }
        }
    },
    "a mini calendar" to Picker(VALVE_DATE) { chosen, onChoose ->
        MiniCalendar(selected = dayOf(chosen), onSelectedChange = { date -> onChoose(deviceOn(date)) })
    },
    "a calendar" to Picker(VALVE_DATE) { chosen, onChoose ->
        Calendar(
            selection = CalendarSelection.Single(dayOf(chosen)),
            onSelectionChange = { next -> onChoose(deviceOn(next.date)) },
        )
    },
    "an action bar" to Picker(VALVE) { _, onChoose ->
        ActionBar(open = true, onClose = {}) {
            devices.forEach { device -> action { Button(onClick = { onChoose(device) }) { Text(device) } } }
        }
    },
    "a dock" to Picker(VALVE) { chosen, onChoose ->
        Dock {
            devices.forEach { device ->
                item(label = device, onClick = { onChoose(device) }, isActive = device == chosen) {}
            }
        }
    },
)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.valuesAfter(
    picker: Picker,
    choose: SemanticsNodeInteraction.() -> Unit,
): Map<String, Double> {
    val values = mutableStateMapOf(PUMP to 40.0, VALVE to UNTOUCHED)
    var chosen by mutableStateOf(PUMP)
    setContent {
        Themed {
            CompositionLocalProvider(LocalClock provides FixedClock, LocalTimeZone provides TimeZone.UTC) {
                Column {
                    NumberInput(
                        value = values[chosen],
                        onValueChange = { number -> values[chosen] = number ?: 0.0 },
                    )
                    picker.content(chosen) { device -> chosen = device }
                }
            }
        }
    }
    val field = onNode(hasSetTextAction())
    field.performMouseInput { click() }
    field.performTextReplacement("55")
    val label = hasText(picker.label).or(hasContentDescription(picker.label))
    onNode(label.and(hasClickAction())).choose()
    waitForIdle()
    chosen = VALVE
    waitForIdle()
    return values.toMap()
}

@OptIn(ExperimentalTestApi::class)
class FocusGateTest : FunSpec({
    pickers.forEach { (name, picker) ->
        test("a number that is typed goes to its record before $name shows another one") {
            runComposeUiTest {
                valuesAfter(picker) { performMouseInput { click() } } shouldContainExactly afterwards
            }
        }

        test("a number that is typed goes to its record before a touch on $name shows another one") {
            runComposeUiTest {
                valuesAfter(picker) { performTouchInput { click() } } shouldContainExactly afterwards
            }
        }
    }
})
