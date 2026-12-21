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
import com.davils.kiro.platform.foreign.macos.MacosSystem
import com.davils.kiro.platform.foreign.macos.SleepAssertion
import com.davils.kore.core.annotation.DavilsInternal

private val Assertions: Map<Inhibition, SleepAssertion> = mapOf(
    Inhibition.Sleep to SleepAssertion.IdleSystemSleep,
    Inhibition.Idle to SleepAssertion.IdleSystemSleep,
    Inhibition.Display to SleepAssertion.IdleDisplaySleep,
)

internal class MacosSource(private val system: MacosSystem, private val opened: Opened) : PlatformSource {
    override val capabilities: Set<SystemCapability> get() = opened.capabilities

    override val zone: String? get() = system.timeZone()

    override val locale: LocaleReading? get() = system.locale()?.let(::readingOf)

    override suspend fun inhibit(kind: Inhibition, reason: InhibitReason): AutoCloseable? {
        val assertion = Assertions[kind] ?: return null
        return system.preventSleep(assertion, reason.code)
    }

    override fun close() {
        opened.close()
        (system as? AutoCloseable)?.close()
    }

    override fun toString(): String = "MacosSource($opened)"
}
