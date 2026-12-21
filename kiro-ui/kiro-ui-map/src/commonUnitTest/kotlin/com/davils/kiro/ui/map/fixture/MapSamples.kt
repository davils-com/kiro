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

package com.davils.kiro.ui.map.fixture

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.map.GeoPoint
import com.davils.kiro.ui.map.MapStyles

private const val LATITUDE: Double = 52.52
private const val LONGITUDE: Double = 13.405

internal fun mapSamples(): List<ValueSample> {
    val theme = Theme.light()
    val style = MapStyles.Default.resolve(theme)
    val point = GeoPoint(latitude = LATITUDE, longitude = LONGITUDE)
    return listOf(
        ValueSample(name = "MapStyle", value = style, copy = style.copy(), changed = style.copy(tileSize = 1.dp)),
        ValueSample(name = "GeoPoint", value = point, copy = point.copy(), changed = point.copy(longitude = 0.0)),
    )
}
