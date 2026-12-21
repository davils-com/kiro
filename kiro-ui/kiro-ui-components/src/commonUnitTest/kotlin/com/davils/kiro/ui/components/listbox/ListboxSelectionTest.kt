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

class ListboxSelectionTest : FunSpec({
    val values = listOf("a", "b", "c", "d")
    val flags = listOf(true, false, true, true)
    val single = ListboxSelection(values = values, flags = flags, isMultiple = false)
    val multiple = ListboxSelection(values = values, flags = flags, isMultiple = true)

    test("keeps exactly the chosen option of a single selection") {
        single.chosen(selected = setOf("a"), index = 2) shouldBe setOf("c")
        single.chosen(selected = setOf("c"), index = 2) shouldBe setOf("c")
    }

    test("toggles an option of a multiple selection") {
        multiple.chosen(selected = setOf("a"), index = 2) shouldBe setOf("a", "c")
        multiple.chosen(selected = setOf("a", "c"), index = 0) shouldBe setOf("c")
    }

    test("takes the enabled options between an anchor and a target, in either direction") {
        multiple.range(anchor = 0, target = 2) shouldBe setOf("a", "c")
        multiple.range(anchor = 3, target = 1) shouldBe setOf("c", "d")
    }

    test("takes every enabled option at once") {
        multiple.all() shouldBe setOf("a", "c", "d")
    }
})
