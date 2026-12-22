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

package com.davils.kiro.ui.core.motion

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val window: IntSize = IntSize(width = 100, height = 100)

class WindowVisibilityTest : FunSpec({
    test("something is seen while a part of it lies in the window") {
        isShown(bounds = Rect(left = 90f, top = 0f, right = 190f, bottom = 10f), window = window) shouldBe true
        isShown(bounds = Rect(left = 100f, top = 0f, right = 200f, bottom = 10f), window = window) shouldBe false
        isShown(bounds = Rect.Zero, window = window) shouldBe false
    }

    test("a window without an area hides nothing") {
        val bounds = Rect(left = 500f, top = 0f, right = 600f, bottom = 10f)
        isShown(bounds = bounds, window = IntSize.Zero) shouldBe true
    }
})
