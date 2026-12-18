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

package com.davils.kiro.application.addon.navigation.route.internal

import com.davils.kiro.application.addon.navigation.route.LinkRefusal
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.arbitrary.Codepoint
import io.kotest.property.arbitrary.codepoints
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll

private const val LONGEST: Int = 64
private const val HEX: String = "0123456789ABCDEF"
private val SURROGATES: IntRange = 0xD800..0xDFFF

private val scalars: Arb<Codepoint> = Arb.codepoints().filter { codepoint -> codepoint.value !in SURROGATES }

private val anyText: Arb<String> = Arb.string(0..LONGEST, scalars)

private fun isCanonical(encoded: String): Boolean {
    var index = 0
    while (index < encoded.length) {
        val character = encoded[index]
        val isEscape = character == '%' && encoded.getOrNull(index + 1) in HEX && encoded.getOrNull(index + 2) in HEX
        if (!isEscape && !PercentCodec.isUnreserved(character)) return false
        index += 3.takeIf { isEscape } ?: 1
    }
    return true
}

private operator fun String.contains(character: Char?): Boolean = character != null && indexOf(character) >= 0

private fun refusalOf(text: String, isQuery: Boolean = false): LinkRefusal? =
    (PercentCodec.decode(text, isQuery) as? Outcome.Failure)?.failure

class PercentCodecTest : FunSpec({
    context("encode") {
        test("writes every text in unreserved characters and upper-case escapes only") {
            checkAll(anyText) { text ->
                val encoded = PercentCodec.encode(text) ?: error("encoded nothing")
                isCanonical(encoded) shouldBe true
            }
        }

        test("refuses a text with a lone surrogate") {
            PercentCodec.encode("a\uD800b") shouldBe null
            PercentCodec.encode("a\uDC00") shouldBe null
            PercentCodec.encode("\uD800") shouldBe null
        }

        test("writes the bytes of UTF-8") {
            PercentCodec.encode("ä b/") shouldBe "%C3%A4%20b%2F"
        }
    }

    context("decode") {
        test("reads back every text it wrote, in a path and in a query") {
            checkAll(anyText) { text ->
                val encoded = PercentCodec.encode(text) ?: error("encoded nothing")
                val hasControl = text.any(PercentCodec::isControl)
                val expected = LinkRefusal.ControlCharacter.takeIf { hasControl }
                refusalOf(encoded) shouldBe expected
                refusalOf(encoded, isQuery = true) shouldBe expected
            }
        }

        test("never throws for any text") {
            checkAll(anyText) { text ->
                PercentCodec.decode(text, isQuery = false).shouldBeInstanceOf<Outcome<String, LinkRefusal>>()
            }
        }

        test("reads lower-case escapes and allowed raw characters") {
            PercentCodec.decode("%c3%a4!", isQuery = false) shouldBe Outcome.Success("ä!")
        }

        test("refuses a malformed escape") {
            listOf("%", "%2", "%zz", "a%G1", "%%41").forEach { text ->
                refusalOf(text) shouldBe LinkRefusal.InvalidEscape
            }
        }

        test("refuses bytes that are no UTF-8 and a byte order mark") {
            listOf("%FF", "%C0%AF", "%E0%80%AF", "%ED%A0%80", "%C3", "%EF%BB%BFa").forEach { text ->
                refusalOf(text) shouldBe LinkRefusal.InvalidEncoding
            }
        }

        test("refuses control characters, encoded or not") {
            listOf("%00", "a%0Ab", "%7F", "%C2%85", "%1F").forEach { text ->
                refusalOf(text) shouldBe LinkRefusal.ControlCharacter
            }
        }

        test("refuses raw characters that must be encoded") {
            val raw = listOf(" ", "ä", "a b", "<", "\"", "\\", "^", "`", "{", "|", "}", "\u0000", "?", "#", "/")
            (raw + "%１１").forEach { text ->
                refusalOf(text) shouldBe LinkRefusal.InvalidCharacter
            }
        }

        test("refuses the delimiters of a query inside a part of the query only") {
            listOf("&", "=", "+").forEach { text ->
                refusalOf(text, isQuery = true) shouldBe LinkRefusal.InvalidCharacter
                refusalOf(text) shouldBe null
            }
        }
    }
})
