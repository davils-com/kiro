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

package com.davils.kiro.ui.ai.kit

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.core.motion.isShown
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val window: IntSize = IntSize(width = 800, height = 600)

class VisibilityTest : FunSpec({
    test("count a node that overlaps the window as shown") {
        isShown(Rect(left = 10f, top = 10f, right = 60f, bottom = 60f), window) shouldBe true
        isShown(Rect(left = -20f, top = 590f, right = 20f, bottom = 640f), window) shouldBe true
    }

    test("count a node beside, above or below the window as hidden") {
        isShown(Rect(left = 0f, top = 700f, right = 40f, bottom = 740f), window) shouldBe false
        isShown(Rect(left = 0f, top = -80f, right = 40f, bottom = -40f), window) shouldBe false
        isShown(Rect(left = 900f, top = 0f, right = 940f, bottom = 40f), window) shouldBe false
    }

    test("count a node as shown while the size of the window is unknown") {
        isShown(Rect(left = 900f, top = 0f, right = 940f, bottom = 40f), IntSize.Zero) shouldBe true
    }

    test("count a node without area as hidden") {
        isShown(Rect(left = 10f, top = 10f, right = 10f, bottom = 10f), window) shouldBe false
    }
})
