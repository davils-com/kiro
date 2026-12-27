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

package com.davils.kiro.ui.components.primitive.item

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.accordion.Accordion
import com.davils.kiro.ui.components.fixture.Kept
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.keeps
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.steps.Steps
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.togglegroup.ToggleGroup
import com.davils.kiro.ui.components.tour.Tour
import com.davils.kiro.ui.components.tour.TourState
import com.davils.kiro.ui.components.tour.TourStep
import io.kotest.core.spec.style.FunSpec

private const val FIRST: String = "North"
private const val SECOND: String = "East"
private const val THIRD: String = "South"

private val lists: Map<String, @Composable (List<String>) -> Unit> = mapOf(
    "an accordion" to { names ->
        Accordion(expanded = names.toSet(), onExpandedChange = {}, isMultiple = true) {
            names.forEach { name -> item(value = name, trigger = { Text(name) }) { Kept(name) } }
        }
    },
    "a toggle group" to { names ->
        ToggleGroup(selected = emptySet(), onSelectedChange = {}) {
            names.forEach { name -> item(value = name) { Kept(name) } }
        }
    },
    "tabs" to { names ->
        Tabs(selected = SECOND, onSelectedChange = {}) {
            names.forEach { name -> tab(value = name, content = { Text(name) }) { Kept(name) } }
        }
    },
)

@OptIn(ExperimentalTestApi::class)
class ItemContentTest : FunSpec({
    context("what an item remembers") {
        lists.forEach { [name, list] ->
            test("stays with it while the items of $name change") {
                runComposeUiTest {
                    val names = mutableStateListOf(FIRST, SECOND, THIRD)
                    setContent { Themed(reducedMotion) { list(names.toList()) } }
                    waitForIdle()

                    names.remove(FIRST)
                    waitForIdle()
                    keeps(SECOND)
                    keeps(THIRD)
                    names.add(index = 0, element = THIRD + SECOND)
                    waitForIdle()
                    keeps(SECOND)
                    keeps(THIRD + SECOND)
                }
            }
        }
    }

    context("what a part remembers") {
        test("starts anew with the next tab") {
            runComposeUiTest {
                var selected by mutableStateOf(FIRST)
                setContent {
                    Themed(reducedMotion) {
                        Tabs(selected = selected, onSelectedChange = { next -> selected = next }) {
                            listOf(FIRST, SECOND).forEach { name ->
                                tab(value = name, content = { Kept(name) }) { Text(name) }
                            }
                        }
                    }
                }
                keeps(FIRST)
                onNodeWithText(SECOND).performClick()
                waitForIdle()
                keeps(SECOND)
            }
        }

        test("starts anew with the next step") {
            runComposeUiTest {
                var current by mutableIntStateOf(0)
                setContent {
                    Themed(reducedMotion) {
                        Steps(current = current) {
                            listOf(FIRST, SECOND).forEach { name -> step(title = name, content = { Kept(name) }) }
                        }
                    }
                }
                keeps(FIRST)
                current = 1
                waitForIdle()
                keeps(SECOND)
            }
        }

        test("starts anew with the next stop of a tour") {
            runComposeUiTest {
                val state = TourState(
                    listOf(FIRST, SECOND).map { name -> TourStep(key = name, title = name, description = name) },
                )
                setContent {
                    Themed(reducedMotion) { Tour(state = state, panel = { step -> Kept(step.title) }) { Text(THIRD) } }
                }
                state.start()
                waitForIdle()
                keeps(FIRST)
                state.next()
                waitForIdle()
                keeps(SECOND)
            }
        }
    }
})
