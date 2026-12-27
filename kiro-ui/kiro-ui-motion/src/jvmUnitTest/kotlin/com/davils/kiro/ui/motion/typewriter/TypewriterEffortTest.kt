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

package com.davils.kiro.ui.motion.typewriter

import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.motion.fixture.allocatedBy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.longs.shouldBeLessThan

private const val SHORT: Int = 1_000
private const val TIMES: Int = 8

private val scripts: Map<String, (String) -> TypewriterScript> = mapOf(
    "typed" to { text -> typewriter { type(text) } },
    "typed and deleted" to { text -> typewriterCycle(phrases = listOf(text)) },
    "typed in many steps" to { text -> typewriter { text.forEach { letter -> type(letter.toString()) } } },
    "deleted in many steps" to { text ->
        typewriter {
            type(text)
            repeat(times = text.length) { delete(count = 1) }
        }
    },
)

private fun bytesFor(script: TypewriterScript): Long =
    allocatedBy { val _ = timelineOf(script = script, style = defaultTypewriterStyle(Theme.light()), seed = 1) }

class TypewriterEffortTest : FunSpec({
    scripts.forEach { [name, scriptOf] ->
        test("a text $name takes memory in proportion to its length") {
            val short = scriptOf("a".repeat(SHORT))
            val long = scriptOf("a".repeat(SHORT * TIMES))
            bytesFor(short)

            bytesFor(long) shouldBeLessThan bytesFor(short) * TIMES * 2
        }
    }
})
