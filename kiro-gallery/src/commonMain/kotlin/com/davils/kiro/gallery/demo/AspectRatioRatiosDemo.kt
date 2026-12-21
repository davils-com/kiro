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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.aspectratio.AspectRatio
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun AspectRatioRatiosDemo() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
        Frame(label = "1:1", ratio = 1f)
        Frame(label = "4:3", ratio = 4f / 3f)
        Frame(label = "16:9", ratio = 16f / 9f)
        Frame(label = "21:9", ratio = 21f / 9f)
    }
}

@Composable
private fun Frame(label: String, ratio: Float) {
    val colors = theme.colors
    AspectRatio(ratio = ratio, modifier = Modifier.width(160.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .surface(shape = RoundedCornerShape(theme.radii.md), color = colors.fill.soft),
            contentAlignment = Alignment.Center,
        ) { Text(label, color = colors.content.subtle) }
    }
}
