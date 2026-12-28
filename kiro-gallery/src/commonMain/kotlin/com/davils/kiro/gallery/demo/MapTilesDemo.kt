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

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.map.GeoPoint
import com.davils.kiro.ui.map.Map
import com.davils.kiro.ui.map.MapTileSource
import com.davils.kiro.ui.map.rememberMapState

@Composable
internal fun MapTilesDemo() {
    val colors = theme.colors
    val tiles = remember(colors) {
        val painted = HashMap<Triple<Int, Int, Int>, Painter>()
        MapTileSource { x, y, zoom ->
            painted.getOrPut(Triple(first = x, second = y, third = zoom)) {
                PlanTilePainter(
                    x = x,
                    y = y,
                    land = colors.surface.raised,
                    park = colors.status.success.soft,
                    street = colors.stroke.default.compositeOver(colors.surface.raised),
                )
            }
        }
    }
    val state = rememberMapState(center = GeoPoint(latitude = 52.5200, longitude = 13.4050), zoom = 12.0)
    Map(
        state = state,
        modifier = Modifier.artFrame(theme = theme, height = 360.dp),
        tiles = tiles,
        attribution = {
            val credit = Modifier
                .surface(shape = theme.radii.shape(theme.radii.sm), color = colors.surface.raised)
                .padding(horizontal = 6.dp, vertical = 2.dp)
            Text("Map images drawn by this demo", modifier = credit, color = colors.content.subtle)
        },
    )
}
