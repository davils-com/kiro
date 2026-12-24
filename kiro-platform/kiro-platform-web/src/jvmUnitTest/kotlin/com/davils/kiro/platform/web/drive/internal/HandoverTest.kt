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

@file:OptIn(ExperimentalCoroutinesApi::class)

package com.davils.kiro.platform.web.drive.internal

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.time.Duration.Companion.seconds

private const val MADE: String = "a page"

private val patience = 5.seconds

class HandoverTest : FunSpec({
    test("what was made goes to who waits for it") {
        runTest {
            val lost = mutableListOf<String>()
            val handover = Handover(lost::add)
            val waiting = async { handover.take(patience) }
            runCurrent()

            handover.give(MADE)

            waiting.await() shouldBe MADE
            lost.shouldBeEmpty()
        }
    }

    test("what comes after the wait is given back") {
        runTest {
            val lost = mutableListOf<String>()
            val handover = Handover(lost::add)

            shouldThrow<TimeoutCancellationException> { handover.take(patience) }
            lost.shouldBeEmpty()
            handover.give(MADE)

            lost shouldContainExactly listOf(MADE)
        }
    }

    test("what arrives together with the end of the wait is given back") {
        runTest {
            val lost = mutableListOf<String>()
            val handover = Handover(lost::add)
            val waiting = async { handover.take(patience) }
            runCurrent()
            handover.give(MADE)

            waiting.cancelAndJoin()

            lost shouldContainExactly listOf(MADE)
        }
    }

    test("a failure reaches who waits") {
        runTest {
            val handover = Handover<String> { }

            handover.fail(IllegalStateException("no page"))

            shouldThrow<IllegalStateException> { handover.take(patience) }.message shouldBe "no page"
        }
    }
})
