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

private const val SELECTED: String = "'.input {\$c :kiro:select values=|one two|} .match \$c * {{a}}'"

private const val MENU: String = "menu:"

private const val OTHER: String = "  title: B"

private const val TITLED: String = "  title: A"

private fun textOf(vararg lines: String): String = lines.joinToString("\n")

private val COLLIDING: List<String> = listOf(
    textOf("open-file: A", "openFile:", OTHER),
    textOf("open-file:", TITLED, "openFile:", "  text: B"),
    textOf("open-file:", TITLED, "openfile:", "  text: B"),
    textOf(MENU, "  my-item: A", "  myItem: B"),
    textOf("file: $SELECTED", "file-c:", OTHER),
)

private val RESERVED: List<String> = listOf(
    "export: '{\$formats} exported'",
    "export: '{\$shop-catalogs} exported'",
    "list-of: 'Hello {\$name}'",
    textOf(MENU, "  list-of: '{\$a} and {\$b}'"),
    "shop-catalogs: Catalogs",
    textOf("shop-catalogs:", OTHER),
    textOf(MENU, "  shop_catalogs: Catalogs"),
)

private val COMPILING: List<String> = listOf(
    "list-of: Goods",
    "formats: Formats",
    "shop-catalogs: '{\$name}'",
    "catalogs: '{\$catalogs} {\$list-of}'",
)

class NameCheckTest : FunSpec({
    test("a message and a group with one name in Kotlin are refused") {
        COLLIDING.forEach { text -> compiled(text).codes() shouldBe listOf("key.collision") }
    }

    test("a name that the generated code uses itself is refused where it stands") {
        RESERVED.forEach { text ->
            val compiled = compiled(text)
            compiled.codes() shouldBe listOf("key.reserved")
            val place = compiled.diagnostics.single().place
            place?.file shouldBe "translations/shop/en.yaml"
        }
        COMPILING.forEach { text -> compiled(text).codes() shouldBe emptyList() }
    }

    test("values of a choice that become one name are refused") {
        listOf("male Male", "north-east north_east", "one one").forEach { values ->
            val text = "a: '.input {\$c :kiro:select values=|$values|} .match \$c * {{a}}'"
            compiled(text).codes() shouldBe listOf("message.option-value")
        }
    }

    test("one name in two groups is fine") {
        compiled(textOf("open:", TITLED, "close:", OTHER)).codes() shouldBe emptyList()
    }

    test("a group does not hide a type that the messages use") {
        val text = textOf("message:", "  long:", "    text: '{\$n :integer}'", "    file: $SELECTED")
        val compiled = compiled(text)
        compiled.codes() shouldBe emptyList()
        compiled.file("ShopTexts") shouldContain "public val message: MessageTexts get() = MessageTexts"
        compiled.file("ShopTexts") shouldContain "public object LongTexts {"
        compiled.file("ShopCatalogEn") shouldContain "ShopTexts.MessageTexts.LongTexts.FileC"
    }
})
