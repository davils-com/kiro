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

package com.davils.kiro.ui.transfer.clipboard

import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.transferContent
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class HeldContentTest : FunSpec({
    val password = transferContent { text("s3cr3t") }

    context("a held content") {
        test("is secret and leaves the clipboard after its time") {
            runTest {
                val clipboard = TransferClipboardMock()
                val held = async { clipboard.hold(content = password, duration = 30.seconds) }
                runCurrent()
                clipboard.content shouldBe password
                clipboard.isSensitive shouldBe true
                advanceTimeBy(31.seconds)
                clipboard.content shouldBe null
                held.await() shouldBe
                    Outcome.Success(ClipboardReceipt(omitted = emptySet(), isConcealed = true))
            }
        }

        test("leaves what replaced it meanwhile") {
            runTest {
                val clipboard = TransferClipboardMock()
                val other = transferContent { text("other") }
                val held = launch { val _ = clipboard.hold(content = password, duration = 30.seconds) }
                runCurrent()
                val _ = clipboard.write(other)
                held.join()
                clipboard.content shouldBe other
            }
        }

        test("leaves the clipboard at once when its coroutine is cancelled") {
            runTest {
                val clipboard = TransferClipboardMock()
                val held = launch { val _ = clipboard.hold(content = password, duration = 30.seconds) }
                runCurrent()
                held.cancel()
                held.join()
                clipboard.content shouldBe null
            }
        }

        test("leaves the clipboard as well when the coroutine is cancelled while it is written") {
            runTest {
                val clipboard = TransferClipboardMock()
                val slow = object : TransferClipboard by clipboard {
                    override suspend fun write(
                        content: TransferContent,
                        isSensitive: Boolean,
                    ): Outcome<ClipboardReceipt, ClipboardFailure> {
                        val _ = clipboard.write(content = content, isSensitive = isSensitive)
                        awaitCancellation()
                    }
                }
                val held = launch { val _ = slow.hold(content = password, duration = 30.seconds) }
                runCurrent()
                held.cancelAndJoin()
                clipboard.content shouldBe null
            }
        }

        test("says when it was not taken or did not go") {
            runTest {
                val clipboard = TransferClipboardMock(failure = ClipboardFailure.Busy)
                clipboard.hold(content = password, duration = 1.seconds).failureOrNull() shouldBe ClipboardFailure.Busy
                clipboard.failure = null
                val held = async { clipboard.hold(content = password, duration = 1.seconds) }
                runCurrent()
                clipboard.failure = ClipboardFailure.Denied
                held.await().failureOrNull() shouldBe ClipboardFailure.Denied
            }
        }
    }
})
