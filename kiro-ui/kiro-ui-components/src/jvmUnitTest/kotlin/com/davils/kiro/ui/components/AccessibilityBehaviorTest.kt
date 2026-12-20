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

@file:OptIn(ExperimentalTestApi::class)

package com.davils.kiro.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.alert.AlertTitle
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.alertdialog.AlertDialogDescription
import com.davils.kiro.ui.components.alertdialog.AlertDialogTitle
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.chart.ChartConfig
import com.davils.kiro.ui.components.chart.ChartContainer
import com.davils.kiro.ui.components.chart.ChartKey
import com.davils.kiro.ui.components.chart.ChartPoint
import com.davils.kiro.ui.components.chart.ChartSeries
import com.davils.kiro.ui.components.chart.ChartStyles
import com.davils.kiro.ui.components.chart.ChartTable
import com.davils.kiro.ui.components.chart.LineChart
import com.davils.kiro.ui.components.datatable.DataTable
import com.davils.kiro.ui.components.datatable.DataTableColumn
import com.davils.kiro.ui.components.datatable.DataTableState
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.spoken
import com.davils.kiro.ui.components.popover.Popover
import com.davils.kiro.ui.components.popover.PopoverTitle
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.toast.ToastType
import com.davils.kiro.ui.components.toast.Toaster
import com.davils.kiro.ui.components.toast.ToasterState
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Urgency
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

private const val HINT: String = "Saves the note"

private val Sales: ChartKey = ChartKey("sales")

private val config: ChartConfig = ChartConfig(series = listOf(ChartSeries(key = Sales, label = "Sales")))

private val points: List<ChartPoint> = listOf(
    ChartPoint(label = "January", values = mapOf(Sales to 10.0)),
    ChartPoint(label = "February", values = mapOf(Sales to 20.0)),
)

private val name: DataTableColumn<String> =
    DataTableColumn(header = "Name", comparator = naturalOrder(), filterText = { row -> row }) { row -> Text(row) }

class AccessibilityBehaviorTest : FunSpec({
    context("what opens over the page") {
        test("says its title and what it asks") {
            announcing(content = {
                AlertDialog(open = true, onOpenChange = {}) {
                    AlertDialogTitle(text = "Delete it?")
                    AlertDialogDescription(text = "It is gone then")
                }
            }) { announcer ->
                announcer.announcements.last() shouldBe ("Delete it?. It is gone then" to Urgency.Polite)
                val pane = SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Delete it?")
                (SemanticsProperties.IsDialog in onNode(pane).fetchSemanticsNode().config) shouldBe true
                onNode(isHeading()).assertExists()
                findings() shouldBe emptyList()
            }
        }

        test("is a pane of its own without being a dialog as a popover") {
            announcing(content = {
                Popover(expanded = true, onExpandedChange = {}, trigger = { Text("open") }) {
                    PopoverTitle(text = "Size")
                }
            }) { announcer ->
                announcer.announcements shouldContain ("Size" to Urgency.Polite)
            }
        }
    }

    context("what appears by itself") {
        test("is said, an error at once") {
            val toaster = ToasterState()
            var isAlerting by mutableStateOf(false)
            announcing(content = {
                Toaster(toaster = toaster)
                if (isAlerting) {
                    Alert {
                        AlertTitle(text = "Offline")
                        AlertDescription(text = "Trying again")
                    }
                }
            }) { announcer ->
                runOnIdle { val _ = toaster.show(title = "Saved", description = "A minute ago") }
                waitForIdle()
                runOnIdle { val _ = toaster.show(title = "Lost", type = ToastType.Error) }
                waitForIdle()
                isAlerting = true
                waitForIdle()
                announcer.announcements shouldBe listOf(
                    "Saved A minute ago" to Urgency.Polite,
                    "Lost" to Urgency.Assertive,
                    "Offline Trying again" to Urgency.Assertive,
                )
            }
            ToasterState.durationOf(ToastType.Error) shouldBe null
            ToasterState.durationOf(ToastType.Success) shouldBe ToasterState.DefaultDuration
        }
    }

    context("a choice in a menu") {
        test("opens for a screen reader and says what the keys are on") {
            announcing(content = {
                Select(selected = "a", onSelectedChange = {}, modifier = Modifier.width(200.dp).testTag(TAG)) {
                    option(value = "a", label = "Apple")
                    option(value = "b", label = "Banana")
                }
            }) { announcer ->
                val trigger = onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
                trigger.performSemanticsAction(SemanticsActions.Expand)
                waitForIdle()
                announcer.announcements shouldBe listOf("Apple" to Urgency.Assertive)
                onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse)).assertExists()
                onNode(isFocused()).performKeyInput { pressKey(Key.DirectionDown) }
                waitForIdle()
                announcer.announcements.last() shouldBe ("Banana" to Urgency.Assertive)
                onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
                    .performSemanticsAction(SemanticsActions.Collapse)
                waitForIdle()
                trigger.assertExists()
            }
        }
    }

    context("a table") {
        test("says the column of a cell, the place of a row, the order and how many rows are left") {
            val state = DataTableState<String>()
            announcing(content = {
                DataTable(
                    data = listOf("ada", "grace"),
                    columns = listOf(name),
                    key = { row -> row },
                    state = state,
                    isSelectable = true,
                )
            }) { announcer ->
                findings() shouldBe emptyList()
                val described = SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription)

                fun spoken(): List<String?> {
                    val nodes = onAllNodes(described).fetchSemanticsNodes()
                    return nodes.map { node -> node.spoken }
                }
                val rows = listOf("Row 1 of 2", "Row 2 of 2", "Select row 1", "Select row 2")
                spoken() shouldContainExactlyInAnyOrder rows + listOf("Select all rows", "Name")
                val texts = onNodeWithText("ada").fetchSemanticsNode().config[SemanticsProperties.Text]
                texts.map { text -> text.text } shouldBe listOf("Name", "ada")
                runOnIdle { state.sortBy(name) }
                waitForIdle()
                spoken() shouldContain "Name, sorted ascending"
                runOnIdle { state.sortBy(name) }
                waitForIdle()
                spoken() shouldContain "Name, sorted descending"
                announcer.announcements shouldBe emptyList()
                runOnIdle { state.filterBy("ada") }
                waitForIdle()
                announcer.announcements shouldBe listOf("1 result" to Urgency.Polite)
            }
        }
    }

    context("a chart") {
        test("describes itself, says the point the keys are on and can be read as a table") {
            announcing(content = {
                Column {
                    ChartContainer(config = config, modifier = Modifier.width(300.dp).height(200.dp)) {
                        LineChart(data = points, modifier = Modifier.testTag(TAG)) {
                            line(key = Sales)
                            tooltip()
                        }
                    }
                    ChartTable(config = config, data = points, label = "Month")
                }
            }) { announcer ->
                val chart = onNode(
                    SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(SUMMARY)),
                )
                chart.requestFocus()
                chart.performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
                announcer.announcements.last() shouldBe ("January, Sales 10" to Urgency.Assertive)
                onNodeWithText("February").assertExists()
            }
        }

        test("says what the application wants it to say, and that it is empty") {
            announcing(content = {
                Column {
                    ChartContainer(config = config, description = "Sales doubled", aspectRatio = 4f) {
                        LineChart(data = points) { line(key = Sales) }
                    }
                    ChartContainer(config = config, aspectRatio = 4f) { LineChart(data = emptyList()) { line(Sales) } }
                }
            }) {
                listOf("Sales doubled", "No results.").forEach { text ->
                    val described = SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(text))
                    onNode(described).assertExists()
                }
            }
        }

        test("draws dashed lines only for a strong contrast") {
            ChartStyles.Default.resolve(Theme.light()).dashes shouldBe emptyList()
            ChartStyles.Default
                .resolve(Theme.highContrast(isDark = false))
                .dashes
                .first() shouldBe 0.dp
        }
    }

    context("a tooltip") {
        test("stays while the pointer is on it, closes with Escape and is said to the keyboard") {
            announcing(content = {
                Tooltip(tooltip = { Text(HINT) }, label = HINT) {
                    Button(onClick = {}, modifier = Modifier.testTag(TAG)) { Text("Save") }
                }
            }) { announcer ->
                onNodeWithTag(TAG).requestFocus()
                onNodeWithTag(TAG).performKeyInput { pressKey(Key.ShiftLeft) }
                waitForIdle()
                announcer.announcements.last() shouldBe (HINT to Urgency.Polite)
                onNodeWithText(HINT).performMouseInput { moveTo(center) }
                waitForIdle()
                onNodeWithText(HINT).assertExists()
                onNodeWithTag(TAG).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                onAllNodesWithText(HINT).fetchSemanticsNodes().size shouldBe 0
            }
        }
    }
})

private const val SUMMARY: String = "Chart of Sales, 2 points from January to February"
