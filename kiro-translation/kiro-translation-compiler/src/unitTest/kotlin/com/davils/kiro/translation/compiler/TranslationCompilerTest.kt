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

package com.davils.kiro.translation.compiler

import com.davils.kiro.translation.compiler.fixture.Workspace
import com.davils.kiro.translation.compiler.fixture.codes
import com.davils.kiro.translation.compiler.fixture.file
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

private const val SOURCE: String = "title: Cart\nhint: Pay now"

private const val GERMAN: String = "title: Warenkorb\nhint: Jetzt zahlen"

private const val ENGLISH_FILE: String = "en.yaml"

private const val GERMAN_FILE: String = "de.yaml"

private const val NAME_INVALID: String = "name.invalid"

private val UNNAMED_PACKAGES: List<String> =
    listOf("in.acme.app", "com.acme.object", "com..acme", "com.acme.", "com.1acme", "com.ac-me", "")

private const val OUTDATED: String = "text.outdated"

private val DE: LanguageRequest = LanguageRequest("de")

private suspend fun shop(): Workspace {
    val workspace = Workspace.create().write(file = ENGLISH_FILE, text = SOURCE)
    return workspace.write(file = GERMAN_FILE, text = GERMAN)
}

class TranslationCompilerTest : FunSpec({
    test("a language has every key of the source and no other") {
        val workspace = shop().write(file = GERMAN_FILE, text = "title: Warenkorb\nfoo: Bar")
        workspace.compile(listOf(DE)).codes() shouldBe listOf("text.missing", "text.unknown")
        workspace.compile(listOf(DE)).files shouldBe emptyList()
    }

    test("a dialect holds only what differs, and no key the source does not know") {
        val workspace = shop().write(file = "bar.yaml", text = "title: Wagerl")
        val dialect = LanguageRequest(tag = "bar", fallback = "de", isDialect = true)
        val compiled = workspace.compile(listOf(DE, dialect))
        compiled.codes() shouldBe emptyList()
        compiled.file("ShopCatalogBar") shouldNotContain "hint"
        val misspelled = workspace.write(file = "bar.yaml", text = "tittle: Wagerl")
        misspelled.compile(listOf(DE, dialect)).codes() shouldBe listOf("text.unknown")
    }

    test("a draft may lack texts and is marked") {
        val workspace = shop().write(file = "fr.yaml", text = "title: Panier")
        val compiled = workspace.compile(listOf(DE, LanguageRequest(tag = "fr", isDraft = true)))
        compiled.codes() shouldBe listOf("text.missing")
        compiled.isAccepted shouldBe true
        compiled.file("ShopCatalogFr") shouldContain "class ShopCatalogFr : ShopCatalogEn()"
        compiled.file("ShopCatalogs") shouldContain "tag = \"fr\", isDraft = true"
    }

    test("a translation is reviewed again when its source text changes") {
        val workspace = shop()
        workspace.compile(listOf(DE), outdated = OutdatedPolicy.Fail).codes() shouldBe listOf(OUTDATED, OUTDATED)
        workspace.lock(workspace.compile(listOf(DE)).reviewed.render())
        workspace.compile(listOf(DE), outdated = OutdatedPolicy.Fail).codes() shouldBe emptyList()
        workspace.write(file = ENGLISH_FILE, text = "title: Basket\nhint: Pay now")
        workspace.compile(listOf(DE), outdated = OutdatedPolicy.Fail).isAccepted shouldBe false
        val warned = workspace.compile(listOf(DE), outdated = OutdatedPolicy.Warn)
        warned.codes() shouldBe listOf(OUTDATED)
        warned.isAccepted shouldBe true
    }

    test("the same translations give the same code") {
        val (first, second) = List(2) { shop().compile(listOf(DE)) }
        first.files shouldBe second.files
        first.files.map { file -> file.path } shouldContain "com/acme/shop/ShopTexts.kt"
        first.sizes.getValue("ShopTexts.kt") shouldBe first.file("ShopTexts").toByteArray().size
    }

    test("two bundles that become one name in Kotlin or one file are refused with both names") {
        listOf("my-shop" to "my_shop", "my-shop" to "myShop", "shop-x" to "shopx").forEach { (first, second) ->
            val workspace = Workspace.create(first).write(file = ENGLISH_FILE, text = SOURCE)
            workspace.write(file = ENGLISH_FILE, text = GERMAN, bundle = second)
            val compiled = workspace.compile(bundles = listOf(first, second))
            compiled.codes() shouldBe listOf("bundle.collision")
            compiled.diagnostics.single().detail shouldBe "$first, $second"
            compiled.isAccepted shouldBe false
        }
        val workspace = shop().write(file = ENGLISH_FILE, text = SOURCE, bundle = "cart")
        val paths = workspace.compile(bundles = listOf("shop", "cart")).files.map { file -> file.path.lowercase() }
        paths.toSet().size shouldBe paths.size
    }

    test("the languages never take the file of a bundle") {
        val compiled = shop().compile(languages = listOf(DE), languagesName = "ShopTexts")
        compiled.codes() shouldBe listOf("bundle.collision")
        compiled.isAccepted shouldBe false
    }

    test("the package and the name of the languages are names of Kotlin") {
        val workspace = shop()
        UNNAMED_PACKAGES.forEach { name ->
            val compiled = workspace.compile(languages = listOf(DE), packageName = name)
            compiled.codes() shouldBe listOf(NAME_INVALID)
        }
        val unnamed = workspace.compile(languages = listOf(DE), languagesName = "Shop-Languages")
        unnamed.codes() shouldBe listOf(NAME_INVALID)
        val named = workspace.compile(languages = listOf(DE), packageName = "com.acme_2.shop")
        named.codes() shouldBe emptyList()
    }

    test("a build has a bounded number of languages") {
        val many = List(Limits.MAX_LANGUAGES + 1) { index -> LanguageRequest("de-x-a$index") }
        val workspace = shop()
        workspace.compile(many).codes() shouldContain "file.limit"
    }
})
