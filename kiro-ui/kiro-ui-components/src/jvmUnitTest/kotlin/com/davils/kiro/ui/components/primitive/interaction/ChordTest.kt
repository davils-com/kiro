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

@file:OptIn(InternalComposeUiApi::class)

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.accordion.Accordion
import com.davils.kiro.ui.components.calendar.Calendar
import com.davils.kiro.ui.components.calendar.CalendarSelection
import com.davils.kiro.ui.components.carousel.Carousel
import com.davils.kiro.ui.components.colorpicker.ColorPicker
import com.davils.kiro.ui.components.dial.AngleSlider
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.listbox.Listbox
import com.davils.kiro.ui.components.minicalendar.MiniCalendar
import com.davils.kiro.ui.components.nativeselect.NativeSelect
import com.davils.kiro.ui.components.navigationmenu.NavigationMenu
import com.davils.kiro.ui.components.radiogroup.RadioGroup
import com.davils.kiro.ui.components.radiogroup.RadioGroupItem
import com.davils.kiro.ui.components.rating.Rating
import com.davils.kiro.ui.components.resizable.ResizablePanelGroup
import com.davils.kiro.ui.components.resizable.rememberResizableState
import com.davils.kiro.ui.components.segmentgroup.SegmentGroup
import com.davils.kiro.ui.components.slider.Slider
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.tagsinput.TagsInput
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import kotlinx.datetime.LocalDate

private const val TAGS: String = "a tags input"
private const val NEAR: String = "near"
private const val MIDDLE: String = "middle"
private const val FAR: String = "far"
private const val HALF: Float = 50f
private const val SCORE: Float = 3f

private val day: LocalDate = LocalDate(year = 2026, month = 12, day = 16)

private val places: List<String> = listOf(NEAR, MIDDLE, FAR)

private val arrows: List<Key> = listOf(Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight)

private val controls: Map<String, @Composable (log: (Any) -> Unit) -> Unit> = mapOf(
    "a slider" to { log -> Slider(value = HALF, onValueChange = log) },
    "an angle slider" to { log -> AngleSlider(value = HALF, onValueChange = log) },
    "a rating" to { log -> Rating(value = SCORE, onValueChange = log) },
    "a color picker" to { log -> ColorPicker(value = Color.Gray, onValueChange = log) },
    "a native select" to { log ->
        NativeSelect(selected = MIDDLE, onSelectedChange = log) {
            places.forEach { place -> option(value = place, label = place) }
        }
    },
    "a segment group" to { log ->
        SegmentGroup(selected = MIDDLE, onSelectedChange = log) {
            places.forEach { place -> segment(value = place) { Text(place) } }
        }
    },
    "a radio group" to { log ->
        RadioGroup(selected = MIDDLE, onSelectedChange = log) {
            places.forEach { place -> RadioGroupItem(value = place) }
        }
    },
    "tabs" to { log ->
        Tabs(selected = MIDDLE, onSelectedChange = log) {
            places.forEach { place -> tab(value = place) { Text(place) } }
        }
    },
    "a listbox" to { log ->
        Listbox(selected = setOf(MIDDLE), onSelectedChange = log) {
            places.forEach { place -> option(value = place, label = place) }
        }
    },
    "an accordion" to { _ ->
        Accordion(expanded = emptySet(), onExpandedChange = {}) {
            places.forEach { place -> item(value = place, trigger = { Text(place) }) { Text(place) } }
        }
    },
    "a navigation menu" to { _ ->
        NavigationMenu { places.forEach { place -> link(label = place, onClick = {}) } }
    },
    "a carousel" to { log -> Carousel(count = places.size) { page -> if (page > 0) log(page) } },
    "a handle between panels" to { _ ->
        ResizablePanelGroup(state = rememberResizableState(HALF, HALF), modifier = Modifier.size(100.dp)) {
            panel { Text(NEAR) }
            panel { Text(FAR) }
        }
    },
    "a calendar" to { log ->
        Calendar(selection = CalendarSelection.Single(day), onSelectionChange = { change -> log(change) })
    },
    "a mini calendar" to { log -> MiniCalendar(selected = day, onSelectedChange = { next -> next?.let(log) }) },
    TAGS to { log -> TagsInput(tags = places, onTagsChange = log) },
)

private fun chordOf(key: Key, index: Int): KeyEvent = KeyEvent(
    key = key,
    type = KeyEventType.KeyDown,
    isCtrlPressed = index == 0,
    isAltPressed = index == 1,
    isMetaPressed = index == 2,
)

@OptIn(ExperimentalTestApi::class)
class ChordTest : FunSpec({
    (controls - TAGS).forEach { (name, control) ->
        test("the arrow keys with Control, Alt and Meta pass by $name") {
            val passed = mutableListOf<Key>()
            val changes = mutableListOf<Any>()
            val requester = FocusRequester()
            val watching = Modifier.onKeyEvent { event -> passed.add(event.key) }
            runComposeUiTest {
                setContent {
                    Themed {
                        Box(modifier = watching.focusRequester(requester).focusGroup()) { control { changes += it } }
                    }
                }
                runOnIdle { requester.requestFocus() }
                repeat(times = 3) { modifier ->
                    arrows.forEach { key -> onNode(isFocused()).performKeyPress(chordOf(key = key, index = modifier)) }
                }
                waitForIdle()
            }

            changes.shouldBeEmpty()
            passed shouldContainExactly arrows + arrows + arrows
        }
    }

    test("Backspace with Control, Alt and Meta takes no tag away") {
        val changes = mutableListOf<Any>()
        val requester = FocusRequester()
        runComposeUiTest {
            setContent {
                Themed {
                    Box(modifier = Modifier.focusRequester(requester).focusGroup()) {
                        controls.getValue(TAGS).invoke { changes += it }
                    }
                }
            }
            runOnIdle { requester.requestFocus() }
            repeat(times = 6) { index ->
                onNode(isFocused()).performKeyPress(chordOf(key = Key.Backspace, index = index % 3))
            }
            waitForIdle()
        }

        changes.shouldBeEmpty()
    }
})
