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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.bubble.Bubble
import com.davils.kiro.ui.components.bubble.BubbleContent
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.message.Message
import com.davils.kiro.ui.components.message.MessageFooter
import com.davils.kiro.ui.components.message.MessageGroup
import com.davils.kiro.ui.components.message.MessageHeader
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.RefreshCw
import com.davils.kiro.ui.icons.lucide.ThumbsUp

@Composable
internal fun MessageActionsDemo() {
    var isLiked by remember { mutableStateOf(false) }
    val liked = ButtonVariant.Secondary.takeIf { isLiked } ?: ButtonVariant.Ghost
    MessageGroup(modifier = Modifier.width(480.dp)) {
        Message(avatar = { Avatar { Text("AI") } }) {
            MessageHeader { Text("Assistant") }
            Bubble { BubbleContent { Text("The audit found three open ports on core-01.") } }
            MessageFooter {
                Action(icon = Lucide.ThumbsUp, name = "Good answer", variant = liked, onClick = { isLiked = !isLiked })
                Action(icon = Lucide.RefreshCw, name = "Answer again", variant = ButtonVariant.Ghost, onClick = {})
            }
        }
    }
}

@Composable
private fun Action(icon: IconGraphic, name: String, variant: ButtonVariant, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = name },
        variant = variant,
        size = ButtonSize.IconSm,
    ) { Icon(icon = icon, placement = IconPlacement.Inline) }
}
