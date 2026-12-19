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

package com.davils.kiro.translation.data

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldMatch

private const val FEWEST: Int = 8_000

private val registry: SubtagRegistry = SubtagRegistry.bundled()

class SubtagRegistryTest : FunSpec({
    test("the bundled registry has a date and every kind of record") {
        registry.date shouldMatch """\d{4}-\d{2}-\d{2}"""
        registry.subtags.map(Subtag::kind).toSet() shouldBe SubtagKind.entries.toSet()
        registry.subtags.size shouldBeGreaterThan FEWEST
        "$registry" shouldBe "SubtagRegistry(date=${registry.date}, subtags=${registry.subtags.size})"
    }

    test("a record tells its description, its successor, its prefixes and its usual script") {
        val german = registry.find(SubtagKind.Language, "DE").shouldNotBeNull()
        german.description shouldBe "German"
        german.suppressedScript shouldBe "Latn"
        german.isDeprecated shouldBe false
        "$german" shouldBe "Subtag(kind=Language, value=de, isDeprecated=false)"
        val hebrew = registry.find(SubtagKind.Language, "iw").shouldNotBeNull()
        hebrew.isDeprecated shouldBe true
        hebrew.preferred shouldBe "he"
        registry.find(SubtagKind.Variant, "nedis")?.prefixes shouldBe listOf("sl")
        registry.find(SubtagKind.Language, "qqq") shouldBe null
    }

    test("the ranges for private use are known") {
        registry.isPrivateUse(SubtagKind.Language, "QAB") shouldBe true
        registry.isPrivateUse(SubtagKind.Script, "Qaaa") shouldBe true
        registry.isPrivateUse(SubtagKind.Region, "XA") shouldBe true
        registry.isPrivateUse(SubtagKind.Language, "de") shouldBe false
        registry.isPrivateUse(SubtagKind.Region, "QAB") shouldBe false
    }
})
