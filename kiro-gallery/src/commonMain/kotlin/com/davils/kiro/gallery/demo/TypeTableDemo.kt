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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.data.typetable.TypeEntry
import com.davils.kiro.ui.data.typetable.TypeParameter
import com.davils.kiro.ui.data.typetable.TypeTable

private val buttonApi: List<TypeEntry> = listOf(
    TypeEntry(
        name = "onClick",
        type = "() -> Unit",
        description = "Called when the button is pressed with the pointer, Enter or the space bar.",
        isRequired = true,
    ),
    TypeEntry(
        name = "variant",
        type = "ButtonVariant",
        description = "The look of the button: solid for the main action, outline or ghost for the others.",
        defaultValue = "ButtonVariant.Solid",
    ),
    TypeEntry(
        name = "enabled",
        type = "Boolean",
        description = "Whether the button can be pressed.",
        defaultValue = "true",
    ),
    TypeEntry(
        name = "onLongPress",
        type = "((position: Offset) -> Boolean)?",
        description = "Called when the button is held down.",
        defaultValue = "null",
        parameters = listOf(TypeParameter(name = "position", description = "Where the pointer rests on the button.")),
        returns = "Whether the press was handled, so that no click follows.",
    ),
)

@Composable
internal fun TypeTableDemo() {
    var open by remember { mutableStateOf(setOf("variant")) }
    TypeTable(
        entries = buttonApi,
        expanded = open,
        onExpandedChange = { names -> open = names },
        modifier = Modifier.width(560.dp),
    )
}
