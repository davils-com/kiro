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

package com.davils.kiro.platform.terminal.process.internal.posix

import com.davils.kiro.platform.terminal.process.ProcessOutput
import com.davils.kiro.platform.terminal.process.internal.PendingBytes
import com.davils.kiro.platform.terminal.process.internal.foreign.NativeError
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout.JAVA_BYTE
import java.lang.foreign.ValueLayout.JAVA_INT
import java.lang.foreign.ValueLayout.JAVA_SHORT
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

private const val LARGEST: Long = 65_536

private const val LARGEST_WRITE: Int = 4_096

private const val PLACE_BYTES: Long = 8

private const val WANTED: Long = 4

private const val FOUND: Long = 6

private const val READABLE: Int = 1

private const val WRITABLE: Int = 4

private const val QUIET_MILLIS: Int = 50

private const val FOREVER: Int = -1

private val LAST_WORDS = 500.milliseconds

internal class PosixTraffic(
    private val calls: PosixCalls,
    private val files: PosixFiles,
    private val output: ProcessOutput,
    private val pending: PendingBytes,
    private val isEnded: () -> Boolean,
) {
    private var endedAt: TimeSource.Monotonic.ValueTimeMark? = null

    fun run() {
        Arena.ofConfined().use { arena ->
            val places = arena.allocate(PLACE_BYTES * 2, PLACE_BYTES)
            places.set(JAVA_INT, 0, files.master)
            places.set(JAVA_INT, PLACE_BYTES, files.waking)
            val turn = Turn(target = arena.allocate(LARGEST), error = NativeError(arena), places = places)
            do {
                val isGoingOn = isGoingOn(turn)
            } while (isGoingOn)
        }
    }

    private fun isGoingOn(turn: Turn): Boolean {
        val isLast = isEnded()
        val wanted = READABLE + (WRITABLE.takeUnless { isLast || pending.isEmpty } ?: 0)
        turn.places.set(JAVA_SHORT, WANTED, wanted.toShort())
        turn.places.set(JAVA_SHORT, PLACE_BYTES + WANTED, READABLE.toShort())
        val millis = QUIET_MILLIS.takeIf { isLast } ?: FOREVER
        val count = calls.poll(places = turn.places, count = 2, millis = millis)
        if (isLast && (count == 0 || isLate())) return false
        if (turn.found(1) != 0) files.calm(turn.target, turn.error)
        val found = turn.found(0)
        if (found and WRITABLE != 0) write(turn)
        return found and WRITABLE.inv() == 0 || isRead(turn)
    }

    private fun isLate(): Boolean {
        val since = endedAt ?: TimeSource.Monotonic.markNow().also { now -> endedAt = now }
        return since.elapsedNow() > LAST_WORDS
    }

    private fun isRead(turn: Turn): Boolean = when (val read = files.read(turn.target, turn.error)) {
        is PosixTransfer.Moved -> {
            val bytes = turn.target.asSlice(0, read.count.toLong()).toArray(JAVA_BYTE)
            output.receive(bytes, read.count)
            true
        }

        PosixTransfer.Later -> {
            true
        }

        PosixTransfer.Ended -> {
            false
        }
    }

    private fun write(turn: Turn) {
        val bytes = pending.next(LARGEST_WRITE) ?: return
        val source = turn.target.asSlice(0, bytes.size.toLong())
        source.copyFrom(MemorySegment.ofArray(bytes))
        when (val written = files.write(source, turn.error)) {
            is PosixTransfer.Moved -> pending.drop(written.count)
            PosixTransfer.Later -> Unit
            PosixTransfer.Ended -> pending.drop(bytes.size)
        }
    }

    private class Turn(val target: MemorySegment, val error: NativeError, val places: MemorySegment) {
        fun found(index: Int): Int = places.get(JAVA_SHORT, index * PLACE_BYTES + FOUND).toInt()
    }
}
