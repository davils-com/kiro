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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.effects.tiltpin.TiltPin

@Composable
internal fun TiltPinDemo() {
    val colors = theme.colors
    val scenery = remember(colors) {
        SceneryPainter(
            sky = colors.fill.soft,
            sun = colors.status.info.solid,
            hills = listOf(colors.content.subtle, colors.content.strong),
        )
    }
    TiltPin(label = "Lisbon office", modifier = Modifier.padding(top = 120.dp)) {
        Card(modifier = Modifier.width(280.dp)) {
            CardHeader {
                CardTitle("Lisbon")
                CardDescription("Rua Augusta 120, open on weekdays from nine to six.")
            }
            CardContent {
                val picture = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(theme.radii.md))
                Image(
                    painter = scenery,
                    contentDescription = null,
                    modifier = picture,
                    contentScale = ContentScale.Crop,
                )
            }
        }
    }
}
