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
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.effects.pixelimage.PixelImage

@Composable
internal fun PixelImageDemo() {
    val colors = theme.colors
    val scenery = remember(colors) {
        SceneryPainter(
            sky = colors.fill.soft,
            sun = colors.status.warning.solid,
            hills = listOf(colors.status.success.solid, colors.content.subtle, colors.content.strong),
        )
    }
    var round by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        key(round) {
            PixelImage(
                painter = scenery,
                contentDescription = "Hills under an afternoon sun",
                modifier = Modifier.size(width = 360.dp, height = 240.dp),
                contentScale = ContentScale.Crop,
            )
        }
        Button(onClick = { round += 1 }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) { Text("Show again") }
    }
}
