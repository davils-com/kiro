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
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.toggle.ToggleSize
import com.davils.kiro.ui.components.toggle.ToggleVariant
import com.davils.kiro.ui.components.togglegroup.ToggleGroup
import com.davils.kiro.ui.components.togglegroup.toggleGroupStyle

@Composable
internal fun ToggleGroupSizesDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Periods(size = ToggleSize.Sm)
        Periods(size = ToggleSize.Default)
        Periods(size = ToggleSize.Lg)
    }
}

@Composable
private fun Periods(size: ToggleSize) {
    var period by remember { mutableStateOf(setOf("week")) }
    ToggleGroup(
        selected = period,
        onSelectedChange = { chosen -> period = chosen },
        style = toggleGroupStyle(variant = ToggleVariant.Outline, size = size),
    ) {
        item(value = "day") { Text("Day") }
        item(value = "week") { Text("Week") }
        item(value = "month") { Text("Month") }
    }
}
