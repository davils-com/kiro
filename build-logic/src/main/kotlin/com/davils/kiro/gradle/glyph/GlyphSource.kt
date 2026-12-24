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

private const val PART_LENGTH: Int = 30_000

internal class GlyphSource(private val packageName: String, private val release: String) {
    fun render(lines: List<String>): String {
        val parts = partsOf(lines)
        val constants = parts.mapIndexed { index, part -> "private const val PART_$index: String = \"$part\"" }
        val names = parts.indices.joinToString(separator = ", ") { index -> "PART_$index" }
        val head = listOf(
            "// Glyph outlines of $release.",
            "// Copyright 2001-2021 The STIX Fonts Project Authors, with Reserved Font Name \"TM Math\".",
            "// This data is licensed under the SIL Open Font License, Version 1.1. See THIRDPARTY.md.",
            "",
            "package $packageName",
            "",
        )
        val holder = listOf("", "internal object GlyphData {", "    val all: List<String> = listOf($names)", "}")
        return listOf(head, constants, holder).flatten().joinToString(separator = "\n", postfix = "\n")
    }

    private fun partsOf(lines: List<String>): List<String> {
        val parts = mutableListOf<MutableList<String>>()
        var length = PART_LENGTH
        lines.forEach { line ->
            if (length + line.length > PART_LENGTH) {
                parts += mutableListOf<String>()
                length = 0
            }
            parts.last() += line
            length += line.length
        }
        return parts.map { part -> part.joinToString(separator = "\\n") }
    }
}
