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

package com.davils.kiro.translation.core.message

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kore.core.annotation.DavilsInternal

/**
 * The texts of a bundle in every language it has; only generated code creates it.
 *
 * Immutable and thread-safe.
 *
 * @param T the type of the generated texts.
 * @param source the texts in the language the bundle is written in, which has every message.
 * @param translations the texts in the other languages.
 * @since 1.0.0
 */
@DavilsInternal
public class TextCatalogs<T : Any>(private val source: TextCatalog<T>, translations: List<TextCatalog<T>>) {
    private val catalogs: Map<String, TextCatalog<T>> = (translations + source).associateBy(TextCatalog<T>::tag)

    /**
     * Returns the texts for a language: its own, those of the closest language it falls back to, or those of the
     * source, so that a library with fewer languages than an application still shows a text. An application in `zh-TW`
     * finds the texts of `zh-Hant`, never those of `zh`, which are written in another script.
     *
     * @param formats the language and whether drafts are allowed.
     * @return the texts.
     * @since 1.0.0
     */
    public fun of(formats: Formats): T {
        val languages = generateSequence(formats.language, Language::fallback)
        val tags = languages.flatMap(::tagsOf)
        val found = tags.mapNotNull(catalogs::get).firstOrNull { catalog -> !catalog.isDraft || formats.isDraftAllowed }
        return (found ?: source).texts
    }

    override fun toString(): String = "TextCatalogs(source=$source, languages=${catalogs.keys})"

    private fun tagsOf(language: Language): Sequence<String> {
        val tag = language.tag
        val wider = listOfNotNull(tag.language, language.script).joinToString("-")
        val regional = listOfNotNull(wider, tag.region).joinToString("-")
        return sequenceOf(tag.toString(), regional, wider)
    }
}
