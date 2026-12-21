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

package com.davils.kiro.ui.components.dock

import androidx.compose.animation.core.LinearEasing
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val REACH: Float = 100f
private const val ITEM: Float = 40f
private const val GAP: Float = 10f

class DockMagnifierTest : FunSpec({
    val magnifier = DockMagnifier(magnification = 2f, reach = REACH, curve = LinearEasing)

    test("grows an item under the pointer to the magnification and less the farther it is") {
        magnifier.scaleAt(distance = 0f).shouldBe(expected = 2f)
        magnifier.scaleAt(distance = 50f).shouldBe(expected = 1.5f)
        magnifier.scaleAt(distance = -50f).shouldBe(expected = 1.5f)
    }

    test("leaves an item at rest beyond the reach and without a pointer") {
        magnifier.scaleAt(distance = REACH).shouldBe(expected = 1f)
        magnifier.scaleAt(distance = 250f).shouldBe(expected = 1f)
        magnifier.scaleAt(distance = null).shouldBe(expected = 1f)
    }

    test("lets nothing grow without a reach or with a magnification of one") {
        val still = DockMagnifier(magnification = 2f, reach = 0f, curve = LinearEasing)
        val flat = DockMagnifier(magnification = 1f, reach = REACH, curve = LinearEasing)

        still.scaleAt(distance = 0f).shouldBe(expected = 1f)
        flat.scaleAt(distance = 0f).shouldBe(expected = 1f)
    }

    test("follows its curve between the edge of the reach and the pointer") {
        val eased = DockMagnifier(magnification = 2f, reach = REACH, curve = { fraction -> fraction * fraction })

        eased.scaleAt(distance = 50f).shouldBe(expected = 1.25f)
    }

    test("finds the centers of items of different sizes at rest") {
        val centers = magnifier.centersOf(sizes = listOf(ITEM, 2f, ITEM), gap = GAP)

        centers.joinToString(separator = " ") shouldBe "20.0 51.0 82.0"
    }
})
