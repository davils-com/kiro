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

package com.davils.kiro.platform.foreign

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment

private const val TEXT: String = "Überall"

class ForeignTextTest : FunSpec({
    test("a text ends at its zero") {
        Arena.ofConfined().use { arena ->
            ForeignText.narrow(arena.allocateFrom(TEXT)) shouldBe TEXT
            ForeignText.wide(arena.allocateFrom(TEXT, Charsets.UTF_16LE)) shouldBe TEXT
        }
    }

    test("a text without an end is cut where the memory ends") {
        val narrow = MemorySegment.ofArray(TEXT.encodeToByteArray())
        ForeignText.narrow(narrow) shouldBe TEXT
        ForeignText.wide(MemorySegment.ofArray(TEXT.toByteArray(Charsets.UTF_16LE))) shouldBe TEXT
    }
})
