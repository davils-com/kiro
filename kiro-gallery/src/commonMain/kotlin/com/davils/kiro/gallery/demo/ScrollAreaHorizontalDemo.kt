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

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.scrollarea.ScrollDirection
import com.davils.kiro.ui.components.text.Text

private const val PHOTOS: Int = 12

@Composable
internal fun ScrollAreaHorizontalDemo() {
    val shape = RoundedCornerShape(theme.radii.md)
    ScrollArea(
        modifier = Modifier
            .width(420.dp)
            .border(width = theme.borders.thin, color = theme.colors.stroke.default, shape = shape),
        direction = ScrollDirection.Horizontal,
        label = "Racks",
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(PHOTOS) { index -> Photo(number = index + 1) }
        }
    }
}

@Composable
private fun Photo(number: Int) {
    val colors = theme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(width = 140.dp, height = 100.dp)
                .surface(shape = RoundedCornerShape(theme.radii.md), color = colors.fill.soft),
        )
        Text("Rack $number", color = colors.content.subtle)
    }
}
