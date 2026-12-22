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

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val longestWait: Duration = 60.seconds

internal class BusLink(
    private val sink: SystemSink,
    private val firstWait: Duration,
    private val connect: suspend () -> SystemBus?,
) {
    @Volatile
    var bus: SystemBus? = null
        private set

    @Volatile
    private var isClosed: Boolean = false

    suspend fun open(scope: CoroutineScope) {
        val opened = connect() ?: return
        bus = opened
        val _ = scope.launch { follow(opened) }
    }

    fun close() {
        isClosed = true
        bus?.close()
    }

    override fun toString(): String = "BusLink(isConnected=${bus != null})"

    private tailrec suspend fun follow(connected: SystemBus) {
        connected.awaitEnd()
        if (isClosed) return
        connected.close()
        sink.reachable(false)
        val next = reconnected(firstWait)
        bus = next
        if (isClosed) return next.close()
        sink.reachable(true)
        next.zone?.let(sink::zoneChanged)
        next.locale?.let(sink::localeChanged)
        follow(next)
    }

    private tailrec suspend fun reconnected(wait: Duration): SystemBus {
        delay(wait)
        return connect() ?: reconnected(minOf(a = wait * 2, b = longestWait))
    }
}
