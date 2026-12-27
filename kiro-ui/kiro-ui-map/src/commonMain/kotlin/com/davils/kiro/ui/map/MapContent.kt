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

package com.davils.kiro.ui.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt

@Composable
internal fun MapContent(view: MapView, content: @Composable MapScope.() -> Unit) {
    val policy = remember(view) { contentPolicy(view) }
    Layout(content = { MapScopeImpl.content() }, modifier = Modifier.fillMaxSize(), measurePolicy = policy)
}

private fun contentPolicy(view: MapView): MeasurePolicy = MeasurePolicy { measurables, constraints ->
    val whole = Constraints.fixed(width = constraints.maxWidth, height = constraints.maxHeight)
    val loose = constraints.copy(minWidth = 0, minHeight = 0)
    val points = measurables.map { measurable -> measurable.layoutId as? GeoPoint }
    val placeables = measurables.mapIndexed { index, measurable ->
        measurable.measure(loose.takeIf { points[index] != null } ?: whole)
    }
    layout(width = constraints.maxWidth, height = constraints.maxHeight) {
        val camera = view.cameraOf(tileSize = view.style.tileSize.toPx())
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        placeables.forEachIndexed { index, placeable ->
            val point = points[index]
            if (point == null) placeable.place(x = 0, y = 0)
            if (point != null && point.isPlace) {
                val x = camera.screenXOf(worldX = worldXOf(point.longitude), width = width) - placeable.width / 2f
                val y = camera.screenYOf(worldY = worldYOf(point.latitude), height = height) - placeable.height
                placeable.place(x = x.roundToInt(), y = y.roundToInt())
            }
        }
    }
}
