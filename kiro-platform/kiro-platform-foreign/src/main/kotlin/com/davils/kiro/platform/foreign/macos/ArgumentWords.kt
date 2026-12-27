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

package com.davils.kiro.platform.foreign.macos

import java.lang.foreign.MemorySegment

internal class ArgumentWords(arguments: List<Any>) {
    val values: LongArray = arguments.map(::wordOf).toLongArray()

    val decimals: Long = arguments.foldIndexed(0L) { index, found, argument ->
        val bit = (1L shl index).takeIf { decimalOf(argument) != null } ?: 0L
        found or bit
    }

    private fun wordOf(argument: Any): Long {
        val word = decimalOf(argument)?.toRawBits() ?: (argument as? Number)?.toLong()
        val address = (argument as? MemorySegment)?.let(::addressOf)
        return requireNotNull(word ?: address) { "Objective-C takes no ${argument.javaClass.simpleName}" }
    }

    private fun decimalOf(argument: Any): Double? = argument as? Double ?: (argument as? Float)?.toDouble()

    private fun addressOf(memory: MemorySegment): Long {
        val thread = Thread.currentThread()
        require(memory.isNative) { "Objective-C cannot read memory of the JVM" }
        check(memory.scope().isAlive && memory.isAccessibleBy(thread)) { "The memory is not open on this thread" }
        return memory.address()
    }
}
