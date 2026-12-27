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

package com.davils.kiro.ui.components.fixture

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.translation.data.LocaleDatabase
import com.davils.kore.core.annotation.DavilsInternal

internal object Cldr {
    private val database: LocaleDatabase = LocaleDatabase()

    private val loaded: MutableMap<String, LocaleData> = mutableMapOf()

    val tags: List<String> get() = database.locales.sorted()

    fun formatsOf(tag: String): Formats = Formats(
        language = Language(
            tag = LanguageTag.of(tag),
            fallback = null,
            isDraft = false,
            data = dataOf(tag),
            regions = emptyMap(),
        ),
        isDraftAllowed = true,
    )

    private fun dataOf(tag: String): LocaleData = synchronized(loaded) {
        val parent = database.parentOf(tag)?.let(::dataOf)
        loaded.getOrPut(tag) { LocaleData(parent = parent, text = database.formatsOf(tag)) }
    }
}
