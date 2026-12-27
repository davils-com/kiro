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
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val ANSWER: Long = 7

private const val MOST: Int = 64

private const val EMPTY: String = "WindowActions(waiting=0)"

private val LIMIT: Duration = 10.seconds

private fun WindowActions.served(): Boolean {
    serve()
    return true
}

class WindowActionsTest : FunSpec({
    test("hands back what an action returned or threw") {
        val actions = WindowActions()
        actions.run(limit = LIMIT, wake = actions::served) { ANSWER } shouldBe ANSWER
        shouldThrow<IllegalArgumentException> {
            actions.run(limit = LIMIT, wake = actions::served) { require(value = false) }
        }
        actions.toString() shouldBe EMPTY
    }

    test("keeps no action the window refused or was closed before") {
        val actions = WindowActions()
        shouldThrow<IllegalStateException> { actions.run(limit = LIMIT, wake = { false }) { ANSWER } }
        val closed = {
            actions.cancel()
            true
        }
        shouldThrow<IllegalStateException> { actions.run(limit = LIMIT, wake = closed) { ANSWER } }
        actions.toString() shouldBe EMPTY
    }

    test("never runs an action late, and refuses one more than it may keep") {
        val actions = WindowActions()
        val ran = AtomicInteger()
        repeat(MOST) {
            shouldThrow<IllegalStateException> {
                actions.run(limit = Duration.ZERO, wake = { true }) { ran.incrementAndGet() }
            }
        }
        val refused = shouldThrow<IllegalStateException> {
            actions.run(limit = LIMIT, wake = { true }) { ran.incrementAndGet() }
        }
        refused.message shouldBe "The window has too many actions waiting"
        actions.serve()
        ran.get() shouldBe 0
        actions.toString() shouldBe EMPTY
    }

    test("serves until the work is done or its time is over") {
        val actions = WindowActions()
        val never = CompletableFuture<Unit>()
        actions.serveUntil(never, 1.milliseconds)
        never.isDone shouldBe false
        actions.serveUntil(CompletableFuture.completedFuture(Unit), LIMIT)
    }

    test("a window with a thread of its own answers and acts there, also while it waits for work") {
        val system = FakeWindowsSystem(hasThreads = true)
        val handler = MessageHandler { _, _, _ -> ANSWER }
        val opened = system.window("kiro", WindowScope.TopLevel, handler)
        opened shouldNotBe null
        opened?.use { window ->
            val fake = window.shouldBeInstanceOf<FakeMessageWindow>()
            fake.send(WindowsMessages.TIME_CHANGE) shouldBe ANSWER
            val inner = window.onThread {
                val done = CompletableFuture.completedFuture(Unit)
                window.serveUntil(done, LIMIT)
                window.onThread { Thread.currentThread() }
            }
            inner shouldNotBe Thread.currentThread()
        }
    }
})
