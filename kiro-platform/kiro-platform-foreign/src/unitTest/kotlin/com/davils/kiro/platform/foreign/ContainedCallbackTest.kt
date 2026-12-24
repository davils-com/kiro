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
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.lang.foreign.MemorySegment
import java.lang.invoke.MethodType
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val REFUSED: Int = -5

private const val REASON: String = "Broken"

private val patience: Duration = 10.seconds

class ContainedCallbackTest : FunSpec({
    val nothing = emptyArray<Any?>()

    test("native code gets what the action answers") {
        val callback = ContainedCallback(action = { arguments -> arguments[0] }, result = Int::class.java)
        callback.call(arrayOf(2)) shouldBe 2
    }

    test("an action that throws answers with the refusal") {
        val callback = ContainedCallback(action = { error(REASON) }, result = Int::class.java, refusal = REFUSED)
        callback.call(nothing) shouldBe REFUSED
    }

    test("an answer native code does not expect is refused as well") {
        listOf(null, 1L, "text").forEach { answer ->
            val callback = ContainedCallback(action = { answer }, result = Int::class.java, refusal = REFUSED)
            callback.call(nothing) shouldBe REFUSED
        }
    }

    test("a refusal nobody named is the zero of the type") {
        val zeros = mapOf(
            Int::class.java to 0,
            Long::class.java to 0L,
            Byte::class.java to 0.toByte(),
            Double::class.java to 0.0,
            MemorySegment::class.java to MemorySegment.NULL,
        )
        zeros.forEach { [type, zero] ->
            ContainedCallback(action = { error(REASON) }, result = type).call(nothing) shouldBe zero
        }
        val nothingAtAll = MethodType.methodType(Void.TYPE)
        val silent = ContainedCallback(action = { error(REASON) }, result = nothingAtAll.returnType())
        silent.call(nothing).shouldBeNull()
    }

    test("a refusal of another type is a mistake") {
        shouldThrow<IllegalArgumentException> {
            ContainedCallback(action = { 0 }, result = Int::class.java, refusal = 1L)
        }
    }

    test("an error of the machine ends no process but is told") {
        val told = mutableListOf<Throwable>()
        val answers = mutableListOf<Any?>()
        val callback = ContainedCallback(
            action = { throw OutOfMemoryError("Too much") },
            result = Int::class.java,
            refusal = REFUSED,
        )
        val thread = Thread { answers += callback.call(nothing) }
        thread.setUncaughtExceptionHandler { _, failure ->
            told += failure
            error("The handler breaks as well")
        }
        thread.start()
        eventually(patience) { thread.isAlive shouldBe false }
        answers shouldBe listOf(REFUSED)
        told shouldHaveSize 1
        told.single().shouldBeInstanceOf<OutOfMemoryError>()
    }

    test("an interruption stays for whoever comes next") {
        val callback = ContainedCallback(
            action = { throw InterruptedException("Leave") },
            result = Int::class.java,
            refusal = REFUSED,
        )
        callback.call(nothing) shouldBe REFUSED
        Thread.interrupted() shouldBe true
    }
})
