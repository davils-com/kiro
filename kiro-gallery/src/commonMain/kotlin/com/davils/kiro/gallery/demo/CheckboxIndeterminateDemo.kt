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
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.field.LabelledControl

private val channels: Set<String> = setOf("Email", "Push notification", "Text message")

@Composable
internal fun CheckboxIndeterminateDemo() {
    var chosen by remember { mutableStateOf(setOf("Email")) }
    val isEveryChosen = chosen.size == channels.size
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LabelledControl(label = "All channels") {
            Checkbox(
                checked = isEveryChosen,
                onCheckedChange = { checked -> chosen = channels.takeIf { checked }.orEmpty() },
                isIndeterminate = chosen.isNotEmpty() && !isEveryChosen,
            )
        }
        channels.forEach { channel ->
            LabelledControl(label = channel, modifier = Modifier.padding(start = 24.dp)) {
                Checkbox(
                    checked = channel in chosen,
                    onCheckedChange = { checked ->
                        if (checked) chosen += channel
                        if (!checked) chosen -= channel
                    },
                )
            }
        }
    }
}
