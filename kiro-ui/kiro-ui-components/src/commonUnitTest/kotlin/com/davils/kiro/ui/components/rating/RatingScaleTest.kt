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

package com.davils.kiro.ui.components.rating

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val STAR: Float = 20f
private const val GAP: Float = 2f

class RatingScaleTest : FunSpec({
    val whole = RatingScale(max = 5, isHalfAllowed = false)
    val halves = RatingScale(max = 5, isHalfAllowed = true)

    test("steps by one star, or by half a star when halves are allowed") {
        whole.step.shouldBe(expected = 1f)
        whole.steps.shouldBe(expected = 4)
        halves.step.shouldBe(expected = 0.5f)
        halves.steps.shouldBe(expected = 9)
    }

    test("snaps a score to a step and keeps it between none and the highest") {
        whole.snapped(value = 2.4f).shouldBe(expected = 2f)
        whole.snapped(value = 2.6f).shouldBe(expected = 3f)
        halves.snapped(value = 2.3f).shouldBe(expected = 2.5f)
        whole.snapped(value = -1f).shouldBe(expected = 0f)
        whole.snapped(value = 9f).shouldBe(expected = 5f)
    }

    test("gives the star under a position, and half of it on its first half") {
        whole.at(position = 0f, star = STAR, gap = GAP).shouldBe(expected = 1f)
        whole.at(position = 70f, star = STAR, gap = GAP).shouldBe(expected = 4f)
        halves.at(position = 70f, star = STAR, gap = GAP).shouldBe(expected = 3.5f)
        halves.at(position = 80f, star = STAR, gap = GAP).shouldBe(expected = 4f)
        whole.at(position = 500f, star = STAR, gap = GAP).shouldBe(expected = 5f)
        whole.at(position = -30f, star = STAR, gap = GAP).shouldBe(expected = 1f)
    }

    test("clears the score when the current one is chosen again, if it may") {
        whole.chosen(current = 3f, target = 3f, isClearable = true).shouldBe(expected = 0f)
        whole.chosen(current = 3f, target = 3f, isClearable = false).shouldBe(expected = 3f)
        whole.chosen(current = 3f, target = 4f, isClearable = true).shouldBe(expected = 4f)
    }
})
