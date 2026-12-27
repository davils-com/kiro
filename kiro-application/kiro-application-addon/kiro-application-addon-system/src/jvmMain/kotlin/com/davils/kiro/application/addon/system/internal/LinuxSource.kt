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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.SystemCapability

internal class LinuxSource(
    private val opened: Opened,
    private val link: BusLink<SystemBus>,
    private val portal: PortalInhibitor?,
) : PlatformSource {
    private val bus: SystemBus? get() = link.link

    override val capabilities: Set<SystemCapability>
        get() = opened.capabilities + bus?.capabilities.orEmpty() + portal?.capabilities.orEmpty()

    override val zone: String? get() = bus?.zone

    override val locale: LocaleReading? get() = bus?.locale

    override suspend fun inhibit(kind: Inhibition, reason: InhibitReason): AutoCloseable? {
        if (portal != null) return portal.inhibit(kind, reason)
        return bus?.inhibit(kind, reason)
    }

    override fun close() {
        opened.close()
        link.close()
        portal?.close()
    }

    override fun toString(): String = "LinuxSource(isBus=${bus != null}, isPortal=${portal != null})"
}
