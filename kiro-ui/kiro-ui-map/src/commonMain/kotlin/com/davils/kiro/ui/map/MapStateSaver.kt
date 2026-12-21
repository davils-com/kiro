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

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

internal val mapStateSaver: Saver<MapState, Any> = listSaver(
    save = { state -> listOf(state.center.latitude, state.center.longitude, state.zoom, state.minZoom, state.maxZoom) },
    restore = { values ->
        MapState(
            center = GeoPoint(latitude = values[0], longitude = values[1]),
            zoom = values[2],
            minZoom = values[3],
            maxZoom = values[4],
        )
    },
)
