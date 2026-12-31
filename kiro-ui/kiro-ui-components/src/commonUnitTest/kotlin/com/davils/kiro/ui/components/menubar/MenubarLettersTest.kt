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

package com.davils.kiro.ui.components.menubar

import com.davils.kiro.ui.components.menubar.internal.lettersOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class MenubarLettersTest : FunSpec({
    context("the letters of a menubar") {
        test("are the first ones that no menu before has") {
            lettersOf(labels = listOf("File", "Format", "View"), reserved = emptySet()) shouldBe listOf(0, 1, 0)
        }

        test("skip reserved ones, whatever their case, and what is no letter") {
            lettersOf(labels = listOf("3D Zoom", "\u00c4ndern"), reserved = setOf('d', 'V')) shouldBe
                listOf("3D ".length, 0)
        }

        test("are missing where none is left") {
            lettersOf(labels = listOf("A", "Aa", ""), reserved = emptySet()) shouldBe listOf(0, null, null)
        }
    }

    context("the options of a menubar") {
        test("are equal by their values and copied with some replaced") {
            val options = MenubarOptions(collapse = MenubarCollapse.WhenNarrow, reservedLetters = setOf('a'))
            options.copy() shouldBe options
            options.copy().hashCode() shouldBe options.hashCode()
            (options.copy(isOpenedByAlt = false) == options) shouldBe false
            "$options" shouldBe "MenubarOptions(collapse=WhenNarrow, collapsedLabel=, hasLetters=true, " +
                "reservedLetters=[a], isOpenedByAlt=true, isOpenedByF10=true, isClosedByMarks=false)"
        }
    }
})
