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
import androidx.compose.foundation.layout.Column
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
import com.davils.kiro.ui.effects.animatedbeam.animatedBeamStyle
import com.davils.kiro.ui.effects.animatedbeam.beamAnchor
import com.davils.kiro.ui.effects.animatedbeam.rememberBeamAnchor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Bot
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Mail
import com.davils.kiro.ui.icons.lucide.MessageSquare
import com.davils.kiro.ui.icons.lucide.Webhook
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun AnimatedBeamHubDemo() {
    val sources = listOf(
        Lucide.Mail to "Email",
        Lucide.MessageSquare to "Chat",
        Lucide.Webhook to "Webhooks",
    )
    val anchors = sources.map { rememberBeamAnchor() }
    val hub = rememberBeamAnchor()
    val shape = theme.radii.shape(theme.radii.xl4)
    val border = Border(width = 1.dp, color = theme.colors.stroke.default)
    val tile = Modifier
        .size(48.dp)
        .surface(shape = shape, color = theme.colors.surface.raised, border = border)
        .padding(12.dp)
    Box(modifier = Modifier.width(320.dp)) {
        anchors.forEachIndexed { index, anchor ->
            val curved = animatedBeamStyle().copy(curvature = 0.2f * (1 - index), delay = (index * 400).milliseconds)
            AnimatedBeam(from = anchor, to = hub, modifier = Modifier.matchParentSize(), style = curved)
        }
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.width(320.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                sources.forEachIndexed { index, (icon, name) ->
                    Icon(icon = icon, contentDescription = name, modifier = tile.beamAnchor(anchors[index]))
                }
            }
            Icon(icon = Lucide.Bot, contentDescription = "Assistant", modifier = tile.beamAnchor(hub))
        }
    }
}
