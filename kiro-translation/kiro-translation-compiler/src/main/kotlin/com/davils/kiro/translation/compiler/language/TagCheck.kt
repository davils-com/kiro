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

import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.diagnostic.Diagnostics
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.translation.data.SubtagKind
import com.davils.kiro.translation.data.SubtagRegistry

internal class TagCheck(private val registry: SubtagRegistry, private val diagnostics: Diagnostics) {
    fun tagOf(text: String): LanguageTag? {
        val tag = LanguageTag.ofOrNull(text)
        if (tag == null) diagnostics.report(code = DiagnosticCode.LanguageInvalid, place = null, detail = text)
        val parts = tag?.let(::partsOf).orEmpty()
        val isKnown = parts.map { (kind, value) -> isKnown(text = text, kind = kind, value = value) }.all { it }
        val isCanonical = tag == null || isCanonical(text = text, tag = tag)
        return tag.takeIf { isKnown && isCanonical }
    }

    private fun partsOf(tag: LanguageTag): List<Pair<SubtagKind, String>> = listOfNotNull(
        SubtagKind.Language to tag.language,
        tag.script?.let { script -> SubtagKind.Script to script },
        tag.region?.let { region -> SubtagKind.Region to region },
    ) +
        tag.variants.map { variant -> SubtagKind.Variant to variant }

    private fun isKnown(text: String, kind: SubtagKind, value: String): Boolean {
        if (registry.isPrivateUse(kind, value)) return true
        val record = registry.find(kind, value)
        val preferred = record?.preferred
        if (record == null) {
            diagnostics.report(code = DiagnosticCode.LanguageUnknown, place = null, detail = "$value in $text")
        }
        if (preferred != null) deprecated(text = text, preferred = preferred)
        return record != null && preferred == null
    }

    private fun isCanonical(text: String, tag: LanguageTag): Boolean {
        val isSame = text == tag.toString()
        if (!isSame) deprecated(text = text, preferred = tag.toString())
        return isSame
    }

    private fun deprecated(text: String, preferred: String) {
        diagnostics.report(code = DiagnosticCode.LanguageDeprecated, place = null, detail = "$text, use $preferred")
    }
}
