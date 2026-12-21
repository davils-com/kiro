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

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

private const val RIGHTS: Int = 1

private const val FD: Long = 4

private const val UNSIGNED: Long = 0xFFFF_FFFFL

internal object ControlMessages {
    const val MAX_FDS: Int = 253

    fun space(layout: SocketLayout, count: Int): Long = layout.controlHeader + aligned(layout, count * FD)

    fun write(layout: SocketLayout, control: MemorySegment, fds: IntArray) {
        control.fill(0)
        val length = layout.controlHeader + fds.size * FD
        writeLength(layout = layout, control = control, offset = 0, length = length)
        val levelOffset = layout.lengthSize
        control.set(ValueLayout.JAVA_INT_UNALIGNED, levelOffset, layout.socketLevel)
        control.set(ValueLayout.JAVA_INT_UNALIGNED, levelOffset + Int.SIZE_BYTES, RIGHTS)
        fds.forEachIndexed { index, fd ->
            control.set(ValueLayout.JAVA_INT_UNALIGNED, layout.controlHeader + index * FD, fd)
        }
    }

    fun read(layout: SocketLayout, control: MemorySegment, length: Long): IntArray {
        val fds = mutableListOf<Int>()
        val offsets = generateSequence(0L) { offset ->
            next(layout = layout, control = control, length = length, offset = offset, fds = fds)
        }
        val _ = offsets.last()
        return fds.toIntArray()
    }

    private fun next(
        layout: SocketLayout,
        control: MemorySegment,
        length: Long,
        offset: Long,
        fds: MutableList<Int>,
    ): Long? {
        if (offset + layout.controlHeader > length) return null
        val size = readLength(layout, control, offset)
        val isInside = size >= layout.controlHeader && offset + size <= length
        if (!isInside) throw DbusException("The ancillary data of a socket is broken")
        val levelOffset = offset + layout.lengthSize
        val level = control.get(ValueLayout.JAVA_INT_UNALIGNED, levelOffset)
        val type = control.get(ValueLayout.JAVA_INT_UNALIGNED, levelOffset + Int.SIZE_BYTES)
        val count = ((size - layout.controlHeader) / FD).toInt()
        if (level == layout.socketLevel && type == RIGHTS) {
            if (fds.size + count > MAX_FDS) throw DbusException("A socket passed too many descriptors")
            repeat(count) { index ->
                fds += control.get(ValueLayout.JAVA_INT_UNALIGNED, offset + layout.controlHeader + index * FD)
            }
        }
        return offset + aligned(layout, size)
    }

    private fun aligned(layout: SocketLayout, size: Long): Long =
        (size + layout.controlAlignment - 1) / layout.controlAlignment * layout.controlAlignment

    private fun readLength(layout: SocketLayout, control: MemorySegment, offset: Long): Long {
        if (layout.isLong) return control.get(ValueLayout.JAVA_LONG_UNALIGNED, offset)
        return control.get(ValueLayout.JAVA_INT_UNALIGNED, offset).toLong() and UNSIGNED
    }

    private fun writeLength(layout: SocketLayout, control: MemorySegment, offset: Long, length: Long) {
        if (layout.isLong) return control.set(ValueLayout.JAVA_LONG_UNALIGNED, offset, length)
        control.set(ValueLayout.JAVA_INT_UNALIGNED, offset, length.toInt())
    }
}
