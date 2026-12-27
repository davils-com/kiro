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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.remote.RemoteLink
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.io.DataInputStream
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

@DavilsPlatformBinding
internal class HelperProcess(private val process: Process) : RemoteLink {
    private val input = DataInputStream(process.inputStream)
    private val output = process.outputStream
    private val words = HelperWords(process.errorStream)
    private val open = AtomicBoolean(true)

    override val problem: WebFailure
        get() {
            val isOver = process.waitFor(PATIENCE, TimeUnit.SECONDS)
            return HelperEnd.of(code = process.takeIf { isOver }?.exitValue(), said = words.said())
        }

    override fun send(message: ByteArray) {
        output.write(message)
        output.flush()
    }

    override fun receive(): ByteArray? {
        val size = Integer.reverseBytes(input.readInt())
        check(size in 1..LARGEST) { "The helper process sent $size bytes" }
        return input.readNBytes(size).takeIf { bytes -> bytes.size == size }
    }

    override fun close() {
        if (!open.compareAndSet(true, false)) return
        val handle = process.toHandle()
        val _ = handle.destroy()
        val end = process.onExit().completeOnTimeout(process, PATIENCE, TimeUnit.SECONDS)
        val _ = end.thenRun { val _ = handle.destroyForcibly() }
    }

    private companion object {
        const val LARGEST: Int = 4_194_304 + 64
        const val PATIENCE: Long = 2
    }
}
