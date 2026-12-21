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
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.effects.pixelimage.PixelImage
import com.davils.kiro.ui.effects.pixelimage.PixelOrder
import com.davils.kiro.ui.effects.pixelimage.pixelImageStyle

@Composable
internal fun PixelImageOrderDemo() {
    val colors = theme.colors
    val scenery = remember(colors) {
        SceneryPainter(
            sky = colors.fill.soft,
            sun = colors.status.info.solid,
            hills = listOf(colors.content.subtle, colors.content.strong),
        )
    }
    val base = pixelImageStyle()
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        val orders = listOf(PixelOrder.Random to "Random", PixelOrder.Rows to "Rows", PixelOrder.Columns to "Columns")
        orders.forEach { (order, name) ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelImage(
                    painter = scenery,
                    contentDescription = null,
                    modifier = Modifier.size(width = 180.dp, height = 120.dp),
                    contentScale = ContentScale.Crop,
                    style = base.copy(order = order, columns = 16, rows = 10),
                )
                Text(name)
            }
        }
    }
}
