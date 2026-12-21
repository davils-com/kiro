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
import java.lang.foreign.MemorySegment

private const val ANSWER: Long = 7

private const val NAME: String = "kiro"

private const val SAVING: String = "Saving"

private const val RECORDING: String = "Recording"

private const val HIDDEN: Int = 5

private const val VARIABLE: Int = 3

private const val UNKNOWN: Int = 99

private val Hint: NetworkHint = NetworkHint(
    level = ConnectivityLevel.InternetAccess,
    cost = ConnectivityCost.Unrestricted,
    isApproachingDataLimit = false,
    isOverDataLimit = false,
    isRoaming = true,
)

private val Silent: MessageHandler = MessageHandler { _, _, _ -> null }

class FakeWindowsSystemTest : FunSpec({
    context("a window") {
        test("hands messages to its handler until it is closed") {
            val system = FakeWindowsSystem()
            val handler = MessageHandler { message, _, _ ->
                ANSWER.takeIf { message == WindowsMessages.WTS_SESSION_CHANGE } ?: error("other")
            }
            val opened = system.window(NAME, WindowScope.MessageOnly, handler)

            opened shouldNotBe null
            opened?.use { window ->
                val fake = window as FakeMessageWindow
                fake.send(WindowsMessages.WTS_SESSION_CHANGE, WindowsMessages.SESSION_LOCK.toLong()) shouldBe ANSWER
                fake.send(WindowsMessages.TIME_CHANGE) shouldBe null
                window.onThread { 1 } shouldBe 1
                window.handle shouldBe MemorySegment.NULL
                fake.name shouldBe NAME
                "$window" shouldBe "FakeMessageWindow(scope=MessageOnly, isOpen=true)"
                window.close()
                fake.send(WindowsMessages.WTS_SESSION_CHANGE) shouldBe null
                shouldThrow<IllegalStateException> { window.onThread { 1 } }
                system.windows shouldBe listOf(fake)
            }
        }
    }

    context("the session, the power and the network") {
        test("are followed until what was returned is closed") {
            val system = FakeWindowsSystem()
            val hints = mutableListOf<NetworkHint>()
            val windowOpened = system.window(NAME, WindowScope.TopLevel, Silent)
            windowOpened shouldNotBe null
            windowOpened?.use { window ->
                val sessions = system.followSessions(window)
                sessions shouldNotBe null
                sessions?.use { _ ->
                    val suspends = system.followSuspend(window)
                    suspends shouldNotBe null
                    suspends?.use { _ ->
                        val blocked = system.blockShutdown(window, SAVING)
                        blocked shouldNotBe null
                        blocked?.use { _ ->
                            val networks = system.followNetwork { hint -> hints += hint }
                            networks shouldNotBe null
                            networks?.use { _ ->
                                system.sessionFollowers shouldBe setOf(window)
                                system.suspendFollowers shouldBe setOf(window)
                                system.shutdownBlocks shouldBe mapOf(window to SAVING)
                                system.emit(Hint)
                                system.networkListeners shouldBe 1
                            }
                        }
                    }
                }
            }

            hints shouldBe listOf(Hint)
            system.sessionFollowers shouldBe emptySet()
            system.suspendFollowers shouldBe emptySet()
            system.shutdownBlocks shouldBe emptyMap()
            system.networkListeners shouldBe 0
            system.allowForeground(WindowsMessages.ANY_PROCESS) shouldBe true
            system.foregrounds shouldBe listOf(-1)
            "$system" shouldBe "FakeWindowsSystem(windows=1, powerRequests=0)"
        }

        test("contains a listener of the network that throws") {
            val system = FakeWindowsSystem()

            val networks2 = system.followNetwork { error("broken") }
            networks2 shouldNotBe null
            networks2?.use { _ -> system.emit(Hint) }
            system.networkListeners shouldBe 0
        }

        test("blocks the shutdown only for an open window at the top level") {
            val system = FakeWindowsSystem()

            val windowOpened2 = system.window(NAME, WindowScope.MessageOnly, Silent)
            windowOpened2 shouldNotBe null
            windowOpened2?.use { hidden ->
                system.blockShutdown(hidden, SAVING) shouldBe null
            }
            val windowOpened3 = system.window(NAME, WindowScope.TopLevel, Silent)
            windowOpened3 shouldNotBe null
            windowOpened3?.use { closed ->
                closed.close()
                system.blockShutdown(closed, SAVING) shouldBe null
                system.followSessions(closed) shouldBe null
            }
        }

        test("keeps the kinds of a power request until it is closed") {
            val system = FakeWindowsSystem()
            val requested = system.powerRequest(RECORDING)
            requested shouldNotBe null
            requested?.use { request ->
                val fake = request as FakePowerRequest
                request.set(PowerRequestKind.SystemRequired) shouldBe true
                request.set(PowerRequestKind.DisplayRequired) shouldBe true
                request.clear(PowerRequestKind.DisplayRequired) shouldBe true
                fake.kinds shouldBe setOf(PowerRequestKind.SystemRequired)
                fake.reason shouldBe RECORDING
                "$request" shouldBe "FakePowerRequest(kinds=1, isClosed=false)"
                request.close()
                fake.isClosed shouldBe true
                fake.kinds shouldBe emptySet()
                request.set(PowerRequestKind.SystemRequired) shouldBe false
                request.clear(PowerRequestKind.SystemRequired) shouldBe false
                system.powerRequests shouldBe listOf(fake)
            }
            PowerRequestKind.ExecutionRequired.code shouldBe VARIABLE
        }

        test("are refused when the system refuses") {
            val system = FakeWindowsSystem()
            val windowOpened4 = system.window(NAME, WindowScope.TopLevel, Silent)
            windowOpened4 shouldNotBe null
            windowOpened4?.use { window ->
                system.isRefusing = true

                system.window(NAME, WindowScope.TopLevel, Silent)?.use { _ -> error("opened") }
                system.followSessions(window) shouldBe null
                system.followSuspend(window) shouldBe null
                system.powerRequest(RECORDING)?.use { _ -> error("requested") }
                system.blockShutdown(window, SAVING) shouldBe null
                system.followNetwork {} shouldBe null
                system.allowForeground(1) shouldBe false
            }
        }

        test("refuse a reason that breaks its bounds") {
            val reasons = listOf("", "a".repeat(WindowsSystem.MAX_REASON + 1), "a\u0000")

            reasons.forEach { reason -> shouldThrow<IllegalArgumentException> { WindowsSystem.checkReason(reason) } }
        }
    }

    context("a hint about the network") {
        test("names its level and cost") {
            val same = NetworkHint(
                level = ConnectivityLevel.InternetAccess,
                cost = ConnectivityCost.Unrestricted,
                isApproachingDataLimit = false,
                isOverDataLimit = false,
                isRoaming = true,
            )

            ConnectivityLevel.of(HIDDEN) shouldBe ConnectivityLevel.Hidden
            ConnectivityLevel.of(UNKNOWN) shouldBe ConnectivityLevel.Unknown
            ConnectivityCost.of(VARIABLE) shouldBe ConnectivityCost.Variable
            ConnectivityCost.of(-1) shouldBe ConnectivityCost.Unknown
            Hint shouldBe same
            Hint.hashCode() shouldBe "$Hint".hashCode()
            "$Hint" shouldBe "NetworkHint(level=InternetAccess, cost=Unrestricted, " +
                "isApproachingDataLimit=false, isOverDataLimit=false, isRoaming=true)"
        }
    }
})
