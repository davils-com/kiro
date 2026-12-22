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

package com.davils.kiro.ui.components.datatable

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val EMAIL: String = "Email"

@OptIn(ExperimentalTestApi::class)
class DataTableTest : FunSpec({
    val email = DataTableColumn<String>(
        header = EMAIL,
        comparator = compareBy { value -> value },
    ) { value -> Text(value) }
    val status = DataTableColumn<String>(header = "Status") { Text("ok") }

    context("styles") {
        test("show an empty row of twenty-four steps of the spacing") {
            val light = Theme.light()

            DataTableStyles.Default.resolve(light).emptyHeight shouldBe light.spacing(steps = 24f)
        }
    }

    context("data table") {
        test("sorts by a header and selects rows") {
            val state = DataTableState<String>()

            runComposeUiTest {
                setContent {
                    Themed {
                        DataTable(
                            data = listOf("b@kiro.dev", "a@kiro.dev"),
                            columns = listOf(email, status),
                            key = { value -> value },
                            state = state,
                            isSelectable = true,
                        )
                    }
                }

                onAllNodesWithText(EMAIL)[0].performClick()
                onAllNodesWithText(EMAIL)[0].performClick()
                onAllNodesWithText("ok")[0].assertExists()
            }

            state.sort?.isDescending shouldBe true
        }

        test("keeps the order and the hidden columns when the columns are created anew") {
            val state = DataTableState<String>()
            val rows = listOf("a", "b")

            fun column(suffix: String): DataTableColumn<String> {
                val order = compareBy<String> { value -> value + suffix }
                return DataTableColumn(header = EMAIL, comparator = order) { value -> Text(value) }
            }

            state.sortBy(column("1"))
            state.sortBy(column("2"))
            state.view(data = rows, columns = listOf(column("3"))).rows shouldBe listOf("b", "a")
            state.sort?.isDescending shouldBe true
            state.toggleColumn(column("4"))
            state.isHidden(column("5")) shouldBe true
            state.view(data = rows, columns = listOf(column("6"))).columns shouldBe emptyList()
            state.toggleColumn(column("7"))
            state.hidden shouldBe emptySet()
        }

        test("shows a message without rows") {
            runComposeUiTest {
                setContent {
                    Themed {
                        DataTable(
                            data = emptyList(),
                            columns = listOf(email),
                            key = { value -> value },
                            emptyText = "Nothing",
                        )
                    }
                }

                onNodeWithText("Nothing").assertExists()
            }
        }
    }
})
