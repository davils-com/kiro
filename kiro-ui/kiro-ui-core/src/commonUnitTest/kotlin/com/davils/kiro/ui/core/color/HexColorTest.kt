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

package com.davils.kiro.ui.core.color

import androidx.compose.ui.graphics.Color
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private val LAVENDER: Color = Color(0xFFB4BEFE)

private val FAINT_LAVENDER: Color = Color(0x80B4BEFE)

private val AMBER: Color = Color(0xFFFFAA00)

private val FAINT_AMBER: Color = Color(0x88FFAA00)

private val INK: Color = Color(0xFF0A0B0C)

private val FAINT_INK: Color = Color(0x800A0B0C)

private val named: Map<String, Color> = mapOf(
    "#b4befe" to LAVENDER,
    "B4BEFE" to LAVENDER,
    " #b4befe80 " to FAINT_LAVENDER,
    "#fa0" to AMBER,
    "#fa08" to FAINT_AMBER,
)

private val nameless: List<String> = listOf("", "#", "#12345", "#1234567", "#xyzxyz", "red", "##b4befe")

class HexColorTest : FunSpec({
    context("a text that names a color") {
        withData(nameFn = { [text, _] -> text }, ts = named.toList()) { [text, color] ->
            hexColor(text) shouldBe color
        }
    }

    context("a text that names none") {
        withData(nameFn = { text -> "[$text]" }, ts = nameless) { text ->
            hexColor(text).shouldBeNull()
        }
    }

    context("the text of a color") {
        test("leaves out the opacity of an opaque color") {
            INK.toHex() shouldBe "#0a0b0c"
            FAINT_INK.toHex() shouldBe "#0a0b0c80"
        }

        test("leads back to the color") {
            val colors = Colors.dark().roles().values
            colors.forEach { color -> hexColor(color.toHex())?.toHex() shouldBe color.toHex() }
        }
    }
})
