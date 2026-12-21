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

package com.davils.kiro.ui.code.disclosure

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "first"

class DisclosureStateTest : FunSpec({
    test("a state starts hidden, toggles and names its value") {
        val state = DisclosureState()

        state.isExpanded shouldBe false
        state.toggle()
        state.isExpanded shouldBe true
        state.toString() shouldBe "DisclosureState(isExpanded=true)"
        DisclosureState(isInitiallyExpanded = true).isExpanded shouldBe true
    }

    test("keys show and hide one part each and name only their count") {
        val keys = DisclosureKeys(initial = setOf(FIRST))

        keys.isExpanded(FIRST) shouldBe true
        keys.toggle("second")
        keys.toggle(FIRST)
        keys.expanded shouldBe setOf("second")
        keys.isExpanded(FIRST) shouldBe false
        keys.toString() shouldBe "DisclosureKeys(expanded=1)"
        DisclosureKeys().expanded shouldBe emptySet()
    }
})
