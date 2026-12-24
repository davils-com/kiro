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
import java.lang.foreign.MemorySegment

@DavilsPlatformBinding
internal class SharedPixels private constructor(private val memory: MemorySegment, override val size: Long) :
    PixelSource {
    override val address: Long get() = memory.address()

    override fun close() {
        val _ = LinuxLibrary.integer("munmap", memory, size)
    }

    companion object {
        private const val READ: Int = 1
        private const val SHARED: Int = 1
        private const val CLOSE_ON_EXEC: Int = 0x0008_0000
        private const val NOT_WAITING: Int = 0x0800
        private const val GET_SEALS: Int = 1_034
        private const val SHRINK: Int = 2
        private const val END: Int = 2
        private const val FAILED: Long = -1

        fun open(process: Long, descriptor: Int, size: Long): PixelSource? {
            val file = LinuxLibrary.named("/proc/$process/fd/$descriptor") { path ->
                LinuxLibrary.integer("open", path, CLOSE_ON_EXEC or NOT_WAITING)
            }
            if (file < 0) return null
            val memory = MemorySegment.NULL.takeUnless { isSteady(file = file, size = size) }
                ?: LinuxLibrary.pointer("mmap", MemorySegment.NULL, size, READ, SHARED, file, 0L)
            val _ = LinuxLibrary.integer("close", file)
            val isMapped = memory.address() != 0L && memory.address() != FAILED
            return SharedPixels(memory = memory, size = size).takeIf { isMapped }
        }

        private fun isSteady(file: Int, size: Long): Boolean {
            val seals = LinuxLibrary.integer("fcntl", file, GET_SEALS, 0)
            val length = LinuxLibrary.long("lseek", file, 0L, END)
            return seals > 0 && seals and SHRINK != 0 && size > 0 && size <= length
        }
    }
}
