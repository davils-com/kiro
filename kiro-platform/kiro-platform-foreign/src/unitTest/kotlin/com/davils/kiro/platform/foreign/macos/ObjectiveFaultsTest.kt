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

package com.davils.kiro.platform.foreign.macos

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize

private const val RANGE: String = "NSRangeException in objectAtIndex:"

private const val GENERIC: String = "NSGenericException in run"

private const val UNKNOWN: String = "Unknown message in fly"

class ObjectiveFaultsTest : FunSpec({
    test("an exception is told once, however often it comes") {
        val heard = mutableListOf<String>()
        val faults = ObjectiveFaults(heard::add)
        repeat(2) { faults.note(RANGE) }
        faults.note(GENERIC)
        heard shouldContainExactly listOf(RANGE, GENERIC).map { problem ->
            "Kiro contained an exception of macOS: $problem"
        }
    }

    test("a message that was not sent is told once, too") {
        val heard = mutableListOf<String>()
        val faults = ObjectiveFaults(heard::add)
        repeat(2) { faults.refuse(UNKNOWN) }
        heard shouldContainExactly listOf("Kiro did not send a message to macOS: $UNKNOWN")
    }

    test("a flood of different ones ends") {
        val heard = mutableListOf<String>()
        val faults = ObjectiveFaults(heard::add)
        repeat(ObjectiveFaults.LIMIT * 2) { number -> faults.note("Exception$number in run") }
        heard shouldHaveSize ObjectiveFaults.LIMIT
    }
})
