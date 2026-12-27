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

@file:OptIn(InternalComposeUiApi::class)

package com.davils.kiro.ui.ai

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.canvas.CanvasNode
import com.davils.kiro.ui.ai.canvas.NodeCanvas
import com.davils.kiro.ui.ai.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly

private val nodes: List<CanvasNode> = listOf(CanvasNode(id = "a", position = DpOffset.Zero, label = "a"))

private val arrows: List<Key> = listOf(Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight)

private val controls: Map<String, @Composable (log: (Any) -> Unit) -> Unit> = mapOf(
    "a canvas" to { log ->
        NodeCanvas(
            nodes = nodes,
            edges = emptyList(),
            onNodeMove = { id, _ -> log(id) },
            modifier = Modifier.size(300.dp),
        )
    },
)

private fun chordOf(key: Key, index: Int): KeyEvent = KeyEvent(
    key = key,
    type = KeyEventType.KeyDown,
    isCtrlPressed = index == 0,
    isAltPressed = index == 1,
    isMetaPressed = index == 2,
)

@OptIn(ExperimentalTestApi::class)
class ChordTest : FunSpec({
    controls.forEach { (name, control) ->
        test("the arrow keys with Control, Alt and Meta pass by $name") {
            val passed = mutableListOf<Key>()
            val changes = mutableListOf<Any>()
            val requester = FocusRequester()
            val watching = Modifier.onKeyEvent { event -> passed.add(event.key) }
            runComposeUiTest {
                setContent {
                    Themed {
                        Box(modifier = watching.focusRequester(requester).focusGroup()) { control { changes += it } }
                    }
                }
                runOnIdle { requester.requestFocus() }
                repeat(times = 3) { modifier ->
                    arrows.forEach { key -> onNode(isFocused()).performKeyPress(chordOf(key = key, index = modifier)) }
                }
                waitForIdle()
            }

            changes.shouldBeEmpty()
            passed shouldContainExactly arrows + arrows + arrows
        }
    }
})
