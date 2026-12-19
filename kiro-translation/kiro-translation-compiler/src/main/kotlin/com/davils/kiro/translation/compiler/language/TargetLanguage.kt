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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.translation.compiler.language

import com.davils.kiro.translation.core.plural.PluralRules
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.annotation.DavilsInternal

internal class TargetLanguage(
    val tag: LanguageTag,
    val fallback: TargetLanguage?,
    val locale: String,
    val isSource: Boolean,
    val isDialect: Boolean,
    val isDraft: Boolean,
    val displayName: String?,
    val cardinalRules: Map<String, String>,
    val ordinalRules: Map<String, String>,
) {
    val cardinals: PluralRules = PluralText.rulesOf(cardinalRules)

    val ordinals: PluralRules = PluralText.rulesOf(ordinalRules)

    val isPartial: Boolean get() = isDialect || isDraft

    override fun toString(): String = tag.toString()
}
