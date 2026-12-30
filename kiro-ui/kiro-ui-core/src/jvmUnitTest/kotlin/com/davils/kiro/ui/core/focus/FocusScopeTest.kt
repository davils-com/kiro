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

package com.davils.kiro.ui.core.focus

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.focus.fixture.Scoped
import com.davils.kiro.ui.core.focus.fixture.Target
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "first"

private const val SECOND: String = "second"

private const val INITIAL: String = "initial"

private const val GONE: String = "gone"

private const val OUTSIDE: String = "outside"

private const val PAGE: String = "one"

private const val OTHER_PAGE: String = "two"

private const val TEXT: String = "text"

private const val BUTTON: String = "button"

private const val PAGE_SECOND: String = "$PAGE-$SECOND"

private const val PAGE_ROW: String = "$PAGE-b"

@OptIn(ExperimentalTestApi::class)
class FocusScopeTest : FunSpec({
    context("entering a scope") {
        test("takes the focus itself, so that keys arrive before anything is focused") {
            val state = FocusScopeState()
            val keys = mutableListOf<Unit>()

            runComposeUiTest {
                setContent { Scoped(state = state, onKey = { keys += Unit }) { Target(FIRST) } }
                waitForIdle()
                onNodeWithTag(FIRST).assertIsNotFocused()
                state.hasFocus shouldBe true

                onRoot().performKeyInput { pressKey(Key.A) }
                waitForIdle()
            }

            keys.isNotEmpty() shouldBe true
        }

        test("leads to its first element with Tab") {
            val state = FocusScopeState()

            runComposeUiTest {
                setContent {
                    Scoped(state) {
                        Target(FIRST)
                        Target(SECOND)
                    }
                }
                waitForIdle()
                onRoot().performKeyInput { pressKey(Key.Tab) }
                waitForIdle()
                onNodeWithTag(FIRST).assertIsFocused()
            }
        }

        test("goes to the element with the initial focus, also when it appears later") {
            val state = FocusScopeState()
            var isLoaded by mutableStateOf(false)

            runComposeUiTest {
                setContent {
                    Scoped(state) {
                        Target(FIRST)
                        if (isLoaded) Target(INITIAL, Modifier.initialFocus())
                    }
                }
                waitForIdle()
                isLoaded = true
                waitForIdle()
                onNodeWithTag(INITIAL).assertIsFocused()
            }
        }

        test("goes on to the scope inside it that has an element with the initial focus") {
            val outer = FocusScopeState()
            val closed = FocusScopeState()
            val inner = FocusScopeState()

            runComposeUiTest {
                setContent {
                    ThemeProvider(theme = Theme.light()) {
                        Column {
                            Column(Modifier.focusScope(outer)) {
                                Target(FIRST)
                                Column(Modifier.focusScope(closed, isEnabled = false)) {
                                    Target(GONE, Modifier.initialFocus())
                                }
                                Column(Modifier.focusScope(inner)) {
                                    Target(INITIAL, Modifier.initialFocus())
                                }
                            }
                            Target(OUTSIDE)
                        }
                    }
                }
                onNodeWithTag(OUTSIDE).requestFocus()
                waitForIdle()
                runOnIdle { outer.requestFocus() shouldBe true }
                onNodeWithTag(INITIAL).assertIsFocused()
            }
        }

        test("leaves the focus of an element alone that took it first") {
            val state = FocusScopeState()
            var isLoaded by mutableStateOf(false)

            runComposeUiTest {
                setContent {
                    Scoped(state) {
                        Target(FIRST)
                        if (isLoaded) Target(INITIAL, Modifier.initialFocus())
                    }
                }
                waitForIdle()
                onNodeWithTag(FIRST).requestFocus()
                isLoaded = true
                waitForIdle()
                onNodeWithTag(FIRST).assertIsFocused()
            }
        }

        test("is refused while the scope is disabled or not shown") {
            val state = FocusScopeState()
            state.requestFocus() shouldBe false

            runComposeUiTest {
                setContent { Scoped(state = state, isEnabled = false) { Target(FIRST) } }
                waitForIdle()
                state.requestFocus() shouldBe false
                state.hasFocus shouldBe false
                onNodeWithTag(FIRST).requestFocus()
                waitForIdle()
                onNodeWithTag(FIRST).assertIsNotFocused()
            }
        }
    }

    context("keeping the focus") {
        test("takes the focus when the focused element disappears") {
            val state = FocusScopeState()
            var isShown by mutableStateOf(true)

            runComposeUiTest {
                setContent { Scoped(state) { if (isShown) Target(GONE) } }
                waitForIdle()
                onNodeWithTag(GONE).requestFocus()
                isShown = false
                waitForIdle()
                state.hasFocus shouldBe true
            }
        }

        test("takes the focus when the focused element is disabled") {
            val state = FocusScopeState()
            var isEnabled by mutableStateOf(true)

            runComposeUiTest {
                setContent { Scoped(state) { Target("save", isEnabled = isEnabled) } }
                waitForIdle()
                onNodeWithTag("save").requestFocus()
                isEnabled = false
                waitForIdle()
                state.hasFocus shouldBe true
            }
        }

        test("leaves it to the innermost scope that is still there") {
            val outer = FocusScopeState()
            val inner = FocusScopeState()
            var isShown by mutableStateOf(true)

            runComposeUiTest {
                setContent {
                    Scoped(outer) {
                        Column(Modifier.focusScope(inner)) { if (isShown) Target(GONE) }
                        Target("other")
                    }
                }
                waitForIdle()
                onNodeWithTag(GONE).requestFocus()
                isShown = false
                waitForIdle()
                inner.hasFocus shouldBe true
            }
        }

        test("comes to rest when two scopes without a common one want it") {
            val first = FocusScopeState()
            val second = FocusScopeState()

            runComposeUiTest {
                setContent {
                    Column {
                        Column(Modifier.focusScope(first, isEntered = true)) { Target(FIRST) }
                        Column(Modifier.focusScope(second, isEntered = true)) { Target(SECOND) }
                    }
                }
                waitForIdle()
                listOf(first.hasFocus, second.hasFocus).count { hasFocus -> hasFocus } shouldBe 1
            }
        }

        test("does not take back what another element outside has") {
            val inner = FocusScopeState()

            runComposeUiTest {
                setContent {
                    ThemeProvider(theme = Theme.light()) {
                        Column {
                            Column(Modifier.focusScope(inner)) { Target("inside") }
                            Target(OUTSIDE)
                        }
                    }
                }
                onNodeWithTag("inside").requestFocus()
                onNodeWithTag(OUTSIDE).requestFocus()
                waitForIdle()
                onNodeWithTag(OUTSIDE).assertIsFocused()
                inner.hasFocus shouldBe false
            }
        }
    }

    context("returning the focus") {
        test("goes back to the last element") {
            val state = FocusScopeState()

            runComposeUiTest {
                setContent {
                    ThemeProvider(theme = Theme.light()) {
                        Column {
                            Column(Modifier.focusScope(state)) {
                                Target(FIRST)
                                Target(SECOND)
                            }
                            Target(OUTSIDE)
                        }
                    }
                }
                onNodeWithTag(SECOND).requestFocus()
                onNodeWithTag(OUTSIDE).requestFocus()
                waitForIdle()
                runOnIdle { state.requestFocus() shouldBe true }
                onNodeWithTag(SECOND).assertIsFocused()

                onNodeWithTag(OUTSIDE).requestFocus()
                runOnIdle { state.forget() }
                runOnIdle { state.requestFocus() }
                waitForIdle()
                onNodeWithTag(SECOND).assertIsNotFocused()
                state.hasFocus shouldBe true
            }
        }

        test("finds the element again after the content was gone") {
            var page by mutableStateOf(PAGE)

            runComposeUiTest {
                setContent {
                    val holder = rememberSaveableStateHolder()
                    ThemeProvider(theme = Theme.light()) {
                        key(page) {
                            holder.SaveableStateProvider(page) {
                                Column(Modifier.focusScope(rememberFocusScopeState(), isEntered = true)) {
                                    Target("$page-first")
                                    Target("$page-second")
                                }
                            }
                        }
                    }
                }
                waitForIdle()
                onNodeWithTag(PAGE_SECOND).requestFocus()
                page = OTHER_PAGE
                waitForIdle()
                onNodeWithTag("two-second").assertIsNotFocused()
                page = PAGE
                waitForIdle()
                onNodeWithTag(PAGE_SECOND).assertIsFocused()
            }
        }

        test("returns to the row of a lazy list by its key and to no other when it is gone") {
            var page by mutableStateOf(PAGE)
            var rows by mutableStateOf(listOf("a", "b", "c"))

            runComposeUiTest {
                setContent {
                    val holder = rememberSaveableStateHolder()
                    ThemeProvider(theme = Theme.light()) {
                        key(page) {
                            holder.SaveableStateProvider(page) {
                                val modifier = Modifier.focusScope(rememberFocusScopeState(), isEntered = true)
                                LazyColumn(modifier) {
                                    items(count = rows.size, key = { index -> rows[index] }) { index ->
                                        val row = rows[index]
                                        Target("$page-$row", Modifier.focusAnchor("row-$row"))
                                    }
                                }
                            }
                        }
                    }
                }
                waitForIdle()
                onNodeWithTag(PAGE_ROW).requestFocus()
                page = OTHER_PAGE
                waitForIdle()
                page = PAGE
                waitForIdle()
                onNodeWithTag(PAGE_ROW).assertIsFocused()

                page = OTHER_PAGE
                waitForIdle()
                rows = listOf("a", "c")
                page = PAGE
                waitForIdle()
                onNodeWithTag("one-a").assertIsNotFocused()
                onNodeWithTag("one-c").assertIsNotFocused()
            }
        }
    }

    context("a change while it is shown") {
        test("moves the memory with the state and the name of an element") {
            val first = FocusScopeState()
            val second = FocusScopeState()
            var isSecond by mutableStateOf(false)
            var name by mutableStateOf("a")

            runComposeUiTest {
                setContent {
                    ThemeProvider(theme = Theme.light()) {
                        Column {
                            val state = second.takeIf { isSecond } ?: first
                            Column(Modifier.focusScope(state)) { Target(FIRST, Modifier.focusAnchor(name)) }
                            Target(OUTSIDE)
                        }
                    }
                }
                onNodeWithTag(FIRST).requestFocus()
                isSecond = true
                waitForIdle()
                first.requestFocus() shouldBe false
                second.hasFocus shouldBe true
                name = "b"
                waitForIdle()
                onNodeWithTag(OUTSIDE).requestFocus()
                runOnIdle { second.requestFocus() shouldBe true }
                onNodeWithTag(FIRST).assertIsFocused()
            }
        }

        test("the initial focus works without a scope") {
            runComposeUiTest {
                setContent { Target(INITIAL, Modifier.initialFocus()) }
                waitForIdle()
                onNodeWithTag(INITIAL).assertIsFocused()
            }
        }

        test("an element that is gone is replaced by the initial one") {
            val state = FocusScopeState()
            var isShown by mutableStateOf(true)

            runComposeUiTest {
                setContent {
                    ThemeProvider(theme = Theme.light()) {
                        Column {
                            Column(Modifier.focusScope(state)) {
                                Target(INITIAL, Modifier.initialFocus())
                                if (isShown) Target(GONE)
                            }
                            Target(OUTSIDE)
                        }
                    }
                }
                onNodeWithTag(GONE).requestFocus()
                onNodeWithTag(OUTSIDE).requestFocus()
                isShown = false
                waitForIdle()
                runOnIdle { state.requestFocus() }
                waitForIdle()
                onNodeWithTag(INITIAL).assertIsFocused()
            }
        }
    }

    context("text inputs") {
        test("are known for the event that goes to them") {
            val typed = mutableListOf<Boolean>()

            runComposeUiTest {
                setContent {
                    ThemeProvider(theme = Theme.light()) {
                        val modality = LocalInputModality.current
                        val keys = Modifier.onKeyEvent { event ->
                            typed += modality?.isTextInput(event) == true
                            false
                        }
                        Column(keys) {
                            BasicTextField(rememberTextFieldState(), Modifier.testTag(TEXT).textInput())
                            Target(BUTTON)
                        }
                    }
                }
                onNodeWithTag(BUTTON).requestFocus()
                onNodeWithTag(BUTTON).performKeyInput { pressKey(Key.A) }
                waitForIdle()
                typed.distinct() shouldBe listOf(false)
                typed.clear()

                onNodeWithTag(TEXT).requestFocus()
                onNodeWithTag(TEXT).performKeyInput { pressKey(Key.F5) }
                waitForIdle()
                typed.distinct() shouldBe listOf(true)
            }
        }
    }
})
