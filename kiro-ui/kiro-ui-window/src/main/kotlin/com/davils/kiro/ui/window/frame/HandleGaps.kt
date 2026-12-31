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

package com.davils.kiro.ui.window.frame

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.toSize
import com.davils.kiro.ui.core.layout.EdgeGrips

@Composable
internal fun Modifier.gapped(grips: EdgeGrips, minimum: Dp, reach: Dp): Modifier {
    val density = LocalDensity.current
    var area by remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
    val gaps by remember(grips, minimum, reach, density) {
        derivedStateOf { density.gapsIn(area = area, grips = grips, minimum = minimum, reach = reach) }
    }
    return onGloballyPositioned { coordinates -> area = coordinates }.graphicsLayer {
        clip = gaps.isNotEmpty()
        shape = GapShape(gaps)
    }
}

private fun gapsOf(grips: List<Rect>, size: Size, minimum: Float, reach: Float): List<Rect> {
    val window = size.toRect()
    val yielding = window.deflate(minimum)
    val inside = window.deflate(reach)
    val gaps = grips.map { grip -> grip.intersect(yielding) }
    return gaps.filter { gap -> !gap.isEmpty && gap.intersect(inside) != gap }
}

private fun Density.gapsIn(area: LayoutCoordinates?, grips: EdgeGrips, minimum: Dp, reach: Dp): List<Rect> {
    val place = area?.takeIf { found -> found.isAttached } ?: return emptyList()
    return gapsOf(
        grips = grips.within(place),
        size = place.size.toSize(),
        minimum = minimum.toPx(),
        reach = reach.toPx(),
    )
}
