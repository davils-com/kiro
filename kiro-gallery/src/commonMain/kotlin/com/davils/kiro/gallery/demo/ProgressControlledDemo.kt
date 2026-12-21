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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.progress.Progress
import com.davils.kiro.ui.components.text.Text

private const val START: Float = 0.3f
private const val STEP: Float = 0.1f

@Composable
internal fun ProgressControlledDemo() {
    var progress by remember { mutableFloatStateOf(START) }
    Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Progress(value = progress, label = "Installing updates", isValueShown = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { progress = (progress - STEP).coerceAtLeast(0f) },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
            ) { Text("Back") }
            Button(
                onClick = { progress = (progress + STEP).coerceAtMost(1f) },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
            ) { Text("Advance") }
        }
    }
}
