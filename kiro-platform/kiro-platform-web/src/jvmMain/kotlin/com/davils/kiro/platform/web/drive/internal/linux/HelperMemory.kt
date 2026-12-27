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

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.io.InputStream
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment

@DavilsPlatformBinding
internal object HelperMemory {
    private const val NAME: String = "kiro-web-view"
    private const val CLOSE_ON_EXEC: Int = 1
    private const val SEALABLE: Int = 2
    private const val EXECUTABLE: Int = 16
    private const val RUNNABLE: Int = 1
    private const val ADD_SEALS: Int = 1_033
    private const val EVERY_SEAL: Int = 15

    private var own: String? = null

    val isPresent: Boolean get() = isPacked() || beside() != null

    @Synchronized
    fun path(): String? {
        own = own ?: contentOf()?.let(::kept)
        return own ?: beside()
    }

    private fun beside(): String? = HelperBinary.pathsOf().firstOrNull { path ->
        LinuxLibrary.named(path) { name -> LinuxLibrary.integer("access", name, RUNNABLE) } == 0
    }

    private fun isPacked(): Boolean = HelperMemory::class.java.getResource(HelperBinary.resourceOf()) != null

    private fun contentOf(): ByteArray? {
        val stream = HelperMemory::class.java.getResourceAsStream(HelperBinary.resourceOf())
        return stream?.use(InputStream::readAllBytes)
    }

    private fun kept(content: ByteArray): String? {
        val descriptor = LinuxLibrary.named(NAME) { name ->
            val modern = LinuxLibrary.integer("memfd_create", name, CLOSE_ON_EXEC or SEALABLE or EXECUTABLE)
            modern.takeIf { number -> number >= 0 }
                ?: LinuxLibrary.integer("memfd_create", name, CLOSE_ON_EXEC or SEALABLE)
        }
        val isWritten = descriptor >= 0 && write(descriptor = descriptor, content = content)
        val isSealed = isWritten && LinuxLibrary.integer("fcntl", descriptor, ADD_SEALS, EVERY_SEAL) == 0
        val process = ProcessHandle.current().pid()
        return "/proc/$process/fd/$descriptor".takeIf { isSealed }
    }

    private fun write(descriptor: Int, content: ByteArray): Boolean = Arena.ofConfined().use { arena ->
        val copy = arena.allocate(content.size.toLong()).copyFrom(MemorySegment.ofArray(content))
        val steps = generateSequence(0L) { done -> next(descriptor = descriptor, content = copy, done = done) }
        steps.last() == copy.byteSize()
    }

    private fun next(descriptor: Int, content: MemorySegment, done: Long): Long? {
        val rest = content.asSlice(done)
        if (rest.byteSize() == 0L) return null
        val count = LinuxLibrary.long("write", descriptor, rest, rest.byteSize())
        return (done + count).takeIf { count > 0 }
    }
}
