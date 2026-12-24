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

package com.davils.kiro.platform.audio.session

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TOO_LONG: Int = 101

private const val SHOWN: Int = 20

class SessionAppTest : FunSpec({
    test("a name for machines holds letters, digits and underscores") {
        SessionApp(id = "Kiro_2", name = "Kiro").id shouldBe "Kiro_2"
    }

    listOf("", "2kiro", "_kiro", "kiro.player", "kiro player", "kirö", "k".repeat(TOO_LONG)).forEach { id ->
        test("'${id.take(SHOWN)}' names no application") {
            shouldThrow<IllegalArgumentException> { SessionApp(id = id, name = "Kiro") }
        }
    }

    listOf(" ", "K".repeat(TOO_LONG)).forEach { name ->
        test("nobody reads '${name.take(SHOWN)}'") {
            shouldThrow<IllegalArgumentException> { SessionApp(id = "kiro", name = name) }
        }
    }
})
