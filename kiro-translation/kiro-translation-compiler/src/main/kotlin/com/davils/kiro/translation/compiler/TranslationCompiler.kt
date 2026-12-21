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

import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.FileType
import com.davils.katalog.files.readText
import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.diagnostic.Diagnostics
import com.davils.kiro.translation.compiler.emit.CatalogEmitter
import com.davils.kiro.translation.compiler.emit.LanguagesEmitter
import com.davils.kiro.translation.compiler.emit.TextsEmitter
import com.davils.kiro.translation.compiler.language.LanguageResolver
import com.davils.kiro.translation.compiler.language.LocaleText
import com.davils.kiro.translation.compiler.language.TargetLanguage
import com.davils.kiro.translation.compiler.review.ReviewKey
import com.davils.kiro.translation.compiler.review.ReviewLock
import com.davils.kiro.translation.data.LocaleDatabase

internal class TranslationCompiler(private val request: CompileRequest) {
    private val diagnostics: Diagnostics = Diagnostics()

    private val database: LocaleDatabase = LocaleDatabase()

    private val locales: LocaleText = LocaleText(database)

    private val lockFile: DiskFile = request.directory.file(LOCK)

    suspend fun compile(): Compilation {
        val isSmall = request.languages.size <= Limits.MAX_LANGUAGES
        if (!isSmall) diagnostics.report(DiagnosticCode.FileLimit, null, "at most ${Limits.MAX_LANGUAGES} languages")
        val languages = resolver().resolve()
        val source = languages.firstOrNull(TargetLanguage::isSource)
        val lock = reviewed()
        val readers = request.bundles.map { bundle -> readerOf(bundle = bundle, languages = languages, lock = lock) }
        val bundles = readers.mapNotNull { reader -> source?.let { found -> reader.read(found) } }
        val isComplete = source != null && bundles.size == request.bundles.size && !diagnostics.hasErrors
        val written = source?.let { found -> filesOf(found, languages, bundles).takeIf { isComplete } }
        val files = written.orEmpty()
        val sources = sourcesOf(bundles)
        val reviewed = lock.with(sources)
        return Compilation(
            diagnostics = diagnostics.all,
            files = files,
            sizes = sizesOf(files),
            reviewed = reviewed.only(sources.keys),
        )
    }

    private fun resolver(): LanguageResolver =
        LanguageResolver(request = request, database = database, locales = locales, diagnostics = diagnostics)

    private suspend fun reviewed(): ReviewLock {
        val isThere = lockFile.knownInfo()?.type == FileType.RegularFile
        val text = lockFile.takeIf { isThere }?.readText()
        return ReviewLock.parse(text.orEmpty())
    }

    private fun readerOf(bundle: String, languages: List<TargetLanguage>, lock: ReviewLock): BundleReader =
        BundleReader(
            request = request,
            bundle = bundle,
            languages = languages,
            lock = lock,
            diagnostics = diagnostics,
        )

    private fun filesOf(
        source: TargetLanguage,
        languages: List<TargetLanguage>,
        bundles: List<TranslatedBundle>,
    ): List<GeneratedFile> {
        val texts = bundles.map { bundle -> TextsEmitter(request.packageName, bundle, request.isPublic).file() }
        val catalogs = bundles.flatMap { bundle -> CatalogEmitter(request.packageName, bundle).files(source) }
        val emitter = LanguagesEmitter(
            request = request,
            languages = languages,
            database = database,
            locales = locales,
        )
        val offered = emitter.files().takeIf { request.languagesName.isNotEmpty() }
        return texts + catalogs + offered.orEmpty()
    }

    private fun sourcesOf(bundles: List<TranslatedBundle>): Map<ReviewKey, String> {
        val pairs = bundles.flatMap { bundle ->
            val texts = bundle.source.associate { message -> message.source.key to message.source.text }
            bundle.translations.flatMap { (language, messages) ->
                val reviewed = messages.takeUnless { language.isDraft }.orEmpty()
                reviewed.map { message ->
                    val key = message.source.key
                    ReviewKey(bundle = bundle.name, language = "$language", message = key) to texts.getValue(key)
                }
            }
        }
        return pairs.toMap()
    }

    private fun sizesOf(files: List<GeneratedFile>): Map<String, Int> =
        files.associate { file -> file.path.substringAfterLast('/') to file.content.toByteArray().size }

    companion object {
        const val LOCK: String = "translations.lock"
    }
}
