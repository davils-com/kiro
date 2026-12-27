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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import kotlin.time.Duration.Companion.seconds

private const val SECOND: Long = 10_000_000

private const val NEXT: Int = 6

class TransportCallsTest : FunSpec({
    test("a listener hears the button and the time in seconds") {
        val listener = HeardTransport()
        val calls = TransportCalls(listener)
        calls.pressed(NEXT)
        calls.placed(2 * SECOND)
        listener.heard shouldContainExactly listOf(NEXT, 2.seconds)
    }

    test("a listener that throws throws nothing at Windows") {
        val listener = HeardTransport(isBroken = true)
        val calls = TransportCalls(listener)
        calls.pressed(NEXT)
        calls.placed(SECOND)
        listener.heard shouldContainExactly listOf(NEXT, 1.seconds)
    }
})
