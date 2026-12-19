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

package com.davils.kiro.translation.core.tag.internal

import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.translation.core.tag.TagExtension

private const val UNDETERMINED: String = "und"

private const val PRIVATE_USE: String = "x"

private const val MAX_EXTENDED_LANGUAGES: Int = 3

internal object TagParser {
    fun parse(text: String): LanguageTag? {
        val lower = lowerCased(text) ?: return null
        val successor = LegacyTags.successorOf(lower)
        return read(successor?.lowercase() ?: lower)
    }

    private fun lowerCased(text: String): String? {
        val isAllowed = text.isNotEmpty() && text.all(Subtags::isTagCharacter)
        return text.takeIf { isAllowed }?.lowercase()
    }

    private fun read(text: String): LanguageTag? {
        val cursor = SubtagCursor(text.split('-'))
        val language = languageOf(cursor)
        val script = cursor.takeIf(Subtags::isScript)
        val region = cursor.takeIf(Subtags::isRegion)
        val variants = cursor.takeWhile(Subtags::isVariant)
        val extensions = extensionsOf(cursor)
        val privateUse = privateUseOf(cursor)
        val isRead = cursor.isAtEnd && isUnique(variants) && isUnique(extensions.map(TagExtension::singleton))
        val tag = language?.let { found ->
            LanguageTag(
                language = found,
                script = script?.replaceFirstChar(Char::uppercaseChar),
                region = region?.uppercase(),
                variants = variants,
                extensions = extensions.sortedBy(TagExtension::singleton),
                privateUse = privateUse,
            )
        }
        return tag.takeIf { isRead }
    }

    private fun isUnique(values: List<Any>): Boolean = values.toSet().size == values.size

    private fun languageOf(cursor: SubtagCursor): String? {
        val none = UNDETERMINED.takeIf { cursor.peek == PRIVATE_USE }
        val language = none ?: cursor.takeIf(Subtags::isLanguage) ?: return null
        val extended = cursor.takeWhile(Subtags::isExtendedLanguage)
        val isExtensible = extended.isEmpty() || Subtags.isExtensible(language)
        return (extended.lastOrNull() ?: language).takeIf { isExtensible && extended.size <= MAX_EXTENDED_LANGUAGES }
    }

    private fun extensionsOf(cursor: SubtagCursor): List<TagExtension> = buildList {
        var extension = extensionOf(cursor)
        while (extension != null) {
            add(extension)
            extension = extensionOf(cursor)
        }
    }

    private fun extensionOf(cursor: SubtagCursor): TagExtension? {
        val subtags = cursor.takeGroup(isHead = Subtags::isSingleton, isPart = Subtags::isExtensionPart)
        val singleton = subtags.firstOrNull() ?: return null
        return TagExtension(singleton = singleton.single(), subtags = subtags.drop(1))
    }

    private fun privateUseOf(cursor: SubtagCursor): List<String> =
        cursor.takeGroup(isHead = { subtag -> subtag == PRIVATE_USE }, isPart = Subtags::isPrivatePart).drop(1)
}
