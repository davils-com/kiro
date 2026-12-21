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

package com.davils.kiro.translation.compiler.launch

import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.exists
import com.davils.katalog.files.readText
import com.davils.katalog.files.write
import com.davils.kiro.translation.compiler.Compilation
import com.davils.kiro.translation.compiler.TranslationCompiler
import com.davils.kiro.translation.compiler.fixture.Workspace
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.ByteArrayOutputStream
import java.util.Properties

private const val LONG: Int = 101

private const val GENERATE: String = "Generate"

private const val CHECK: String = "Check"

private const val REPORT: String = "reports/report.json"

private suspend fun requestOf(
    workspace: Workspace,
    mode: String,
    languagesName: String = "ShopLanguages",
    bavarian: String = "Boarisch",
): DiskFile {
    val root = workspace.root.path
    val directory = workspace.directory.path
    val values = mapOf(
        "mode" to mode,
        "version" to "1.0.0",
        "directory" to "$directory",
        "lock" to "${directory.resolve(TranslationCompiler.LOCK)}",
        "package" to "com.acme.shop",
        "source" to "en",
        "languages" to "de||language|final,bar|de|dialect|draft",
        "name.bar" to bavarian,
        "bundles" to "shop",
        "languagesName" to languagesName,
        "public" to "false",
        "outdated" to "Warn",
        "verdict" to "${root.resolve("verdict")}",
        "sources" to "${root.resolve("kotlin")}",
        "resources" to "${root.resolve("resources")}",
        "report" to "${root.resolve(REPORT)}",
        "sarif" to "${root.resolve("reports/report.sarif")}",
    )
    val properties = Properties()
    values.forEach { (name, value) -> properties.setProperty(name, value) }
    val bytes = ByteArrayOutputStream()
    properties.store(bytes, null)
    val file = workspace.root.file("request.properties")
    file.write(bytes.toByteArray())
    return file
}

private suspend fun shop(german: String = "title: Warenkorb"): Workspace {
    val workspace = Workspace.create().write(file = "en.yaml", text = "title: Cart")
    return workspace.write(file = "de.yaml", text = german)
}

private suspend fun launched(file: DiskFile): Compilation = Launcher.run(LaunchRequest.read(file))

class LauncherTest : FunSpec({
    test("a generation writes the code, the license and the reports, and a review the lock") {
        val workspace = shop()
        val root = workspace.root
        main(arrayOf("${requestOf(workspace, mode = "Review").path}"))
        workspace.directory.file(TranslationCompiler.LOCK).readText() shouldContain "shop de title "
        main(arrayOf("${requestOf(workspace, mode = GENERATE).path}"))
        root.file("kotlin/com/acme/shop/ShopTexts.kt").readText() shouldContain "internal object ShopTexts"
        root.file("resources/META-INF/licenses/unicode-cldr.txt").readText() shouldContain "UNICODE LICENSE"
        root.file(REPORT).readText() shouldContain """accepted": true"""
        root.file("reports/report.sarif").readText() shouldContain """"version": "2.1.0"""
    }

    test("a language has the name the build gives it, unless that name is unusable") {
        val workspace = shop()
        val root = workspace.root
        main(arrayOf("${requestOf(workspace, mode = GENERATE).path}"))
        val names = root.file("kotlin/com/acme/shop/internal/LanguageBar.kt").readText()
        names shouldContain """name.bar=Boarisch"""
        names shouldContain """name.de=Deutsch"""
        listOf(" ", "B\u202Ear", "a".repeat(LONG)).forEach { name ->
            val compilation = launched(requestOf(workspace, mode = CHECK, bavarian = name))
            compilation.isAccepted shouldBe false
            root.file(REPORT).readText() shouldContain """"code": "language.name"""
        }
    }

    test("a check writes the reports only, with the place of every diagnostic") {
        val workspace = shop(german = "titel: Warenkorb")
        val root = workspace.root
        val compilation = launched(requestOf(workspace, mode = CHECK, languagesName = ""))
        compilation.isAccepted shouldBe false
        root.directory("kotlin").exists() shouldBe false
        root.file("reports/report.sarif").readText() shouldContain """"uri": "translations/shop/de.yaml"""
        root.file(REPORT).readText() shouldContain """"code": "text.unknown"""
        workspace.directory.file(TranslationCompiler.LOCK).exists() shouldBe false
    }

    test("a request that is missing or incomplete is refused") {
        val workspace = shop()
        shouldThrow<IllegalArgumentException> { LaunchRequest.read(workspace.directory.file("none")) }
        val file = requestOf(workspace, mode = CHECK)
        file.write("mode=Check")
        shouldThrow<IllegalArgumentException> { LaunchRequest.read(file) }
    }
})
