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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.fixture.FakeLink
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

private const val QUARTER: Int = 16 * 1_048_576
private const val ROOM: Int = 4
private const val MOST: Int = 4_096

class RemoteOutboxTest : FunSpec({
    test("what waits for a page that does not read has an end") {
        val outbox = RemoteOutbox(FakeLink())
        val answers = List(ROOM + 1) { outbox.offer(ByteArray(QUARTER)) }

        answers shouldContainExactly listOf(true, true, true, true, false)
        outbox.offer(ByteArray(0)) shouldBe true
    }

    test("the number of what waits has an end too") {
        val outbox = RemoteOutbox(FakeLink())
        val answers = List(MOST + 1) { outbox.offer(ByteArray(1)) }

        answers.count { isKept -> isKept } shouldBe MOST
    }

    test("a file is only written down when it is its turn") {
        val link = FakeLink()
        val outbox = RemoteOutbox(link)
        val made = mutableListOf<Int>()
        val deliveries = List(3) { number ->
            async(start = CoroutineStart.UNDISPATCHED) {
                outbox.deliver {
                    made += number
                    byteArrayOf(number.toByte())
                }
            }
        }

        made shouldContainExactly listOf(0)
        link.sent.shouldBeEmpty()
        val draining = launch { outbox.drain() }
        deliveries.forEach { delivery -> delivery.await() }
        draining.cancelAndJoin()

        made shouldContainExactly listOf(0, 1, 2)
        link.sent.toList() shouldContainExactly listOf("00", "01", "02")
    }

    test("what was written makes room again") {
        val link = FakeLink()
        val outbox = RemoteOutbox(link)
        repeat(ROOM) { outbox.offer(ByteArray(QUARTER)) shouldBe true }
        outbox.offer(ByteArray(QUARTER)) shouldBe false

        val draining = launch(start = CoroutineStart.UNDISPATCHED) { outbox.drain() }
        draining.cancelAndJoin()

        link.sent shouldHaveSize ROOM
        outbox.offer(ByteArray(QUARTER)) shouldBe true
    }

    test("after the end nobody waits") {
        val outbox = RemoteOutbox(FakeLink())
        val waiting = async(start = CoroutineStart.UNDISPATCHED) { outbox.deliver { ByteArray(1) } }

        outbox.close()
        waiting.await()

        outbox.offer(ByteArray(1)) shouldBe false
        shouldThrow<CancellationException> { outbox.deliver { ByteArray(1) } }
    }
})
