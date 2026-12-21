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
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemMedia
import com.davils.kiro.ui.components.item.ItemSize
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Plus

private val members: List<Triple<String, String, String>> = listOf(
    Triple(first = "AL", second = "Ada Lovelace", third = "Owner"),
    Triple(first = "GH", second = "Grace Hopper", third = "Maintainer"),
)

@Composable
internal fun CardActionDemo() {
    Card(modifier = Modifier.width(360.dp)) {
        CardHeader(action = { InviteButton() }) {
            CardTitle(text = "Team members")
            CardDescription(text = "People with access to this project.")
        }
        CardContent {
            members.forEach { (initials, name, role) ->
                Item(size = ItemSize.Sm) {
                    ItemMedia { Avatar { Text(initials) } }
                    ItemContent {
                        ItemTitle(text = name)
                        ItemDescription(text = role)
                    }
                }
            }
        }
    }
}

@Composable
private fun InviteButton() {
    Button(onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
        Icon(icon = Lucide.Plus, placement = IconPlacement.Leading)
        Text("Invite")
    }
}
