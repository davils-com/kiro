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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemActions
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemMedia
import com.davils.kiro.ui.components.item.ItemMediaVariant
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.item.ItemVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Plus
import com.davils.kiro.ui.icons.lucide.ShieldCheck

@Composable
internal fun ItemMediaDemo() {
    Column(modifier = Modifier.width(420.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Item(variant = ItemVariant.Outline) {
            ItemMedia(variant = ItemMediaVariant.Icon) { Icon(icon = Lucide.ShieldCheck, contentDescription = null) }
            ItemContent {
                ItemTitle(text = "Security check passed")
                ItemDescription(text = "No open ports were found on core-01.")
            }
        }
        Item(variant = ItemVariant.Outline) {
            ItemMedia(variant = ItemMediaVariant.Image) {
                Image(
                    painter = rememberSampleLandscape(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            ItemContent {
                ItemTitle(text = "Evening ridge")
                ItemDescription(text = "Taken on the way down to the valley.")
            }
        }
        Item(variant = ItemVariant.Outline) {
            ItemMedia { Avatar { Text("GH") } }
            ItemContent {
                ItemTitle(text = "Grace Hopper")
                ItemDescription(text = "grace@example.com")
            }
            ItemActions {
                Button(
                    onClick = {},
                    modifier = Modifier.semantics { contentDescription = "Invite Grace Hopper" },
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.IconSm,
                ) { Icon(icon = Lucide.Plus, placement = IconPlacement.Inline) }
            }
        }
    }
}
