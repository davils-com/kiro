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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.map.GeoPoint
import com.davils.kiro.ui.map.Map
import com.davils.kiro.ui.map.Marker
import com.davils.kiro.ui.map.rememberMapState

@Composable
internal fun MapDemo() {
    val offices = listOf(
        Triple(
            first = "Head office",
            second = "Rua Augusta 120, open from nine to six",
            third = GeoPoint(latitude = 38.7106, longitude = -9.1368),
        ),
        Triple(
            first = "Warehouse",
            second = "Doca de Alcântara, deliveries until four",
            third = GeoPoint(latitude = 38.7033, longitude = -9.1760),
        ),
        Triple(
            first = "Service desk",
            second = "Avenida da Liberdade 45, walk-ins welcome",
            third = GeoPoint(latitude = 38.7200, longitude = -9.1450),
        ),
    )
    val state = rememberMapState(center = GeoPoint(latitude = 38.7139, longitude = -9.1550), zoom = 13.0)
    Map(state = state, modifier = Modifier.artFrame(theme = theme, height = 360.dp)) {
        offices.forEach { (name, details, place) ->
            Marker(
                point = place,
                contentDescription = name,
                popup = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(name)
                        Text(details, color = theme.colors.content.subtle)
                    }
                },
            )
        }
    }
}
