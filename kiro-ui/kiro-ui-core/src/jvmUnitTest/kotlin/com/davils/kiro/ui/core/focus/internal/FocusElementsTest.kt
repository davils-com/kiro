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

package com.davils.kiro.ui.core.focus.internal

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.platform.InspectableValue
import com.davils.kiro.ui.core.focus.FocusRegions
import com.davils.kiro.ui.core.focus.FocusScopeState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private fun namesOf(value: InspectableValue): List<String> =
    value.inspectableElements.map { element -> element.name }.toList()

class FocusElementsTest : FunSpec({
    val state = FocusScopeState()
    val regions = FocusRegions()

    test("the elements are equal when their values are, so that nothing is updated without need") {
        val scope = FocusScopeElement(state = state, isEnabled = true, isEntered = false)
        scope shouldBe FocusScopeElement(state = state, isEnabled = true, isEntered = false)
        scope.hashCode() shouldBe FocusScopeElement(state = state, isEnabled = true, isEntered = false).hashCode()
        scope shouldNotBe FocusScopeElement(state = state, isEnabled = false, isEntered = false)
        FocusAnchorElement("a") shouldBe FocusAnchorElement("a")
        FocusAnchorElement("a").hashCode() shouldBe FocusAnchorElement("a").hashCode()
        FocusAnchorElement("a") shouldNotBe FocusAnchorElement("b")
        val region = FocusRegionElement(regions = regions, state = state)
        region shouldBe FocusRegionElement(regions = regions, state = state)
        region.hashCode() shouldBe FocusRegionElement(regions = regions, state = state).hashCode()
        region shouldNotBe FocusRegionElement(regions = FocusRegions(), state = state)
        val text = TextFieldState()
        TextInputElement(text) shouldBe TextInputElement(text)
        TextInputElement(text).hashCode() shouldBe TextInputElement(text).hashCode()
        TextInputElement(text) shouldNotBe TextInputElement(state = null)
    }

    test("an element for own keys is equal only for the same handler") {
        val first = OwnKeyElement { true }
        val second = OwnKeyElement { false }

        first shouldBe first
        first shouldNotBe second
        first.hashCode() shouldBe first.hashCode()
        namesOf(first) shouldBe emptyList()
    }

    test("the elements show their values to the inspector, but never a key") {
        namesOf(FocusScopeElement(state = state, isEnabled = true, isEntered = false)) shouldBe
            listOf("state", "isEnabled", "isEntered")
        namesOf(FocusRegionElement(regions = regions, state = state)) shouldBe listOf("state")
        namesOf(FocusAnchorElement("a")) shouldBe emptyList()
        namesOf(InitialFocusElement) shouldBe emptyList()
        namesOf(TextInputElement(state = null)) shouldBe emptyList()
        TextInputElement(state = null).nameFallback shouldBe "textInput"
        OwnKeyElement { true }.nameFallback shouldBe "onOwnKeyEvent"
    }

    test("a mark is read only from what a mark saved") {
        "${checkNotNull(FocusMark.of(arrayListOf("a", 1, 2)))}" shouldBe "FocusMark(index=1, count=2)"
        listOf("a", listOf("a"), listOf("a", "b", "c"), listOf(1, 1, 2), listOf("a", 1, "c")).forEach { saved ->
            FocusMark.of(saved) shouldBe null
        }
    }

    test("the states show counts") {
        "$state" shouldBe "FocusScopeState(hasFocus=false, isRemembered=false)"
        "$regions" shouldBe "FocusRegions(regions=0)"
    }
})
