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

package com.davils.kiro.ui.terminal.drawing.internal

import com.davils.kiro.ui.terminal.screen.ScreenRun
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val FOLDER: String = "\uDB80\uDE4B"

private val PLACES = listOf(4, 7, 8)

private const val FOLDER_CODE: Int = 0xF024B

private fun partsOf(text: String, isFreeBehind: Boolean = false): List<SignPart> =
    SignParts.of(run = ScreenRun(column = 3, columns = text.length, text = text), isFreeBehind = isFreeBehind)

class SignPartsTest : FunSpec({
    test("words stay together and signs the view draws stand alone") {
        val parts = partsOf(" ab \u2502c")
        parts.map { part -> part.kind } shouldBe listOf(SignKind.Row, SignKind.Shape, SignKind.Row)
        parts.map { part -> part.column } shouldBe PLACES
        parts.map { part -> part.text } shouldBe listOf("ab", "\u2502", "c")
    }

    test("a symbol may use the free cell behind it") {
        partsOf("\uF07B x").first().columns shouldBe 2
        partsOf("\uF07Bx").first().columns shouldBe 1
    }

    test("a symbol at the end of its run may use the free cell of the next one") {
        partsOf("\uF07B", isFreeBehind = true).first().columns shouldBe 2
        partsOf("\uF07B").first().columns shouldBe 1
    }

    test("a cluster is one sign, also beyond the first plane") {
        val run = ScreenRun(column = 0, columns = 1, text = FOLDER, isCluster = true)
        val part = SignParts.of(run = run, isFreeBehind = true).single()
        part.code shouldBe FOLDER_CODE
        part.kind shouldBe SignKind.Symbol
        part.columns shouldBe 2
    }

    test("blanks need nothing") {
        partsOf("   ").shouldBeEmpty()
    }
})
