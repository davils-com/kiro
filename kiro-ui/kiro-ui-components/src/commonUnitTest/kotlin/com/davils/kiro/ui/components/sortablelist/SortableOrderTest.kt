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

package com.davils.kiro.ui.components.sortablelist

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SortableOrderTest : FunSpec({
    val order = SortableOrder(groups = listOf(0, 0, 0, 1, 1))

    test("bounds a row by the rows of its group") {
        order.bounds(index = 1).toString() shouldBe "0..2"
        order.bounds(index = 4).toString() shouldBe "3..4"
    }

    test("counts the place of a row within its group from one") {
        order.position(index = 2).shouldBe(expected = 3)
        order.position(index = 3).shouldBe(expected = 1)
        order.count(index = 0).shouldBe(expected = 3)
        order.count(index = 4).shouldBe(expected = 2)
    }

    test("steps a row by a place and never out of its group") {
        order.stepped(index = 1, step = 1).shouldBe(expected = 2)
        order.stepped(index = 1, step = -1).shouldBe(expected = 0)
        order.stepped(index = 2, step = 1) shouldBe null
        order.stepped(index = 3, step = -1) shouldBe null
    }

    test("tells whether two rows share a group") {
        order.isShared(first = 0, second = 2) shouldBe true
        order.isShared(first = 2, second = 3) shouldBe false
    }
})
