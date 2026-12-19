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

package com.davils.kiro.ui.window.notification.windows.internal

import com.davils.kiro.ui.window.notification.foreign.internal.Foreign
import com.davils.kiro.ui.window.notification.foreign.internal.ForeignCallback
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.UUID

private const val POINTER: Long = 8

private const val IID_SIZE: Long = 16

private const val OK: Int = 0

private const val HELD: Int = 1

private const val NO_INTERFACE: Int = 0x80004002.toInt()

private val UNKNOWN: UUID = UUID.fromString("00000000-0000-0000-c000-000000000046")

private val AGILE: UUID = UUID.fromString("94ea2b94-e9cc-49e0-c0ff-ee64ca8f5b90")

@DavilsPlatformBinding
internal class ToastHandler(iid: UUID, onInvoke: (sender: MemorySegment, arguments: MemorySegment) -> Unit) {
    private val known: Set<UUID> = setOf(UNKNOWN, AGILE, iid)

    val instance: MemorySegment = Arena.global().allocate(POINTER, POINTER)

    init {
        val methods = listOf(
            method(parameters = 3) { [self, asked, target] -> query(self, asked, target) },
            method(parameters = 1) { HELD },
            method(parameters = 1) { HELD },
            method(parameters = 3) { [_, sender, arguments] ->
                onInvoke(sender, arguments)
                OK
            },
        )
        val table = Arena.global().allocate(POINTER * methods.size, POINTER)
        methods.forEachIndexed { index, method -> table.set(ValueLayout.ADDRESS, index * POINTER, method) }
        instance.set(ValueLayout.ADDRESS, 0, table)
    }

    private fun method(parameters: Int, action: (List<MemorySegment>) -> Int): MemorySegment {
        val guarded = ForeignCallback { arguments ->
            val result = isolated { action(arguments.filterIsInstance<MemorySegment>()) }
            result.getOrDefault(OK)
        }
        return Foreign.callback(
            parameters = List(parameters) { ValueLayout.ADDRESS },
            result = ValueLayout.JAVA_INT,
            action = guarded,
        )
    }

    private fun query(self: MemorySegment, iid: MemorySegment, target: MemorySegment): Int {
        val asked = Guid.of(iid.reinterpret(IID_SIZE).toArray(ValueLayout.JAVA_BYTE))
        val isKnown = asked in known
        target.reinterpret(POINTER).set(ValueLayout.ADDRESS, 0, self.takeIf { isKnown } ?: MemorySegment.NULL)
        return OK.takeIf { isKnown } ?: NO_INTERFACE
    }
}
