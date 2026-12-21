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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.toast.ToastPosition
import com.davils.kiro.ui.components.toast.Toaster
import com.davils.kiro.ui.components.toast.rememberToaster

@Composable
internal fun ToastPositionDemo() {
    val toaster = rememberToaster()
    var position by remember { mutableStateOf(ToastPosition.BottomEnd) }
    FlowRow(
        modifier = Modifier.width(420.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ToastPosition.entries.forEach { place ->
            Button(
                onClick = {
                    position = place
                    toaster.show(title = "Shown at ${place.name}")
                },
                variant = ButtonVariant.Outline,
            ) { Text(place.name) }
        }
    }
    Toaster(toaster = toaster, position = position)
}
