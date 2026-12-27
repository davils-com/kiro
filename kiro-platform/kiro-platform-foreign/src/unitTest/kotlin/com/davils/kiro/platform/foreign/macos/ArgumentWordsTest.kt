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

package com.davils.kiro.platform.foreign.macos

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.util.concurrent.CompletableFuture

private const val SIZE: Long = 8

private const val HALF: Double = 0.5

private const val DECIMALS: Long = 0b1100

private const val BYTE: Byte = 2

private fun wordsOf(vararg arguments: Any): List<Long> = ArgumentWords(arguments.asList()).values.toList()

class ArgumentWordsTest : FunSpec({
    test("a number is its word, and a decimal is marked at its place") {
        val words = ArgumentWords(listOf(-1, Long.MIN_VALUE, 1.0, HALF.toFloat(), BYTE))
        words.values.toList() shouldBe listOf(-1L, Long.MIN_VALUE, 1.0.toRawBits(), HALF.toRawBits(), 2L)
        words.decimals shouldBe DECIMALS
    }

    test("no arguments are no words") {
        val words = ArgumentWords(emptyList())
        words.values.size shouldBe 0
        words.decimals shouldBe 0L
    }

    test("memory is its address") {
        Arena.ofConfined().use { arena ->
            val memory = arena.allocate(SIZE)
            wordsOf(memory, MemorySegment.NULL) shouldBe listOf(memory.address(), 0L)
        }
    }

    test("memory Objective-C cannot read is refused") {
        shouldThrow<IllegalArgumentException> { wordsOf(MemorySegment.ofArray(byteArrayOf(1))) }
        val closed = Arena.ofConfined().use { arena -> arena.allocate(SIZE) }
        shouldThrow<IllegalStateException> { wordsOf(closed) }
        Arena.ofConfined().use { arena ->
            val foreign = arena.allocate(SIZE)
            val elsewhere = CompletableFuture.supplyAsync { runCatching { wordsOf(foreign) } }
            shouldThrow<IllegalStateException> { elsewhere.join().getOrThrow() }
        }
    }

    test("what Objective-C does not know is a mistake") {
        val refused = shouldThrow<IllegalArgumentException> { wordsOf("text") }
        refused.message shouldBe "Objective-C takes no String"
    }
})
