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
import com.davils.kiro.ui.ai.agent.Agent
import com.davils.kiro.ui.ai.agent.AgentProfile
import com.davils.kiro.ui.ai.agent.AgentTool

private const val ORDER_SCHEMA: String = """{ "type": "object", "properties": { "number": { "type": "string" } } }"""
private const val REFUND_SCHEMA: String = """{ "type": "object", "properties": { "order": { "type": "string" } } }"""
private const val ANSWER_SCHEMA: String = """{ "type": "object", "required": ["reply", "escalate"] }"""

private val supportAgent: AgentProfile = AgentProfile(
    name = "Support assistant",
    model = "claude-sonnet-5-5",
    instructions = "Answer customers of the web shop politely and in their language. Look orders up before you " +
        "answer questions about them. Hand the conversation to a person when a customer asks for it.",
    tools = listOf(
        AgentTool(name = "lookup_order", description = "Finds an order by its number", schema = ORDER_SCHEMA),
        AgentTool(name = "start_refund", description = "Starts the refund of a paid order", schema = REFUND_SCHEMA),
    ),
    outputSchema = ANSWER_SCHEMA,
)

@Composable
internal fun AgentDemo() {
    var isOpen by remember { mutableStateOf(true) }
    var tools by remember { mutableStateOf(setOf("lookup_order")) }
    Agent(
        profile = supportAgent,
        instructionsExpanded = isOpen,
        onInstructionsExpandedChange = { open -> isOpen = open },
        expandedTools = tools,
        onExpandedToolsChange = { names -> tools = names },
        modifier = Modifier.width(520.dp),
    )
}
