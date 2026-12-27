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

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.lang.ref.Reference

@DavilsPlatformBinding
internal object ObjectiveCalls {
    private val logger: System.Logger by lazy { System.getLogger("com.davils.kiro.platform.foreign") }
    private val faults: ObjectiveFaults = ObjectiveFaults { text -> logger.log(System.Logger.Level.WARNING, text) }

    fun send(
        receiver: MemorySegment,
        message: String,
        answer: Int,
        arguments: List<Any> = emptyList(),
        parent: MemorySegment = MemorySegment.NULL,
    ): Long {
        val selector = ObjectiveC.selector(message)
        val words = ArgumentWords(arguments)
        return guarded(listOf(receiver, arguments)) {
            send(
                receiver = receiver.address(),
                parent = parent.address(),
                selector = selector.address(),
                words = words.values,
                decimals = words.decimals,
                answer = answer,
            )
        }
    }

    fun run(block: MemorySegment, arguments: List<Any>) {
        val words = ArgumentWords(arguments)
        guarded(listOf(block, arguments)) {
            invoke(block = block.address(), words = words.values, decimals = words.decimals)
        }
    }

    fun turn(): Unit = guarded(Unit) { turn() }

    fun <T> pooled(call: () -> T): T {
        NativeLibrary.checkPresent()
        val pool = Foreign.pointer(ObjectiveRuntime.symbol("objc_autoreleasePoolPush"), emptyList())
        try {
            return call()
        } finally {
            ObjectiveGuard.drain(pool.address())
        }
    }

    private inline fun <T> guarded(used: Any, call: ObjectiveGuard.() -> T): T {
        NativeLibrary.checkPresent()
        try {
            return ObjectiveGuard.call()
        } catch (failure: IllegalStateException) {
            faults.note(failure.message.orEmpty())
            throw failure
        } catch (refusal: IllegalArgumentException) {
            faults.refuse(refusal.message.orEmpty())
            throw refusal
        } finally {
            Reference.reachabilityFence(used)
        }
    }
}
