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

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import java.lang.foreign.MemorySegment
import java.lang.invoke.MethodHandles
import java.lang.invoke.MethodType

internal class ContainedCallback(
    private val action: ForeignCallback,
    result: Class<*>,
    refusal: Any? = null,
) : ForeignCallback {
    private val boxed = MethodType.methodType(result).wrap()
    private val type = boxed.returnType()

    private val refusal: Any? = refusal ?: zeroOf(result)

    init {
        require(refusal == null || type.isInstance(refusal)) { "Native code expects ${type.simpleName}" }
    }

    override fun call(arguments: Array<Any?>): Any? {
        val answered = runCatching {
            val answer = isolated { action.call(arguments) }
            answer.getOrNull()
        }
        answered.exceptionOrNull()?.let(::handOver)
        return answered.getOrNull()?.takeIf(type::isInstance) ?: refusal
    }

    private fun handOver(failure: Throwable) {
        val thread = Thread.currentThread()
        if (failure is InterruptedException) return thread.interrupt()
        val _ = runCatching { thread.uncaughtExceptionHandler.uncaughtException(thread, failure) }
    }

    private companion object {
        fun zeroOf(result: Class<*>): Any? {
            val zero = MethodHandles.zero(result).invokeWithArguments()
            return zero ?: MemorySegment.NULL.takeIf { result == MemorySegment::class.java }
        }
    }
}
