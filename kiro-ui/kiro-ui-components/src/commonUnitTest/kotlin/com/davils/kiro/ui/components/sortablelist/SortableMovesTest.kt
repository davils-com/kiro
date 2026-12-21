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

class SortableMovesTest : FunSpec({
    val letters = listOf("a", "b", "c", "d")

    test("moves an element down and up to a place") {
        letters.moved(from = 0, to = 2) shouldBe listOf("b", "c", "a", "d")
        letters.moved(from = 3, to = 1) shouldBe listOf("a", "d", "b", "c")
        letters.moved(from = 1, to = 1) shouldBe letters
    }

    test("keeps the list when a place lies outside of it") {
        letters.moved(from = -1, to = 2) shouldBe letters
        letters.moved(from = 1, to = 4) shouldBe letters
    }
})
