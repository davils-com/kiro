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

package com.davils.kiro.application.addon.desktop.fixture

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import kotlin.coroutines.CoroutineContext

internal class LateDispatcher(
    private val delegate: CoroutineDispatcher = Dispatchers.Default,
    private val isLate: () -> Boolean,
) : CoroutineDispatcher() {
    private val lock: ReentrantLock = ReentrantLock()
    private val held: MutableList<Runnable> = mutableListOf()
    private var isReleased: Boolean = false

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        val isHeld = lock.withLock { !isReleased && isLate() && held.add(block) }
        if (!isHeld) delegate.dispatch(context, block)
    }

    fun release() {
        lock.withLock { isReleased = true }
        held.forEach { block -> delegate.dispatch(this, block) }
    }
}
