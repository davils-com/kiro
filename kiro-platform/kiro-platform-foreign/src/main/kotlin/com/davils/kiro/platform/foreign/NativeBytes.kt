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

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.lang.foreign.MemorySegment
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

/**
 * Bytes native code asks for with a call back, such as those of a sound or a video a codec of the operating system
 * reads. Native code knows them by their [handle], which is a number and never an address of memory.
 *
 * Native code cannot be cancelled, but it ends without bytes. So it gets none any more once these bytes are closed,
 * some seconds after the caller of [serve] was cancelled, and when it worked for half a minute without a result. The
 * time it waits for the source does not count.
 *
 * @property size how many bytes there are.
 * @param clock measures how long native code works.
 * @param dispatcher runs the source, never native code.
 * @param reading puts bytes from a position into an array and returns how many, or `-1` at the end.
 * @since 1.0.0
 */
@DavilsInternal
public class NativeBytes(
    public val size: Long,
    private val clock: TimeSource = TimeSource.Monotonic,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val reading: suspend (at: Long, into: ByteArray, offset: Int, length: Int) -> Int,
) {
    private val id = ids.incrementAndGet()
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val work = WorkClock(clock)
    private var block: NativeBlock? = null

    @Volatile
    private var turn: NativeTurn? = null

    /**
     * Where the last reading failed, or `null` while every one gave its bytes.
     *
     * @since 1.0.0
     */
    @Volatile
    public var lostAt: Long? = null
        private set

    /**
     * The pointer native code passes back.
     *
     * @since 1.0.0
     */
    public val handle: MemorySegment = MemorySegment.ofAddress(id)

    /**
     * Whether the native code [serve] runs worked for too long. What waits for its result gives up then.
     *
     * @since 1.0.0
     */
    public val isOverdue: Boolean get() = turn?.isOverdue == true

    init {
        open[id] = this
    }

    /**
     * Runs native code that reads these bytes on a thread that is kept for native code, so that the threads that
     * read the source stay free.
     *
     * @param T the type of what is made.
     * @param release takes back what was made for a caller that was cancelled meanwhile.
     * @param block the calls of native code.
     * @return what the block returned or threw.
     * @since 1.0.0
     */
    public suspend fun <T> serve(release: (T) -> Unit = {}, block: suspend () -> T): Result<T> {
        var made: Result<T>? = null
        var isTaken = false
        turn = NativeTurn(caller = currentCoroutineContext().job, work = work, clock = clock)
        try {
            withContext(threads) { made = attempted { block() } }
            isTaken = true
        } finally {
            turn = null
            if (!isTaken) made?.onSuccess { lost -> isolated { release(lost) } }
        }
        return checkNotNull(made) { "Native code made nothing" }
    }

    /**
     * Reads bytes and waits for them. A reading that throws leaves its place in [lostAt].
     *
     * @param at the position of the first byte.
     * @param into the memory to fill as far as the bytes reach.
     * @return how many bytes were read, `0` at the end, or `-1` when there are none for native code any more.
     * @since 1.0.0
     */
    @Synchronized
    public fun read(at: Long, into: MemorySegment): Int {
        val end = minOf(a = at + minOf(a = into.byteSize(), b = LARGEST), b = size)
        var place = at
        while (place < end) {
            val found = blockAt(place) ?: return LOST
            val count = found.copy(from = place, into = into, offset = place - at, length = end - place)
            if (count == 0) break
            place += count
        }
        return (place - at).toInt()
    }

    private fun blockAt(position: Long): NativeBlock? {
        val asking = turn
        val isRefused = position < 0L || asking?.isOverdue == true
        if (isRefused || isLeft(asking)) return null
        val start = NativeBlock.startOf(position)
        val known = block?.takeIf { found -> found.start == start }
        return known ?: fetched(start = start, position = position, asking = asking)
    }

    private fun fetched(start: Long, position: Long, asking: NativeTurn?): NativeBlock? {
        block = null
        val reading = scope.async { NativeBlock(start = start, bytes = filled(start)) }
        val arrived = isolated {
            try {
                work.waiting { runBlocking { arrived(reading, asking) } }
            } finally {
                reading.cancel()
            }
        }
        if (arrived.isFailure && scope.isActive) lostAt = position
        block = arrived.getOrNull()
        return block
    }

    private fun isLeft(asking: NativeTurn?): Boolean = !scope.isActive || asking?.isAbandoned == true

    private suspend fun arrived(reading: Deferred<NativeBlock>, asking: NativeTurn?): NativeBlock? {
        while (!reading.isCompleted) {
            if (isLeft(asking)) return null
            val _ = withTimeoutOrNull(GLANCE) { reading.join() }
        }
        return reading.await()
    }

    private suspend fun filled(start: Long): ByteArray {
        val bytes = ByteArray(minOf(a = NativeBlock.SIZE.toLong(), b = size - start).toInt())
        var count = 0
        var read = 1
        while (count < bytes.size && read > 0) {
            read = reading(start + count, bytes, count, bytes.size - count)
            check(read <= bytes.size - count) { "The source gave more bytes than there was room for" }
            if (read > 0) count += read
        }
        return bytes.takeIf { count == bytes.size } ?: bytes.copyOf(count)
    }

    /**
     * Forgets the bytes. Native code that still asks for them or waits for them gets none.
     *
     * @since 1.0.0
     */
    public fun close() {
        val _ = open.remove(id)
        scope.cancel()
    }

    /**
     * Finds the bytes of a handle.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val LARGEST: Long = 1L shl 24
        private const val LOST: Int = -1
        private const val THREADS: Int = 32
        private val GLANCE: Duration = 100.milliseconds

        private val ids: AtomicLong = AtomicLong()
        private val open: MutableMap<Long, NativeBytes> = ConcurrentHashMap()
        private val threads: CoroutineDispatcher = threadsOf()

        private fun threadsOf(all: CoroutineDispatcher = Dispatchers.IO): CoroutineDispatcher =
            all.limitedParallelism(parallelism = THREADS, name = "kiro-native")

        /**
         * Finds the bytes of a handle.
         *
         * @param handle what native code passed back.
         * @return the bytes, or `null` once they are closed.
         * @since 1.0.0
         */
        public fun of(handle: MemorySegment): NativeBytes? = open[handle.address()]
    }
}
