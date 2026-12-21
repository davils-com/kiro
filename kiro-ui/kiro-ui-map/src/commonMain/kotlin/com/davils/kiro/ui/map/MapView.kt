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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.math.floor

internal class MapView(val state: MapState, val style: MapStyle) {
    fun cameraOf(tileSize: Float): MapCamera = MapCamera(
        centerX = state.worldX,
        centerY = state.worldY,
        zoom = state.zoom,
        tileSize = tileSize,
        maxLevel = floor(state.maxZoom).toInt(),
    )
}

internal val LocalMapView = staticCompositionLocalOf<MapView?> { null }

@Composable
internal fun mapViewStyle(): MapStyle = LocalMapView.current?.style ?: mapStyle()
