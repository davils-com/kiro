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

package com.davils.kiro.translation.compiler.language

import com.davils.kiro.translation.compiler.CompileRequest
import com.davils.kiro.translation.compiler.LanguageRequest
import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.diagnostic.Diagnostics
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.translation.data.LocaleDatabase
import com.davils.kiro.translation.data.SubtagRegistry

internal class LanguageResolver(
    private val request: CompileRequest,
    private val database: LocaleDatabase,
    private val locales: LocaleText,
    private val diagnostics: Diagnostics,
) {
    private val check: TagCheck = TagCheck(registry = SubtagRegistry.bundled(), diagnostics = diagnostics)

    private val scripts: Scripts = Scripts(database)

    private val requests: Map<String, LanguageRequest> =
        (listOf(LanguageRequest(request.source)) + request.languages).associateBy(LanguageRequest::tag)

    private val resolved: MutableMap<String, TargetLanguage> = linkedMapOf()

    fun resolve(): List<TargetLanguage> {
        val isRepeated = requests.size != request.languages.size + 1
        if (isRepeated) reportFallback(tag = request.source, reason = "a language is declared twice")
        requests.keys.forEach { tag -> languageOf(tag = tag, path = emptyList()) }
        return resolved.values.toList()
    }

    private fun languageOf(tag: String, path: List<String>): TargetLanguage? {
        val known = resolved[tag]
        val wanted = requests[tag]
        val isLoop = tag in path
        if (isLoop) reportFallback(tag, "the languages fall back to each other: ${path.joinToString()}")
        val request = wanted?.takeIf { known == null && !isLoop }
        return known ?: request?.let { found -> created(request = found, path = path + tag) }
    }

    private fun created(request: LanguageRequest, path: List<String>): TargetLanguage? {
        val tag = check.tagOf(request.tag) ?: return null
        val fallback = fallbackOf(request = request, tag = tag, path = path)
        val isLost = request.isDialect && fallback == null
        if (isLost) reportFallback(tag = request.tag, reason = "name one with fallback")
        val language = targetOf(request = request, tag = tag, fallback = fallback)
        resolved[request.tag] = language
        return language
    }

    private fun fallbackOf(request: LanguageRequest, tag: LanguageTag, path: List<String>): TargetLanguage? {
        if (request.tag == this.request.source) return null
        val explicit = request.fallback
        val isLost = explicit != null && explicit !in requests
        if (isLost) reportFallback(tag = request.tag, reason = "its fallback is not declared")
        val source = this.request.source.takeUnless { request.isDialect }
        val fitting = (related(tag) + listOfNotNull(source)).firstOrNull { found -> !leadsTo(found, path) }
        return (explicit ?: fitting)?.let { found -> languageOf(tag = found, path = path) }
    }

    private fun related(tag: LanguageTag): List<String> {
        val found = (wider(tag) + understood(tag)).filter { other -> scripts.isSame(tag, other) }
        return found.filter { other -> other in requests && other != tag.toString() }
    }

    private fun leadsTo(tag: String, path: List<String>): Boolean {
        val chosen = generateSequence(tag) { found -> requests[found]?.fallback }
        return chosen.take(requests.size).any { found -> found in path }
    }

    private fun wider(tag: LanguageTag): List<String> {
        val parents = generateSequence(scripts.written(tag)) { found -> database.parentOf(found) ?: shorter(found) }
        return parents.toList()
    }

    private fun shorter(tag: String): String? = tag
        .substringBeforeLast(delimiter = '-', missingDelimiterValue = "")
        .ifEmpty { null }

    private fun understood(tag: LanguageTag): List<String> {
        val matches = database.matches.filter { (desired, _) -> desired == tag.language }
        val script = scripts.scriptOf(tag)
        return matches.flatMap { (_, other) -> listOfNotNull(other, script?.let { found -> "$other-$found" }) }
    }

    private fun localeOf(tag: LanguageTag, fallback: TargetLanguage?): String {
        val written = generateSequence(scripts.written(tag), ::shorter).filter { found -> scripts.isSame(tag, found) }
        val plain = generateSequence(tag.withoutExtensions().toString(), ::shorter)
        val own = (written + plain).firstOrNull { found -> found in database.locales }
        val near = related(tag).firstOrNull { found -> found in database.locales }
        return own ?: fallback?.locale ?: near ?: ROOT
    }

    private fun targetOf(request: LanguageRequest, tag: LanguageTag, fallback: TargetLanguage?): TargetLanguage {
        val locale = localeOf(tag = tag, fallback = fallback)
        return TargetLanguage(
            tag = tag,
            fallback = fallback,
            locale = locale,
            isSource = request.tag == this.request.source,
            isDialect = request.isDialect,
            isDraft = request.isDraft,
            displayName = nameOf(request),
            cardinalRules = locales.rulesOf(locale = locale, prefix = "pl.c."),
            ordinalRules = locales.rulesOf(locale = locale, prefix = "pl.o."),
        )
    }

    private fun nameOf(request: LanguageRequest): String? {
        val name = request.displayName ?: return null
        val isClean = name.none { character -> character.isISOControl() || character.category in INVISIBLE }
        val isValid = name.isNotBlank() && name.length <= MAXIMUM_NAME && isClean
        if (!isValid) diagnostics.report(code = DiagnosticCode.LanguageName, place = null, detail = request.tag)
        return name.takeIf { isValid }
    }

    private fun reportFallback(tag: String, reason: String) {
        diagnostics.report(code = DiagnosticCode.LanguageFallback, place = null, detail = "$tag: $reason")
    }

    private companion object {
        private const val ROOT: String = "und"

        private const val MAXIMUM_NAME: Int = 100

        private val INVISIBLE: Set<CharCategory> =
            setOf(CharCategory.FORMAT, CharCategory.LINE_SEPARATOR, CharCategory.PARAGRAPH_SEPARATOR)
    }
}
