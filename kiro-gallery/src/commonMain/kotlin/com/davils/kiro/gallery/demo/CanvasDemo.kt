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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.canvas.CanvasControls
import com.davils.kiro.ui.ai.canvas.CanvasEdge
import com.davils.kiro.ui.ai.canvas.CanvasEdgeKind
import com.davils.kiro.ui.ai.canvas.CanvasNode
import com.davils.kiro.ui.ai.canvas.CanvasPanel
import com.davils.kiro.ui.ai.canvas.NodeCanvas
import com.davils.kiro.ui.ai.canvas.rememberNodeCanvasState
import com.davils.kiro.ui.components.text.Text

private const val INPUT: String = "input"
private const val ROUTER: String = "router"
private const val SEARCH: String = "search"
private const val DOCS: String = "docs"
private const val ANSWER: String = "answer"

@Composable
internal fun CanvasDemo() {
    var nodes by remember {
        mutableStateOf(
            listOf(
                CanvasNode(id = INPUT, position = DpOffset(x = 32.dp, y = 140.dp), label = "User question"),
                CanvasNode(id = ROUTER, position = DpOffset(x = 240.dp, y = 140.dp), label = "Router"),
                CanvasNode(id = SEARCH, position = DpOffset(x = 440.dp, y = 60.dp), label = "Web search"),
                CanvasNode(id = DOCS, position = DpOffset(x = 440.dp, y = 220.dp), label = "Docs lookup"),
                CanvasNode(id = ANSWER, position = DpOffset(x = 660.dp, y = 140.dp), label = "Answer"),
            ),
        )
    }
    val edges = listOf(
        CanvasEdge(from = INPUT, to = ROUTER),
        CanvasEdge(from = ROUTER, to = SEARCH, kind = CanvasEdgeKind.Animated),
        CanvasEdge(from = ROUTER, to = DOCS),
        CanvasEdge(from = SEARCH, to = ANSWER, kind = CanvasEdgeKind.Animated),
        CanvasEdge(from = DOCS, to = ANSWER, kind = CanvasEdgeKind.Temporary),
    )
    val state = rememberNodeCanvasState()
    var moved by remember { mutableStateOf("Drag a node, or focus it and use the arrow keys.") }
    NodeCanvas(
        nodes = nodes,
        edges = edges,
        onNodeMove = { id, position ->
            nodes = nodes.map { node -> node.copy(position = position).takeIf { node.id == id } ?: node }
            moved = "Moved $id"
        },
        modifier = Modifier.fillMaxWidth().height(420.dp),
        state = state,
        overlay = {
            CanvasControls(state = state, modifier = Modifier.align(Alignment.BottomStart).padding(12.dp))
            CanvasPanel(modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("Research agent")
                    Text(moved)
                }
            }
        },
    )
}
