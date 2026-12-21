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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.pinlist.PinList
import com.davils.kiro.ui.components.pinlist.pinListStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Star
import com.davils.kiro.ui.icons.lucide.StarOff

private val channels: Map<String, String> = mapOf(
    "general" to "Announcements for everyone",
    "design" to "Reviews and critique",
    "releases" to "What shipped this week",
    "support" to "Questions from customers",
)

@Composable
internal fun PinListLabelsDemo() {
    var starred by remember { mutableStateOf(setOf("releases")) }
    PinList(
        pinned = starred,
        onPinnedChange = { next -> starred = next },
        modifier = Modifier.width(360.dp),
        style = pinListStyle().copy(pinnedLabel = "Starred", othersLabel = "All channels"),
        indicator = { isPinned ->
            Icon(icon = Lucide.StarOff.takeIf { isPinned } ?: Lucide.Star, contentDescription = null)
        },
    ) {
        channels.forEach { [channel, topic] ->
            item(value = channel, label = channel, enabled = channel != "support") {
                Column {
                    Text("# $channel")
                    Text(text = topic, color = Theme.current.colors.content.subtle)
                }
            }
        }
    }
}
