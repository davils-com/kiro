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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.linux

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val REALTIME: Int = 0

private const val CLOSE_ON_EXEC: Int = 0x0008_0000

private const val NON_BLOCKING: Int = 0x0000_0800

private const val ABSOLUTE: Int = 1

private const val CANCEL_ON_SET: Int = 2

private const val SPEC_SIZE: Long = 32

private const val VALUE_SECONDS: Long = 16

private const val FAR_FUTURE: Long = 4_294_967_294

private const val POLL_SIZE: Long = 8

private const val FDS: Long = 2

private const val READABLE: Short = 1

private const val TIMER_EVENTS: Long = 6

private const val WAKE_EVENTS: Long = 14

private const val FOREVER: Int = -1

private const val CANCELED: Int = 125

/**
 * [LinuxSystem] through the C library: `timerfd_create`, `timerfd_settime`, `eventfd`, `poll`, `read` and `write`.
 *
 * @param timeout how long [AutoCloseable.close] waits for the thread of a watch.
 * @param isNativeAllowed whether native code may run, [Foreign.isAllowed] unless a test of the real system says so.
 * @constructor Binds the functions; nothing is loaded before the first call.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class TimerFdSystem(
    private val timeout: Duration = 5.seconds,
    private val isNativeAllowed: Boolean = Foreign.isAllowed,
) : LinuxSystem {
    private val lookup: SymbolLookup by lazy { Linker.nativeLinker().defaultLookup() }

    @Suppress("MissingUseCall")
    override fun followClock(listener: () -> Unit): AutoCloseable? {
        if (!isNativeAllowed) return null
        val timer = Foreign.integer(function("timerfd_create"), listOf(REALTIME, CLOSE_ON_EXEC or NON_BLOCKING))
        val wake = Foreign.integer(function("eventfd"), listOf(0, CLOSE_ON_EXEC or NON_BLOCKING))
        val isArmed = timer >= 0 && wake >= 0 && arm(timer)
        if (!isArmed) closed(timer, wake)
        return listener.takeIf { isArmed }?.let { found -> ClockWatch(timer = timer, wake = wake, listener = found) }
    }

    override fun toString(): String = "TimerFdSystem"

    private fun arm(timer: Int): Boolean = Arena.ofConfined().use { arena ->
        val spec = arena.allocate(SPEC_SIZE, Long.SIZE_BYTES.toLong())
        spec.set(ValueLayout.JAVA_LONG, VALUE_SECONDS, FAR_FUTURE)
        val arguments = listOf(timer, ABSOLUTE or CANCEL_ON_SET, spec, MemorySegment.NULL)
        Foreign.integer(function("timerfd_settime"), arguments) == 0
    }

    private fun closed(vararg fds: Int) {
        val open = fds.filter { fd -> fd >= 0 }
        open.forEach { fd -> val _ = Foreign.integer(function("close"), listOf(fd)) }
    }

    private fun function(name: String): MemorySegment = lookup.find(name).orElseThrow()

    @DavilsPlatformBinding
    private inner class ClockWatch(
        private val timer: Int,
        private val wake: Int,
        private val listener: () -> Unit,
    ) : AutoCloseable {
        private val isClosed: AtomicBoolean = AtomicBoolean(false)
        private val thread: Thread = Thread(::watch, "kiro-clock-watch").apply {
            isDaemon = true
            start()
        }

        override fun close() {
            if (!isClosed.compareAndSet(false, true)) return
            Arena.ofConfined().use { arena ->
                val one = arena.allocateFrom(ValueLayout.JAVA_LONG, 1L)
                val _ = Foreign.long(function("write"), listOf(wake, one, Long.SIZE_BYTES.toLong()))
            }
            thread.join(timeout.inWholeMilliseconds)
            if (!thread.isAlive) closed(timer, wake)
        }

        override fun toString(): String = "ClockWatch(isClosed=${isClosed.get()})"

        private fun watch() {
            Arena.ofConfined().use { arena ->
                val polls = arena.allocate(POLL_SIZE * FDS, Int.SIZE_BYTES.toLong())
                polls.set(ValueLayout.JAVA_INT, 0, timer)
                polls.set(ValueLayout.JAVA_SHORT, Int.SIZE_BYTES.toLong(), READABLE)
                polls.set(ValueLayout.JAVA_INT, POLL_SIZE, wake)
                polls.set(ValueLayout.JAVA_SHORT, POLL_SIZE + Int.SIZE_BYTES, READABLE)
                val expirations = arena.allocate(ValueLayout.JAVA_LONG)
                while (!isClosed.get()) step(polls, expirations)
            }
        }

        private fun step(polls: MemorySegment, expirations: MemorySegment) {
            val ready = Foreign.integer(function("poll"), listOf(polls, FDS, FOREVER))
            val isWoken = polls.get(ValueLayout.JAVA_SHORT, WAKE_EVENTS) != 0.toShort()
            val isTimer = polls.get(ValueLayout.JAVA_SHORT, TIMER_EVENTS) != 0.toShort()
            if (ready <= 0 || isWoken || !isTimer) return
            val read = Foreign.checked(function("read"), listOf(timer, expirations, Long.SIZE_BYTES.toLong()))
            if (read.value < 0 && read.error == CANCELED) {
                val _ = isolated { listener() }
                val _ = arm(timer)
            }
            if (read.value > 0) {
                val _ = arm(timer)
            }
        }
    }
}
