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
import com.davils.kiro.ui.ai.checkpoint.Checkpoint
import com.davils.kiro.ui.components.bubble.Bubble
import com.davils.kiro.ui.components.bubble.BubbleContent
import com.davils.kiro.ui.components.message.Message
import com.davils.kiro.ui.components.message.MessageAlign
import com.davils.kiro.ui.components.message.MessageGroup
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun CheckpointDemo() {
    var isRestored by remember { mutableStateOf(false) }
    MessageGroup(modifier = Modifier.width(480.dp)) {
        Message(align = MessageAlign.End) { Bubble { BubbleContent { Text("Rename the config keys to camel case.") } } }
        Message { Bubble { BubbleContent { Text("Done: 14 keys in three files were renamed.") } } }
        Checkpoint(onRestore = { isRestored = true }, label = "Before the rename")
        if (!isRestored) {
            Message(align = MessageAlign.End) { Bubble { BubbleContent { Text("Now drop the unused keys.") } } }
            Message { Bubble { BubbleContent { Text("Removed six keys that nothing reads.") } } }
        }
    }
}
