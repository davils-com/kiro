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

import com.davils.kiro.platform.foreign.isWindowsSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes

private const val KEY: String = """Software\com.davils.kiro.test"""

private const val VERSION: String = """SOFTWARE\Microsoft\Windows NT\CurrentVersion"""

private const val REASON: String = "Kiro test"

private const val WAIT: Long = 60

class WindowsSystemTest : FunSpec({
    test("the registry keeps the values of the user and reads the machine").config(enabled = isWindowsSystemTest) {
        val name = "${UUID.randomUUID()}"
        val values = listOf(
            RegistryValue.Text("kiro"),
            RegistryValue.Number(-1),
            RegistryValue.Binary(byteArrayOf(0, 1)),
        )

        values.forEach { value ->
            WindowsRegistry.write(key = KEY, name = name, value = value)
            WindowsRegistry.read(root = RegistryRoot.CurrentUser, key = KEY, name = name) shouldBe value
        }
        WindowsRegistry.delete(key = KEY, name = name) shouldBe true
        WindowsRegistry.delete(key = KEY, name = name) shouldBe false
        WindowsRegistry.read(root = RegistryRoot.CurrentUser, key = KEY, name = name) shouldBe null
        val product = WindowsRegistry.read(root = RegistryRoot.LocalMachine, key = VERSION, name = "ProductName")
        (product as? RegistryValue.Text)?.value shouldNotBe null
    }

    test("a window runs its loop and follows the session").config(enabled = isWindowsSystemTest) {
        val system = Win32System(isNativeAllowed = true, timeout = 1.minutes)
        val windowOpened = system.window(REASON, WindowScope.MessageOnly) { _, _, _ -> null }
        windowOpened shouldNotBe null
        windowOpened?.use { window ->
            window.onThread { Thread.currentThread().name } shouldBe "kiro-message-window"
            val sessions = system.followSessions(window)
            sessions shouldNotBe null
            sessions?.use { _ -> }
            val suspends = system.followSuspend(window)
            suspends shouldNotBe null
            suspends?.use { _ -> }
            window.close()
            window.isOpen shouldBe false
        }
    }

    test("the power, the shutdown and the network are taken and released").config(enabled = isWindowsSystemTest) {
        val system = Win32System(isNativeAllowed = true, timeout = 1.minutes)
        val messages = CountDownLatch(1)
        val hints = CountDownLatch(1)
        val handler = MessageHandler { _, _, _ ->
            messages.countDown()
            null
        }
        val requested = system.powerRequest(REASON)
        requested shouldNotBe null
        requested?.use { request ->
            request.set(PowerRequestKind.SystemRequired) shouldBe true
            request.clear(PowerRequestKind.SystemRequired) shouldBe true
        }
        val windowOpened2 = system.window(REASON, WindowScope.TopLevel, handler)
        windowOpened2 shouldNotBe null
        windowOpened2?.use { window ->
            val blocked = system.blockShutdown(window, REASON)
            blocked shouldNotBe null
            blocked?.use { _ -> }
            messages.await(WAIT, TimeUnit.SECONDS) shouldBe true
        }
        val networks = system.followNetwork { hints.countDown() }
        networks shouldNotBe null
        networks?.use { _ ->
            hints.await(WAIT, TimeUnit.SECONDS) shouldBe true
        }
        val _ = system.allowForeground(WindowsMessages.ANY_PROCESS)
    }
})
