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

package com.davils.kiro.ui.core.layout.internal

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.platform.InspectableValue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private fun shownOf(value: InspectableValue): Map<String, Any?> =
    value.inspectableElements.associate { element -> element.name to element.value }

class NaturalSizeElementTest : FunSpec({
    val element = NaturalSizeElement(size = IntrinsicSize.Max, isWidth = true)

    test("is equal when its values are, so that nothing is measured again without need") {
        val same = NaturalSizeElement(size = IntrinsicSize.Max, isWidth = true)

        element shouldBe same
        element.hashCode() shouldBe same.hashCode()
        element shouldNotBe NaturalSizeElement(size = IntrinsicSize.Min, isWidth = true)
        element shouldNotBe NaturalSizeElement(size = IntrinsicSize.Max, isWidth = false)
    }

    test("shows its name and its values to the inspector") {
        element.nameFallback shouldBe "naturalSize"
        shownOf(element) shouldBe mapOf("size" to IntrinsicSize.Max, "isWidth" to true)
    }
})
