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

internal object HostNumbers {
    private const val PARTS: Int = 4
    private const val LARGEST: Int = 255
    private const val GROUPS: Int = 8
    private const val DIGITS: Int = 4
    private const val GAP: String = "::"
    private const val HEX: String = "0123456789abcdef"
    private const val HEX_START: String = "0x"
    private val bytes: Set<String> = (0..LARGEST).map(Int::toString).toSet()

    fun isNumber(host: String): Boolean {
        val last = host.substringAfterLast('.')
        val isHex = last.startsWith(HEX_START) && last.drop(HEX_START.length).all(HEX::contains)
        val isDecimal = last.isNotEmpty() && last.all(::isDigit)
        return isHex || isDecimal
    }

    fun isFour(host: String): Boolean {
        val parts = host.split('.')
        return parts.size == PARTS && parts.all(bytes::contains)
    }

    fun isSix(host: String): Boolean {
        val sides = host.split(GAP)
        val groups = sides.map(::groupsOf)
        val missing = GROUPS - groups.sumOf(List<String>::size)
        val isWhole = sides.size == 1 && missing == 0
        val isShort = sides.size == 2 && missing > 1
        val isComplete = isWhole || isShort
        if (!isComplete || !groups.flatten().all(::isGroup)) return false
        val gap = List(missing) { "0" }
        return written(groups.first() + gap + groups.drop(1).flatten()) == host
    }

    private fun groupsOf(side: String): List<String> {
        val groups = side.split(':')
        return groups.takeIf { side.isNotEmpty() }.orEmpty()
    }

    private fun isDigit(character: Char): Boolean = character in '0'..'9'

    private fun isGroup(text: String): Boolean {
        val isPadded = text.length > 1 && text.startsWith('0')
        return text.length in 1..DIGITS && !isPadded && text.all(HEX::contains)
    }

    private fun written(groups: List<String>): String {
        val runs = groups.indices.map { start -> start to groups.drop(start).takeWhile { group -> group == "0" }.size }
        val [start, length] = runs.maxBy { [_, size] -> size }
        if (length <= 1) return groups.joinToString(":")
        return groups.take(start).joinToString(":") + GAP + groups.drop(start + length).joinToString(":")
    }
}
