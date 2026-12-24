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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeout
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration

internal class Handover<T : Any>(private val onLost: (T) -> Unit) {
    private val value = AtomicReference<T>()
    private val given = CompletableDeferred<Unit>()

    fun give(made: T) {
        value.set(made)
        if (!given.complete(Unit)) drop()
    }

    fun fail(cause: Throwable) {
        val _ = given.completeExceptionally(cause)
    }

    suspend fun take(patience: Duration): T = builtOn(::abandon) {
        withTimeout(patience) { given.await() }
        checkNotNull(value.getAndSet(null)) { "Nothing was handed over" }
    }

    private fun abandon() {
        given.cancel()
        drop()
    }

    private fun drop() {
        value.getAndSet(null)?.let(onLost)
    }
}
