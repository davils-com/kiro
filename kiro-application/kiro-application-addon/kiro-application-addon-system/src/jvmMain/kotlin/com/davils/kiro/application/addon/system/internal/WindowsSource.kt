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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.platform.foreign.windows.PowerRequestKind
import com.davils.kiro.platform.foreign.windows.WindowsSystem
import com.davils.kore.core.annotation.DavilsInternal

private val Requests: Map<Inhibition, PowerRequestKind> = mapOf(
    Inhibition.Sleep to PowerRequestKind.SystemRequired,
    Inhibition.Idle to PowerRequestKind.SystemRequired,
    Inhibition.Display to PowerRequestKind.DisplayRequired,
)

internal class WindowsSource(
    private val system: WindowsSystem,
    private val messages: WindowsMessageHandler,
    private val opened: Opened,
) : PlatformSource {
    override val capabilities: Set<SystemCapability> get() = opened.capabilities

    override val zone: String? get() = system.timeZone()

    override val locale: LocaleReading? get() = system.locale()?.let(::readingOf)

    @Suppress("MissingUseCall")
    override suspend fun inhibit(kind: Inhibition, reason: InhibitReason): AutoCloseable? {
        val request = Requests[kind] ?: return blocked(reason)
        val created = system.powerRequest(reason.code)
        val isSet = created?.set(request) == true
        if (!isSet) created?.close()
        return created.takeIf { isSet }
    }

    override fun close() {
        opened.close()
    }

    override fun toString(): String = "WindowsSource($opened)"

    private fun blocked(reason: InhibitReason): AutoCloseable? {
        val block = messages.window?.let { window -> system.blockShutdown(window, reason.code) } ?: return null
        val _ = messages.shutdownBlocks.incrementAndGet()
        return AutoCloseable {
            block.close()
            val _ = messages.shutdownBlocks.decrementAndGet()
        }
    }
}
