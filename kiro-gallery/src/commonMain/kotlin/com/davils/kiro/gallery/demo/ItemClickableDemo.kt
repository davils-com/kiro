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
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemActions
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.item.ItemVariant
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide

private val plans: List<Pair<String, String>> = listOf(
    "Free" to "Three projects and community support",
    "Team" to "Unlimited projects, roles and audit logs",
    "Enterprise" to "Single sign-on and a support contact",
)

@Composable
internal fun ItemClickableDemo() {
    var selected by remember { mutableStateOf("Team") }
    Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        plans.forEach { (name, summary) ->
            Item(variant = ItemVariant.Outline, onClick = { selected = name }) {
                ItemContent {
                    ItemTitle(text = name)
                    ItemDescription(text = summary)
                }
                if (name == selected) {
                    ItemActions { Icon(icon = Lucide.Check, contentDescription = "Selected") }
                }
            }
        }
    }
}
