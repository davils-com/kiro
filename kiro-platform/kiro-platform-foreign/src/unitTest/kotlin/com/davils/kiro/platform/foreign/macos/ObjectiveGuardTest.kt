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

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.isMacosSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldStartWith
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.seconds

private const val WAIT: Long = 10

private const val COUNT: Int = 100

private const val LATER: Double = 0.3

private const val PERFORM: String = "performSelector:withObject:afterDelay:"

private const val METHOD: String = "v@:"

private const val ROOT: String = "NSObject"

private const val STARTS: String = "hasPrefix:"

private const val MISFIT: String = "Wrong arguments in hasPrefix:"

private const val NAME: String = "description"

private const val HALF: Double = 0.5

private const val WIDTH: Double = 800.0

private const val HEIGHT: Double = 600.25

private val receiving: List<ValueLayout> = listOf(ValueLayout.ADDRESS, ValueLayout.ADDRESS)

private fun raising(): MemorySegment {
    val message = ObjectiveC.selector("mutableCopy")
    return ObjectiveC.ask(ObjectiveC.type(ROOT), "instanceMethodForSelector:", message)
}

private fun typeOf(name: String, methods: Map<String, MemorySegment>): MemorySegment = ObjectiveC.extend(
    name = name,
    parent = ObjectiveC.type(ROOT),
    methods = methods.map { [message, function] ->
        ObjectiveMethod(message = message, types = METHOD, function = function)
    },
)

private fun failureOf(call: () -> Unit): String? = shouldThrow<IllegalStateException>(call).message

private fun refusalOf(call: () -> Unit): String? = shouldThrow<IllegalArgumentException>(call).message

class ObjectiveGuardTest : FunSpec({
    test("an exception arrives as a failure that names it").config(enabled = isMacosSystemTest) {
        ObjectiveC.pooled {
            val nothing = ObjectiveC.array(emptyList())
            failureOf { ObjectiveC.tell(nothing, "objectAtIndex:", 0L) } shouldBe "NSRangeException in objectAtIndex:"
            val missing = MemorySegment.NULL
            failureOf { ObjectiveC.tell(nothing, "addObject:", missing) } shouldStartWith "NSInvalidArgumentException"
            ObjectiveC.number(nothing, "count") shouldBe 0L
        }
    }

    test("a message that does not fit is refused before it is sent").config(enabled = isMacosSystemTest) {
        ObjectiveC.pooled {
            val text = ObjectiveC.string("kiro")
            refusalOf { ObjectiveC.tell(text, "kiroKnowsNoSuch") } shouldBe "Unknown message in kiroKnowsNoSuch"
            refusalOf { ObjectiveC.tell(text, STARTS) } shouldBe MISFIT
            refusalOf { ObjectiveC.tell(text, STARTS, HALF) } shouldBe MISFIT
            refusalOf { ObjectiveC.tell(text, STARTS, text, text) } shouldBe MISFIT
            refusalOf { val _ = ObjectiveC.decimal(text, "length") } shouldBe "Wrong answer in length"
            refusalOf { ObjectiveC.tell(text, "copy", *Array(COUNT) { 0L }) } shouldBe "Too many arguments in copy"
        }
    }

    test("numbers and structures arrive as they were given").config(enabled = isMacosSystemTest) {
        ObjectiveC.pooled {
            val half = ObjectiveC.ask(ObjectiveC.type("NSNumber"), "numberWithFloat:", HALF)
            ObjectiveC.decimal(half, "doubleValue") shouldBe HALF
            ObjectiveC.decimal(half, "floatValue") shouldBe HALF
            val text = ObjectiveC.string("kiro")
            ObjectiveC.text(ObjectiveC.ask(text, "substringWithRange:", 1L, 2L)) shouldBe "ir"
            ObjectiveC.flag(text, STARTS, ObjectiveC.string("ki")) shouldBe true
            val sides = listOf(HALF, -1.0, WIDTH, HEIGHT)
            val [left, top, width, height] = sides
            val rectangle =
                ObjectiveC.ask(ObjectiveC.type("NSValue"), "valueWithRect:", left, top, width, height)
            Arena.ofConfined().use { arena ->
                val memory = arena.allocate(ValueLayout.JAVA_DOUBLE, sides.size.toLong())
                ObjectiveC.tell(rectangle, "getValue:size:", memory, memory.byteSize())
                memory.toArray(ValueLayout.JAVA_DOUBLE).toList() shouldContainExactly sides
            }
        }
    }

    test("nothing answers nothing, and a parent answers for its child").config(enabled = isMacosSystemTest) {
        ObjectiveC.pooled {
            ObjectiveC.number(MemorySegment.NULL, "count") shouldBe 0L
            val named = Foreign.callback(receiving, ValueLayout.ADDRESS) { _ -> ObjectiveC.string("child") }
            val method = ObjectiveMethod(message = NAME, types = "@@:", function = named)
            val parent = ObjectiveC.type(ROOT)
            val type = ObjectiveC.extend(name = "KiroGuardChild", parent = parent, methods = listOf(method))
            val child = ObjectiveC.autoreleased(ObjectiveC.ask(type, "new"))
            ObjectiveC.text(ObjectiveC.ask(child, NAME)) shouldBe "child"
            val inherited = ObjectiveC.inherited(receiver = child, parent = parent, message = NAME)
            ObjectiveC.text(inherited).orEmpty() shouldStartWith "<KiroGuardChild"
        }
    }

    test("a parent is told as well, without an answer").config(enabled = isMacosSystemTest) {
        val heard = AtomicInteger()
        val hearing = Foreign.callback(receiving) { _ ->
            val _ = heard.incrementAndGet()
            null
        }
        val parent = typeOf(name = "KiroGuardTold", methods = mapOf("ring" to hearing))
        val silence = Foreign.callback(receiving) { _ -> null }
        val silent = ObjectiveMethod(message = "ring", types = METHOD, function = silence)
        val type = ObjectiveC.extend(name = "KiroGuardSilent", parent = parent, methods = listOf(silent))
        ObjectiveC.pooled {
            val child = ObjectiveC.autoreleased(ObjectiveC.ask(type, "new"))
            ObjectiveC.tell(child, "ring")
            heard.get() shouldBe 0
            ObjectiveC.tell(child, "ring", parent = parent)
            heard.get() shouldBe 1
        }
    }

    test("a block gets its arguments, and its exception is a failure as well").config(enabled = isMacosSystemTest) {
        val heard = mutableListOf<Any?>()
        val parameters = listOf(ValueLayout.ADDRESS, ValueLayout.JAVA_LONG, ValueLayout.JAVA_DOUBLE)
        val hearing = Foreign.callback(parameters) { arguments ->
            heard.addAll(arguments.drop(1))
            null
        }
        ObjectiveC.pooled {
            ObjectiveC.run(ObjectiveC.block(hearing), 2L, HALF)
            failureOf { ObjectiveC.run(ObjectiveC.block(raising())) } shouldBe "NSInvalidArgumentException in a block"
        }
        heard shouldContainExactly listOf(2L, HALF)
    }

    test("a pool is emptied although objects raise while they go").config(enabled = isMacosSystemTest) {
        val ended = AtomicInteger()
        val ending = Foreign.callback(receiving) { _ ->
            val _ = ended.incrementAndGet()
            null
        }
        val broken = typeOf(name = "KiroGuardBroken", methods = mapOf("dealloc" to raising()))
        val counted = typeOf(name = "KiroGuardCounted", methods = mapOf("dealloc" to ending))
        ObjectiveC.pooled {
            repeat(COUNT) {
                val _ = ObjectiveC.autoreleased(ObjectiveC.ask(counted, "new"))
                val _ = ObjectiveC.autoreleased(ObjectiveC.ask(broken, "new"))
            }
        }
        ended.get() shouldBe COUNT
    }

    test("a run loop goes on after an exception in it").config(enabled = isMacosSystemTest) {
        val rung = CountDownLatch(1)
        val ringing = Foreign.callback(receiving) { _ ->
            rung.countDown()
            null
        }
        val type = typeOf(name = "KiroGuardTimer", methods = mapOf("raise" to raising(), "ring" to ringing))
        val started = RunLoopThread.start(WAIT.seconds, isNativeAllowed = true)
        started shouldNotBe null
        started?.use { loop ->
            loop.onThread {
                ObjectiveC.pooled {
                    val timer = ObjectiveC.autoreleased(ObjectiveC.ask(type, "new"))
                    ObjectiveC.tell(timer, PERFORM, ObjectiveC.selector("raise"), MemorySegment.NULL, 0.0)
                    ObjectiveC.tell(timer, PERFORM, ObjectiveC.selector("ring"), MemorySegment.NULL, LATER)
                }
            }
            rung.await(WAIT, TimeUnit.SECONDS) shouldBe true
            loop.isOpen shouldBe true
            loop.onThread { COUNT } shouldBe COUNT
            loop.close()
            loop.isOpen shouldBe false
        }
    }
})
