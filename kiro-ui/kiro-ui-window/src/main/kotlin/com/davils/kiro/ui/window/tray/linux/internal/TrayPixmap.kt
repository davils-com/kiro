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

package com.davils.kiro.ui.window.tray.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import java.nio.ByteBuffer

internal class TrayPixmap(val size: Int, private val pixels: IntArray) {
    fun write(writer: DbusWriter) {
        val bytes = ByteBuffer.allocate(pixels.size * Int.SIZE_BYTES)
        bytes.asIntBuffer().put(pixels)
        writer.struct {
            int(size)
            int(size)
            bytes(bytes.array())
        }
    }

    fun colorAt(x: Int, y: Int): Int = pixels[y * size + x]

    override fun equals(other: Any?): Boolean =
        other is TrayPixmap && size == other.size && pixels.contentEquals(other.pixels)

    override fun hashCode(): Int = listOf(size, pixels.contentHashCode()).hashCode()

    override fun toString(): String = "TrayPixmap(size=$size)"
}
