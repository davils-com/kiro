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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.floating.FloatPlacement
import com.davils.kiro.ui.components.floating.Floating
import com.davils.kiro.ui.components.floating.floatingStyle
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun FloatingOffsetDemo() {
    val inside = floatingStyle().copy(outside = 0f, offsetX = 8.dp, offsetY = 8.dp)
    Floating(floating = { Badge { Text("Sale") } }, placement = FloatPlacement.TopStart, style = inside) {
        Box(
            modifier = Modifier
                .size(width = 200.dp, height = 120.dp)
                .surface(shape = theme.radii.shape(theme.radii.xl), color = theme.colors.fill.soft),
            contentAlignment = Alignment.Center,
        ) { Text("Desk lamp") }
    }
}
