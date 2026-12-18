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

package com.davils.kiro.application.addon.navigation.route.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.internal.Names

private const val SEPARATOR: Char = '/'
private const val OPEN: Char = '{'
private const val CLOSE: Char = '}'
private const val DOT: String = "."
private const val DOTS: String = ".."
private const val LITERAL_MARKS: String = "-._~"

internal fun templateSegmentsOf(text: String): List<TemplateSegment>? {
    if (text.length > Limits.MAX_PATH_LENGTH) return null
    return emptyList<TemplateSegment>().takeIf { text.isEmpty() } ?: parsedSegmentsOf(text)
}

internal fun placeholderNamesOf(segments: List<TemplateSegment>): List<String> =
    segments.filterIsInstance<TemplateSegment.Placeholder>().map { placeholder -> placeholder.name }

private fun parsedSegmentsOf(text: String): List<TemplateSegment>? {
    val count = text.count { character -> character == SEPARATOR } + 1
    if (count > Limits.MAX_PATH_SEGMENTS) return null
    val segments = text.split(SEPARATOR).map(::templateSegmentOf)
    val parsed = segments.filterNotNull()
    val names = placeholderNamesOf(parsed)
    val isValid = parsed.size == segments.size && names.distinct().size == names.size
    return parsed.takeIf { isValid }
}

private fun templateSegmentOf(text: String): TemplateSegment? {
    val isPlaceholder = text.startsWith(OPEN) && text.endsWith(CLOSE)
    if (isPlaceholder) return placeholderOf(text.substring(startIndex = 1, endIndex = text.length - 1))
    val isLiteral = text.isNotEmpty() && text != DOT && text != DOTS && text.all(::isLiteralCharacter)
    return TemplateSegment.Literal(text).takeIf { isLiteral }
}

private fun placeholderOf(name: String): TemplateSegment? {
    val isValid = Names.PARAMETER.matches(name)
    return TemplateSegment.Placeholder(name).takeIf { isValid }
}

private fun isLiteralCharacter(character: Char): Boolean =
    character in 'a'..'z' || character in '0'..'9' || character in LITERAL_MARKS
