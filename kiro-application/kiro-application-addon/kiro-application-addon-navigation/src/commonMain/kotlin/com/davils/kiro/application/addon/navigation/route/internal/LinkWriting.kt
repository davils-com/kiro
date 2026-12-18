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
import com.davils.kiro.application.addon.navigation.route.LinkRefusal
import com.davils.kore.core.outcome.Outcome

private const val DOT: String = "."
private const val DOTS: String = ".."
private const val SEPARATORS: String = "/\\"
private const val BYTE_ORDER_MARK: Char = '\uFEFF'

internal fun canonicalTextOf(segments: List<String>, query: Map<String, String>): Outcome<String, LinkRefusal> {
    val refusal = countRefusalOf(segments = segments, query = query)
        ?: segments.firstNotNullOfOrNull(::segmentRefusalOf)
        ?: queryRefusalOf(query)
    if (refusal != null) return Outcome.Failure(refusal)
    val path = segments.joinToString(separator = "/", prefix = "/") { segment -> encoded(segment) }
    val pairs = query.entries.sortedBy { entry -> entry.key }
    val written = pairs.joinToString(separator = "&") { [name, value] -> "$name=${encoded(value)}" }
    val text = path + "?$written".takeIf { pairs.isNotEmpty() }.orEmpty()
    return refused(LinkRefusal.TooLong.takeIf { text.length > Limits.MAX_PATH_LENGTH }) ?: Outcome.Success(text)
}

private fun countRefusalOf(segments: List<String>, query: Map<String, String>): LinkRefusal? =
    LinkRefusal.TooManySegments.takeIf { segments.size > Limits.MAX_PATH_SEGMENTS }
        ?: LinkRefusal.TooManyQueryParameters.takeIf { query.size > Limits.MAX_QUERY_PARAMETERS }

private fun segmentRefusalOf(segment: String): LinkRefusal? {
    val hasSeparator = segment.any { character -> character in SEPARATORS }
    return LinkRefusal.EmptySegment.takeIf { segment.isEmpty() }
        ?: LinkRefusal.DotSegment.takeIf { segment == DOT || segment == DOTS }
        ?: LinkRefusal.EncodedSeparator.takeIf { hasSeparator }
        ?: valueRefusalOf(segment)
}

private fun queryRefusalOf(query: Map<String, String>): LinkRefusal? {
    val isNamed = query.keys.all(Names.PARAMETER::matches)
    return LinkRefusal.InvalidQuery.takeUnless { isNamed } ?: query.values.firstNotNullOfOrNull(::valueRefusalOf)
}

private fun valueRefusalOf(value: String): LinkRefusal? {
    val isEncodable = !value.startsWith(BYTE_ORDER_MARK) && PercentCodec.encode(value) != null
    return LinkRefusal.ParameterTooLong.takeIf { value.length > Limits.MAX_PARAMETER_LENGTH }
        ?: LinkRefusal.ControlCharacter.takeIf { value.any(PercentCodec::isControl) }
        ?: LinkRefusal.InvalidEncoding.takeUnless { isEncodable }
}

private fun encoded(value: String): String = PercentCodec.encodedWellFormed(value)
