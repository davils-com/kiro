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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemMedia
import com.davils.kiro.ui.components.item.ItemMediaVariant
import com.davils.kiro.ui.components.item.ItemSize
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.item.ItemVariant
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Server

@Composable
internal fun ItemSizesDemo() {
    Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Device(size = ItemSize.Default, name = "Default")
        Device(size = ItemSize.Sm, name = "Small")
        Device(size = ItemSize.Xs, name = "Extra small")
    }
}

@Composable
private fun Device(size: ItemSize, name: String) {
    Item(variant = ItemVariant.Outline, size = size) {
        ItemMedia(variant = ItemMediaVariant.Icon) { Icon(icon = Lucide.Server, contentDescription = null) }
        ItemContent {
            ItemTitle(text = name)
            ItemDescription(text = "core-01 in rack 12")
        }
    }
}
