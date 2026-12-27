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

package com.davils.kiro.ui.diagram.mermaid

import com.davils.kiro.ui.diagram.fixture.allocatedBy
import com.davils.kiro.ui.diagram.fixture.lines
import com.davils.kiro.ui.diagram.view.DiagramParser
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.longs.shouldBeLessThan

private const val HEAD: String = "graph TD"
private const val SMALL: Int = 250
private const val TIMES: Int = 8
private const val MOST: Long = 3L * TIMES

private val samples: Map<String, (Int) -> String> = mapOf(
    "joined names" to { size ->
        val names = List(size) { "a" }.joinToString("&")
        lines(HEAD, "$names --> $names")
    },
    "missing names" to { size -> lines(HEAD, "a --> " + "&".repeat(size)) },
    "statements in a line" to { size -> "graph TD; " + "%%a;".repeat(size) },
    "entities" to { size -> lines(HEAD, "a[" + "#a".repeat(size) + ";]") },
    "slices" to { size -> lines("pie", List(size) { "\"a\" : 1" }.joinToString("\n")) },
    "names of a note" to { size ->
        val names = List(size) { index -> "a$index" }.joinToString(",")
        lines("sequenceDiagram", "Note over $names: b")
    },
)

class ReadingEffortTest : FunSpec({
    samples.forEach { [name, sample] ->
        test("the effort for $name grows with the text") {
            val small = sample(SMALL)
            val large = sample(SMALL * TIMES)
            repeat(2) { val _ = DiagramParser.parse(small) }
            val least = allocatedBy { val _ = DiagramParser.parse(small) }
            allocatedBy { val _ = DiagramParser.parse(large) } shouldBeLessThan least * MOST
        }
    }
})
