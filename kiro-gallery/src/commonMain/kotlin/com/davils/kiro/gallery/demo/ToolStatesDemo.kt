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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.tool.Tool
import com.davils.kiro.ui.ai.tool.ToolCall

@Composable
internal fun ToolStatesDemo() {
    var openCall by remember { mutableStateOf("query_database") }
    val calls = listOf(
        Triple("list_files", RunState.Pending, ToolCall(input = """{ "path": "src" }""")),
        Triple("query_database", RunState.Running, ToolCall(input = "SELECT count(*) FROM orders WHERE paid")),
        Triple("send_email", RunState.AwaitingApproval, ToolCall(input = """{ "to": "team@example.com" }""")),
        Triple(
            "fetch_invoice",
            RunState.Failed,
            ToolCall(input = """{ "id": "INV-2041" }""", error = "404 Not Found: no invoice with this id"),
        ),
    )
    Column(modifier = Modifier.width(460.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        calls.forEach { (name, state, call) ->
            Tool(
                name = name,
                state = state,
                expanded = openCall == name,
                onExpandedChange = { open -> openCall = name.takeIf { open }.orEmpty() },
                call = call,
            )
        }
    }
}
