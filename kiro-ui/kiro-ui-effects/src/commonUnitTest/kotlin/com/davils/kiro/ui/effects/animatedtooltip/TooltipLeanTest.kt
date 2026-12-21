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

package com.davils.kiro.ui.effects.animatedtooltip

import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val WIDTH: Float = 40f
private const val NAME: String = "Mara Lindqvist"

class TooltipLeanTest : FunSpec({
    test("the tag leans to the side of the pointer, fully at an edge and not at all in the middle") {
        leanOf(x = 0f, width = WIDTH) shouldBe -1f
        leanOf(x = WIDTH / 2, width = WIDTH) shouldBe 0f
        leanOf(x = WIDTH, width = WIDTH) shouldBe 1f
        leanOf(x = WIDTH * 2, width = WIDTH) shouldBe 1f
        leanOf(x = WIDTH, width = 0f) shouldBe 0f
    }

    test("the initials are the first letters of the first two words") {
        initialsOf(NAME) shouldBe "ML"
        initialsOf("  ada  ") shouldBe "A"
        initialsOf("Jean Paul Sartre") shouldBe "JP"
        initialsOf("") shouldBe ""
    }

    test("the label of an avatar names the person and says the description") {
        val texts = TooltipTexts(Theme.light().formats)
        texts.person(name = NAME, description = "Design") shouldBe "Mara Lindqvist, Design"
        texts shouldBe TooltipTexts(Theme.light().formats)
        texts.hashCode() shouldBe TooltipTexts(Theme.light().formats).hashCode()
        (texts == Any()) shouldBe false
    }

    test("a person equals its copy and names its values") {
        val person = TooltipPerson(name = NAME, description = "Design")
        person.copy() shouldBe person
        person.copy().hashCode() shouldBe person.hashCode()
        (person.copy(description = "Research") == person) shouldBe false
        (person == Any()) shouldBe false
        person.toString() shouldBe "TooltipPerson(name=Mara Lindqvist, description=Design, picture=null)"
    }
})
