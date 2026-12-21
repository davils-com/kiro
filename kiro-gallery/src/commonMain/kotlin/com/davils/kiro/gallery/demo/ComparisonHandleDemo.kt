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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.comparison.Comparison
import com.davils.kiro.ui.media.comparison.comparisonStyle

@Composable
internal fun ComparisonHandleDemo() {
    var position by remember { mutableFloatStateOf(value = 0.3f) }
    val picture = Modifier.width(320.dp).aspectRatio(ratio = 1f)
    Comparison(
        value = position,
        onValueChange = { position = it },
        before = {
            Image(
                painter = rememberSampleLandscape(isGraded = false),
                contentDescription = "The original scan of the hills",
                modifier = picture,
                contentScale = ContentScale.Crop,
            )
        },
        after = {
            Image(
                painter = rememberSampleLandscape(),
                contentDescription = "The restored scan of the hills",
                modifier = picture,
                contentScale = ContentScale.Crop,
            )
        },
        style = comparisonStyle().copy(step = 0.05f),
    ) { isActive ->
        val colors = theme.colors
        val color = colors.accent.solid.takeIf { isActive } ?: colors.knob
        val edge = Border(width = 1.dp, color = theme.colors.stroke.strong)
        val pill = Modifier.surface(shape = CircleShape, color = color, border = edge)
        Box(modifier = Modifier.size(width = 10.dp, height = 56.dp).then(pill))
    }
}
