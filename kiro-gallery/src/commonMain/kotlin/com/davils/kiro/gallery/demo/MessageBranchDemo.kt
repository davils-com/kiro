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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.messagebranch.MessageBranch
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.bubble.Bubble
import com.davils.kiro.ui.components.bubble.BubbleContent
import com.davils.kiro.ui.components.message.Message
import com.davils.kiro.ui.components.message.MessageHeader
import com.davils.kiro.ui.components.text.Text

private val answers = listOf(
    "Port 22 is open on core-01 and core-02. Both accept passwords; switch them to keys.",
    "Two hosts expose SSH with password login: core-01 and core-02.",
    "SSH with passwords on core-01 and core-02 is the only finding above Low.",
)

@Composable
internal fun MessageBranchDemo() {
    var selected by remember { mutableIntStateOf(answers.lastIndex) }
    Message(modifier = Modifier.width(480.dp), avatar = { Avatar { Text("AI") } }) {
        MessageHeader { Text("Assistant") }
        MessageBranch(
            count = answers.size,
            selected = selected,
            onSelectedChange = { index -> selected = index },
        ) { index ->
            Bubble { BubbleContent { Text(answers[index]) } }
        }
    }
}
