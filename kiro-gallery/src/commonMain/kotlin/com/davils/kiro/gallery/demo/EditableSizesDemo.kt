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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.editable.Editable
import com.davils.kiro.ui.components.editable.EditableSize
import com.davils.kiro.ui.components.editable.editableStyle

@Composable
internal fun EditableSizesDemo() {
    var heading by remember { mutableStateOf("Release notes") }
    var summary by remember { mutableStateOf("What changed in this version") }
    var note by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Editable(
            value = heading,
            onValueChange = { next -> heading = next },
            placeholder = "Heading",
            style = editableStyle(EditableSize.Lg),
        )
        Editable(value = summary, onValueChange = { next -> summary = next }, placeholder = "Summary")
        Editable(
            value = note,
            onValueChange = { next -> note = next },
            placeholder = "Add a note",
            style = editableStyle(EditableSize.Sm),
        )
    }
}
