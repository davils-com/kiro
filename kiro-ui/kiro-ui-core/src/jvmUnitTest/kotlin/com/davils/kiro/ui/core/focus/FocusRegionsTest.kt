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
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.focus.fixture.Target
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val BAR: String = "bar"

private const val SIDE: String = "side"

private const val CONTENT: String = "content"

private fun firstOf(name: String): String = "$name-first"

@Composable
private fun Region(name: String) {
    Column(Modifier.focusRegion()) {
        Target(firstOf(name), Modifier.initialFocus())
        Target("$name-second")
    }
}

@OptIn(ExperimentalTestApi::class)
private fun regionTest(direction: LayoutDirection, block: ComposeUiTest.(regions: FocusRegions) -> Unit) {
    var regions: FocusRegions? = null
    runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                ThemeProvider(theme = Theme.light()) {
                    regions = LocalFocusRegions.current
                    Column {
                        Region(BAR)
                        Row {
                            Region(SIDE)
                            Region(CONTENT)
                        }
                    }
                }
            }
        }
        waitForIdle()
        regions?.let { found -> block(found) }
    }
}

@OptIn(ExperimentalTestApi::class)
class FocusRegionsTest : FunSpec({
    test("go round in the order of the layout") {
        regionTest(LayoutDirection.Ltr) { regions ->
            listOf(BAR, SIDE, CONTENT, BAR).forEach { name ->
                runOnIdle { regions.next() shouldBe true }
                onNodeWithTag(firstOf(name)).assertIsFocused()
            }
        }
    }

    test("go back and start at the last region") {
        regionTest(LayoutDirection.Ltr) { regions ->
            listOf(CONTENT, SIDE, BAR, CONTENT).forEach { name ->
                runOnIdle { regions.previous() shouldBe true }
                onNodeWithTag(firstOf(name)).assertIsFocused()
            }
        }
    }

    test("follow the direction of the text") {
        regionTest(LayoutDirection.Rtl) { regions ->
            listOf(BAR, SIDE, CONTENT).forEach { name ->
                runOnIdle { regions.next() }
                onNodeWithTag(firstOf(name)).assertIsFocused()
            }
        }
    }

    test("return to the last element of a region") {
        regionTest(LayoutDirection.Ltr) { regions ->
            onNodeWithTag("$SIDE-second").requestFocus()
            runOnIdle { regions.next() }
            onNodeWithTag(firstOf(CONTENT)).assertIsFocused()
            runOnIdle { regions.previous() }
            onNodeWithTag("$SIDE-second").assertIsFocused()
        }
    }

    test("go on with another state and other regions that a region gets") {
        val states = listOf(FocusScopeState(), FocusScopeState())
        val all = listOf(FocusRegions(), FocusRegions())
        var current by mutableIntStateOf(0)
        runComposeUiTest {
            setContent {
                ThemeProvider(theme = Theme.light()) {
                    Column(Modifier.focusRegion(state = states[current], regions = all[current])) { Target(CONTENT) }
                }
            }
            onNodeWithTag(CONTENT).requestFocus()
            waitForIdle()
            states.map { state -> state.hasFocus } shouldContainExactly listOf(true, false)
            current = 1
            waitForIdle()
            states.map { state -> state.hasFocus } shouldContainExactly listOf(false, true)
            all.map { regions -> "$regions" } shouldContainExactly
                listOf("FocusRegions(regions=0)", "FocusRegions(regions=1)")
        }
    }

    test("do nothing without a region") {
        FocusRegions().next() shouldBe false
        FocusRegions().previous() shouldBe false
    }
})
