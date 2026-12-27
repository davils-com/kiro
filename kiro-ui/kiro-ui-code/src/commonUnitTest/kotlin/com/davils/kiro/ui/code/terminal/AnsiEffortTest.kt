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

package com.davils.kiro.ui.code.terminal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

private const val COUNT: Int = 10_000
private const val TIMES: Int = 10
private const val ROOM: Int = 5
private const val ESCAPE: String = "\u001B"

private val lines: Map<String, (Int) -> String> = mapOf(
    "lone escapes" to { count -> ESCAPE.repeat(count) },
    "escapes before digits" to { count -> "${ESCAPE}1".repeat(count) },
    "colors without an end" to { count -> "$ESCAPE[1".repeat(count) },
    "links without an end" to { count -> "$ESCAPE]8;".repeat(count) },
    "escapes before text" to { count -> "$ESCAPE é".repeat(count) },
    "many codes in one color" to { count -> "$ESCAPE[" + "38;".repeat(count) + "m" },
    "many digits in one color" to { count -> "$ESCAPE[" + "3".repeat(count) + "m" },
)

private fun timeOf(line: String): Duration = measureTime { plainTextOf(line) }

class AnsiEffortTest : FunSpec({
    lines.forEach { [name, lineOf] ->
        test("a line with $name takes time in proportion to its length") {
            val short = timeOf(lineOf(COUNT))

            timeOf(lineOf(COUNT * TIMES)) shouldBeLessThan short * TIMES * ROOM + 1.seconds
        }
    }
})
