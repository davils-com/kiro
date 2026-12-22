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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.collapsible.Collapsible
import com.davils.kiro.ui.components.collapsible.CollapsibleContent
import com.davils.kiro.ui.components.collapsible.CollapsibleTrigger
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemSize
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.item.ItemVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ChevronsUpDown
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun CollapsibleListDemo() {
    var isOpen by remember { mutableStateOf(false) }
    Collapsible(expanded = isOpen, onExpandedChange = { open -> isOpen = open }, modifier = Modifier.width(320.dp)) {
        CollapsibleTrigger(modifier = Modifier.fillMaxWidth(), indicator = {}) {
            Text("Ada starred 3 repositories", modifier = Modifier.weight(1f).padding(vertical = 8.dp))
            Icon(icon = Lucide.ChevronsUpDown, contentDescription = null)
        }
        Repository(name = "davils/kiro")
        CollapsibleContent {
            Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Repository(name = "davils/kore")
                Repository(name = "davils/kreate")
            }
        }
    }
}

@Composable
private fun Repository(name: String) {
    Item(variant = ItemVariant.Outline, size = ItemSize.Sm) { ItemContent { ItemTitle(text = name) } }
}
