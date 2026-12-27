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

import com.davils.kiro.platform.foreign.isMacosSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.lang.foreign.MemorySegment
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val ANSWER: Int = 42

private const val LONG: Int = 5_000

private const val WAIT: Long = 60

private const val YES: Byte = 1

private fun post(center: String, name: String, vararg rest: Any) {
    ObjectiveC.pooled {
        val receiver = ObjectiveC.ask(ObjectiveC.type(center), "defaultCenter")
        val message = "postNotificationName:object:userInfo:deliverImmediately:".takeIf { rest.isNotEmpty() }
            ?: "postNotificationName:object:"
        ObjectiveC.tell(receiver, message, ObjectiveC.string(name), MemorySegment.NULL, *rest)
    }
}

class MacosSystemTest : FunSpec({
    test("a run loop and a dispatch queue run what they are handed").config(enabled = isMacosSystemTest) {
        val ran = CountDownLatch(1)
        val started = RunLoopThread.start(WAIT.seconds, isNativeAllowed = true)
        started shouldNotBe null
        started?.use { loop ->
            val created = DispatchQueue.create("com.davils.kiro.test", isNativeAllowed = true)
            created shouldNotBe null
            created?.use { queue ->
                loop.onThread { Thread.currentThread().name } shouldBe "kiro-run-loop"
                loop.onThread { ANSWER } shouldBe ANSWER
                loop.loop shouldNotBe MemorySegment.NULL
                queue.async { ran.countDown() } shouldBe true
                ran.await(WAIT, TimeUnit.SECONDS) shouldBe true
                queue.close()
                queue.async {} shouldBe false
            }
            loop.close()
            loop.isOpen shouldBe false
        }
    }

    test("a text is read whole or cut, and what is no text is none").config(enabled = isMacosSystemTest) {
        val long = "ä日😀\u0000".repeat(LONG)

        ObjectiveC.pooled {
            ObjectiveC.text(ObjectiveC.string(long)) shouldBe long
            ObjectiveC.text(ObjectiveC.string(long), limit = 2) shouldBe "ä日"
            ObjectiveC.text(ObjectiveC.string("")) shouldBe ""
            ObjectiveC.text(ObjectiveC.array(emptyList())) shouldBe null
            ObjectiveC.text(MemorySegment.NULL) shouldBe null
        }
    }

    test("the power management and an assertion are taken and released").config(enabled = isMacosSystemTest) {
        CocoaSystem(isNativeAllowed = true, timeout = 1.minutes).use { system ->
            val registered = system.followPower { _, _ -> }
            registered shouldNotBe null
            registered?.use { registration ->
                val asserted = system.preventSleep(SleepAssertion.IdleSystemSleep, "Kiro test")
                asserted shouldNotBe null
                asserted?.use { assertion ->
                    assertion.close()
                }
                registration.close()
                registration.allow(0) shouldBe false
            }
        }
    }

    test("the observers are told the notifications of their centers").config(enabled = isMacosSystemTest) {
        val name = "com.davils.kiro.test.${UUID.randomUUID()}"
        val distributed = CountDownLatch(1)
        val local = CountDownLatch(1)
        CocoaSystem(isNativeAllowed = true, timeout = 1.minutes).use { system ->
            val observedHere = system.observe(NotificationCenter.Distributed, name) { distributed.countDown() }
            observedHere shouldNotBe null
            observedHere?.use { _ ->
                val observedHere2 = system.observe(NotificationCenter.Default, name) { local.countDown() }
                observedHere2 shouldNotBe null
                observedHere2?.use { _ ->
                    val observedHere3 = system.observe(NotificationCenter.Workspace, name) {}
                    observedHere3 shouldNotBe null
                    observedHere3?.use { _ ->
                        post("NSDistributedNotificationCenter", name, MemorySegment.NULL, YES)
                        post("NSNotificationCenter", name)
                        distributed.await(WAIT, TimeUnit.SECONDS) shouldBe true
                        local.await(WAIT, TimeUnit.SECONDS) shouldBe true
                        "$system" shouldBe "CocoaSystem(observers=3)"
                    }
                }
            }
            "$system" shouldBe "CocoaSystem(observers=0)"
        }
    }
})
