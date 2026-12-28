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

package com.davils.kiro.application.addon.navigation.window.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.internal.OrderMark
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

internal class OpeningQueue(private val isSerial: () -> Boolean) {
    private val lanes: MutableStateFlow<Map<WindowKind<*>?, OpeningLane>> = MutableStateFlow(emptyMap())

    suspend fun run(kind: WindowKind<*>, open: suspend () -> WindowOpenResult): WindowOpenResult {
        val isReentrant = currentCoroutineContext()[Marker]?.queue === this
        val key = kind.takeUnless { isSerial() }
        val lane = joined(key = key, isReentrant = isReentrant)
            ?: return WindowOpenResult.Refused(NavigationResult.Busy)
        return try {
            lane.order.withLock { withContext(Marker(this)) { open() } }
        } finally {
            lanes.update { found -> found.changed(key = key, lane = found[key]?.left()) }
        }
    }

    override fun toString(): String = "OpeningQueue(lanes=${lanes.value.size})"

    private fun joined(key: WindowKind<*>?, isReentrant: Boolean): OpeningLane? {
        val fresh = OpeningLane()
        val before = lanes.getAndUpdate { found ->
            val joined = (found[key] ?: fresh).joined()
            found.takeIf { isReentrant || isFull(found = found, key = key) } ?: found.changed(key = key, lane = joined)
        }
        val lane = before[key] ?: fresh
        return lane.takeUnless { isReentrant || isFull(found = before, key = key) }
    }

    private fun isFull(found: Map<WindowKind<*>?, OpeningLane>, key: WindowKind<*>?): Boolean {
        val waiting = found.values.sumOf { lane -> lane.waiting }
        return key in found && waiting >= Limits.MAX_WAITING_OPENINGS
    }

    private fun Map<WindowKind<*>?, OpeningLane>.changed(
        key: WindowKind<*>?,
        lane: OpeningLane?,
    ): Map<WindowKind<*>?, OpeningLane> = lane?.let { found -> this + (key to found) } ?: (this - key)

    private class Marker(val queue: OpeningQueue) :
        AbstractCoroutineContextElement(Marker),
        OrderMark {
        companion object Key : CoroutineContext.Key<Marker>
    }
}
