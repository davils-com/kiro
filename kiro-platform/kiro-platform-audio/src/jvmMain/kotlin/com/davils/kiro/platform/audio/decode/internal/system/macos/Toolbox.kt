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

package com.davils.kiro.platform.audio.decode.internal.system.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal object Toolbox {
    private const val LIBRARY: String = "/System/Library/Frameworks/AudioToolbox.framework/AudioToolbox"
    private const val UNREADABLE: Int = -39
    private val library: SymbolLookup by lazy { Foreign.library(LIBRARY) }
    private val pointer = ValueLayout.ADDRESS
    private val integer = ValueLayout.JAVA_INT

    val read: MemorySegment by lazy {
        val parameters = listOf(pointer, ValueLayout.JAVA_LONG, integer, pointer, pointer)
        Foreign.callback(parameters = parameters, result = integer, refusal = UNREADABLE, action = ::read)
    }

    val size: MemorySegment by lazy {
        Foreign.callback(listOf(pointer), ValueLayout.JAVA_LONG) { arguments ->
            NativeBytes.of(segmentOf(arguments[0]))?.size ?: 0L
        }
    }

    private fun read(arguments: Array<Any?>): Int {
        val position = arguments[1] as? Long ?: 0L
        val asked = Integer.toUnsignedLong(arguments[2] as? Int ?: 0)
        val into = segmentOf(arguments[3]).reinterpret(asked)
        val count = NativeBytes.of(segmentOf(arguments[0]))?.read(at = position, into = into) ?: -1
        val done = segmentOf(arguments.last()).reinterpret(Int.SIZE_BYTES.toLong())
        done.set(integer, 0L, count.coerceAtLeast(0))
        return UNREADABLE.takeIf { count < 0 } ?: 0
    }

    private fun segmentOf(argument: Any?): MemorySegment = argument as? MemorySegment ?: MemorySegment.NULL

    fun status(function: String, vararg arguments: Any): Int = status(function, arguments.asList())

    fun status(function: String, arguments: List<Any>): Int =
        Foreign.integer(library.find(function).orElseThrow(), arguments)

    fun call(function: String, vararg arguments: Any) {
        val status = status(function, arguments.asList())
        check(status == 0) { "$function failed with $status" }
    }
}
