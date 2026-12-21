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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.canvas.CanvasEdge
import com.davils.kiro.ui.ai.canvas.CanvasEdgeKind
import com.davils.kiro.ui.ai.canvas.CanvasNode
import com.davils.kiro.ui.ai.canvas.NodeCanvas
import com.davils.kiro.ui.components.text.Text

private const val START: String = "start"

@Composable
internal fun CanvasEdgesDemo() {
    var nodes by remember {
        mutableStateOf(
            listOf(
                CanvasNode(id = START, position = DpOffset(x = 32.dp, y = 120.dp), label = "Start"),
                CanvasNode(id = "solid", position = DpOffset(x = 300.dp, y = 24.dp), label = "Solid"),
                CanvasNode(id = "temporary", position = DpOffset(x = 300.dp, y = 120.dp), label = "Temporary"),
                CanvasNode(id = "animated", position = DpOffset(x = 300.dp, y = 216.dp), label = "Animated"),
            ),
        )
    }
    val edges = listOf(
        CanvasEdge(from = START, to = "solid"),
        CanvasEdge(from = START, to = "temporary", kind = CanvasEdgeKind.Temporary),
        CanvasEdge(from = START, to = "animated", kind = CanvasEdgeKind.Animated),
    )
    NodeCanvas(
        nodes = nodes,
        edges = edges,
        onNodeMove = { id, position ->
            nodes = nodes.map { node -> node.copy(position = position).takeIf { node.id == id } ?: node }
        },
        modifier = Modifier.fillMaxWidth().height(300.dp),
    ) { node ->
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(node.label)
            Text("Drag me")
        }
    }
}
