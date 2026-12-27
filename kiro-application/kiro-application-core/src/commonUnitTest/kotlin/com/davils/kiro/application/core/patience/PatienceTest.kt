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

package com.davils.kiro.application.core.patience

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val ANSWER: String = "yes"

class PatienceTest : FunSpec({
    test("hands out what the call returned or threw") {
        runTest {
            val patience = Patience()

            patience.wait(1.seconds) { ANSWER } shouldBe Result.success(ANSWER)
            patience.wait(1.seconds) { error("broken") }?.exceptionOrNull()?.message shouldBe "broken"
            patience.wait(1.seconds) { throw CancellationException("its own") }?.isFailure shouldBe true
            "$patience" shouldBe "Patience(isBusy=false)"
        }
    }

    test("lets go of a call that ignores that it was cancelled, and starts no second one beside it") {
        runTest {
            val patience = Patience(grace = 10.milliseconds)
            val gate = CompletableDeferred<Unit>()
            val calls = MutableStateFlow(0)
            val stubborn: suspend () -> Unit = {
                calls.value += 1
                withContext(NonCancellable) { gate.await() }
            }

            patience.wait(1.seconds, stubborn) shouldBe null
            "$patience" shouldBe "Patience(isBusy=true)"
            patience.wait(1.seconds, stubborn) shouldBe null
            calls.value shouldBe 1
            gate.complete(Unit) shouldBe true
            testScheduler.advanceUntilIdle()
            patience.wait(1.seconds, stubborn)?.isSuccess shouldBe true
            calls.value shouldBe 2
        }
    }

    test("cancels the call with its caller and lets it clean up") {
        runTest {
            val cleaned = MutableStateFlow(false)
            val patience = Patience()
            val caller = launch {
                val _ = patience.wait(1.seconds) {
                    try {
                        awaitCancellation()
                    } finally {
                        cleaned.value = true
                    }
                }
            }
            testScheduler.runCurrent()
            caller.cancelAndJoin()

            cleaned.value shouldBe true
        }
    }
})
