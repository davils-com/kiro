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

package com.davils.kiro.gradle.lucide.writer

import com.davils.kiro.gradle.lucide.LucideIcon
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

private const val PACKAGE: String = "com.example.icons"

private val PROVENANCE: Provenance = Provenance(release = "lucide-icons 1.71.0", since = "1.0.0")

private fun iconsOf(count: Int): List<LucideIcon> = (0 until count).map { index ->
    LucideIcon(
        name = "icon-$index",
        propertyName = "Icon$index",
        paths = emptyList(),
        tags = listOf("tag"),
        categories = emptyList(),
    )
}

class LookupWriterTest : FunSpec({
    context("write") {
        test("finds an icon by its name without touching another one") {
            val file = LookupWriter.write(icons = iconsOf(count = 1), packageName = PACKAGE, provenance = PROVENANCE)
            val source = file.toString()

            file.name shouldBe LOOKUP_FILE
            source shouldContain "public fun Lucide.find(name: String): IconGraphic? = find0(name)"
            source shouldContain "\"icon-0\" -> Lucide.Icon0"
            source shouldContain "else -> null"
        }

        test("splits the names into functions of one hundred, so no method grows too large") {
            val file = LookupWriter.write(icons = iconsOf(count = 101), packageName = PACKAGE, provenance = PROVENANCE)
            val source = file.toString()

            source shouldContain "private fun find1(name: String): IconGraphic?"
            source shouldNotContain "find2"
        }

        test("finds nothing in an empty set") {
            val file = LookupWriter.write(icons = emptyList(), packageName = PACKAGE, provenance = PROVENANCE)

            file.toString() shouldContain "public fun Lucide.find(name: String): IconGraphic? = null"
        }
    }
})
