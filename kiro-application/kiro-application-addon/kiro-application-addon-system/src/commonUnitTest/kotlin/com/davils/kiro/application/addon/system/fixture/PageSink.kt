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

package com.davils.kiro.application.addon.system.fixture

import com.davils.kiro.application.addon.system.Connectivity
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.application.addon.system.internal.LocaleReading
import com.davils.kiro.application.addon.system.internal.SystemSink
import kotlin.time.Duration

private const val NONE: String = "none"

internal class PageSink : SystemSink {
    val calls: MutableList<String> = mutableListOf()

    override fun suspending(deadline: Duration?, release: () -> Unit) {
        calls += "suspending:${deadline ?: NONE}"
        release()
    }

    override fun resumed() {
        calls += "resumed"
    }

    override fun locked(isLocked: Boolean) {
        calls += "locked:$isLocked"
    }

    override fun active(isActive: Boolean) {
        calls += "active:$isActive"
    }

    override fun connectivity(connectivity: Connectivity, isMetered: Boolean?) {
        calls += "connectivity:$connectivity:${isMetered ?: NONE}"
    }

    override fun clockChanged() {
        calls += "clock"
    }

    override fun zoneChanged(id: String) {
        calls += "zone:$id"
    }

    override fun localeChanged(reading: LocaleReading) {
        calls += "locale:${reading.languages}"
    }

    override fun reachable(isReachable: Boolean) = Unit

    override fun shutdownPending(release: () -> Unit) {
        calls += "shutdown"
        release()
    }

    override fun capabilitiesChanged() {
        calls += "capabilities"
    }

    override fun missed() {
        calls += "missed"
    }

    override fun unavailable(capability: SystemCapability, cause: Throwable?) {
        calls += "unavailable:$capability"
    }
}
