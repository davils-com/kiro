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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.bubble.Bubble
import com.davils.kiro.ui.components.bubble.BubbleContent
import com.davils.kiro.ui.components.bubble.BubbleVariant
import com.davils.kiro.ui.components.message.Message
import com.davils.kiro.ui.components.message.MessageAlign
import com.davils.kiro.ui.components.message.MessageGroup
import com.davils.kiro.ui.components.message.MessageHeader
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.trace.Trace
import com.davils.kiro.ui.components.trace.TraceDescription
import com.davils.kiro.ui.components.trace.TraceLine
import com.davils.kiro.ui.components.trace.TraceTitle
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Bot
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun MessageAssistantDemo() {
    MessageGroup(modifier = Modifier.width(480.dp)) {
        Message(align = MessageAlign.End) {
            Bubble { BubbleContent { Text("Which ports are open on core-01?") } }
        }
        Message(avatar = { Avatar { Icon(icon = Lucide.Bot, contentDescription = null) } }) {
            MessageHeader { Text("Assistant") }
            Trace {
                TraceLine {
                    TraceTitle(text = "Scanned core-01")
                    TraceDescription(text = "2.4 s")
                }
            }
            Bubble(variant = BubbleVariant.Ghost) {
                BubbleContent { Text("Ports 22, 443 and 8443 are open. Port 8443 is not in the firewall rules.") }
            }
        }
    }
}
