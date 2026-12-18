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
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.flatMap
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.outcome.map

private const val SEPARATOR: Char = '/'
private const val EMPTY_SEGMENT: String = "//"
private const val QUERY_START: Char = '?'
private const val FRAGMENT_START: Char = '#'
private const val PAIR_SEPARATOR: Char = '&'
private const val ASSIGNMENT: Char = '='
private const val ROOT: String = "/"

internal class LinkParts(val segments: List<String>, val query: Map<String, String>)

internal fun linkPartsOf(text: String): Outcome<LinkParts, LinkRefusal> {
    val refusal = framingRefusalOf(text)
    if (refusal != null) return Outcome.Failure(refusal)
    val query = text.substringAfter(QUERY_START, missingDelimiterValue = "").takeIf { QUERY_START in text }
    return segmentsOf(text.substringBefore(QUERY_START)).flatMap { segments -> partsOf(segments, query) }
}

internal fun refused(refusal: LinkRefusal?): Outcome.Failure<LinkRefusal>? =
    refusal?.let { found -> Outcome.Failure(found) }

private fun partsOf(segments: List<String>, query: String?): Outcome<LinkParts, LinkRefusal> {
    val pairs = query?.let(::queryOf) ?: Outcome.Success(emptyMap())
    return pairs.map { decoded -> LinkParts(segments = segments, query = decoded) }
}

private fun framingRefusalOf(text: String): LinkRefusal? =
    LinkRefusal.TooLong.takeIf { text.length > Limits.MAX_PATH_LENGTH }
        ?: LinkRefusal.Fragment.takeIf { FRAGMENT_START in text }
        ?: LinkRefusal.NotAbsolute.takeUnless { text.startsWith(SEPARATOR) }

private fun segmentsOf(path: String): Outcome<List<String>, LinkRefusal> {
    if (path == ROOT) return Outcome.Success(emptyList())
    return refused(pathRefusalOf(path)) ?: allDecoded(path.substring(1).split(SEPARATOR), isQuery = false)
}

private fun pathRefusalOf(path: String): LinkRefusal? {
    val count = path.count { character -> character == SEPARATOR }
    val isEmpty = path.endsWith(SEPARATOR) || EMPTY_SEGMENT in path
    return LinkRefusal.TooManySegments.takeIf { count > Limits.MAX_PATH_SEGMENTS }
        ?: LinkRefusal.EmptySegment.takeIf { isEmpty }
}

private fun queryOf(query: String): Outcome<Map<String, String>, LinkRefusal> {
    val refusal = queryShapeRefusalOf(query)
    if (refusal != null) return Outcome.Failure(refusal)
    val pairs = query.split(PAIR_SEPARATOR)
    val names = pairs.map { pair -> pair.substringBefore(ASSIGNMENT) }
    val values = pairs.map { pair -> pair.substringAfter(ASSIGNMENT) }
    val decoded = allDecoded(values, isQuery = true).map { texts -> names.zip(texts).toMap() }
    return refused(namesRefusalOf(pairs = pairs, names = names)) ?: decoded
}

private fun queryShapeRefusalOf(query: String): LinkRefusal? {
    val count = query.count { character -> character == PAIR_SEPARATOR } + 1
    return LinkRefusal.InvalidQuery.takeIf { query.isEmpty() }
        ?: LinkRefusal.TooManyQueryParameters.takeIf { count > Limits.MAX_QUERY_PARAMETERS }
}

private fun namesRefusalOf(pairs: List<String>, names: List<String>): LinkRefusal? {
    val isNamed = pairs.all { pair -> ASSIGNMENT in pair } && names.all(Names.PARAMETER::matches)
    return LinkRefusal.InvalidQuery.takeUnless { isNamed }
        ?: LinkRefusal.DuplicateQueryParameter.takeIf { names.distinct().size != names.size }
}

private fun allDecoded(texts: List<String>, isQuery: Boolean): Outcome<List<String>, LinkRefusal> {
    val values = texts.map { text -> PercentCodec.decode(text, isQuery) }
    val refusal = values.firstNotNullOfOrNull { value -> value.failureOrNull() }
    return refused(refusal) ?: Outcome.Success(values.mapNotNull { value -> value.getOrNull() })
}
