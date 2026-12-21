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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.effects.animatedbeam.AnimatedBeam
import com.davils.kiro.ui.effects.animatedbeam.beamAnchor
import com.davils.kiro.ui.effects.animatedbeam.rememberBeamAnchor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Database
import com.davils.kiro.ui.icons.lucide.Laptop
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Server

@Composable
internal fun AnimatedBeamDemo() {
    val app = rememberBeamAnchor()
    val api = rememberBeamAnchor()
    val database = rememberBeamAnchor()
    val shape = theme.radii.shape(theme.radii.lg)
    val border = Border(width = 1.dp, color = theme.colors.stroke.default)
    val tile = Modifier
        .size(56.dp)
        .surface(shape = shape, color = theme.colors.surface.raised, border = border)
        .padding(16.dp)
    Box(modifier = Modifier.width(420.dp)) {
        AnimatedBeam(from = app, to = api, modifier = Modifier.matchParentSize())
        AnimatedBeam(from = api, to = database, modifier = Modifier.matchParentSize())
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.width(420.dp),
        ) {
            Icon(icon = Lucide.Laptop, contentDescription = "Web app", modifier = tile.beamAnchor(app))
            Icon(icon = Lucide.Server, contentDescription = "API", modifier = tile.beamAnchor(api))
            Icon(icon = Lucide.Database, contentDescription = "Database", modifier = tile.beamAnchor(database))
        }
    }
}
