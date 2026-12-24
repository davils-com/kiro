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

package com.davils.kiro.ui.markdown.parser.internal.inline

import com.davils.kiro.ui.markdown.document.MarkdownInline

private const val LOCAL: String = ".!#$%&'*+/=?^_`{|}~-"
private const val LONGEST_PART: Int = 63

private val SchemeLength: IntRange = 2..32

internal object AngleLinks {
    fun at(text: String, start: Int): Scanned<MarkdownInline>? {
        var end = start + 1
        while (end < text.length && text[end] > ' ' && text[end] !in "<>") end += 1
        if (text.getOrNull(end) != '>') return null
        val content = text.substring(startIndex = start + 1, endIndex = end)
        val destination = content.takeIf(::isAddress) ?: "mailto:$content".takeIf { isMail(content) }
        return destination?.let { found -> Scanned(value = linkOf(text = content, destination = found), end = end + 1) }
    }

    private fun isAddress(content: String): Boolean {
        val scheme = content.substringBefore(delimiter = ':', missingDelimiterValue = "")
        val isNamed = scheme.firstOrNull()?.let(::isAsciiLetter) == true
        val isScheme = scheme.all { character -> isAsciiLetterOrDigit(character) || character in "+.-" }
        return isNamed && isScheme && scheme.length in SchemeLength
    }

    private fun isMail(content: String): Boolean {
        val local = content.substringBefore(delimiter = '@', missingDelimiterValue = "")
        val isLocal = local.isNotEmpty() && local.all { it in LOCAL || isAsciiLetterOrDigit(it) }
        val parts = content.substringAfter('@').split('.')
        return isLocal && parts.all(::isDomainPart)
    }

    private fun isDomainPart(part: String): Boolean {
        val isKnown = part.all { character -> isAsciiLetterOrDigit(character) || character == '-' }
        val isBound = !part.startsWith('-') && !part.endsWith('-')
        return isKnown && isBound && part.length in 1..LONGEST_PART
    }
}

internal fun linkOf(text: String, destination: String): MarkdownInline.Link =
    MarkdownInline.Link(destination = destination, title = null, content = listOf(MarkdownInline.Text(text)))
