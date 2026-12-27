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

package com.davils.kiro.application.addon.instance.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.core.activation.Activations
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class Leadership(
    private val context: AddonContext,
    private val platform: InstancePlatform,
    private val installation: Installation,
    private val admission: Admission,
    private val bounds: Bounds,
    private val telemetry: InstanceTelemetry,
    activations: Activations,
) {
    private val readiness: Readiness = Readiness(context.shutdown)
    private val deliveries: Deliveries = Deliveries(activations, telemetry)
    private val ending: Ending = Ending(installation)
    private val door: MutableStateFlow<Door?> = MutableStateFlow(null)
    private val seat: MutableStateFlow<Seat.Held?> = MutableStateFlow(null)
    private var delivering: Job? = null
    private var watching: Job? = null

    suspend fun take(held: Seat.Held) {
        seat.value = held
        ending.clear()
        watching = context.scope.launch {
            readiness.awaitEnding()
            withContext(NonCancellable) { end() }
        }
    }

    suspend fun isServing(): Boolean {
        val identity = Identity(installation)
        val id = identity.ensure(context.entropy)
        val name = id?.let { found -> Identity.nameOf(host = context.host.name, id = found) }
        val opened = name?.let { found ->
            withContext(NonCancellable) { platform.courier.listen(found, Limits.MAX_FRAME_BYTES) }
        }
        if (opened == null) {
            telemetry.unbound("bind".takeIf { _ -> id != null } ?: "identity")
            return false
        }
        serve(opened)
        return true
    }

    fun running() {
        readiness.running()
    }

    suspend fun close() {
        if (!readiness.isEnding) watching?.cancel()
        withContext(NonCancellable) {
            shut()
            watching?.join()
        }
        deliveries.close()
        delivering?.join()
    }

    suspend fun release() {
        val held = seat.getAndUpdate { null }
        withContext(NonCancellable) { held?.run { release() } }
    }

    private fun serve(listener: Listener) {
        val reception = Reception(
            admission = admission,
            bounds = bounds,
            bucket = TokenBucket(bounds.forwardsPerSecond, context.timeSource),
            readiness = readiness,
            deliveries = deliveries,
            telemetry = telemetry,
        )
        delivering = context.scope.launch { deliveries.run() }
        val serving = context.scope.launch { Doorway(listener, reception, telemetry).run() }
        door.value = Door(listener, serving)
    }

    private suspend fun end() {
        shut()
        ending.announce()
    }

    private suspend fun shut() {
        val open = door.getAndUpdate { null } ?: return
        open.serving.cancelAndJoin()
        open.listener.close()
    }

    private class Door(val listener: Listener, val serving: Job)
}
