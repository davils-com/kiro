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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.Limits
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class WindowGeometryTest : FunSpec({
    context("a window geometry") {
        test("floats by default and compares, hashes and copies by its values") {
            val geometry = WindowGeometry(x = -10, y = 20, width = 800, height = 600)

            geometry.mode shouldBe WindowMode.Floating
            geometry shouldBe WindowGeometry(x = -10, y = 20, width = 800, height = 600)
            geometry.hashCode() shouldBe WindowGeometry(x = -10, y = 20, width = 800, height = 600).hashCode()
            geometry shouldNotBe geometry.copy(mode = WindowMode.Maximized)
            geometry shouldNotBe "geometry"
            geometry.copy(width = 1).width shouldBe 1
            geometry.copy(x = 1, y = 2, height = 3) shouldBe WindowGeometry(x = 1, y = 2, width = 800, height = 3)
            geometry.toString() shouldBe "WindowGeometry(x=-10, y=20, width=800, height=600, mode=Floating)"
        }

        test("is refused beyond its limits") {
            val extent = Limits.MAX_WINDOW_EXTENT
            val edge = WindowGeometry(x = -extent, y = extent, width = extent, height = 1, mode = WindowMode.Fullscreen)
            edge.x shouldBe -extent
            shouldThrow<IllegalArgumentException> { WindowGeometry(x = extent + 1, y = 0, width = 1, height = 1) }
            shouldThrow<IllegalArgumentException> { WindowGeometry(x = 0, y = -extent - 1, width = 1, height = 1) }
            shouldThrow<IllegalArgumentException> { WindowGeometry(x = 0, y = 0, width = 0, height = 1) }
            shouldThrow<IllegalArgumentException> { WindowGeometry(x = 0, y = 0, width = 1, height = extent + 1) }
        }
    }
})
