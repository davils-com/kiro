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

package com.davils.kiro.platform.terminal.process.internal.windows

import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.process.ProcessOutput
import com.davils.kiro.platform.terminal.process.TerminalProcess
import com.davils.kiro.platform.terminal.process.internal.PendingBytes
import com.davils.kiro.platform.terminal.process.internal.ProgramNames
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout.JAVA_BYTE
import java.lang.foreign.ValueLayout.JAVA_INT
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Semaphore
import kotlin.concurrent.thread
import kotlin.time.Duration.Companion.seconds

private const val LARGEST: Long = 65_536

private const val LARGEST_WRITE: Int = 4_096

private val GRACE = 2.seconds

internal class WindowsProcess(
    private val calls: WindowsCalls,
    private val files: WindowsFiles,
    private val created: WindowsCreated,
    private val output: ProcessOutput,
) : TerminalProcess {
    private val pending = PendingBytes()
    private val waiting = Semaphore(0)
    private val code = CompletableFuture<Int>()
    private val ended = CompletableDeferred<Int>()

    override val id: Long = created.id.toLong()

    override val running: String? get() = ProgramNames.belowOf(id)

    init {
        val reader = thread(name = "kide-terminal-$id", isDaemon = true) { read() }
        val writer = thread(name = "kide-terminal-in-$id", isDaemon = true) { write() }
        val _ = thread(name = "kide-terminal-end-$id", isDaemon = true) { await(reader, writer) }
    }

    override fun write(bytes: ByteArray): Boolean {
        val isTaken = !code.isDone && pending.add(bytes)
        if (isTaken) waiting.release()
        return isTaken
    }

    override fun resize(size: TerminalSize) {
        files.resize(size)
    }

    override suspend fun end(): Int = ended.await()

    override suspend fun stop() {
        val _ = thread(name = "kide-terminal-stop-$id", isDaemon = true) { files.endConsole() }
        withTimeoutOrNull(GRACE) { ended.await() } ?: calls.endJob(files.job)
        val _ = ended.await()
    }

    private fun read() {
        Arena.ofConfined().use { arena ->
            val target = arena.allocate(LARGEST)
            val count = arena.allocate(JAVA_INT)
            do {
                val found = calls.read(file = files.output, target = target, count = count)
                val bytes = target.asSlice(0, found.coerceAtLeast(0).toLong()).toArray(JAVA_BYTE)
                if (found > 0) output.receive(bytes, found)
            } while (found >= 0)
        }
    }

    private fun write() {
        Arena.ofConfined().use { arena ->
            val source = arena.allocate(LARGEST_WRITE.toLong())
            val count = arena.allocate(JAVA_INT)
            while (!code.isDone) {
                waiting.acquire()
                do {
                    val bytes = pending.next(LARGEST_WRITE) ?: ByteArray(0)
                    source.copyFrom(MemorySegment.ofArray(bytes))
                    val part = source.asSlice(0, bytes.size.toLong())
                    val written = calls.write(file = files.input, source = part, count = count)
                    pending.drop(written.takeIf { number -> number >= 0 } ?: bytes.size)
                } while (bytes.isNotEmpty())
            }
        }
    }

    private fun await(reader: Thread, writer: Thread) {
        val found = calls.await(created.process)
        val _ = code.complete(found)
        waiting.release()
        files.endConsole()
        reader.join()
        calls.endJob(files.job)
        writer.join(GRACE.inWholeMilliseconds)
        calls.close(created.process)
        files.close()
        val _ = ended.complete(found)
    }
}
