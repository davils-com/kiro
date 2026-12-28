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

package com.davils.kiro.ui.window.frame.linux.internal

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.awt.Toolkit
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val LIBRARY: String = "libX11.so.6"

private const val TOOLKIT: String = "sun.awt.X11.XToolkit"

private const val WAYLAND: String = "WAYLAND_DISPLAY"

private const val SUPPORTED: String = "_NET_SUPPORTED"

private const val MOVE_RESIZE: String = "_NET_WM_MOVERESIZE"

private const val ATOM_TYPE: Long = 4L

private const val MOST_ATOMS: Long = 1_024L

private const val CLIENT_MESSAGE: Int = 33

private const val WINDOW_MANAGER_MASK: Long = 0x180000L

private const val EVENT_BYTES: Long = 192L

private const val WINDOW_OFFSET: Long = 32L

private const val TYPE_OFFSET: Long = 40L

private const val FORMAT_OFFSET: Long = 48L

private const val DATA_OFFSET: Long = 56L

private const val LONG_FORMAT: Int = 32

private const val PRIMARY_BUTTON: Long = 1L

private const val FROM_APPLICATION: Long = 1L

@DavilsPlatformBinding
internal object X11WindowManager {
    private val library: SymbolLookup by lazy { Foreign.library(LIBRARY) }

    private val display: MemorySegment by lazy {
        Foreign.pointer(function("XOpenDisplay"), listOf(MemorySegment.NULL))
    }

    private val root: Long by lazy { Foreign.long(function("XDefaultRootWindow"), listOf(display)) }

    val isPresent: Boolean by lazy { isXWayland() && isolated { isMoveResizeSupported() }.getOrDefault(false) }

    fun grip(window: Long, direction: Long) {
        Arena.ofConfined().use { arena ->
            val [x, y] = pointer(arena)
            val event = arena.allocate(EVENT_BYTES, Long.SIZE_BYTES.toLong())
            event.set(ValueLayout.JAVA_INT, 0L, CLIENT_MESSAGE)
            event.set(ValueLayout.JAVA_LONG, WINDOW_OFFSET, window)
            event.set(ValueLayout.JAVA_LONG, TYPE_OFFSET, atom(arena, MOVE_RESIZE))
            event.set(ValueLayout.JAVA_INT, FORMAT_OFFSET, LONG_FORMAT)
            val data = listOf(x.toLong(), y.toLong(), direction, PRIMARY_BUTTON, FROM_APPLICATION)
            data.forEachIndexed { index, value ->
                event.set(ValueLayout.JAVA_LONG, DATA_OFFSET + index * Long.SIZE_BYTES, value)
            }
            val _ = Foreign.integer(function("XSendEvent"), listOf(display, root, 0, WINDOW_MANAGER_MASK, event))
            val _ = Foreign.integer(function("XFlush"), listOf(display))
        }
    }

    private fun isXWayland(): Boolean {
        val isX11 = Toolkit.getDefaultToolkit().javaClass.name == TOOLKIT
        return isX11 && Foreign.isAllowed && !System.getenv(WAYLAND).isNullOrEmpty()
    }

    private fun isMoveResizeSupported(): Boolean {
        if (display.address() == 0L) return false
        return Arena.ofConfined().use { arena -> atom(arena, MOVE_RESIZE) in supported(arena) }
    }

    private fun supported(arena: Arena): List<Long> {
        val type = arena.allocate(ValueLayout.JAVA_LONG)
        val format = arena.allocate(ValueLayout.JAVA_INT)
        val count = arena.allocate(ValueLayout.JAVA_LONG)
        val rest = arena.allocate(ValueLayout.JAVA_LONG)
        val found = arena.allocate(ValueLayout.ADDRESS)
        val question = listOf(display, root, atom(arena, SUPPORTED), 0L, MOST_ATOMS, 0, ATOM_TYPE)
        val answer = listOf(type, format, count, rest, found)
        val _ = Foreign.integer(function("XGetWindowProperty"), question + answer)
        val address = found.get(ValueLayout.ADDRESS, 0L)
        if (address.address() == 0L) return emptyList()
        val length = count.get(ValueLayout.JAVA_LONG, 0L).coerceIn(minimumValue = 0L, maximumValue = MOST_ATOMS)
        val atoms = address.reinterpret(length * Long.SIZE_BYTES).toArray(ValueLayout.JAVA_LONG)
        val _ = Foreign.integer(function("XFree"), listOf(address))
        return atoms.toList()
    }

    private fun pointer(arena: Arena): Pair<Int, Int> {
        val x = arena.allocate(ValueLayout.JAVA_INT)
        val y = arena.allocate(ValueLayout.JAVA_INT)
        val windows = List(2) { arena.allocate(ValueLayout.JAVA_LONG) }
        val rest = List(3) { arena.allocate(ValueLayout.JAVA_INT) }
        val arguments = listOf(display, root) + windows + listOf(x, y) + rest
        val _ = Foreign.integer(function("XQueryPointer"), arguments)
        return x.get(ValueLayout.JAVA_INT, 0L) to y.get(ValueLayout.JAVA_INT, 0L)
    }

    private fun atom(arena: Arena, name: String): Long =
        Foreign.long(function("XInternAtom"), listOf(display, arena.allocateFrom(name), 0))

    private fun function(name: String): MemorySegment = library.find(name).orElseThrow()
}
