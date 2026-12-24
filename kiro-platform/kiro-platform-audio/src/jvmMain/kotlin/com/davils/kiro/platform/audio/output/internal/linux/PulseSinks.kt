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

package com.davils.kiro.platform.audio.output.internal.linux

import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.CompletableDeferred
import java.lang.foreign.AddressLayout
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class PulseSinks(private val session: PulseSession) {
    private val id = ids.incrementAndGet()
    private val found = mutableListOf<AudioDevice>()
    private val standard = CompletableDeferred<String?>()
    private val all = CompletableDeferred<List<AudioDevice>>()

    suspend fun list(): List<AudioDevice> {
        asked[id] = this
        try {
            val user = MemorySegment.ofAddress(id)
            val context = session.context
            session.locked {
                session.forget(Pulse.pointer("pa_context_get_server_info", context, onServer, user))
                session.forget(Pulse.pointer("pa_context_get_sink_info_list", context, onSink, user))
            }
            val name = standard.await()
            return all.await().map { device -> device.copy(isDefault = device.id == name) }
        } finally {
            val _ = asked.remove(id)
        }
    }

    private fun server(info: MemorySegment) {
        val _ = standard.complete(textAt(info, STANDARD_SINK))
    }

    private fun sink(info: MemorySegment, isOver: Boolean) {
        if (isOver) {
            val _ = all.complete(found)
            return
        }
        val name = textAt(info, 0L) ?: return
        found += AudioDevice(id = name, name = textAt(info, DESCRIPTION) ?: name)
    }

    private fun textAt(info: MemorySegment, offset: Long): String? {
        if (info.address() == 0L) return null
        val text = info.reinterpret(offset + ValueLayout.ADDRESS.byteSize()).get(ValueLayout.ADDRESS, offset)
        return Foreign.text(text)
    }

    private companion object {
        const val STANDARD_SINK: Long = 48L
        const val DESCRIPTION: Long = 16L
        val ids: AtomicLong = AtomicLong()
        val asked: MutableMap<Long, PulseSinks> = ConcurrentHashMap()
        val address: AddressLayout = ValueLayout.ADDRESS

        val onServer: MemorySegment by lazy {
            Foreign.callback(listOf(address, address, address)) { arguments ->
                asked[segment(arguments[2]).address()]?.server(segment(arguments[1]))
                null
            }
        }

        val onSink: MemorySegment by lazy {
            Foreign.callback(listOf(address, address, ValueLayout.JAVA_INT, address)) { arguments ->
                asked[segment(arguments.last()).address()]?.sink(segment(arguments[1]), arguments[2] != 0)
                null
            }
        }

        fun segment(argument: Any?): MemorySegment = argument as? MemorySegment ?: MemorySegment.NULL
    }
}
