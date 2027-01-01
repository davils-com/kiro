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

import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.process.ProcessOutput
import com.davils.kiro.platform.terminal.process.TerminalProcess
import com.davils.kiro.platform.terminal.process.internal.PendingBytes
import com.davils.kiro.platform.terminal.process.internal.ProgramNames
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.CompletableFuture
import kotlin.concurrent.thread
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val HANG_UP: Int = 1

private const val KILL: Int = 9

private const val QUESTION: Int = 0

private val GRACE = 2.seconds

private val STEP = 20.milliseconds

internal class PosixProcess(
    private val calls: PosixCalls,
    private val files: PosixFiles,
    private val process: Int,
    output: ProcessOutput,
) : TerminalProcess {
    private val pending = PendingBytes()
    private val code = CompletableFuture<Int>()
    private val ended = CompletableDeferred<Int>()

    override val id: Long = process.toLong()

    override val running: String?
        get() = files.foreground?.takeIf { group -> group != process }?.let(ProgramNames::of)

    init {
        val traffic = PosixTraffic(
            calls = calls,
            files = files,
            output = output,
            pending = pending,
            isEnded = code::isDone,
        )
        val _ = thread(name = "kide-terminal-$process", isDaemon = true) { work(traffic) }
        val _ = thread(name = "kide-terminal-end-$process", isDaemon = true) { await() }
    }

    override fun write(bytes: ByteArray): Boolean {
        val isTaken = !code.isDone && pending.add(bytes)
        if (isTaken) files.wake()
        return isTaken
    }

    override fun resize(size: TerminalSize) {
        files.resize(size)
    }

    override suspend fun end(): Int = ended.await()

    override suspend fun stop() {
        val groups = setOfNotNull(process, files.foreground)
        groups.forEach(::hangUp)
        val _ = withTimeoutOrNull(GRACE) { leave(groups) }
        groups.filter(::isAlive).forEach { group -> calls.signal(process = -group, number = KILL) }
        val _ = ended.await()
    }

    private suspend fun leave(groups: Set<Int>) {
        while (groups.any(::isAlive)) delay(STEP)
    }

    private fun hangUp(group: Int) {
        val _ = calls.signal(process = -group, number = HANG_UP)
        val _ = calls.signal(process = -group, number = calls.system.goOn)
    }

    private fun isAlive(group: Int): Boolean = calls.signal(process = -group, number = QUESTION)

    private fun work(traffic: PosixTraffic) {
        traffic.run()
        files.close()
        val _ = ended.complete(code.join())
    }

    private fun await() {
        val _ = code.complete(calls.await(process))
        files.wake()
    }
}
