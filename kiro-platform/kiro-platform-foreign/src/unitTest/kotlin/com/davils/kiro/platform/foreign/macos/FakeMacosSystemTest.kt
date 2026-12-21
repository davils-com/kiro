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

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SLEEP: Long = 11

private const val IDLE: Long = 12

private const val LOCKED: String = "com.apple.screenIsLocked"

private const val WILL_SLEEP: Int = 0xE0000280.toInt()

private const val POWERED_ON: Int = 0xE0000300.toInt()

class FakeMacosSystemTest : FunSpec({
    context("the power management") {
        test("tells its listeners and takes their answers") {
            val system = FakeMacosSystem()
            val told = mutableListOf<PowerMessage>()
            val listener = PowerListener { message, notification ->
                told += message
                check(message != PowerMessage.CanSleep)
                check(message != PowerMessage.WillSleep || notification == SLEEP)
            }

            val registered = system.followPower(listener)
            registered shouldNotBe null
            registered?.use { registration ->
                system.emit(PowerMessage.WillSleep, SLEEP)
                registration.allow(SLEEP) shouldBe true
                registration.cancel(IDLE) shouldBe true
                system.emit(PowerMessage.CanSleep, IDLE)
                system.emit(PowerMessage.HasPoweredOn, 0)
                system.powerFollowers shouldBe 1
                registration.close()
                registration.allow(SLEEP) shouldBe false
            }
            told shouldBe listOf(PowerMessage.WillSleep, PowerMessage.CanSleep, PowerMessage.HasPoweredOn)
            system.answers shouldBe listOf(SLEEP to true, IDLE to false, IDLE to true)
            system.powerFollowers shouldBe 0
        }

        test("names its messages") {
            PowerMessage.of(WILL_SLEEP) shouldBe PowerMessage.WillSleep
            PowerMessage.of(POWERED_ON) shouldBe PowerMessage.HasPoweredOn
            PowerMessage.of(0) shouldBe null
            PowerMessage.WillSleep.isAnswered shouldBe true
            PowerMessage.HasPoweredOn.isAnswered shouldBe false
            SleepAssertion.IdleSystemSleep.type shouldBe "PreventUserIdleSystemSleep"
        }
    }

    context("an assertion and an observer") {
        test("last until they are closed") {
            val system = FakeMacosSystem()
            val seen = mutableListOf<String>()
            val asserted = system.preventSleep(SleepAssertion.IdleDisplaySleep, "Presenting")
            asserted shouldNotBe null
            asserted?.use { _ ->
                val observedHere = system.observe(NotificationCenter.Distributed, LOCKED) { seen += LOCKED }
                observedHere shouldNotBe null
                observedHere?.use { _ ->
                    val observedHere2 = system.observe(NotificationCenter.Default, LOCKED) { error("broken") }
                    observedHere2 shouldNotBe null
                    observedHere2?.use { _ ->
                        system.assertions shouldBe listOf(SleepAssertion.IdleDisplaySleep to "Presenting")
                        system.post(NotificationCenter.Distributed, LOCKED)
                        system.post(NotificationCenter.Workspace, LOCKED)
                        system.post(NotificationCenter.Default, LOCKED)
                        system.observed.size shouldBe 2
                        "$system" shouldBe "FakeMacosSystem(powerFollowers=0, assertions=1, observers=2)"
                    }
                    system.observed shouldBe listOf(NotificationCenter.Distributed to LOCKED)
                }
            }

            seen shouldBe listOf(LOCKED)
            system.assertions shouldBe emptyList()
            system.observed shouldBe emptyList()
        }

        test("are refused when the system refuses or the reason breaks its bounds") {
            val system = FakeMacosSystem()
            system.isRefusing = true

            system.followPower { _, _ -> }?.use { _ -> error("followed") }
            system.preventSleep(SleepAssertion.SystemSleep, "Backup") shouldBe null
            system.observe(NotificationCenter.Workspace, LOCKED) {} shouldBe null
            shouldThrow<IllegalArgumentException> { MacosSystem.checkReason("") }
            shouldThrow<IllegalArgumentException> { MacosSystem.checkReason("a".repeat(MacosSystem.MAX_REASON + 1)) }
        }
    }
})
