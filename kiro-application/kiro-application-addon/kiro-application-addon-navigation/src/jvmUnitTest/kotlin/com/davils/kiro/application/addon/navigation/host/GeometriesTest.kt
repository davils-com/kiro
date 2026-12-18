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

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.host.internal.geometryOf
import com.davils.kiro.application.addon.navigation.host.internal.layoutOf
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kiro.ui.window.WindowLayout
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class GeometriesTest : FunSpec({
    context("the geometry of a chrome window") {
        test("is read from its layout in whole dp and written back in every mode") {
            val bounds = DpRect(left = (-10.4).dp, top = 20.6.dp, right = 790.dp, bottom = 621.dp)
            val layout = WindowLayout(bounds = bounds, placement = WindowPlacement.Fullscreen)
            val geometry = WindowGeometry(x = -10, y = 21, width = 800, height = 600, mode = WindowMode.Fullscreen)
            geometryOf(layout) shouldBe geometry
            WindowMode.entries.forEach { mode ->
                val written = layoutOf(geometry.copy(mode = mode))
                geometryOf(written) shouldBe geometry.copy(mode = mode)
            }
            layoutOf(geometry.copy(mode = WindowMode.Maximized)).placement shouldBe WindowPlacement.Maximized
            layoutOf(geometry).bounds shouldBe DpRect(left = (-10).dp, top = 21.dp, right = 790.dp, bottom = 621.dp)
        }

        test("is kept within the limits and is unknown while the layout is not") {
            val extent = Limits.MAX_WINDOW_EXTENT
            val far = DpRect(left = (-2 * extent).dp, top = 0.dp, right = 0.dp, bottom = 0.dp)
            val clamped = geometryOf(WindowLayout(bounds = far, placement = WindowPlacement.Floating))
            clamped shouldBe WindowGeometry(x = -extent, y = 0, width = extent, height = 1)
            val unknown = DpRect(left = Float.NaN.dp, top = 0.dp, right = 1.dp, bottom = 1.dp)
            geometryOf(WindowLayout(bounds = unknown, placement = WindowPlacement.Floating)) shouldBe null
        }
    }
})
