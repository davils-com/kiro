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

package com.davils.kiro.platform.terminal.process.internal.posix

import java.lang.foreign.MemoryLayout
import java.lang.foreign.ValueLayout

internal enum class PosixSystem(
    val openFlags: Int,
    val sizeRequest: Long,
    val nonBlocking: Int,
    val spawnFlags: Int,
    val again: Int,
    val goOn: Int,
    val countLayout: MemoryLayout,
) {
    Macos(
        openFlags = 0x20002,
        sizeRequest = 0x80087467L,
        nonBlocking = 0x4,
        spawnFlags = 0x440C,
        again = 35,
        goOn = 19,
        countLayout = ValueLayout.JAVA_INT,
    ),

    Linux(
        openFlags = 0x102,
        sizeRequest = 0x5414L,
        nonBlocking = 0x800,
        spawnFlags = 0x8C,
        again = 11,
        goOn = 18,
        countLayout = ValueLayout.JAVA_LONG,
    ),
    ;

    fun count(number: Int): Any = when (this) {
        Macos -> number
        Linux -> number.toLong()
    }
}
