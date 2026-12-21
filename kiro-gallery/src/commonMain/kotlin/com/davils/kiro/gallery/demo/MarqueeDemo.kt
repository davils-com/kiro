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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.effects.marquee.Marquee
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Anchor
import com.davils.kiro.ui.icons.lucide.Cloud
import com.davils.kiro.ui.icons.lucide.Hexagon
import com.davils.kiro.ui.icons.lucide.Leaf
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Rocket
import com.davils.kiro.ui.icons.lucide.Shield

@Composable
internal fun MarqueeDemo() {
    val customers = listOf(
        Lucide.Anchor to "Harbor Freight Lines",
        Lucide.Cloud to "Cumulus Hosting",
        Lucide.Hexagon to "Hive Analytics",
        Lucide.Leaf to "Greenfield Energy",
        Lucide.Rocket to "Orbit Logistics",
        Lucide.Shield to "Bastion Insurance",
    )
    Marquee(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            customers.forEach { (icon, name) ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon = icon, contentDescription = null)
                    Text(name, color = theme.colors.content.subtle)
                }
            }
        }
    }
}
