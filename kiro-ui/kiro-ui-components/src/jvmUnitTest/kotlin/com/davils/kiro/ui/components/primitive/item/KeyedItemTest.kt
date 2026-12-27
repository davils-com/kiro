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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.actionbar.ActionBar
import com.davils.kiro.ui.components.buttongroup.ButtonGroup
import com.davils.kiro.ui.components.dock.Dock
import com.davils.kiro.ui.components.fixture.Kept
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.keeps
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.resizable.ResizablePanelGroup
import com.davils.kiro.ui.components.resizable.rememberResizableState
import com.davils.kiro.ui.components.segmentgroup.SegmentGroup
import com.davils.kiro.ui.components.table.Table
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec

private const val FIRST: String = "North"
private const val SECOND: String = "East"
private const val THIRD: String = "South"
private const val DOCK: String = "a dock"
private const val PANEL: String = "a group of panels"
private const val QUARTER: Float = 25f
private const val HALF: Float = 50f

private val lists: Map<String, @Composable (List<String>) -> Unit> = mapOf(
    "an action bar" to { names ->
        ActionBar(open = true, onClose = {}) {
            names.forEach { name -> content(key = name) { Kept(name) } }
            names.forEach { name -> action(key = name) { Text(name) } }
        }
    },
    DOCK to { names ->
        Dock { names.forEach { name -> item(label = name, onClick = {}, key = name) { Kept(name) } } }
    },
    "a button group" to { names -> ButtonGroup { names.forEach { name -> item(key = name) { Kept(name) } } } },
    "a segment group" to { names ->
        SegmentGroup(selected = SECOND, onSelectedChange = {}) {
            names.forEach { name -> segment(value = name) { Kept(name) } }
        }
    },
    "a table" to { names ->
        Table { names.forEach { name -> row(key = name) { cell { Kept(name) } } } }
    },
    "a row of a table" to { names ->
        Table { row { names.forEach { name -> cell(key = name) { Kept(name) } } } }
    },
    PANEL to { names ->
        val state = rememberResizableState(QUARTER, QUARTER, HALF)
        ResizablePanelGroup(state = state) { names.forEach { name -> panel(key = name) { Kept(name) } } }
    },
)

@OptIn(ExperimentalTestApi::class)
private fun changed(list: @Composable (List<String>) -> Unit, change: (List<String>) -> List<String>) {
    runComposeUiTest {
        var names by mutableStateOf(listOf(FIRST, SECOND, THIRD))
        setContent { Themed(reducedMotion) { list(names) } }
        waitForIdle()

        names = change(names)
        waitForIdle()

        names.forEach { name -> keeps(name) }
    }
}

@OptIn(ExperimentalTestApi::class)
class KeyedItemTest : FunSpec({
    context("the content of an item with a key") {
        lists.forEach { [name, list] ->
            test("stays with it while the order in $name changes") { changed(list) { names -> names.reversed() } }
        }

        (lists - PANEL).forEach { [name, list] ->
            test("stays with it while another item of $name goes") { changed(list) { names -> names.drop(1) } }
        }

        test("may share its key with another one") {
            runComposeUiTest {
                setContent { Themed(reducedMotion) { lists.getValue(DOCK)(listOf(FIRST, FIRST)) } }

                onAllNodesWithText("$FIRST keeps $FIRST", useUnmergedTree = true).assertCountEquals(2)
            }
        }
    }
})
