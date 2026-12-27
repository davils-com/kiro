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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.Kept
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.keeps
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec

private const val FIRST: String = "Pump 1"
private const val SECOND: String = "Pump 2"
private const val THIRD: String = "Pump 3"
private const val NEW: String = "Pump 0"
private const val STATE: String = "running"

@Composable
private fun Pumps(rows: List<String>, columns: List<DataTableColumn<String>>, state: DataTableState<String>) {
    Themed(reducedMotion) { DataTable(data = rows, columns = columns, key = { row -> row }, state = state) }
}

@OptIn(ExperimentalTestApi::class)
class DataTableRowTest : FunSpec({
    val name = DataTableColumn<String>(header = "Name") { row -> Kept(row) }
    val status = DataTableColumn<String>(header = "State") { Text(STATE) }

    context("what a cell remembers") {
        test("stays with its row while rows come, go and are sorted") {
            runComposeUiTest {
                val rows = mutableStateListOf(FIRST, SECOND, THIRD)
                setContent { Pumps(rows = rows.toList(), columns = listOf(name), state = rememberDataTableState()) }
                waitForIdle()

                rows.add(index = 0, element = NEW)
                waitForIdle()
                listOf(NEW, FIRST, SECOND, THIRD).forEach { row -> keeps(row) }
                rows.remove(FIRST)
                rows.reverse()
                waitForIdle()
                listOf(NEW, SECOND, THIRD).forEach { row -> keeps(row) }
            }
        }

        test("stays with its column while another one before it goes") {
            runComposeUiTest {
                var columns by mutableStateOf(listOf(status, name))
                setContent { Pumps(rows = listOf(FIRST), columns = columns, state = rememberDataTableState()) }
                waitForIdle()

                columns = listOf(name)
                waitForIdle()
                keeps(FIRST)
            }
        }
    }

    context("the focus in a row") {
        test("stays with its row while another one is added before it") {
            runComposeUiTest {
                val rows = mutableStateListOf(FIRST, SECOND)
                val action = DataTableColumn<String>(header = "Open") { row ->
                    Button(onClick = {}) { Text("Open $row") }
                }
                setContent { Pumps(rows = rows.toList(), columns = listOf(action), state = rememberDataTableState()) }
                onNodeWithText("Open $SECOND").requestFocus()

                rows.add(index = 0, element = NEW)
                waitForIdle()

                onNodeWithText("Open $SECOND").assertIsFocused()
            }
        }
    }
})
