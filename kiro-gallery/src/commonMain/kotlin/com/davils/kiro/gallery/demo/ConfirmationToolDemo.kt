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
import com.davils.kiro.ui.ai.confirmation.Confirmation
import com.davils.kiro.ui.ai.confirmation.Decision
import com.davils.kiro.ui.ai.tool.Tool
import com.davils.kiro.ui.ai.tool.ToolCall

@Composable
internal fun ConfirmationToolDemo() {
    var decision by remember { mutableStateOf<Decision?>(null) }
    var isExpanded by remember { mutableStateOf(false) }
    val input = """{ "to": "finance@example.com", "subject": "Invoice INV-2041" }"""
    val call = when (decision) {
        Decision.Approved -> ToolCall(input = input, output = "Sent at 14:02")
        Decision.Rejected -> ToolCall(input = input, error = "The request was rejected")
        null -> ToolCall(input = input)
    }
    val state = when (decision) {
        Decision.Approved -> RunState.Completed
        Decision.Rejected -> RunState.Failed
        null -> RunState.AwaitingApproval
    }
    Column(modifier = Modifier.width(460.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Tool(
            name = "send_email",
            state = state,
            expanded = isExpanded,
            onExpandedChange = { open -> isExpanded = open },
            call = call,
        )
        Confirmation(
            request = "Send the invoice INV-2041 to finance@example.com?",
            decision = decision,
            onDecide = { made -> decision = made },
        )
    }
}
