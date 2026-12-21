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

import com.davils.kiro.application.addon.system.Connectivity
import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.SystemCapability
import kotlinx.coroutines.CoroutineScope

private val Metered: Map<String, Boolean> = mapOf("cellular" to true, "wifi" to false, "ethernet" to false)

internal class BrowserPlatform(private val page: BrowserPage) : SystemPlatform {
    override suspend fun open(sink: SystemSink, scope: CoroutineScope, holder: String): PlatformSource {
        if (!page.isPresent) return EmptySource
        val listeners = Listeners(page)
        if (page.hasLifecycle) {
            listeners.on(PageEvent.Freeze) { sink.suspending(null) {} }
            listeners.on(PageEvent.Resume, sink::resumed)
        }
        if (page.hasNetwork) {
            val report = { network(sink) }
            listOf(PageEvent.Online, PageEvent.Offline, PageEvent.ConnectionChange).forEach { event ->
                listeners.on(event, report)
            }
            report()
        }
        listeners.on(PageEvent.LanguageChange) { sink.localeChanged(LocaleReading(page.languages(), null)) }
        listeners.on(PageEvent.VisibilityChange) { page.timeZone()?.let(sink::zoneChanged) }
        listeners.on(PageEvent.PageHide) { sink.shutdownPending {} }
        if (page.hasWakeLock) listeners.claim(SystemCapability.InhibitDisplay)
        return BrowserSource(page, listeners)
    }

    override fun toString(): String = "BrowserPlatform"

    private fun network(sink: SystemSink) {
        val isOnline = page.isOnline()
        val connectivity = Connectivity.Online.takeIf { isOnline == true }
            ?: Connectivity.Offline.takeIf { isOnline == false }
            ?: Connectivity.Unknown
        sink.connectivity(connectivity, page.connectionType()?.let(Metered::get))
    }

    private class BrowserSource(private val page: BrowserPage, private val listeners: Listeners) : PlatformSource {
        override val capabilities: Set<SystemCapability> get() = listeners.capabilities

        override val zone: String? get() = page.timeZone()

        override val locale: LocaleReading get() = LocaleReading(page.languages(), null)

        override suspend fun inhibit(kind: Inhibition, reason: InhibitReason): AutoCloseable? {
            if (kind != Inhibition.Display) return null
            return page.wakeLock()
        }

        override fun close() {
            listeners.close()
        }

        override fun toString(): String = "BrowserSource(${listeners.capabilities.size})"
    }
}
