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

package com.davils.kiro.ui.components.listbox

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val COLUMNS: Int = 3

class ListboxGridTest : FunSpec({
    val list = ListboxGrid(sections = listOf(element = 5), columns = 1, flags = listOf(true, false, true, true, false))
    val grid = ListboxGrid(sections = listOf(4, 3), columns = COLUMNS, flags = List(size = 7) { index -> index != 5 })

    test("moves through a list one option at a time, skips disabled options and stops at the ends") {
        list.target(move = ListboxMove.Below, current = 0).shouldBe(expected = 2)
        list.target(move = ListboxMove.Above, current = 2).shouldBe(expected = 0)
        list.target(move = ListboxMove.Above, current = 0) shouldBe null
        list.target(move = ListboxMove.Below, current = 3) shouldBe null
    }

    test("goes to the first and the last option that can be chosen") {
        list.target(move = ListboxMove.First, current = 3).shouldBe(expected = 0)
        list.target(move = ListboxMove.Last, current = 0).shouldBe(expected = 3)
        list.first().shouldBe(expected = 0)
    }

    test("starts at the first option while none has the keyboard") {
        list.target(move = ListboxMove.Below, current = -1).shouldBe(expected = 0)
        ListboxGrid(sections = emptyList(), columns = 1, flags = emptyList()).first() shouldBe null
    }

    test("counts a row for every line of every group") {
        list.rowCount.shouldBe(expected = 5)
        grid.rowCount.shouldBe(expected = 3)
        list.isGrid shouldBe false
        grid.isGrid shouldBe true
    }

    test("moves along a row of a grid and on into the next one") {
        grid.target(move = ListboxMove.Next, current = 0).shouldBe(expected = 1)
        grid.target(move = ListboxMove.Next, current = 2).shouldBe(expected = 3)
        grid.target(move = ListboxMove.Next, current = 4).shouldBe(expected = 6)
        grid.target(move = ListboxMove.Previous, current = 6).shouldBe(expected = 4)
        grid.target(move = ListboxMove.Previous, current = 0) shouldBe null
    }

    test("keeps the column between the rows of a grid, also into another group") {
        grid.target(move = ListboxMove.Below, current = 0).shouldBe(expected = 3)
        grid.target(move = ListboxMove.Below, current = 3).shouldBe(expected = 4)
        grid.target(move = ListboxMove.Above, current = 6).shouldBe(expected = 3)
        grid.target(move = ListboxMove.Above, current = 4).shouldBe(expected = 3)
    }

    test("takes the last option of a row that is shorter than the column asks for") {
        grid.target(move = ListboxMove.Below, current = 2).shouldBe(expected = 3)
        grid.target(move = ListboxMove.Below, current = 1).shouldBe(expected = 3)
        grid.target(move = ListboxMove.Below, current = 6) shouldBe null
    }
})
