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

class ListboxTypeaheadTest : FunSpec({
    val labels = listOf("Apple", "Apricot", "Banana", "Blueberry", "Cherry")
    val typeahead = ListboxTypeahead(labels = labels, flags = listOf(true, true, true, false, true))

    test("goes to the next option that starts with a typed letter, whatever its case") {
        typeahead.target(typed = "b", current = 0).shouldBe(expected = 2)
        typeahead.target(typed = "C", current = 0).shouldBe(expected = 4)
        typeahead.target(typed = "a", current = -1).shouldBe(expected = 0)
    }

    test("walks through the options of a letter that is typed again and starts over after the last") {
        typeahead.target(typed = "a", current = 0).shouldBe(expected = 1)
        typeahead.target(typed = "aa", current = 1).shouldBe(expected = 0)
    }

    test("narrows the search with every further letter and stays where the letters still match") {
        typeahead.target(typed = "ap", current = 0).shouldBe(expected = 0)
        typeahead.target(typed = "apr", current = 0).shouldBe(expected = 1)
    }

    test("finds nothing for letters no option starts with, and never a disabled option") {
        typeahead.target(typed = "x", current = 0) shouldBe null
        typeahead.target(typed = "bl", current = 0) shouldBe null
        typeahead.target(typed = "", current = 0) shouldBe null
    }
})
