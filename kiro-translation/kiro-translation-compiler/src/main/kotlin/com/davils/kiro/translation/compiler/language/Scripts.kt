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

import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.translation.data.LocaleDatabase

internal class Scripts(private val database: LocaleDatabase) {
    fun scriptOf(tag: LanguageTag): String? = tag.script ?: likelyOf(language = tag.language, region = tag.region)

    fun isSame(tag: LanguageTag, other: String): Boolean {
        val script = scriptOf(tag)
        val another = LanguageTag.ofOrNull(other)?.let(::scriptOf)
        return script == null || another == null || script == another
    }

    fun unusualOf(tag: LanguageTag): String? {
        val script = scriptOf(tag).takeIf { tag.script == null }
        return script?.takeIf { found -> found != likelyOf(language = tag.language, region = null) }
    }

    fun written(tag: LanguageTag): String {
        val plain = tag.withoutExtensions().toString()
        val script = unusualOf(tag) ?: return plain
        return plain.replaceFirst(oldValue = tag.language, newValue = "${tag.language}-$script")
    }

    private fun likelyOf(language: String, region: String?): String? {
        val regional = region?.let { found -> database.likely["$language-$found"] }
        val full = regional ?: database.likely[language].orEmpty()
        return full.split('-').getOrNull(1)
    }
}
