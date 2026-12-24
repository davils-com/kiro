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

package com.davils.kiro.platform.audio.output.internal.windows

import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.windows.ComObject
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class Endpoints : AutoCloseable {
    private val finder = ComObject.create(
        kind = "BCDE0395-E52F-467C-8E3D-C4579291692E",
        shape = "A95664D2-9614-4F35-A746-DE8DB63617E6",
    )

    val defaultId: String get() = default().use(::idOf)

    fun default(): ComObject = finder.ask(DEFAULT, PLAYBACK, MEDIA)

    fun named(id: String): ComObject = Arena.ofConfined().use { arena ->
        finder.ask(BY_ID, arena.allocateFrom(id, Charsets.UTF_16LE))
    }

    fun list(): List<AudioDevice> {
        val default = defaultId
        return finder.ask(ALL, PLAYBACK, ACTIVE).use { all ->
            val count = number { found -> all.call(COUNT, found) }
            List(count) { index -> all.ask(ITEM, index).use { device -> deviceOf(device, default) } }
        }
    }

    private fun deviceOf(device: ComObject, default: String): AudioDevice {
        val id = idOf(device)
        return AudioDevice(id = id, name = nameOf(device) ?: id, isDefault = id == default)
    }

    private fun idOf(device: ComObject): String = Arena.ofConfined().use { arena ->
        val found = arena.allocate(ValueLayout.ADDRESS)
        device.call(ID, found)
        val text = found.get(ValueLayout.ADDRESS, 0L)
        val id = Foreign.wideText(text)
        ComObject.free(text)
        checkNotNull(id) { "Windows names no device" }
    }

    private fun nameOf(device: ComObject): String? = Arena.ofConfined().use { arena ->
        val key = arena.allocate(KEY_SIZE, Int.SIZE_BYTES.toLong())
        val _ = key.copyFrom(ComObject.idOf(arena, "A45C254E-DF1C-4EFD-8020-67D146A850E0"))
        key.set(ValueLayout.JAVA_INT, KEY_NUMBER, FRIENDLY_NAME)
        val value = arena.allocate(VARIANT_SIZE, Long.SIZE_BYTES.toLong())
        device.ask(PROPERTIES, 0).use { properties -> properties.call(VALUE, key, value) }
        val isText = value.get(ValueLayout.JAVA_SHORT, 0L) == TEXT
        val text = value.get(ValueLayout.ADDRESS, Long.SIZE_BYTES.toLong())
        val name = text.takeIf { isText }?.let(Foreign::wideText)
        ComObject.clear(value)
        name
    }

    override fun close() {
        finder.close()
    }

    companion object {
        private const val ALL: Int = 3
        private const val DEFAULT: Int = 4
        private const val BY_ID: Int = 5
        private const val COUNT: Int = 3
        private const val ITEM: Int = 4
        private const val PROPERTIES: Int = 4
        private const val ID: Int = 5
        private const val VALUE: Int = 5
        private const val PLAYBACK: Int = 0
        private const val MEDIA: Int = 1
        private const val ACTIVE: Int = 1
        private const val KEY_SIZE: Long = 20L
        private const val KEY_NUMBER: Long = 16L
        private const val FRIENDLY_NAME: Int = 14
        private const val VARIANT_SIZE: Long = 24L
        private const val TEXT: Short = 31

        fun number(block: (MemorySegment) -> Unit): Int = Arena.ofConfined().use { arena ->
            val found = arena.allocate(ValueLayout.JAVA_INT)
            block(found)
            found.get(ValueLayout.JAVA_INT, 0L)
        }
    }
}
