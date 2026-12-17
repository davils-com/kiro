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

package com.davils.kiro.application.core.navigation

import com.davils.kiro.application.core.navigation.fixture.codesOf
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class TimeoutsTest : FunSpec({
    context("timeouts") {
        test("default to five seconds, two minutes and five seconds") {
            Timeouts.DEFAULT.guard shouldBe 5.seconds
            Timeouts.DEFAULT.leave shouldBe 2.minutes
            Timeouts.DEFAULT.close shouldBe 5.seconds
            Timeouts.DEFAULT.toString() shouldBe "Timeouts(guard=5s, leave=2m, close=5s)"
        }

        test("are built and compared") {
            val builder = TimeoutsBuilder()
            builder.guard = 1.seconds
            builder.leave = 1.minutes
            builder.close = 2.seconds
            val timeouts = builder.build()
            timeouts shouldBe Timeouts(guard = 1.seconds, leave = 1.minutes, close = 2.seconds)
            timeouts.hashCode() shouldBe Timeouts(guard = 1.seconds, leave = 1.minutes, close = 2.seconds).hashCode()
            timeouts shouldNotBe Timeouts.DEFAULT
            timeouts.equals(1.seconds) shouldBe false
            shouldThrow<IllegalStateException> { builder.guard = 2.seconds }
            shouldThrow<IllegalStateException> { builder.leave = 2.seconds }
            shouldThrow<IllegalStateException> { builder.close = 2.seconds }
        }

        test("must be positive and within the limit") {
            val builder = TimeoutsBuilder()
            builder.guard = Duration.ZERO
            builder.leave = Limits.MAX_TIMEOUT + 1.seconds
            builder.close = (-1).seconds
            codesOf { builder.build() } shouldBe setOf(ViolationCodes.INVALID_TIMEOUT)
        }
    }
})
