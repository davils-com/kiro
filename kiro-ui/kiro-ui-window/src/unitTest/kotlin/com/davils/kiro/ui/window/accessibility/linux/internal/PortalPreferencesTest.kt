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

package com.davils.kiro.ui.window.accessibility.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.window.notification.linux.fixture.FakeBus
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val CONTRAST: String = "org.freedesktop.appearance contrast"

private const val MOTION: String = "org.freedesktop.appearance reduced-motion"

private const val GNOME: String = "org.gnome.desktop.interface"

private const val DOUBLE: Int = 8

private const val BROKEN: Int = 64

private const val HUGE: Double = 12.0

private fun number(value: Int): DbusWriter.() -> Unit = { variant("v") { variant("u") { int(value) } } }

private fun truth(value: Boolean): DbusWriter.() -> Unit = { variant("b") { boolean(value) } }

private fun bytesOf(value: Double): ByteArray {
    val buffer = ByteBuffer.allocate(DOUBLE).order(ByteOrder.LITTLE_ENDIAN)
    return buffer.putDouble(value).array()
}

private fun decimal(value: Double): DbusWriter.() -> Unit = {
    variant("d") {
        align(DOUBLE)
        raw(bytesOf(value))
    }
}

private val nested: DbusWriter.() -> Unit = {
    variant("v") { variant("v") { variant("v") { variant("v") { variant("v") { variant("u") { int(1) } } } } } }
}

private suspend fun watched(
    settings: MutableMap<String, DbusWriter.() -> Unit>,
    greeting: String = "OK 1234",
    timeout: Duration = 5.seconds,
    isSilent: (DbusMessage) -> Boolean = { false },
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    test: suspend (FakeBus, PortalPreferences) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    FakeBus(
        capabilities = emptyList(),
        greeting = greeting,
        settings = settings,
        isSilent = isSilent,
    ).use { bus ->
        bus.start(scope)
        test(bus, PortalPreferences(environment = bus.environment, timeout = timeout, pause = 1.milliseconds))
    }
    scope.cancel()
}

class PortalPreferencesTest : FunSpec({
    context("the preferences of a Linux desktop") {
        test("come from the settings portal") {
            watched(mutableMapOf(CONTRAST to number(1), MOTION to number(1))) { _, source ->
                source.watch().first() shouldBe
                    AccessibilityPreferences(contrast = Contrast.High, isMotionReduced = true)
                "$source" shouldBe "PortalPreferences"
            }
        }

        test("come from GNOME, with the size of the texts") {
            val settings = mutableMapOf(
                "org.gnome.desktop.a11y.interface high-contrast" to truth(true),
                "$GNOME enable-animations" to truth(false),
                "$GNOME text-scaling-factor" to decimal(1.5),
            )
            watched(settings) { _, source ->
                source.watch().first() shouldBe
                    AccessibilityPreferences(contrast = Contrast.High, isMotionReduced = true, textScale = 1.5f)
            }
        }

        test("ignore a size no one can read and a value that is nested without an end") {
            val settings = mutableMapOf("$GNOME text-scaling-factor" to decimal(HUGE), CONTRAST to nested)
            watched(settings) { _, source -> source.watch().first() shouldBe AccessibilityPreferences() }
        }

        test("follow a change") {
            val settings = mutableMapOf(CONTRAST to number(0))
            watched(settings) { bus, source ->
                val found = mutableListOf<AccessibilityPreferences?>()
                val changes = source.watch().take(2)
                changes.collect { preferences ->
                    found += preferences
                    settings[CONTRAST] = number(1)
                    bus.signal(member = "SettingChanged", number = 0) {}
                }
                found shouldBe listOf(AccessibilityPreferences(), AccessibilityPreferences(contrast = Contrast.High))
            }
        }

        test("are asked for again when the portal did not answer in time or went away") {
            val settings = mutableMapOf(CONTRAST to number(1))
            val isSilent = AtomicBoolean(true)
            val beforeReply: (DbusMessage) -> Boolean = { call -> isSilent.get() && call.member == "Read" }
            watched(settings, timeout = 50.milliseconds, isSilent = beforeReply) { bus, source ->
                val found = Channel<AccessibilityPreferences?>(Channel.UNLIMITED)
                coroutineScope {
                    val watching = launch { source.watch().collect(found::send) }
                    found.receive() shouldBe null
                    isSilent.set(false)
                    found.receive() shouldBe AccessibilityPreferences(contrast = Contrast.High)
                    settings[CONTRAST] = number(0)
                    bus.send(ByteArray(BROKEN))
                    found.receive() shouldBe AccessibilityPreferences()
                    watching.cancel()
                }
            }
        }

        test("are unknown without a portal, without a bus and when the bus refuses or hangs") {
            watched(mutableMapOf()) { _, source -> source.watch().first() shouldBe null }
            watched(mutableMapOf(), greeting = "REJECTED") { _, source ->
                source.watch().toList() shouldBe listOf(null)
            }
            watched(mutableMapOf(), greeting = "", timeout = 50.milliseconds) { _, source ->
                source.watch().toList() shouldBe listOf(null)
            }
            val alone = PortalPreferences(environment = { null })
            alone.watch().toList() shouldBe listOf(null)
        }
    }
})
