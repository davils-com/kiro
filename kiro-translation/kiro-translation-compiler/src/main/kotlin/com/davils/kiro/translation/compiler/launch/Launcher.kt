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

import com.davils.kiro.translation.compiler.Compilation
import com.davils.kiro.translation.compiler.GeneratedFile
import com.davils.kiro.translation.compiler.TranslationCompiler
import com.davils.kiro.translation.data.LocaleDatabase
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.nio.file.Files
import java.nio.file.Path

private const val NOTICE: String = "META-INF/licenses/unicode-cldr.txt"

private val readable: Json = Json { prettyPrint = true }

internal object Launcher {
    fun run(request: LaunchRequest): Compilation {
        val compilation = TranslationCompiler(request.request).compile()
        writeJson(request.report, ReportFiles.json(compilation))
        writeJson(request.sarif, ReportFiles.sarif(compilation = compilation, version = request.version))
        when (request.mode) {
            LaunchMode.Check -> Unit
            LaunchMode.Generate -> generate(request = request, compilation = compilation)
            LaunchMode.Review -> review(request = request, compilation = compilation)
        }
        return compilation
    }

    private fun generate(request: LaunchRequest, compilation: Compilation) {
        compilation.files.forEach { file -> write(root = request.sources, file = file) }
        val hasLanguages = compilation.isAccepted && request.request.languagesName.isNotEmpty()
        val license = GeneratedFile(path = NOTICE, content = LocaleDatabase().license)
        if (hasLanguages) write(root = request.resources, file = license)
    }

    private fun review(request: LaunchRequest, compilation: Compilation) {
        if (compilation.isAccepted) Files.writeString(request.lockFile, compilation.reviewed.render())
    }

    private fun write(root: Path, file: GeneratedFile) {
        val target = root.resolve(file.path)
        Files.createDirectories(target.parent)
        Files.writeString(target, file.content)
    }

    private fun writeJson(file: Path, content: JsonObject) {
        Files.createDirectories(file.toAbsolutePath().parent)
        Files.writeString(file, readable.encodeToString(JsonObject.serializer(), content))
    }
}
