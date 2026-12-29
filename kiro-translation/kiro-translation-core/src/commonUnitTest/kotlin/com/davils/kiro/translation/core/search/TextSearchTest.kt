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

package com.davils.kiro.translation.core.search

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private const val ROUTING: String = "Routing"

private const val RUN: String = "run"
private const val PRUNE: String = "prune"
private const val RUNNING: String = "running"

private const val SIZE: String = "Schriftgr\u00F6\u00DFe"

private fun ranked(query: String, vararg items: String): List<String> =
    TextSearch(query).rank(items.toList()) { item -> listOf(item) }

private fun marked(query: String, text: String): String? {
    val match = TextSearch(query).find(text)
    return match?.let { found -> text.substring(found.range) }
}

class TextSearchTest : FunSpec({
    context("a text search") {
        test("orders exact before prefix before the start of a word before inside") {
            ranked(RUN, "show running-config", RUNNING, RUN, PRUNE, "Run history") shouldBe
                listOf(RUN, RUNNING, "Run history", "show running-config", PRUNE)
        }

        test("takes the best place of a text and tells which characters match") {
            TextSearch(RUN).find("prune run") shouldBe TextMatch(rank = MatchRank.Word, range = 6..8)
            TextSearch(RUN).find(PRUNE) shouldBe TextMatch(rank = MatchRank.Inside, range = 1..3)
            val phrase = TextSearch("of the log").find("Level of the log")
            phrase?.rank shouldBe MatchRank.Word
        }

        test("keeps every item in its order while the query is blank") {
            ranked("  ", "b", "a") shouldBe listOf("b", "a")
            TextSearch(" ").isEmpty shouldBe true
            val empty = TextSearch("")
            empty.find(ROUTING).shouldBeNull()
        }

        test("looks at all texts of an item and drops what does not match") {
            val search = TextSearch("ospf")
            val texts = mapOf("Interfaces" to listOf("ports"), ROUTING to listOf(ROUTING, "ospf"))
            val found = search.rank(texts.keys.toList()) { item -> texts.getValue(item) }
            found shouldBe listOf(ROUTING)
            search.find("vlan").shouldBeNull()
        }

        test("counts neither case nor accents, in both directions") {
            marked(query = "GROSSE", text = SIZE) shouldBe "gr\u00F6\u00DFe"
            marked(query = "\u00F6SS", text = "Grosse") shouldBe "oss"
            marked(query = "resume", text = "Mon R\u00E9sum\u00E9") shouldBe "R\u00E9sum\u00E9"
            marked(query = "istanbul", text = "\u0130stanbul") shouldBe "\u0130stanbul"
            marked(query = "lodz", text = "\u0141\u00F3d\u017A") shouldBe "\u0141\u00F3d\u017A"
            marked(query = "aero", text = "\u00C6ro") shouldBe "\u00C6ro"
        }

        test("marks a letter together with the accents that follow it") {
            marked(query = "re", text = "Re\u0301sume") shouldBe "Re\u0301"
            marked(query = "\u0627\u0644\u0644\u063A\u0629", text = "\u0627\u0644\u0644\u0651\u063A\u0629") shouldBe
                "\u0627\u0644\u0644\u0651\u063A\u0629"
        }

        test("never shows what is searched for") {
            TextSearch("s3cr3t").toString() shouldNotContain "s3cr3t"
        }
    }
})
