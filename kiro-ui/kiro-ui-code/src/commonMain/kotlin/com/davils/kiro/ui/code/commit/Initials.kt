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

package com.davils.kiro.ui.code.commit

private const val MOST: Int = 2

internal fun initialsOf(name: String): String {
    val words = name.split(' ', '-', '_', '.').filter(String::isNotBlank)
    val letters = words.take(MOST).map { word -> firstOf(word).uppercase() }
    return letters.joinToString(separator = "")
}

private fun firstOf(word: String): String {
    val isPair = word.length > 1 && word[0].isHighSurrogate() && word[1].isLowSurrogate()
    return word.take(2).takeIf { isPair } ?: word.take(1)
}
