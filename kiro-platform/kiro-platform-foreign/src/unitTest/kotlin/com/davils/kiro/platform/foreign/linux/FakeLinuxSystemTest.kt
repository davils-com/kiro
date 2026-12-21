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

package com.davils.kiro.platform.foreign.linux

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.util.concurrent.atomic.AtomicInteger

class FakeLinuxSystemTest : FunSpec({
    test("a jump of the clock is told to every listener until it is closed") {
        val system = FakeLinuxSystem()
        val jumps = AtomicInteger()
        val watched = system.followClock { error("broken") }
        watched shouldNotBe null
        watched?.use { _ ->
            val watched2 = system.followClock { val _ = jumps.incrementAndGet() }
            watched2 shouldNotBe null
            watched2?.use { _ ->
                system.jump()
                system.clockFollowers shouldBe 2
                "$system" shouldBe "FakeLinuxSystem(clockFollowers=2)"
            }
            system.jump()
        }

        jumps.get() shouldBe 1
        system.clockFollowers shouldBe 0
        system.isRefusing = true
        system.followClock {} shouldBe null
    }
})
