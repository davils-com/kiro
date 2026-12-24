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

package com.davils.kiro.platform.audio.session.internal.windows

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.windows.ComObject
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap

@DavilsPlatformBinding
internal class ComListener(shape: String, private val action: (ComObject) -> Unit) : AutoCloseable {
    private val arena: Arena = Arena.global()
    private val shapes: List<ByteArray> = listOf(UNKNOWN, AGILE, shape).map { id ->
        ComObject.idOf(arena, id).toArray(ValueLayout.JAVA_BYTE)
    }

    val address: MemorySegment = arena.allocate(ValueLayout.ADDRESS)

    init {
        address.set(ValueLayout.ADDRESS, 0L, table)
        listeners[address.address()] = this
    }

    override fun close() {
        listeners.remove(address.address())
    }

    private fun answers(id: MemorySegment): Boolean {
        val asked = id.reinterpret(ID_SIZE).toArray(ValueLayout.JAVA_BYTE)
        return shapes.any { shape -> shape.contentEquals(asked) }
    }

    companion object {
        private const val UNKNOWN: String = "00000000-0000-0000-c000-000000000046"
        private const val AGILE: String = "94ea2b94-e9cc-49e0-c0ff-ee64ca8f5b90"
        private const val ID_SIZE: Long = 16
        private const val NO_INTERFACE: Int = 0x8000_4002.toInt()
        private const val OTHER: Int = 2

        private val listeners: MutableMap<Long, ComListener> = ConcurrentHashMap()

        private val pointers: List<ValueLayout> = List(OTHER + 1) { ValueLayout.ADDRESS }

        private val table: MemorySegment by lazy {
            val functions = listOf(
                Foreign.callback(
                    parameters = pointers,
                    result = ValueLayout.JAVA_INT,
                    refusal = NO_INTERFACE,
                    action = ::query,
                ),
                Foreign.callback(pointers.take(1), ValueLayout.JAVA_INT) { 1 },
                Foreign.callback(pointers.take(1), ValueLayout.JAVA_INT) { 1 },
                Foreign.callback(pointers, ValueLayout.JAVA_INT) { arguments ->
                    invoke(arguments)
                    0
                },
            )
            val table = Arena.global().allocate(ValueLayout.ADDRESS, functions.size.toLong())
            functions.forEachIndexed { index, function ->
                table.setAtIndex(ValueLayout.ADDRESS, index.toLong(), function)
            }
            table
        }

        private fun query(arguments: Array<Any?>): Int {
            val [self, id, found] = arguments.filterIsInstance<MemorySegment>()
            val isAnswered = listeners[self.address()]?.answers(id) == true
            val answer = self.takeIf { isAnswered } ?: MemorySegment.NULL
            found.reinterpret(ValueLayout.ADDRESS.byteSize()).set(ValueLayout.ADDRESS, 0L, answer)
            return 0.takeIf { isAnswered } ?: NO_INTERFACE
        }

        private fun invoke(arguments: Array<Any?>) {
            val [self, _, event] = arguments.filterIsInstance<MemorySegment>()
            listeners[self.address()]?.run { action(ComObject.of(event)) }
        }
    }
}
