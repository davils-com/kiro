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

package com.davils.kiro.platform.web.address.internal

internal object HostNames {
    private const val LONGEST: Int = 253
    private const val LONGEST_LABEL: Int = 63
    private const val NUMBERS: String = "0123456789abcdef:."

    fun hostOf(place: String): String? {
        val numbers = place.substringBefore(delimiter = ']', missingDelimiterValue = "")
        if (numbers.isEmpty()) return place.substringBefore(':').takeIf(::isName)
        val isNumeric = numbers.startsWith('[') && numbers.length > 2 && numbers.drop(1).all(NUMBERS::contains)
        return "$numbers]".takeIf { isNumeric }
    }

    fun isName(host: String): Boolean = host.length in 1..LONGEST && host.split('.').all(::isLabel)

    fun isLocal(host: String): Boolean = host == "localhost" || host == "[::1]" || host == "127.0.0.1"

    private fun isLabel(label: String): Boolean {
        val isLetters = label.all { character -> character in 'a'..'z' || character in '0'..'9' || character in "-_" }
        return isLetters && label.length in 1..LONGEST_LABEL && label.first() != '-' && label.last() != '-'
    }
}
