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
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.channels.Channel
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.incrementAndFetch
import kotlin.time.Duration

private const val CAPACITY: Int = 256

@OptIn(ExperimentalAtomicApi::class)
internal class SignalSink(private val shuttingDown: (() -> Unit) -> Unit = { release -> release() }) : SystemSink {
    private val dropped: AtomicInt = AtomicInt(0)

    val signals: Channel<Signal> = Channel(CAPACITY, onUndeliveredElement = ::letGo)

    val droppedCount: Int get() = dropped.load()

    fun send(signal: Signal) {
        if (signals.trySend(signal).isSuccess) return
        missed()
        letGo(signal)
    }

    override fun suspending(deadline: Duration?, release: () -> Unit) = send(Signal.Suspending(deadline, release))

    override fun resumed() = send(Signal.Resumed)

    override fun locked(isLocked: Boolean) = send(Signal.Locked(isLocked))

    override fun active(isActive: Boolean) = send(Signal.Active(isActive))

    override fun connectivity(connectivity: Connectivity, isMetered: Boolean?) =
        send(Signal.Network(connectivity, isMetered))

    override fun clockChanged() = send(Signal.ClockChanged)

    override fun zoneChanged(id: String) = send(Signal.Zone(id))

    override fun localeChanged(reading: LocaleReading) = send(Signal.Locale(reading))

    override fun shutdownPending(release: () -> Unit) = send(Signal.Shutdown(release))

    override fun reachable(isReachable: Boolean) = send(Signal.Source(isReachable))

    override fun capabilitiesChanged() = send(Signal.Capabilities)

    override fun unavailable(capability: SystemCapability, cause: Throwable?) =
        send(Signal.Unavailable(capability, cause))

    override fun missed() {
        val _ = dropped.incrementAndFetch()
    }

    fun close() {
        signals.cancel()
    }

    override fun toString(): String = "SignalSink(dropped=$droppedCount)"

    private fun letGo(signal: Signal) {
        val release = signal.release ?: return
        val _ = isolated {
            if (signal is Signal.Shutdown) return@isolated shuttingDown(release)
            release()
        }
    }
}
