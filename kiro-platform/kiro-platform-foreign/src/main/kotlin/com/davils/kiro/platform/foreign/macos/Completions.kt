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

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicLong

/**
 * Blocks for the completion handlers of Objective-C that receive a result and an `NSError`. A block is used again once
 * it was called.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object Completions {
    private const val PARAMETERS: Int = 3

    private val tags = AtomicLong()
    private val free = ConcurrentLinkedQueue<MemorySegment>()
    private val waiting = ConcurrentHashMap<Long, (MemorySegment, MemorySegment) -> Unit>()

    private val invoke: MemorySegment by lazy {
        Foreign.callback(List(PARAMETERS) { ValueLayout.ADDRESS }) { arguments ->
            val [block, result, failure] = arguments.map(::pointerOf)
            val action = waiting.remove(ObjectiveC.tagOf(block))
            free += block
            val _ = isolated { action?.invoke(result, failure) }
            null
        }
    }

    /**
     * Returns a block that runs an action once.
     *
     * @param action receives the result and the error, each of which may be `nil`; what it throws is contained.
     * @return the block.
     * @since 1.0.0
     */
    public fun of(action: (MemorySegment, MemorySegment) -> Unit): MemorySegment {
        val block = free.poll()
            ?: ObjectiveC.block(invoke = invoke, tag = tags.incrementAndGet(), arena = Arena.global())
        waiting[ObjectiveC.tagOf(block)] = action
        return block
    }

    private fun pointerOf(argument: Any?): MemorySegment = argument as? MemorySegment ?: MemorySegment.NULL
}
