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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.subagent.Subagent
import com.davils.kiro.ui.ai.tool.Tool
import com.davils.kiro.ui.ai.tool.ToolCall
import com.davils.kiro.ui.components.text.Text

private const val SEARCH: String = "web_search"
private const val READ: String = "read_page"
private const val SEARCH_INPUT: String = """{ "query": "Ktor 4 breaking changes" }"""

@Composable
internal fun SubagentDemo() {
    var isExpanded by remember { mutableStateOf(true) }
    var openCall by remember { mutableStateOf("") }
    Subagent(
        name = "Researcher",
        task = "Collect the breaking changes of Ktor 4",
        state = RunState.Completed,
        expanded = isExpanded,
        onExpandedChange = { open -> isExpanded = open },
        modifier = Modifier.width(480.dp),
    ) {
        Tool(
            name = SEARCH,
            state = RunState.Completed,
            expanded = openCall == SEARCH,
            onExpandedChange = { open -> openCall = SEARCH.takeIf { open }.orEmpty() },
            call = ToolCall(input = SEARCH_INPUT, output = "5 results"),
        )
        Tool(
            name = READ,
            state = RunState.Completed,
            expanded = openCall == READ,
            onExpandedChange = { open -> openCall = READ.takeIf { open }.orEmpty() },
            call = ToolCall(input = "https://ktor.io/docs/migration", output = "12 sections read"),
        )
        Text("Found 4 breaking changes: the engine API, the routing DSL, the plugin hooks and the test host.")
    }
}
