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
import com.davils.kiro.ui.components.dropzone.DropZone
import com.davils.kiro.ui.components.dropzone.DropZoneDescription
import com.davils.kiro.ui.components.dropzone.DropZoneIcon
import com.davils.kiro.ui.components.dropzone.DropZoneTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.extension
import com.davils.kiro.ui.transfer.drag.accepting

private val endings: Set<String> = setOf("png", "jpg", "jpeg", "pdf")

@Composable
internal fun DropZoneDemo() {
    var taken by remember { mutableStateOf("Nothing was dropped yet.") }
    Column(modifier = Modifier.width(420.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DropZone(
            accepts = accepting(TransferKind.Files),
            onTransfer = { content ->
                val isSuitable = content.files.all { file -> file.extension in endings }
                if (isSuitable) taken = content.files.joinToString { file -> file.name }
                isSuitable
            },
        ) {
            DropZoneIcon()
            DropZoneTitle()
            DropZoneDescription(text = "Images and PDF documents")
        }
        Text(taken)
    }
}
