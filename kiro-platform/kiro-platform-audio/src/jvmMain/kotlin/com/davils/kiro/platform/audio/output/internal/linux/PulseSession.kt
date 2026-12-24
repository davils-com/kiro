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

package com.davils.kiro.platform.audio.output.internal.linux

import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.delay
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.jvm.optionals.getOrDefault
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class PulseSession private constructor() {
    private val loop = Pulse.pointer("pa_threaded_mainloop_new")
    private val isClosed = AtomicBoolean()
    val context: MemorySegment

    init {
        check(loop.address() != 0L) { "The sound server lends no loop" }
        context = builtOn({ Pulse.run("pa_threaded_mainloop_free", loop) }) { contextOf(loop) }
        val _ = Pulse.integer("pa_context_connect", context, MemorySegment.NULL, 0, MemorySegment.NULL)
        val _ = Pulse.integer("pa_threaded_mainloop_start", loop)
    }

    fun <T> locked(block: () -> T): T {
        Pulse.run("pa_threaded_mainloop_lock", loop)
        try {
            return block()
        } finally {
            Pulse.run("pa_threaded_mainloop_unlock", loop)
        }
    }

    suspend fun awaitState(ready: Int, state: () -> Int) {
        var found = locked(state)
        while (found != ready) {
            check(found in 0..<ready) { "The sound server refused with state $found" }
            delay(WAIT)
            found = locked(state)
        }
    }

    fun forget(operation: MemorySegment) {
        if (operation.address() != 0L) Pulse.run("pa_operation_unref", operation)
    }

    inline fun <T> use(block: (PulseSession) -> T): T {
        try {
            return block(this)
        } finally {
            close()
        }
    }

    fun close() {
        if (!isClosed.compareAndSet(false, true)) return
        locked { Pulse.run("pa_context_disconnect", context) }
        Pulse.run("pa_threaded_mainloop_stop", loop)
        Pulse.run("pa_context_unref", context)
        Pulse.run("pa_threaded_mainloop_free", loop)
    }

    companion object {
        private const val READY: Int = 4
        private val WAIT: Duration = 5.milliseconds

        private fun contextOf(loop: MemorySegment): MemorySegment = Arena.ofConfined().use { arena ->
            val process = ProcessHandle.current().info()
            val command = process.command().getOrDefault("kiro")
            val api = Pulse.pointer("pa_threaded_mainloop_get_api", loop)
            val context = Pulse.pointer("pa_context_new", api, arena.allocateFrom(command.substringAfterLast('/')))
            check(context.address() != 0L) { "The sound server lends no context" }
            context
        }

        suspend fun open(): PulseSession {
            val session = PulseSession()
            builtOn(session::close) {
                session.awaitState(READY) { Pulse.integer("pa_context_get_state", session.context) }
            }
            return session
        }
    }
}
