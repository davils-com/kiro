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

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.lang.foreign.Arena
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val SIZE: Long = 1_000L
private const val PIECE: Long = 100L
private const val MANY: Int = 200
private val LONG: Duration = 1.minutes

private fun waitFor(end: Deferred<Unit>) {
    runBlocking { end.await() }
}

class NativeServingTest : FunSpec({
    val all = threads()

    fun NativeBytes.one(at: Long = 0L): Int =
        Arena.ofConfined().use { arena -> read(at = at, into = arena.allocate(PIECE)) }

    test("what native code makes is handed on, and what it throws as well") {
        val bytes = NativeBytes(SIZE) { _, _, _, length -> length }
        bytes.serve { bytes.one() }.getOrThrow() shouldBe PIECE
        val failed = bytes.serve<Int> { error("Refused") }
        failed.exceptionOrNull().shouldBeInstanceOf<IllegalStateException>()
        bytes.close()
    }

    test("a source that needs threads of its own is read by any number of codecs at once") {
        withTimeout(LONG) {
            val made = List(MANY) {
                async(all) {
                    val bytes = NativeBytes(SIZE) { _, _, _, length -> withContext(all) { length } }
                    val read = bytes.serve { bytes.one() }
                    bytes.close()
                    read.getOrThrow()
                }
            }
            made.awaitAll().distinct() shouldBe listOf(PIECE.toInt())
        }
    }

    test("a source that hangs ends with the caller, some seconds after it was cancelled") {
        val clock = ManualClock()
        val asked = CompletableDeferred<Unit>()
        val bytes = NativeBytes(size = SIZE, clock = clock) { _, _, _, _ ->
            asked.complete(Unit)
            awaitCancellation()
        }
        val read = CompletableDeferred<Int>()
        val caller = launch(all) { bytes.serve { val _ = read.complete(bytes.one()) }.getOrThrow() }
        asked.await()
        caller.cancel()
        while (!read.isCompleted) {
            clock.advance(1.seconds)
            Thread.yield()
        }
        read.await() shouldBe -1
        bytes.lostAt.shouldBeNull()
        caller.join()
        bytes.close()
    }

    test("native code that waits for a source ends when the bytes are closed") {
        val asked = CompletableDeferred<Unit>()
        val bytes = NativeBytes(SIZE) { _, _, _, _ ->
            asked.complete(Unit)
            awaitCancellation()
        }
        val read = async(all) { bytes.serve { bytes.one() }.getOrThrow() }
        asked.await()
        bytes.close()
        read.await() shouldBe -1
        bytes.lostAt.shouldBeNull()
    }

    test("native code that works for too long gets no more bytes") {
        val clock = ManualClock()
        val bytes = NativeBytes(size = SIZE, clock = clock) { _, _, _, length -> length }
        val seen = bytes.serve {
            val early = bytes.one()
            clock.advance(LONG)
            Triple(first = early, second = bytes.isOverdue, third = bytes.one())
        }
        seen.getOrThrow() shouldBe Triple(first = PIECE.toInt(), second = true, third = -1)
        bytes.isOverdue shouldBe false
        bytes.lostAt.shouldBeNull()
        bytes.serve { bytes.one() }.getOrThrow() shouldBe PIECE
        bytes.close()
    }

    test("the time a slow source takes is not the time of native code") {
        val clock = ManualClock()
        val bytes = NativeBytes(size = SIZE, clock = clock) { _, _, _, length ->
            clock.advance(LONG)
            length
        }
        val seen = bytes.serve { bytes.one() to bytes.isOverdue }
        seen.getOrThrow() shouldBe Pair(first = PIECE.toInt(), second = false)
        bytes.close()
    }

    test("what was made for a caller that left is released") {
        val released = AtomicInteger()
        val begun = CompletableDeferred<Unit>()
        val end = CompletableDeferred<Unit>()
        val bytes = NativeBytes(SIZE) { _, _, _, length -> length }
        val caller = launch(all) {
            val made = bytes.serve(release = released::addAndGet) {
                begun.complete(Unit)
                waitFor(end)
                2
            }
            made.isSuccess shouldBe false
        }
        begun.await()
        launch { end.complete(Unit) }
        caller.cancelAndJoin()
        released.get() shouldBe 2
        bytes.close()
    }
}) {
    private companion object {
        fun threads(all: CoroutineDispatcher = Dispatchers.IO): CoroutineDispatcher = all
    }
}
