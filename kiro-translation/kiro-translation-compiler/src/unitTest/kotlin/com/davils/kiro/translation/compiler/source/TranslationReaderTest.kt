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

package com.davils.kiro.translation.compiler.source

import com.davils.katalog.files.delete
import com.davils.katalog.files.exists
import com.davils.kiro.translation.compiler.LanguageRequest
import com.davils.kiro.translation.compiler.Limits
import com.davils.kiro.translation.compiler.fixture.Workspace
import com.davils.kiro.translation.compiler.fixture.codes
import com.davils.kiro.translation.compiler.fixture.compiled
import com.davils.kiro.translation.compiler.fixture.file
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val TITLE: String = "title: Cart"

private const val ENGLISH_FILE: String = "en.yaml"

private const val LINKED: String = "linked"

private const val STRUCTURE: String = "file.structure"

private const val LIMIT: String = "file.limit"

private const val MISSING: String = "file.missing"

private const val SYNTAX: String = "file.syntax"

private const val NO_BREAK_SPACE: Char = '\u00A0'

private const val LITERAL: String = $$"""= "A\" + x + \"\$y" + "\u00a0""""

private val REFUSED: Map<String, String> = mapOf(
    "title: [" to SYNTAX,
    "title: A\ntitle: B" to SYNTAX,
    "title: [A, B]" to STRUCTURE,
    "title: &anchor A" to STRUCTURE,
    "- A" to STRUCTURE,
    "title: A\n---\ntitle: B" to STRUCTURE,
    "[A]: B" to STRUCTURE,
    "title:" to "text.empty",
    "title: ''" to "text.empty",
    "1title: A" to "key.invalid",
    "title-: A" to "key.invalid",
    "my-title: A\nmyTitle: B" to "key.collision",
    """title: "A\u202E"""" to "text.control",
    """title: "A\u0007"""" to "text.control",
    "title: \"{#b}A{/b}\"" to "message.markup",
    "title: \"{A\"" to "message.syntax",
    "a: {b: {c: {d: {e: {f: {g: {h: {i: A}}}}}}}}" to LIMIT,
)

class TranslationReaderTest : FunSpec({
    test("what is no group of texts is refused") {
        REFUSED.forEach { (text, code) ->
            compiled(text).codes() shouldContain code
        }
    }

    test("a text that is too long is refused") {
        compiled("title: ${"A".repeat(Limits.MAX_TEXT_LENGTH + 1)}").codes() shouldBe listOf(LIMIT)
    }

    test("an error names the line and the column within a text of several lines") {
        val lines = listOf(".input {\$count :integer}", ".match \$count", "* {{{\$count :nothing}}}")
        val message = lines.map { line -> "    $line" }
        val text = (listOf("", "# A comment", "cart:", "  items: |") + message).joinToString("\n")
        val found = compiled(text).diagnostics
        found.first().render() shouldBe
            "translations/shop/en.yaml:7:9: error: [message.function] Kiro does not know this " +
            "function: cart.items: :nothing"
    }

    test("files of no language and languages without a file are reported") {
        val unknown = "file.unknown"
        compiled(english = TITLE, "fr" to TITLE, languages = emptyList()).codes() shouldBe listOf(unknown)
        val german = listOf(LanguageRequest("de"))
        compiled(english = TITLE, "fr" to TITLE, languages = german).codes() shouldBe listOf(MISSING, unknown)
        val workspaces = listOf(Workspace.create(), Workspace.create(bundle = "9shop"))
        val lost = workspaces.map { workspace -> workspace.compile() }
        lost.map { compilation -> compilation.codes() } shouldBe List(size = 2) { listOf(MISSING) }
    }

    test("a file that is too large is not read") {
        val large = "$TITLE\n# ".padEnd(Limits.MAX_FILE_BYTES.toInt() + 1, 'A')
        compiled(large).codes() shouldBe listOf(LIMIT)
    }

    test("a link to a file or to a bundle is not followed") {
        val workspace = Workspace.create().write(file = ENGLISH_FILE, text = TITLE)
        val bundle = workspace.directory.directory("shop")
        val file = bundle.link("de.yaml").create(bundle.file(ENGLISH_FILE).path)
        workspace.compile(listOf(LanguageRequest("de"))).codes() shouldBe listOf(MISSING, "text.missing")
        val linked = Workspace.create(bundle = LINKED)
        linked.directory.directory(LINKED).delete()
        val folder = linked.directory.link(LINKED).create(bundle.path)
        linked.compile().codes() shouldBe listOf(MISSING)
        listOf(file, folder).forEach { link -> link.exists() shouldBe true }
    }

    test("the comment above a text becomes its documentation, which it cannot leave") {
        val text = "# The heading */ class Evil\ntitle: 'Cart */ \$x'"
        val generated = compiled(text).file("ShopTexts")
        generated shouldContain " * The heading *&#47; class Evil"
        generated shouldContain " * `Cart *&#47; \$x`"
    }

    test("a text reaches the code as a literal only") {
        val generated = compiled("title: 'A\" + x + \"\$y{|$NO_BREAK_SPACE|}'").file("ShopCatalogEn")
        generated shouldContain LITERAL
    }
})
