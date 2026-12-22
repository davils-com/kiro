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

package com.davils.kiro.translation.compiler.check

import com.davils.kiro.translation.compiler.fixture.codes
import com.davils.kiro.translation.compiler.fixture.compiled
import com.davils.kiro.translation.compiler.fixture.file
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val MISSING: String = "plural.missing"

private const val UNREACHABLE: String = "plural.unreachable"

private const val MISSING_IN_ARABIC: Int = 4

private const val INTEGER: String = ":integer"

private const val CATALOG: String = "ShopCatalogEn"

private const val COUNTED: String = ".input {\$n :integer} .match \$n one {{a}} * {{b}}"

private infix fun String.choosing(variants: String): String = ".input {\$n $this} .match \$n $variants"

private suspend fun String.codesIn(tag: String): List<String> =
    compiled(english = "text: '$COUNTED'", tag to "text: '$this'").codes()

class VariantCheckTest : FunSpec({
    test("every plural category of a language has a variant") {
        COUNTED.codesIn("pl") shouldBe listOf(MISSING, MISSING)
        COUNTED.codesIn("ar") shouldBe List(MISSING_IN_ARABIC) { MISSING }
        (INTEGER choosing "one {{a}} few {{b}} many {{c}} * {{d}}").codesIn("pl") shouldBe emptyList()
        ".input {\$n :integer} {{a}}".codesIn("ja") shouldBe emptyList()
    }

    test("a category is covered by the numbers that belong to it") {
        (INTEGER choosing "1 {{a}} * {{b}}").codesIn("de") shouldBe emptyList()
        (":number" choosing "1 {{a}} * {{b}}").codesIn("de") shouldBe listOf(MISSING)
        (INTEGER choosing "0 {{a}} 1 {{b}} * {{c}}").codesIn("fr") shouldBe listOf(MISSING)
    }

    test("a variant no number reaches in a language is refused") {
        (INTEGER choosing "one {{a}} few {{b}} * {{c}}").codesIn("de") shouldBe listOf(UNREACHABLE)
        (INTEGER choosing "one {{a}} 1.5 {{b}} * {{c}}").codesIn("de") shouldBe listOf(UNREACHABLE)
        (":integer select=exact" choosing "one {{a}} * {{c}}").codesIn("de") shouldBe listOf(UNREACHABLE)
        COUNTED.codesIn("en").size shouldBe 1
    }

    test("the most exact variant wins, whatever the order of the file is") {
        val message = ".input {\$a :integer} .input {\$b :number} .input {\$c :string} " +
            ".match \$a \$b \$c * * * {{z}} one one * {{y}} 1 1.5 x {{x}}"
        val compiled = compiled("text: '$message'")
        val lines = compiled.file(CATALOG).lines()
        val branches = lines.filter { line -> "->" in line }.map(String::trim)
        branches shouldBe listOf(
            """value0 == 1L && value1.compareTo(Decimal.of("1.5")) == 0 && value2 == "x" -> "x"""",
            "category0 == PluralCategory.One && category1 == PluralCategory.One -> \"y\"",
            "else -> \"z\"",
        )
    }

    test("a whole number is compared with the value of a key, however the key is written") {
        val source = "text: '${INTEGER choosing "-9223372036854775808 {{a}} one {{b}} * {{c}}"}'"
        val german = "text: '${":number" choosing "1.0 {{a}} 1.5 {{b}} one {{c}} * {{d}}"}'"
        val compiled = compiled(english = source, "de" to german)
        compiled.codes() shouldBe emptyList()
        compiled.file(CATALOG) shouldContain "value0 == Long.MIN_VALUE -> \"a\""
        val catalog = compiled.file("ShopCatalogDe")
        catalog shouldContain """Decimal.of(value0).compareTo(Decimal.of("1.0")) == 0 -> "a""""
        catalog shouldContain """Decimal.of(value0).compareTo(Decimal.of("1.5")) == 0 -> "b""""
    }

    test("ordinals, percentages and choices select as well") {
        val ordinal = ":integer select=ordinal" choosing "one {{a}} two {{b}} few {{c}} * {{d}}"
        val percent = ":percent" choosing "one {{a}} * {{b}}"
        val choice = ":kiro:select values=|on-time late|" choosing "on-time {{a}} * {{b}}"
        val group = "group: {choice: '$choice'}"
        val text = listOf("ordinal: '$ordinal'", "percent: '$percent'", group).joinToString("\n")
        val compiled = compiled(text)
        compiled.codes() shouldBe emptyList()
        compiled.file(CATALOG) shouldContain "NumberStyle.Integer, ordinals)"
        compiled.file(CATALOG) shouldContain "formats.percentCategory(value0, NumberStyle.Default, cardinals)"
        compiled.file(CATALOG) shouldContain "value0 == ShopTexts.Group.ChoiceN.OnTime -> \"a\""
        compiled.file("ShopTexts") shouldContain "public enum class ChoiceN {"
    }

    test("a choice knows its values only") {
        val choice = ":kiro:select values=|on-time late|" choosing "early {{a}} * {{b}}"
        compiled("text: '$choice'").codes() shouldBe
            listOf(UNREACHABLE)
    }
})
