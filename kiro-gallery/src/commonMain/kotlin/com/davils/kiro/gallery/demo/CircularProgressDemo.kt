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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant.Outline
import com.davils.kiro.ui.components.progress.CircularProgress
import com.davils.kiro.ui.components.progress.circularProgressStyle
import com.davils.kiro.ui.components.text.Text

private const val STEP: Float = 0.2f

@Composable
internal fun CircularProgressDemo() {
    var progress by remember { mutableFloatStateOf(0.4f) }
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
        CircularProgress(value = progress)
        CircularProgress(
            value = progress,
            isValueShown = true,
            style = circularProgressStyle().copy(size = 64.dp, thickness = 6.dp),
        )
        CircularProgress(value = null)
        Button(onClick = { progress = 0f.takeIf { progress >= 1f } ?: progress + STEP }, variant = Outline) {
            Text("Advance")
        }
    }
}
