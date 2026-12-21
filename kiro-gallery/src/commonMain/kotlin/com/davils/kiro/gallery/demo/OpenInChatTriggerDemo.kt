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
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.openinchat.OpenInChat
import com.davils.kiro.ui.ai.openinchat.OpenInChatTarget
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MessageSquareShare

@Composable
internal fun OpenInChatTriggerDemo() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Quarterly access review: 3 accounts without an owner")
        OpenInChat(
            prompt = "List the accounts without an owner and suggest who should own them.",
            targets = listOf(OpenInChatTarget(label = "Compliance assistant", onOpen = {})),
        ) { open ->
            Button(
                onClick = open,
                modifier = Modifier.semantics { contentDescription = "Ask about this finding" },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.IconSm,
            ) { Icon(icon = Lucide.MessageSquareShare, placement = IconPlacement.Inline) }
        }
    }
}
