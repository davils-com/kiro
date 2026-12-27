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
import com.davils.kiro.application.addon.system.SystemCapability
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val NONE: String = "none"

internal class RecordingSink(private val isReleasing: Boolean = true) : SystemSink {
    private val recorded: MutableList<String> = CopyOnWriteArrayList()

    val releases: MutableList<() -> Unit> = CopyOnWriteArrayList()

    val calls: List<String> get() = recorded.toList()

    suspend fun awaitCall(call: String) {
        withTimeout(10.seconds) { while (call !in recorded) delay(10.milliseconds) }
    }

    override fun suspending(deadline: Duration?, release: () -> Unit) {
        recorded += "suspending:${deadline ?: NONE}"
        keep(release)
    }

    override fun resumed() {
        recorded += "resumed"
    }

    override fun locked(isLocked: Boolean) {
        recorded += "locked:$isLocked"
    }

    override fun active(isActive: Boolean) {
        recorded += "active:$isActive"
    }

    override fun connectivity(connectivity: Connectivity, isMetered: Boolean?) {
        recorded += "connectivity:$connectivity:${isMetered ?: NONE}"
    }

    override fun clockChanged() {
        recorded += "clock"
    }

    override fun zoneChanged(id: String) {
        recorded += "zone:$id"
    }

    override fun localeChanged(reading: LocaleReading) {
        recorded += "locale:${reading.languages}:${reading.region ?: NONE}"
    }

    override fun reachable(isReachable: Boolean) {
        recorded += "reachable:$isReachable"
    }

    override fun shutdownPending(release: () -> Unit) {
        recorded += "shutdown"
        keep(release)
    }

    override fun capabilitiesChanged() {
        recorded += "capabilities"
    }

    override fun missed() {
        recorded += "missed"
    }

    override fun unavailable(capability: SystemCapability, cause: Throwable?) {
        recorded += "unavailable:$capability"
    }

    suspend fun awaitCall(call: String, count: Int) {
        withTimeout(10.seconds) { while (recorded.count { found -> found == call } < count) delay(10.milliseconds) }
    }

    override fun toString(): String = "RecordingSink(calls=${recorded.size})"

    private fun keep(release: () -> Unit) {
        if (isReleasing) return release()
        releases += release
    }
}
