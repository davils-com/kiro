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

package com.davils.kiro.platform.foreign.windows

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Duration.Companion.seconds

private const val SECOND: Long = 10_000_000

class WindowsTimeTest : FunSpec({
    test("a tick is a hundred nanoseconds") {
        WindowsTime.of(SECOND) shouldBe 1.seconds
        WindowsTime.of(1) shouldBe 100.nanoseconds
        WindowsTime.of(-SECOND) shouldBe (-1).seconds
        WindowsTime.ticksOf(1.seconds) shouldBe SECOND
        WindowsTime.ticksOf(199.nanoseconds) shouldBe 1L
        WindowsTime.ticksOf(Duration.ZERO) shouldBe 0L
    }

    test("a time Windows cannot tell stays in its bounds") {
        (WindowsTime.of(Long.MAX_VALUE) > WindowsTime.of(SECOND)) shouldBe true
        (WindowsTime.of(Long.MIN_VALUE) < Duration.ZERO) shouldBe true
        (WindowsTime.ticksOf(Duration.INFINITE) > SECOND) shouldBe true
    }
})
