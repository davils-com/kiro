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

package com.davils.kiro.ui.components.sidebar.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.sidebar.Sidebar
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.SidebarContent
import com.davils.kiro.ui.components.sidebar.SidebarGroup
import com.davils.kiro.ui.components.sidebar.SidebarHeader
import com.davils.kiro.ui.components.sidebar.SidebarHeaderRow
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarState
import com.davils.kiro.ui.components.sidebar.SidebarTrigger
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.User
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LAST: Int = 3

private const val SIZE: String = "Font size"

private const val SCALE: String = "Interface scale"

private const val LANGUAGE: String = "Gr\u00F6\u00DFe der Sprache"

private const val PLACEHOLDER: String = "Search..."

private const val TOGGLE: String = "Toggle Sidebar"

private val hits: List<SidebarSearchHit<Int>> = listOf(
    SidebarSearchHit(value = 1, label = SCALE, path = listOf("Interface", "Appearance"), icon = Lucide.User),
    SidebarSearchHit(value = 2, label = SIZE, path = listOf("Appearance"), keywords = listOf("text")),
    SidebarSearchHit(value = LAST, label = LANGUAGE),
)

@Composable
private fun Searched(
    sidebar: SidebarState = remember { SidebarState() },
    state: SidebarSearchState<Int> = rememberSidebarSearchState(),
    options: SidebarSearchOptions<Int> = SidebarSearchOptions(),
    entries: List<SidebarSearchHit<Int>> = hits,
    onSelect: (Int) -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    Themed(theme = reducedMotion) {
        SidebarProvider(state = sidebar) {
            Sidebar(collapsible = SidebarCollapsible.Icon) {
                SidebarHeader {
                    SidebarHeaderRow(leading = { SidebarTrigger() }) {
                        SidebarSearchField(
                            query = query,
                            onQueryChange = { typed -> query = typed },
                            state = state,
                            options = options,
                        )
                    }
                }
                SidebarContent {
                    SidebarGroup {
                        SidebarSearchHits(
                            hits = entries,
                            query = query,
                            state = state,
                            onSelect = onSelect,
                            options = options,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.typed(text: String) {
    onNode(hasSetTextAction()).performTextInput(text)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key) {
    onNode(hasSetTextAction()).performKeyInput { pressKey(key) }
}

@OptIn(ExperimentalTestApi::class)
class SidebarSearchTest : FunSpec({
    context("a search of a sidebar") {
        test("shows only what matches, with its path and by its keywords too") {
            runComposeUiTest {
                setContent { Searched() }
                onNodeWithText(SCALE).assertExists()
                onNodeWithText("Interface \u203A Appearance").assertExists()
                typed("grosse")
                onNodeWithText(LANGUAGE).assertExists()
                onNodeWithText(SCALE).assertDoesNotExist()
                press(Key.Escape)
                typed("text")
                onNodeWithText(SIZE).assertExists()
                onNodeWithText(LANGUAGE).assertDoesNotExist()
            }
        }

        test("moves through the hits with the arrow keys, takes one with Enter and empties with Escape") {
            val taken = mutableListOf<Int>()
            runComposeUiTest {
                setContent { Searched(onSelect = { value -> taken += value }) }
                typed("s")
                onNodeWithText(SCALE).assertIsSelected()
                press(Key.DirectionDown)
                onNodeWithText(SIZE).assertIsSelected()
                onNodeWithText(SCALE).assertIsNotSelected()
                press(Key.DirectionUp)
                press(Key.DirectionUp)
                onNodeWithText(LANGUAGE).assertIsSelected()
                press(Key.Enter)
                taken shouldBe listOf(LAST)
                press(Key.Escape)
                onNodeWithText(PLACEHOLDER).assertExists()
            }
        }

        test("takes the first hit again after more was typed") {
            val taken = mutableListOf<Int>()
            runComposeUiTest {
                setContent { Searched(onSelect = { value -> taken += value }) }
                typed("s")
                press(Key.DirectionDown)
                typed("c")
                press(Key.Enter)
                taken shouldBe listOf(1)
            }
        }

        test("shows at most ten hits, or as many as it is told") {
            val many = List(size = 12) { index -> SidebarSearchHit(value = index, label = "Entry ${'a' + index}") }
            runComposeUiTest {
                setContent { Searched(entries = many) }
                typed("entry")
                onNodeWithText("Entry j").assertExists()
                onNodeWithText("Entry k").assertDoesNotExist()
            }
            runComposeUiTest {
                setContent { Searched(entries = many, options = SidebarSearchOptions(limit = 1)) }
                onNodeWithText("Entry a").assertExists()
                onNodeWithText("Entry b").assertDoesNotExist()
            }
            shouldThrow<IllegalArgumentException> { SidebarSearchOptions<Int>(limit = 0) }
        }

        test("says that nothing matches, in the words it is given") {
            val options = SidebarSearchOptions<Int>(placeholder = "Find", emptyText = "Nothing here")
            runComposeUiTest {
                setContent { Searched(options = options) }
                onNodeWithText("Find").assertExists()
                typed("xyz")
                onNodeWithText("Nothing here").assertExists()
                press(Key.Enter)
                onNodeWithContentDescription("Clear").performClick()
                onNodeWithText(SCALE).assertExists()
                onNode(hasSetTextAction()).assertIsFocused()
            }
        }

        test("keeps the hits of a caller that searched already") {
            val options = SidebarSearchOptions<Int>(filter = SidebarSearchFilter.none())
            runComposeUiTest {
                setContent { Searched(options = options) }
                typed("xyz")
                onNodeWithText(SCALE).assertExists()
            }
        }

        test("opens a sidebar collapsed to its icons and brings the focus into the field") {
            val sidebar = SidebarState(isInitiallyOpen = false)
            runComposeUiTest {
                setContent { Searched(sidebar = sidebar) }
                onNode(hasSetTextAction()).assertDoesNotExist()
                onNodeWithContentDescription(PLACEHOLDER).performClick()
                waitUntil { sidebar.isOpen }
                onNode(hasSetTextAction()).assertIsFocused()
            }
        }

        test("stands beside a button that keeps its place while the sidebar is collapsed to its icons") {
            val sidebar = SidebarState()
            runComposeUiTest {
                setContent { Searched(sidebar = sidebar) }
                val trigger = onNodeWithContentDescription(TOGGLE)
                val open = trigger.getBoundsInRoot()
                val field = onNode(hasSetTextAction()).getBoundsInRoot()
                (field.left > open.right) shouldBe true
                trigger.performClick()
                waitUntil { !sidebar.isOpen }
                waitForIdle()
                trigger.getBoundsInRoot() shouldBe open
                val icon = onNodeWithContentDescription(PLACEHOLDER).getBoundsInRoot()
                icon.left + icon.right shouldBe open.left + open.right
                (icon.top > open.bottom) shouldBe true
            }
        }

        test("brings the focus into the field on request") {
            val state = SidebarSearchState<Int>()
            runComposeUiTest {
                setContent { Searched(state = state) }
                state.focus()
                waitForIdle()
                onNode(hasSetTextAction()).assertIsFocused()
                state.highlighted shouldBe 1
            }
        }
    }
})
