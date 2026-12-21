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
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.lang.foreign.Arena
import java.lang.foreign.ValueLayout

private const val FIRST: Int = 3

private const val SECOND: Int = 7

private const val THIRD: Int = 11

private const val LATER: Int = 13

private const val CREDENTIALS: Int = 2

private val Layouts: Map<String, SocketLayout> = mapOf("Linux" to SocketLayout.Linux, "macOS" to SocketLayout.Darwin)

class ControlMessagesTest : FunSpec({
    Layouts.forEach { [system, layout] ->
        test("the descriptors of a message are read as they were written on $system") {
            Arena.ofConfined().use { arena ->
                val fds = intArrayOf(FIRST, SECOND, THIRD)
                val space = ControlMessages.space(layout, fds.size)
                val control = arena.allocate(space * 2, Long.SIZE_BYTES.toLong())
                ControlMessages.write(layout, control, fds)
                ControlMessages.write(layout, control.asSlice(space), intArrayOf(LATER))

                ControlMessages.read(layout, control, space + ControlMessages.space(layout, 1)).toList() shouldBe
                    listOf(FIRST, SECOND, THIRD, LATER)
                ControlMessages.read(layout, control, layout.controlHeader - 1).toList() shouldBe emptyList()
            }
        }
    }

    Layouts.forEach { [system, layout] ->
        test("ancillary data of another kind is skipped on $system") {
            Arena.ofConfined().use { arena ->
                val space = ControlMessages.space(layout, 1)
                val control = arena.allocate(space, Long.SIZE_BYTES.toLong())
                ControlMessages.write(layout, control, intArrayOf(FIRST))
                val levelOffset = layout.controlHeader - Int.SIZE_BYTES * 2
                control.set(ValueLayout.JAVA_INT_UNALIGNED, levelOffset + Int.SIZE_BYTES, CREDENTIALS)

                ControlMessages.read(layout, control, space).toList() shouldBe emptyList()
            }
        }
    }

    Layouts.forEach { [system, layout] ->
        test("broken ancillary data is refused on $system") {
            Arena.ofConfined().use { arena ->
                val tooMany = ControlMessages.space(layout, ControlMessages.MAX_FDS + 1)
                val control = arena.allocate(tooMany, Long.SIZE_BYTES.toLong())
                ControlMessages.write(layout, control, IntArray(ControlMessages.MAX_FDS + 1) { index -> index })
                val short = arena.allocate(tooMany, Long.SIZE_BYTES.toLong())
                ControlMessages.write(layout, short, intArrayOf(1))

                shouldThrow<DbusException> { ControlMessages.read(layout, control, tooMany) }
                shouldThrow<DbusException> { ControlMessages.read(layout, short, layout.controlHeader + 1) }
            }
        }
    }

    context("the layouts of the systems") {
        test("are found by the name of the system") {
            SocketLayout.of("Linux") shouldBe SocketLayout.Linux
            SocketLayout.of("Mac OS X") shouldBe SocketLayout.Darwin
            SocketLayout.of("Windows 11") shouldBe null
        }
    }
})
