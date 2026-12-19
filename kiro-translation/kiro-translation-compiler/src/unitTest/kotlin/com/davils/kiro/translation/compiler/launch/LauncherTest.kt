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

import com.davils.kiro.translation.compiler.TranslationCompiler
import com.davils.kiro.translation.compiler.fixture.Workspace
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties
import kotlin.io.path.exists
import kotlin.io.path.outputStream
import kotlin.io.path.readText

private const val LONG: Int = 101

private const val GENERATE: String = "Generate"

private const val CHECK: String = "Check"

private const val REPORT: String = "reports/report.json"

private fun requestOf(
    workspace: Workspace,
    mode: String,
    languagesName: String = "ShopLanguages",
    bavarian: String = "Boarisch",
): Path {
    val root = workspace.directory.parent
    val values = mapOf(
        "mode" to mode,
        "version" to "1.0.0",
        "directory" to "${workspace.directory}",
        "lock" to "${workspace.directory.resolve(TranslationCompiler.LOCK)}",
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
    val file = root.resolve("request.properties")
    file.outputStream().use { stream -> properties.store(stream, null) }
    return file
}

private fun shop(german: String = "title: Warenkorb"): Workspace {
    val workspace = Workspace().write(file = "en.yaml", text = "title: Cart")
    return workspace.write(file = "de.yaml", text = german)
}

class LauncherTest : FunSpec({
    test("a generation writes the code, the license and the reports, and a review the lock") {
        val workspace = shop()
        val root = workspace.directory.parent
        main(arrayOf("${requestOf(workspace, mode = "Review")}"))
        workspace.directory.resolve(TranslationCompiler.LOCK).readText() shouldContain "shop de title "
        main(arrayOf("${requestOf(workspace, mode = GENERATE)}"))
        root.resolve("kotlin/com/acme/shop/ShopTexts.kt").readText() shouldContain "internal object ShopTexts"
        root.resolve("resources/META-INF/licenses/unicode-cldr.txt").readText() shouldContain "UNICODE LICENSE"
        root.resolve(REPORT).readText() shouldContain """accepted": true"""
        root.resolve("reports/report.sarif").readText() shouldContain """"version": "2.1.0"""
    }

    test("a language has the name the build gives it, unless that name is unusable") {
        val workspace = shop()
        val root = workspace.directory.parent
        main(arrayOf("${requestOf(workspace, mode = GENERATE)}"))
        val names = root.resolve("kotlin/com/acme/shop/internal/LanguageBar.kt").readText()
        names shouldContain """name.bar=Boarisch"""
        names shouldContain """name.de=Deutsch"""
        listOf(" ", "B\u202Ear", "a".repeat(LONG)).forEach { name ->
            val compilation = Launcher.run(LaunchRequest.read(requestOf(workspace, mode = CHECK, bavarian = name)))
            compilation.isAccepted shouldBe false
            root.resolve(REPORT).readText() shouldContain """"code": "language.name"""
        }
    }

    test("a check writes the reports only, with the place of every diagnostic") {
        val workspace = shop(german = "titel: Warenkorb")
        val root = workspace.directory.parent
        val compilation = Launcher.run(LaunchRequest.read(requestOf(workspace, mode = CHECK, languagesName = "")))
        compilation.isAccepted shouldBe false
        root.resolve("kotlin").exists() shouldBe false
        root.resolve("reports/report.sarif").readText() shouldContain """"uri": "translations/shop/de.yaml"""
        root.resolve(REPORT).readText() shouldContain """"code": "text.unknown"""
        Files.exists(workspace.directory.resolve(TranslationCompiler.LOCK)) shouldBe false
    }

    test("a request that is missing or incomplete is refused") {
        val workspace = shop()
        shouldThrow<IllegalArgumentException> { LaunchRequest.read(workspace.directory.resolve("none")) }
        val file = requestOf(workspace, mode = CHECK)
        Files.writeString(file, "mode=Check")
        shouldThrow<IllegalArgumentException> { LaunchRequest.read(file) }
    }
})
