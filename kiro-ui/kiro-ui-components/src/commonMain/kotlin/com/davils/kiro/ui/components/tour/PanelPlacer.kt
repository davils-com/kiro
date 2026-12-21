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

package com.davils.kiro.ui.components.tour

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.primitive.overlay.AnchorPositionProvider

internal class PanelPlacer(step: TourStep, offset: Int, margin: Int) {
    private val provider: AnchorPositionProvider = AnchorPositionProvider(
        side = step.side,
        align = step.align,
        sideOffset = offset,
        alignOffset = 0,
        padding = margin,
    )

    fun position(anchor: IntRect?, area: IntSize, size: IntSize, direction: LayoutDirection): IntOffset {
        val centered = IntOffset(x = (area.width - size.width) / 2, y = (area.height - size.height) / 2)
        val target = anchor ?: return centered
        return provider.calculatePosition(
            anchorBounds = target,
            windowSize = area,
            layoutDirection = direction,
            popupContentSize = size,
        )
    }
}
