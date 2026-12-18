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

package com.davils.kiro.application.addon.navigation.route

import com.davils.kiro.application.addon.navigation.Limits
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.property.Arb
import io.kotest.property.arbitrary.Codepoint
import io.kotest.property.arbitrary.az
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.codepoints
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll

private const val LOGS_PATH: String = "servers/{id}/logs"
private const val X_PATH: String = "a/{x}"
private const val LONGEST_NAME: Int = 12
private const val MOST_SEGMENTS: Int = 8

private val words: Arb<String> = Arb.string(1..LONGEST_NAME, Codepoint.az())
private val segments: Arb<Pair<String, Boolean>> = Arb.bind(words, Arb.boolean()) { word, isPlaceholder ->
    word to isPlaceholder
}

private fun textOf(parts: List<Pair<String, Boolean>>): String {
    val written = parts.mapIndexed { index, [word, isPlaceholder] -> "{$word$index}".takeIf { isPlaceholder } ?: word }
    return written.joinToString(separator = "/")
}

class PathTemplateTest : FunSpec({
    context("parse") {
        test("reads literals and placeholders") {
            val template = PathTemplate.parse("servers/{id}/logs/{log-id}")
            template.text shouldBe "servers/{id}/logs/{log-id}"
            template.parameterNames shouldBe listOf("id", "log-id")
        }

        test("reads the empty template as the root") {
            PathTemplate.parse("") shouldBe PathTemplate.ROOT
            PathTemplate.ROOT.parameterNames shouldBe emptyList()
        }

        test("reads every template of valid segments") {
            checkAll(Arb.list(segments, 1..MOST_SEGMENTS)) { parts ->
                val text = textOf(parts)
                val template = PathTemplate.parse(text)
                template.parameterNames.size shouldBe parts.count { [_, isPlaceholder] -> isPlaceholder }
            }
        }

        test("refuses templates that break the grammar") {
            listOf(
                "/servers",
                "servers/",
                "servers//logs",
                "Servers",
                "servers/{Id}",
                "servers/{}",
                "servers/{id",
                "servers/id}",
                "servers/{id}{name}",
                "servers/x{id}",
                "servers/{id}/{id}",
                ".",
                "a/../b",
                "a b",
                "ä",
                "a%20b",
                "a?b",
            ).forEach { text -> PathTemplate.parseOrNull(text) shouldBe null }
        }

        test("refuses templates beyond the limits") {
            val most = List(Limits.MAX_PATH_SEGMENTS) { "a" }.joinToString(separator = "/")
            PathTemplate.parseOrNull(most)?.text shouldBe most
            PathTemplate.parseOrNull("$most/a") shouldBe null
            PathTemplate.parseOrNull("a".repeat(Limits.MAX_PATH_LENGTH + 1)) shouldBe null
        }

        test("never throws from parseOrNull for any text") {
            checkAll(Arb.string(0..LONGEST_NAME * MOST_SEGMENTS, Arb.codepoints())) { text ->
                val _ = PathTemplate.parseOrNull(text)
            }
        }

        test("throws from parse with the text escaped") {
            val failure = shouldThrow<IllegalArgumentException> { PathTemplate.parse("a\u0000b") }
            failure.message.orEmpty() shouldNotContain "\u0000"
            failure.message.orEmpty() shouldContain "path template"
        }
    }

    context("match and fill") {
        test("binds the values of the placeholders and compares literals exactly") {
            val template = PathTemplate.parse(LOGS_PATH)
            val segments = listOf("servers", "7", "logs")
            template.match(segments) shouldBe mapOf("id" to segments[1])
            template.match(listOf("Servers") + segments.drop(1)) shouldBe null
            template.match(segments.dropLast(1)) shouldBe null
            template.fill(mapOf("id" to segments[1])) shouldBe segments
            template.fill(emptyMap()) shouldBe null
        }

        test("gives templates with the same literals the same shape") {
            PathTemplate.parse(X_PATH).shape shouldBe PathTemplate.parse("a/{y}").shape
            (PathTemplate.parse(X_PATH).shape == PathTemplate.parse("a/b").shape) shouldBe false
        }
    }

    context("equality and toString") {
        test("compares and shows the text") {
            PathTemplate.parse(X_PATH) shouldBe PathTemplate.parse(X_PATH)
            PathTemplate.parse(X_PATH).hashCode() shouldBe X_PATH.hashCode()
            PathTemplate.parse(X_PATH).toString() shouldBe "PathTemplate(/a/{x})"
        }
    }
})
