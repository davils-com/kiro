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

import com.davils.kiro.application.addon.instance.ForwardRejection
import com.davils.kiro.application.addon.instance.Limits
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Semaphore
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private val BACKOFF: Duration = 100.milliseconds

internal class Doorway(
    private val listener: Listener,
    private val reception: Reception,
    private val telemetry: InstanceTelemetry,
) {
    suspend fun run() {
        val slots = Semaphore(Limits.MAX_CONNECTIONS)
        supervisorScope {
            var isOpen = true
            while (isOpen) {
                slots.acquire()
                isOpen = admitted(scope = this, arrival = listener.accept(), slots = slots)
            }
        }
    }

    private suspend fun admitted(scope: CoroutineScope, arrival: Arrival, slots: Semaphore): Boolean = when (arrival) {
        is Arrival.Connected -> {
            val _ = scope.launch {
                try {
                    reception.serve(arrival.link)
                } finally {
                    slots.release()
                }
            }
            true
        }

        Arrival.Foreign -> {
            slots.release()
            telemetry.rejected(ForwardRejection.ForeignPeer)
            true
        }

        Arrival.Failed -> {
            slots.release()
            delay(BACKOFF)
            true
        }

        Arrival.Closed -> {
            slots.release()
            false
        }
    }
}
