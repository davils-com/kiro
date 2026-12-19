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

package com.davils.kiro.translation.core.tag

import com.davils.kiro.translation.data.SubtagKind
import com.davils.kiro.translation.data.SubtagRegistry
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull

private val registry: SubtagRegistry = SubtagRegistry.bundled()

private fun unread(kind: SubtagKind, tagOf: (String) -> String): List<String> {
    val values = registry.subtags.filter { subtag -> subtag.kind == kind }.map { subtag -> tagOf(subtag.value) }
    return values.filter { tag -> LanguageTag.ofOrNull(tag)?.toString() != tag }
}

class RegisteredTagsTest : FunSpec({
    test("every registered subtag is read and written unchanged") {
        unread(SubtagKind.Language) { value -> value }.shouldBeEmpty()
        unread(SubtagKind.Script) { value -> "und-$value" }.shouldBeEmpty()
        unread(SubtagKind.Region) { value -> "und-$value" }.shouldBeEmpty()
        unread(SubtagKind.Variant) { value -> "und-${value.lowercase()}" }.shouldBeEmpty()
    }

    test("an extended language becomes the language it names") {
        val extended = registry.subtags.filter { subtag -> subtag.kind == SubtagKind.ExtendedLanguage }
        val wrong = extended.filter { subtag ->
            LanguageTag.ofOrNull("${subtag.prefixes.single()}-${subtag.value}")?.language != subtag.preferred
        }
        wrong.map { subtag -> subtag.value }.shouldBeEmpty()
    }

    test("every tag from before RFC 4646 is read, as its successor where it has one") {
        val legacy = registry.subtags.filter { subtag ->
            subtag.kind == SubtagKind.Grandfathered || subtag.kind == SubtagKind.Redundant
        }
        legacy.forEach { subtag -> LanguageTag.ofOrNull(subtag.value).shouldNotBeNull() }
        val wrong = legacy.filter { subtag ->
            val preferred = subtag.preferred
            preferred != null && LanguageTag.of(subtag.value) != LanguageTag.of(preferred)
        }
        wrong.map { subtag -> subtag.value }.shouldBeEmpty()
    }
})
