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

import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.ensureExists
import com.davils.katalog.files.write
import com.davils.kiro.translation.compiler.Compilation
import com.davils.kiro.translation.compiler.CompileRequest
import com.davils.kiro.translation.compiler.LanguageRequest
import com.davils.kiro.translation.compiler.OutdatedPolicy
import com.davils.kiro.translation.compiler.TranslationCompiler
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlin.uuid.Uuid

internal class Workspace private constructor(val root: DiskDirectory, private val bundle: String) {
    val directory: DiskDirectory = root.directory("translations")

    private val folder: DiskDirectory = directory.directory(bundle)

    suspend fun write(file: String, text: String, bundle: String = this.bundle): Workspace {
        val folder = directory.directory(bundle)
        folder.ensureExists()
        folder.file(file).write(text)
        return this
    }

    suspend fun lock(text: String) {
        directory.file(TranslationCompiler.LOCK).write(text)
    }

    suspend fun compile(
        languages: List<LanguageRequest> = emptyList(),
        source: String = "en",
        outdated: OutdatedPolicy = OutdatedPolicy.Ignore,
        languagesName: String = "ShopLanguages",
        packageName: String = "com.acme.shop",
        bundles: List<String> = listOf(bundle),
    ): Compilation = TranslationCompiler(
        CompileRequest(
            directory = directory,
            packageName = packageName,
            source = source,
            languages = languages,
            bundles = bundles,
            languagesName = languagesName,
            isPublic = true,
            outdated = outdated,
        ),
    ).compile()

    companion object {
        suspend fun create(bundle: String = "shop", dispatcher: CoroutineDispatcher = Dispatchers.IO): Workspace {
            val temporary = Disk(dispatcher).temp
            val workspace = Workspace(root = temporary.directory("kiro-${Uuid.random()}"), bundle = bundle)
            workspace.folder.ensureExists()
            return workspace
        }
    }
}

internal suspend fun compiled(
    english: String,
    vararg others: Pair<String, String>,
    languages: List<LanguageRequest> = others.map { (tag, _) -> LanguageRequest(tag) },
): Compilation {
    val workspace = Workspace.create().write(file = "en.yaml", text = english)
    others.forEach { (tag, text) -> workspace.write(file = "$tag.yaml", text = text) }
    return workspace.compile(languages)
}

internal fun Compilation.codes(): List<String> = diagnostics.map { diagnostic -> diagnostic.code.id }

internal fun Compilation.file(name: String): String {
    val found = files.single { file -> file.path.endsWith("/$name.kt") }
    return found.content
}
