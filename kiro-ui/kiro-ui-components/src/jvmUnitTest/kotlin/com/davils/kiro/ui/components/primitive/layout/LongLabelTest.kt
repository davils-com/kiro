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

package com.davils.kiro.ui.components.primitive.layout

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertAny
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.autocomplete.Autocomplete
import com.davils.kiro.ui.components.bottomnavigation.BottomNavigation
import com.davils.kiro.ui.components.buttongroup.ButtonGroup
import com.davils.kiro.ui.components.chart.ChartTooltipIndicator
import com.davils.kiro.ui.components.chart.chartStyle
import com.davils.kiro.ui.components.chart.frame.ChartTooltipPanel
import com.davils.kiro.ui.components.chart.frame.TooltipModel
import com.davils.kiro.ui.components.chart.frame.TooltipRow
import com.davils.kiro.ui.components.chart.spec.TooltipSpec
import com.davils.kiro.ui.components.combobox.Combobox
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.limelightnav.LimelightNav
import com.davils.kiro.ui.components.listbox.Listbox
import com.davils.kiro.ui.components.menudock.MenuDock
import com.davils.kiro.ui.components.nativeselect.NativeSelect
import com.davils.kiro.ui.components.segmentgroup.SegmentGroup
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.togglegroup.ToggleGroup
import io.kotest.core.spec.style.FunSpec

private const val WORDS: Int = 8_000

private const val WORD: String = "word"

private const val SHORT: String = "short"

private const val OPEN: String = "Open"

private const val NARROW: Int = 80

private const val COLLAPSED: Int = 12

private val long: String = "$WORD ".repeat(WORDS)

@OptIn(ExperimentalTestApi::class)
class LongLabelTest : FunSpec({
    context("a very long label") {
        places().forEach { [name, content] ->
            test("shows in $name") {
                runComposeUiTest {
                    setContent { Themed(theme = reducedMotion, content = content) }

                    onNodeWithText(text = WORD, substring = true).assertExists()
                }
            }
        }

        test("shows in an open menu") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        DropdownMenu(expanded = true, onExpandedChange = {}, trigger = { Text(OPEN) }) {
                            item(label = long, onClick = {}, shortcut = SHORT)
                        }
                    }
                }

                onNodeWithText(text = WORD, substring = true).assertExists()
            }
        }

        test("shows in an open combobox") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Combobox(
                            items = listOf(SHORT, long),
                            selected = SHORT,
                            onSelectedChange = {},
                            label = { text -> text },
                            modifier = Modifier.width(NARROW.dp),
                        )
                    }
                }
                onNodeWithText(SHORT).performClick()
                waitForIdle()

                onNodeWithText(text = WORD, substring = true).assertExists()
            }
        }

        test("shows in an open native select") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        NativeSelect(selected = SHORT, onSelectedChange = {}, modifier = Modifier.width(NARROW.dp)) {
                            option(value = SHORT, label = SHORT)
                            option(value = long, label = long)
                        }
                    }
                }
                onNodeWithText(SHORT).performClick()
                waitForIdle()

                onNodeWithText(text = WORD, substring = true).assertExists()
            }
        }

        test("shows among the suggestions of an autocomplete") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Autocomplete(value = "w", onValueChange = {}, suggestions = listOf(long))
                    }
                }
                onNode(hasSetTextAction()).performTextInput("o")
                waitForIdle()

                onNode(hasText(text = "$WORD $WORD", substring = true)).assertExists()
            }
        }
    }

    context("a navigation in a panel narrower than its gaps") {
        List(COLLAPSED + 1) { width -> width }.forEach { width ->
            test("shows at a width of $width") {
                runComposeUiTest {
                    setContent {
                        Themed(theme = reducedMotion) {
                            Box(modifier = Modifier.width(width.dp)) { Navigations() }
                        }
                    }

                    onAllNodesWithText(SHORT).assertAny(hasText(SHORT))
                }
            }
        }
    }
})

private val row = TooltipRow(color = Color.Black, name = long, value = 1.0, icon = null)

private fun places(): List<Pair<String, @Composable () -> Unit>> = listOf(
    "a listbox" to { Listbox(selected = emptySet<Int>(), onSelectedChange = {}) { option(value = 1, label = long) } },
    "vertical tabs" to {
        Tabs(selected = 1, onSelectedChange = {}, orientation = Orientation.Vertical) {
            tab(value = 1) { Text(long) }
        }
    },
    "tabs that scroll" to {
        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            Tabs(selected = 1, onSelectedChange = {}) { tab(value = 1) { Text(long) } }
        }
    },
    "a vertical toggle group" to {
        ToggleGroup(selected = emptySet<Int>(), onSelectedChange = {}, orientation = Orientation.Vertical) {
            item(value = 1) { Text(long) }
        }
    },
    "a vertical button group" to { ButtonGroup(orientation = Orientation.Vertical) { item { Text(long) } } },
    "a vertical segment group" to {
        SegmentGroup(selected = 1, onSelectedChange = {}, orientation = Orientation.Vertical) {
            segment(value = 1) { Text(long) }
        }
    },
    "the tooltip of a chart" to {
        ChartTooltipPanel(
            model = TooltipModel(label = SHORT, rows = listOf(row)),
            spec = TooltipSpec(
                indicator = ChartTooltipIndicator.Dot,
                isLabelHidden = false,
                isIndicatorHidden = false,
                format = Double::toString,
            ),
            style = chartStyle().tooltip,
        )
    },
)

@Composable
private fun Navigations() {
    val items = List(size = 5) { index -> index }
    LimelightNav(selected = 0, onSelectedChange = {}, modifier = Modifier.fillMaxWidth()) {
        items.forEach { index -> item(value = index, label = SHORT) }
    }
    MenuDock(selected = 0, onSelectedChange = {}, modifier = Modifier.fillMaxWidth()) {
        items.forEach { index -> item(value = index, label = SHORT) {} }
    }
    BottomNavigation(selected = 0, onSelectedChange = {}, modifier = Modifier.fillMaxWidth()) {
        items.forEach { index -> item(value = index, label = SHORT) {} }
    }
    SegmentGroup(selected = 0, onSelectedChange = {}, modifier = Modifier.fillMaxWidth()) {
        items.forEach { index -> segment(value = index) { Text(SHORT) } }
    }
}
