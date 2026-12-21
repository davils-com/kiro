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

package com.davils.kiro.ui.components.creditcard

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val QUARTER: Float = 0.25f
private const val THREE_QUARTERS: Float = 0.75f

class CardTurnTest : FunSpec({
    test("turns the front away and the back in, and shows the side that faces the viewer") {
        val early = CardTurn(progress = QUARTER, isTurning = true)
        val late = CardTurn(progress = THREE_QUARTERS, isTurning = true)

        early.rotationOf(isBack = false).shouldBe(expected = 45f)
        early.isShown(isBack = false) shouldBe true
        early.isShown(isBack = true) shouldBe false
        late.rotationOf(isBack = true).shouldBe(expected = -45f)
        late.alphaOf(isBack = true).shouldBe(expected = 1f)
        late.isShown(isBack = false) shouldBe false
        val turned = CardTurn(progress = 1f, isTurning = true)
        turned.rotationOf(isBack = true).shouldBe(expected = 0f)
    }

    test("fades from one side to the other without a turn") {
        val fading = CardTurn(progress = QUARTER, isTurning = false)

        fading.rotationOf(isBack = false).shouldBe(expected = 0f)
        fading.alphaOf(isBack = false).shouldBe(expected = 0.75f)
        fading.alphaOf(isBack = true).shouldBe(expected = 0.25f)
        fading.isShown(isBack = true) shouldBe true
        CardTurn(progress = 0f, isTurning = false).isShown(isBack = true) shouldBe false
        CardTurn(progress = 1f, isTurning = false).isShown(isBack = false) shouldBe false
    }
})
