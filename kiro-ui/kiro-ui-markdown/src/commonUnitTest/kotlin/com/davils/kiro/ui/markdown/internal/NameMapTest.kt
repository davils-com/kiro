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

package com.davils.kiro.ui.markdown.internal

import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeUnique
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val ONE: String = "Aa"
private const val OTHER: String = "BB"
private const val PAIRS: Int = 8
private const val DOUBLINGS: Int = 10
private const val FACTORS: Int = 500
private const val STRIDE: Long = 4_294_967

private val factors: List<Long> = List(FACTORS) { index -> (index + 1) * STRIDE }

private fun wordsOf(pairs: Int): List<String> = (1..pairs).fold(listOf("")) { words, _ ->
    words.flatMap { word -> listOf(word + ONE, word + OTHER) }
}

private fun mirroredNames(doublings: Int): Pair<String, String> =
    (1..doublings).fold("a" to "b") { [name, mirrored], _ -> name + mirrored to mirrored + name }

class NameMapTest : FunSpec({
    test("names of the same hash code have hash codes of their own, whatever the factor is") {
        val words = wordsOf(PAIRS)

        words.map(String::hashCode).distinct().size shouldBe 1
        factors.forEach { factor ->
            withClue(factor) { words.map { word -> hashOf(text = word, factor = factor) }.shouldBeUnique() }
        }
    }

    test("long names that mirror each other have hash codes of their own, whatever the factor is") {
        val [name, mirrored] = mirroredNames(doublings = DOUBLINGS)

        factors.forEach { factor ->
            withClue(factor) { hashOf(name, factor) shouldNotBe hashOf(mirrored, factor) }
        }
    }

    test("a name keeps its hash code") {
        Name(ONE).hashCode() shouldBe Name(ONE).hashCode()
        Name(ONE).hashCode() shouldNotBe Name(OTHER).hashCode()
    }

    test("keeps the first value that is added and the last that is set") {
        val map = NameMap<Int>()

        map.add(name = ONE, value = 1) shouldBe true
        map.add(name = ONE, value = 2) shouldBe false
        map[ONE] shouldBe 1
        map[ONE] = 2
        map[ONE] shouldBe 2
        (OTHER in map) shouldBe false
    }

    test("puts two maps together, of which the first one wins, and keeps the names that are asked for") {
        val first = NameMap<Int>().apply { this[ONE] = 1 }
        val second = NameMap<Int>().apply {
            this[ONE] = 2
            this[OTHER] = 2
        }
        val both = first.and(second)

        both.names shouldBe listOf(ONE, OTHER)
        both[ONE] shouldBe 1
        both.within(listOf(OTHER, "none")) shouldBe NameMap<Int>().apply { this[OTHER] = 2 }
        both.toString() shouldBe "{Aa=1, BB=2}"
        both.hashCode() shouldBe first.and(second).hashCode()
        both.remove(OTHER)
        both shouldBe first
        both.isEmpty shouldBe false
    }

    test("lists every name once, in order") {
        listOf(OTHER, ONE, OTHER).distinctNames() shouldBe listOf(OTHER, ONE)
    }
})
