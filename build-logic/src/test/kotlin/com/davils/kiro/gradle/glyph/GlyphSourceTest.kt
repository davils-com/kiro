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

package com.davils.kiro.gradle.glyph

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

class GlyphSourceTest : FunSpec({
    val source = GlyphSource(packageName = "a.b", release = "Some Font 1.0")

    test("names the license of the data and its origin") {
        val text = source.render(listOf("c A 1"))

        text shouldContain "// Glyph outlines of Some Font 1.0."
        text shouldContain "SIL Open Font License"
        text shouldContain "package a.b"
    }

    test("keeps the lines in one constant while they fit") {
        val text = source.render(listOf("c A 1", "c B 2"))

        text shouldContain "PART_0: String = \"c A 1\\nc B 2\""
        text shouldNotContain "PART_1"
    }

    test("starts another constant before one gets too long for a class file") {
        val text = source.render(listOf("a".repeat(20_000), "b".repeat(20_000)))

        text shouldContain "listOf(PART_0, PART_1)"
    }
})
