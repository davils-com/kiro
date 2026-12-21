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
import com.davils.katalog.files.write
import com.davils.kiro.translation.compiler.Compilation
import com.davils.kiro.translation.compiler.TranslationCompiler
import com.davils.kiro.translation.data.LocaleDatabase
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

private const val NOTICE: String = "META-INF/licenses/unicode-cldr.txt"

private val readable: Json = Json { prettyPrint = true }

internal object Launcher {
    suspend fun run(request: LaunchRequest): Compilation {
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

    private suspend fun generate(request: LaunchRequest, compilation: Compilation) {
        compilation.files.forEach { file -> write(request.sources.file(file.path), file.content) }
        val hasLanguages = compilation.isAccepted && request.request.languagesName.isNotEmpty()
        if (hasLanguages) write(request.resources.file(NOTICE), LocaleDatabase().license)
    }

    private suspend fun review(request: LaunchRequest, compilation: Compilation) {
        if (compilation.isAccepted) request.lockFile.write(compilation.reviewed.render())
    }

    private suspend fun writeJson(file: DiskFile, content: JsonObject) {
        write(file, readable.encodeToString(JsonObject.serializer(), content))
    }

    private suspend fun write(file: DiskFile, text: String) {
        file.write(text) {
            createParents()
            fast()
        }
    }
}
