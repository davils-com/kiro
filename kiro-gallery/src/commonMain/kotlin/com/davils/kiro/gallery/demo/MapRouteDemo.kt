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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.map.GeoPoint
import com.davils.kiro.ui.map.Map
import com.davils.kiro.ui.map.Marker
import com.davils.kiro.ui.map.Route
import com.davils.kiro.ui.map.rememberMapState

@Composable
internal fun MapRouteDemo() {
    val depot = GeoPoint(latitude = 48.1351, longitude = 11.5820)
    val stops = listOf(
        "Stop 1, bakery on the market square" to GeoPoint(latitude = 48.1374, longitude = 11.5755),
        "Stop 2, pharmacy by the river" to GeoPoint(latitude = 48.1312, longitude = 11.5880),
        "Stop 3, office tower in the east" to GeoPoint(latitude = 48.1405, longitude = 11.5990),
    )
    val state = rememberMapState(center = depot, zoom = 14.0)
    Map(
        state = state,
        modifier = Modifier.artFrame(theme = theme, height = 360.dp),
        onLocate = { state.moveTo(center = depot, zoom = 15.0) },
    ) {
        Route(points = listOf(depot) + stops.map { (_, place) -> place } + depot)
        Marker(point = depot, contentDescription = "Depot", popup = { Text("Depot, vans leave at seven") })
        stops.forEach { (name, place) -> Marker(point = place, contentDescription = name, popup = { Text(name) }) }
    }
}
