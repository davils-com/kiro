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

package com.davils.kiro.translation.compiler.fixture

import com.davils.kiro.translation.compiler.Compilation
import com.davils.kiro.translation.compiler.CompileRequest
import com.davils.kiro.translation.compiler.LanguageRequest
import com.davils.kiro.translation.compiler.OutdatedPolicy
import com.davils.kiro.translation.compiler.TranslationCompiler
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.createTempDirectory
import kotlin.io.path.writeText

internal class Workspace(private val bundle: String = "shop") {
    val directory: Path = createTempDirectory("kiro").resolve("translations")

    private val folder: Path = directory.resolve(bundle)

    init {
        val _ = folder.createDirectories()
    }

    fun write(file: String, text: String): Workspace {
        folder.resolve(file).writeText(text)
        return this
    }

    fun lock(text: String) {
        directory.resolve(TranslationCompiler.LOCK).writeText(text)
    }

    fun compile(
        languages: List<LanguageRequest> = emptyList(),
        source: String = "en",
        outdated: OutdatedPolicy = OutdatedPolicy.Ignore,
        languagesName: String = "ShopLanguages",
    ): Compilation = TranslationCompiler(
        CompileRequest(
            directory = directory,
            packageName = "com.acme.shop",
            source = source,
            languages = languages,
            bundles = listOf(bundle),
            languagesName = languagesName,
            isPublic = true,
            outdated = outdated,
        ),
    ).compile()
}

internal fun compiled(
    english: String,
    vararg others: Pair<String, String>,
    languages: List<LanguageRequest> = others.map { (tag, _) -> LanguageRequest(tag) },
): Compilation {
    val workspace = Workspace().write(file = "en.yaml", text = english)
    others.forEach { (tag, text) -> workspace.write(file = "$tag.yaml", text = text) }
    return workspace.compile(languages)
}

internal fun Compilation.codes(): List<String> = diagnostics.map { diagnostic -> diagnostic.code.id }

internal fun Compilation.file(name: String): String {
    val found = files.single { file -> file.path.endsWith("/$name.kt") }
    return found.content
}
