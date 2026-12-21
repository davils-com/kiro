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
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.Side
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val OFFSET: Int = 12
private const val MARGIN: Int = 16

private val area: IntSize = IntSize(width = 800, height = 600)
private val size: IntSize = IntSize(width = 300, height = 150)

private fun placed(
    side: Side,
    anchor: IntRect?,
    align: Align = Align.Center,
    direction: LayoutDirection = LayoutDirection.Ltr,
): IntOffset {
    val placer = PanelPlacer(
        step = TourStep(key = "target", title = "Title", description = "Text", side = side, align = align),
        offset = OFFSET,
        margin = MARGIN,
    )
    return placer.position(anchor = anchor, area = area, size = size, direction = direction)
}

class PanelPlacerTest : FunSpec({
    val anchor = IntRect(left = 300, top = 100, right = 500, bottom = 140)

    test("centers the panel without a target") {
        placed(side = Side.Bottom, anchor = null) shouldBe IntOffset(x = 250, y = 225)
    }

    test("opens the panel on the side of the target, centered and with the offset between them") {
        placed(side = Side.Bottom, anchor = anchor) shouldBe IntOffset(x = 250, y = 152)
        placed(side = Side.End, anchor = anchor) shouldBe IntOffset(x = 512, y = 45)
    }

    test("opens on the other side when the panel does not fit, and keeps the margin to the edges") {
        val corner = IntRect(left = 0, top = 300, right = 40, bottom = 340)

        placed(side = Side.Top, anchor = anchor) shouldBe IntOffset(x = 250, y = 152)
        placed(side = Side.Bottom, anchor = corner, align = Align.Start) shouldBe IntOffset(x = MARGIN, y = 352)
    }

    test("follows the layout direction") {
        val before = placed(side = Side.Start, anchor = anchor, direction = LayoutDirection.Rtl)

        before shouldBe IntOffset(x = 512, y = 45)
    }
})
