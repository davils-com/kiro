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

package com.davils.kiro.ui.markdown.fixture

private val pairs: List<Pair<String, String>> = List(14) { "Aa" to "BB" }
private val others: List<Pair<String, String>> = List(14) { "Aa" to "Ba" }

internal val equalHashes: List<String> = wordsOf(pairs)
internal val otherHashes: List<String> = wordsOf(others)

private fun wordsOf(parts: List<Pair<String, String>>): List<String> = parts.fold(listOf("")) { words, [one, other] ->
    words.flatMap { word -> listOf(word + one, word + other) }
}
