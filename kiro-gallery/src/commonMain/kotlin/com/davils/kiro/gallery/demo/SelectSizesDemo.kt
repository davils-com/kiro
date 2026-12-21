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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.components.select.SelectSize

@Composable
internal fun SelectSizesDemo() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        StatusSelect(size = SelectSize.Default)
        StatusSelect(size = SelectSize.Sm)
    }
}

@Composable
private fun StatusSelect(size: SelectSize) {
    var status by remember { mutableStateOf<String?>(null) }
    Select(
        selected = status,
        onSelectedChange = { chosen -> status = chosen },
        modifier = Modifier.width(200.dp),
        size = size,
    ) {
        placeholder("Select status")
        option(value = "open", label = "Open")
        option(value = "review", label = "In review")
        option(value = "done", label = "Done")
    }
}
