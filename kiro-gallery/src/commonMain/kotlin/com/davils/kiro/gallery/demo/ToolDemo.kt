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
import com.davils.kiro.ui.ai.tool.Tool
import com.davils.kiro.ui.ai.tool.ToolCall

private const val WEATHER_INPUT: String = """{ "city": "Hamburg", "unit": "celsius" }"""
private const val WEATHER_OUTPUT: String = """{ "temperature": 7, "conditions": "light rain", "wind": "18 km/h W" }"""

@Composable
internal fun ToolDemo() {
    var isExpanded by remember { mutableStateOf(true) }
    Tool(
        name = "get_weather",
        state = RunState.Completed,
        expanded = isExpanded,
        onExpandedChange = { open -> isExpanded = open },
        modifier = Modifier.width(460.dp),
        call = ToolCall(
            input = WEATHER_INPUT,
            output = WEATHER_OUTPUT,
        ),
    )
}
