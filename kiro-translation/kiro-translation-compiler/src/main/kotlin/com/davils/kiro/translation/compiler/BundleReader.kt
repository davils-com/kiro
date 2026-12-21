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

import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.Entry
import com.davils.katalog.files.FileType
import com.davils.katalog.files.list
import com.davils.katalog.files.readText
import com.davils.kiro.translation.compiler.check.VariantCheck
import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.diagnostic.Diagnostics
import com.davils.kiro.translation.compiler.diagnostic.Place
import com.davils.kiro.translation.compiler.diagnostic.Severity
import com.davils.kiro.translation.compiler.emit.BundleNames
import com.davils.kiro.translation.compiler.language.TargetLanguage
import com.davils.kiro.translation.compiler.review.ReviewKey
import com.davils.kiro.translation.compiler.review.ReviewLock
import com.davils.kiro.translation.compiler.source.SourceText
import com.davils.kiro.translation.compiler.source.TranslationReader
import com.davils.kiro.translation.compiler.type.KotlinNames
import com.davils.kiro.translation.compiler.type.MessageTyping
import com.davils.kiro.translation.compiler.type.TypedMessage

internal class BundleReader(
    private val request: CompileRequest,
    private val bundle: String,
    private val languages: List<TargetLanguage>,
    private val lock: ReviewLock,
    private val diagnostics: Diagnostics,
) {
    private val folder: DiskDirectory = request.directory.directory(bundle)

    suspend fun read(source: TargetLanguage): TranslatedBundle? {
        val isNamed = KotlinNames.isKey(bundle) && isFolder()
        if (!isNamed) diagnostics.report(DiagnosticCode.FileMissing, null, "the folder of the bundle $bundle")
        if (!isNamed) return null
        reportForeignFiles()
        val texts = textsOf(source)
        checkKeys(texts)
        val messages = texts.mapNotNull { text -> typed(text = text, language = source, original = null) }
        val originals = messages.associateBy { message -> message.source.key }
        val keys = texts.map(SourceText::key).toSet()
        val others = languages.filterNot(TargetLanguage::isSource)
        val translations = others.associateWith { language -> translated(language, keys, originals) }
        return TranslatedBundle(name = bundle, source = messages, translations = translations)
    }

    private suspend fun translated(
        language: TargetLanguage,
        keys: Set<String>,
        originals: Map<String, TypedMessage>,
    ): List<TypedMessage> {
        val texts = textsOf(language)
        val (known, unknown) = texts.partition { text -> text.key in keys }
        unknown.forEach { text -> diagnostics.report(DiagnosticCode.TextUnknown, text.keyPlace, text.key) }
        val missing = keys - texts.map(SourceText::key).toSet()
        val severity = Severity.Warning.takeIf { language.isDraft } ?: Severity.Error
        val place = Place(file = nameOf(language), line = 1, column = 1)
        val isReported = !language.isDialect && fileOf(language).knownInfo() != null
        val reported = missing.filter { isReported }
        reported.sorted().forEach { key ->
            diagnostics.report(code = DiagnosticCode.TextMissing, place = place, detail = key, severity = severity)
        }
        return known.mapNotNull { text ->
            originals[text.key]?.let { original ->
                checkReview(language = language, text = text, original = original)
                typed(text = text, language = language, original = original)
            }
        }
    }

    private fun checkReview(language: TargetLanguage, text: SourceText, original: TypedMessage) {
        val key = ReviewKey(bundle = bundle, language = "$language", message = text.key)
        val isReviewed = language.isDraft || lock.isReviewed(key, original.source.text)
        val severity = when (request.outdated) {
            OutdatedPolicy.Fail -> Severity.Error
            OutdatedPolicy.Warn -> Severity.Warning
            OutdatedPolicy.Ignore -> null
        }
        if (isReviewed || severity == null) return
        val detail = "${text.key}; compare it and run kiroTranslationsReview"
        diagnostics.report(
            code = DiagnosticCode.TextOutdated,
            place = text.keyPlace,
            detail = detail,
            severity = severity,
        )
    }

    private fun typed(text: SourceText, language: TargetLanguage, original: TypedMessage?): TypedMessage? {
        val typing = MessageTyping(source = text, signature = original?.parameters, diagnostics = diagnostics)
        val message = typing.typed()
        return message?.takeIf { found -> VariantCheck(language, diagnostics).check(found) }
    }

    private suspend fun textsOf(language: TargetLanguage): List<SourceText> {
        val file = fileOf(language)
        val info = folder.entry(file.name).knownInfo()
        val isThere = info?.type == FileType.RegularFile
        val isNeeded = !isThere && !language.isPartial
        if (isNeeded) diagnostics.report(DiagnosticCode.FileMissing, null, nameOf(language))
        val isSmall = isThere && info.size.bytes <= Limits.MAX_FILE_BYTES
        if (isThere && !isSmall) diagnostics.report(DiagnosticCode.FileLimit, null, nameOf(language))
        if (!isSmall) return emptyList()
        return TranslationReader(file = nameOf(language), text = file.readText(), diagnostics).read()
    }

    private fun checkKeys(texts: List<SourceText>) {
        val isLarge = texts.size > Limits.MAX_MESSAGES
        if (isLarge) {
            diagnostics.report(
                DiagnosticCode.FileLimit,
                null,
                "$bundle has more than ${Limits.MAX_MESSAGES} messages",
            )
        }
        val names = BundleNames(bundle)
        val invalid = texts.filterNot { text -> text.path.all(KotlinNames::isKey) }
        invalid.forEach { text -> diagnostics.report(DiagnosticCode.KeyInvalid, text.keyPlace, text.key) }
        val same = (texts - invalid.toSet()).groupBy { text -> names.method(text.path).lowercase() }
        same.values.filter { group -> group.size > 1 }.forEach { group ->
            val keys = group.joinToString { text -> text.key }
            diagnostics.report(DiagnosticCode.KeyCollision, group.last().keyPlace, keys)
        }
    }

    private suspend fun isFolder(): Boolean {
        val info = request.directory.entry(bundle).knownInfo()
        return info?.type == FileType.Directory
    }

    private suspend fun reportForeignFiles() {
        val expected = languages.map { language -> "$language.yaml" }.toSet()
        val found = folder.list().map(Entry::name)
        val foreign = found.filterNot { name -> name in expected || name.startsWith('.') }.sorted()
        foreign.forEach { name -> diagnostics.report(DiagnosticCode.FileUnknown, null, "$bundle/$name") }
    }

    private fun fileOf(language: TargetLanguage): DiskFile = folder.file("$language.yaml")

    private fun nameOf(language: TargetLanguage): String = "${request.directory.name}/$bundle/$language.yaml"
}
