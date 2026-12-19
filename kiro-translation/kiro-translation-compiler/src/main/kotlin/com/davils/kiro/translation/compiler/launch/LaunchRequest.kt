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

import com.davils.kiro.translation.compiler.CompileRequest
import com.davils.kiro.translation.compiler.LanguageRequest
import com.davils.kiro.translation.compiler.OutdatedPolicy
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties
import kotlin.io.path.bufferedReader

private const val LIST: Char = ','

private const val FIELD: Char = '|'

private const val FALLBACK: Int = 1

private const val KIND: Int = 2

internal class LaunchRequest private constructor(private val properties: Properties) {
    val mode: LaunchMode = LaunchMode.valueOf(text("mode"))

    val version: String = text("version")

    val sources: Path = path("sources")

    val resources: Path = path("resources")

    val report: Path = path("report")

    val sarif: Path = path("sarif")

    val lockFile: Path = path("lock")

    val verdict: Path = path("verdict")

    val request: CompileRequest = CompileRequest(
        directory = path("directory"),
        packageName = text("package"),
        source = text("source"),
        languages = list("languages").map(::languageOf),
        bundles = list("bundles"),
        languagesName = text("languagesName"),
        isPublic = text("public").toBooleanStrict(),
        outdated = policyOf(text("outdated")),
    )

    private fun policyOf(text: String): OutdatedPolicy =
        OutdatedPolicy.Ignore.takeIf { mode == LaunchMode.Review } ?: OutdatedPolicy.valueOf(text)

    private fun languageOf(text: String): LanguageRequest {
        val fields = text.split(FIELD)
        return LanguageRequest(
            tag = fields.first(),
            fallback = fields[FALLBACK].ifEmpty { null },
            isDialect = fields[KIND] == "dialect",
            isDraft = fields.last() == "draft",
            displayName = properties.getProperty("name.${fields.first()}"),
        )
    }

    private fun text(name: String): String =
        requireNotNull(properties.getProperty(name)) { "The request of the translation compiler has no $name" }

    private fun path(name: String): Path = Path.of(text(name))

    private fun list(name: String): List<String> {
        val values = text(name).split(LIST)
        return values.filter(String::isNotEmpty)
    }

    companion object {
        fun read(file: Path): LaunchRequest {
            require(Files.isRegularFile(file)) { "The request of the translation compiler is missing" }
            val properties = Properties()
            file.bufferedReader().use(properties::load)
            return LaunchRequest(properties)
        }
    }
}
