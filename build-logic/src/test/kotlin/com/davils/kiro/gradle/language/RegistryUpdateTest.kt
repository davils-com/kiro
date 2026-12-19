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

package com.davils.kiro.gradle.language

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val FILLING: Int = 9_000

private val GERMAN: String = """
Type: language
Subtag: de
Description: German
Added: 2005-10-16
""".trim()

private val BAVARIAN: String = """
Type: language
Subtag: bar
Description: Bavarian
Added: 2009-07-29
Comments: spoken in Bavaria
  and in Austria
""".trim()

private fun registryOf(date: String, vararg records: String, size: Int = FILLING): SubtagRegistryText {
    val filling = (1..size).map { number -> "Type: variant\nSubtag: x$number\nDescription: $number\nAdded: 2020-01-01" }
    return SubtagRegistryText((listOf("File-Date: $date") + records + filling).joinToString("\n%%\n"))
}

class RegistryUpdateTest : FunSpec({
    test("names what is new, changed and deprecated") {
        val old = registryOf("2026-01-01", GERMAN, "Type: region\nSubtag: AN\nDescription: Antilles\nAdded: 2005-10-16")
        val new = registryOf(
            "2026-02-01",
            "$GERMAN\nSuppress-Script: Latn",
            BAVARIAN,
            "Type: region\nSubtag: AN\nDescription: Antilles\nAdded: 2005-10-16\nDeprecated: 2026-01-20",
        )
        val update = RegistryUpdate(current = old, offered = new)
        update.verify()
        update.isNewer shouldBe true
        update.added shouldBe listOf("language bar")
        update.changed shouldBe listOf("language de")
        update.deprecated shouldBe listOf("region AN")
        update.summary() shouldContain "from 2026-01-01 to 2026-02-01"
    }

    test("says that a registry is current") {
        val registry = registryOf("2026-01-01", GERMAN)
        val update = RegistryUpdate(current = registry, offered = registryOf("2026-01-01", GERMAN))
        update.verify()
        update.isNewer shouldBe false
        update.summary() shouldBe "The registry of IANA is current: 2026-01-01"
    }

    test("refuses a registry that is older, shorter, rewritten or lacks a subtag") {
        val current = registryOf("2026-01-01", GERMAN, BAVARIAN)
        val refused = listOf(
            registryOf("2025-12-31", GERMAN, BAVARIAN) to "older",
            registryOf("2026-02-01", GERMAN, BAVARIAN, size = 1) to "incomplete",
            registryOf("2026-01-01", "$GERMAN\nScope: macrolanguage", BAVARIAN) to "without a new date",
            registryOf("2026-02-01", GERMAN) to "language bar",
        )
        refused.forEach { (offered, reason) ->
            val failure = shouldThrow<IllegalArgumentException> { RegistryUpdate(current, offered).verify() }
            failure.message shouldContain reason
        }
    }

    test("refuses what is no registry") {
        shouldThrow<NoSuchElementException> { SubtagRegistryText("<html>An error page</html>") }
        listOf("Type: planet\nSubtag: x", "Type: language\nAdded: 2020-01-01", "Type: language\nSubtag: xx").forEach {
            shouldThrow<IllegalArgumentException> { SubtagRegistryText("File-Date: 2026-01-01\n%%\n$it") }
        }
    }
})
