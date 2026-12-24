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

package com.davils.kiro.platform.video.frame.internal

import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.decrementAndFetch

@OptIn(ExperimentalAtomicApi::class)
internal class Owners(private val onAlone: () -> Unit) {
    private val count = AtomicInt(1)
    private val gone = AtomicBoolean(false)

    fun <T : Any> held(block: () -> T): T? {
        if (!join()) return null
        try {
            return block()
        } finally {
            drop()
        }
    }

    private fun join(): Boolean {
        var known = count.load()
        while (known > 0) {
            if (count.compareAndSet(expectedValue = known, newValue = known + 1)) return true
            known = count.load()
        }
        return false
    }

    fun leave() {
        val isFirst = gone.compareAndSet(expectedValue = false, newValue = true)
        if (isFirst) drop()
    }

    private fun drop() {
        val isAlone = count.decrementAndFetch() == 0
        if (isAlone) onAlone()
    }
}
