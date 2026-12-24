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
import io.kotest.matchers.string.shouldContain

private val place = ViewBounds(left = 0.0, top = 1.0, width = 2.0, height = 1.0)

class ViewMenuTest : FunSpec({
    test("a menu is a value") {
        val menu = ViewMenu(bounds = place, options = listOf(ViewOption("One")))
        val same = ViewMenu(bounds = place, options = listOf(ViewOption("One")))

        menu shouldBe same
        menu.hashCode() shouldBe same.hashCode()
        menu shouldNotBe ViewMenu(bounds = place, options = emptyList())
        menu.toString() shouldContain "options=[ViewOption(label=One, isEnabled=true, isSelected=false, isTitle=false)]"
    }

    test("an option is what it says and does") {
        ViewOption("One").hashCode() shouldBe ViewOption("One").hashCode()
        ViewOption("One") shouldNotBe ViewOption(label = "One", isSelected = true)
    }
})
