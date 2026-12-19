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

package com.davils.kiro.translation.core.number.internal

import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kore.core.annotation.DavilsInternal

private const val LATIN: String = "latn"

private const val ASCII: String = "0123456789"

private val SIGNS: Map<Char, String> = mapOf('-' to "minus", '+' to "plus", '%' to "percent")

internal class NumberSymbols(private val data: LocaleData, requested: String?) {
    private val system: String = systemOf(requested)

    private val digits: String = data.find("digits.$system") ?: ASCII

    val decimal: String = symbol("decimal").ifEmpty { "." }

    val group: String = symbol("group").ifEmpty { "," }

    val currencyDecimal: String = symbol("cdecimal").ifEmpty { decimal }

    val currencyGroup: String = symbol("cgroup").ifEmpty { group }

    val minimumGroup: Int = data.find("n.group")?.toIntOrNull() ?: 1

    fun localized(asciiDigits: String): String {
        if (digits == ASCII) return asciiDigits
        val points = digits.length / ASCII.length
        return asciiDigits.map { digit -> digits.drop(digit.digitToInt() * points).take(points) }.joinToString("")
    }

    fun affix(text: String): String = text.map { sign -> symbolOf(sign).ifEmpty { sign.toString() } }.joinToString("")

    private fun symbolOf(sign: Char): String = SIGNS[sign]?.let(::symbol).orEmpty()

    fun pattern(name: String): String? = data.find("p.$system.$name") ?: data.find("p.$LATIN.$name")

    fun compact(width: String, power: Int, count: String): String? =
        data.find("c.$system.$width.$power.$count") ?: data.find("c.$LATIN.$width.$power.$count")

    private fun symbol(name: String): String = data.find("s.$system.$name") ?: data.find("s.$LATIN.$name").orEmpty()

    private fun systemOf(requested: String?): String {
        val native = data.find("n.native")
        val wanted = native.takeIf { requested == "native" } ?: requested
        val isKnown = wanted != null && data.find("digits.$wanted") != null
        return wanted?.takeIf { isKnown } ?: data.find("n.sys") ?: LATIN
    }
}
