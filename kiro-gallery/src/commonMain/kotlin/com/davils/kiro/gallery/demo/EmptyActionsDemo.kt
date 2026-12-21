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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.empty.Empty
import com.davils.kiro.ui.components.empty.EmptyContent
import com.davils.kiro.ui.components.empty.EmptyDescription
import com.davils.kiro.ui.components.empty.EmptyHeader
import com.davils.kiro.ui.components.empty.EmptyMedia
import com.davils.kiro.ui.components.empty.EmptyMediaVariant
import com.davils.kiro.ui.components.empty.EmptyTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.FolderOpen
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Upload

@Composable
internal fun EmptyActionsDemo() {
    Empty(modifier = Modifier.width(420.dp)) {
        EmptyHeader {
            EmptyMedia(variant = EmptyMediaVariant.Icon) {
                Icon(icon = Lucide.FolderOpen, contentDescription = null)
            }
            EmptyTitle(text = "No documents")
            EmptyDescription(text = "Upload a file or import your documents from another workspace.")
        }
        EmptyContent {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {}) {
                    Icon(icon = Lucide.Upload, placement = IconPlacement.Leading)
                    Text("Upload")
                }
                Button(onClick = {}, variant = ButtonVariant.Outline) { Text("Import") }
            }
            Button(onClick = {}, variant = ButtonVariant.Link) { Text("Learn more") }
        }
    }
}
