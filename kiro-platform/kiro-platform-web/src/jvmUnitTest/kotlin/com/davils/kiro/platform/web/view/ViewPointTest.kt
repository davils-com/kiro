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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.view

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class ViewPointTest : FunSpec({
    test("a point is a value") {
        val point = ViewPoint(left = 1.0, top = 2.0, modifiers = setOf(ViewModifier.Shift))

        point shouldBe ViewPoint(left = 1.0, top = 2.0, modifiers = setOf(ViewModifier.Shift))
        point.hashCode() shouldBe ViewPoint(left = 1.0, top = 2.0, modifiers = setOf(ViewModifier.Shift)).hashCode()
        point shouldNotBe ViewPoint(left = 1.0, top = 2.0)
        point.toString() shouldBe "ViewPoint(left=1.0, top=2.0, modifiers=[Shift])"
    }
})
