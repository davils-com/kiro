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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseInjectionScope
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.floatingpanel.FloatingPanel
import com.davils.kiro.ui.components.floatingpanel.FloatingPanelState
import com.davils.kiro.ui.components.resizable.ResizablePanelGroup
import com.davils.kiro.ui.components.resizable.ResizableState
import com.davils.kiro.ui.components.sortablelist.SortableList
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HALF: Float = 50f
private const val STEP: Float = 10f
private const val STEPS: Int = 3
private const val TITLE: String = "Inspector"

private fun MouseInjectionScope.pull() {
    moveTo(center)
    press()
    repeat(STEPS) { moveBy(Offset(x = STEP, y = STEP)) }
}

@OptIn(ExperimentalTestApi::class)
class CalledOffDragTest : FunSpec({
    test("a list that is switched off while a row is dragged lets go of the row") {
        var isEnabled by mutableStateOf(true)
        runComposeUiTest {
            setContent {
                Themed {
                    SortableList(onMove = { _, _ -> }, enabled = isEnabled) {
                        item(key = TITLE, label = TITLE) { Text(text = TITLE) }
                    }
                }
            }

            val handle = onNodeWithContentDescription("Reorder $TITLE")
            handle.performMouseInput { pull() }
            handle.assertIsSelected()
            isEnabled = false
            waitForIdle()
            handle.assertIsNotSelected()
        }
    }

    test("panels that turn while their border is dragged are no longer dragged") {
        val state = ResizableState(listOf(HALF, HALF))
        var orientation by mutableStateOf(Orientation.Horizontal)
        runComposeUiTest {
            setContent {
                Themed {
                    ResizablePanelGroup(state = state, modifier = Modifier.size(200.dp), orientation = orientation) {
                        panel { Text(TITLE) }
                        panel { Text(TITLE) }
                    }
                }
            }

            onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Focused))[0].performMouseInput { pull() }
            waitForIdle()
            state.isDragging shouldBe true
            orientation = Orientation.Vertical
            waitForIdle()
            state.isDragging shouldBe false
        }
    }

    test("a panel that goes while it is dragged is no longer dragged") {
        val size = DpSize(width = 200.dp, height = 200.dp)
        val state = FloatingPanelState(initialOffset = DpOffset.Zero, initialSize = size)
        var isShown by mutableStateOf(true)
        runComposeUiTest {
            setContent {
                Themed {
                    Box(modifier = Modifier.size(400.dp)) {
                        if (isShown) FloatingPanel(state = state, title = TITLE) { Text(TITLE) }
                    }
                }
            }

            onNodeWithContentDescription("Move $TITLE").performMouseInput { pull() }
            waitForIdle()
            state.isDragging shouldBe true
            isShown = false
            waitForIdle()
            state.isDragging shouldBe false
        }
    }
})
