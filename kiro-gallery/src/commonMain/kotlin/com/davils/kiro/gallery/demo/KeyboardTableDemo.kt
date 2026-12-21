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
import com.davils.kiro.ui.data.keyboardtable.KeyboardTable

@Composable
internal fun KeyboardTableDemo() {
    KeyboardTable(modifier = Modifier.width(480.dp)) {
        shortcut(keys = listOf("Ctrl", "K"), description = "Open the command menu")
        shortcut(keys = listOf("Ctrl", "Shift", "F"), description = "Search in every project")
        shortcut(keys = listOf("Ctrl", "B"), description = "Show or hide the sidebar")
        shortcut(keys = listOf("Alt", "←"), description = "Go back to the last page")
        shortcut(keys = listOf("?"), description = "Show this table")
    }
}
