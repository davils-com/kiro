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

package com.davils.kiro.application.addon.navigation.fixture

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Delay
import kotlinx.coroutines.InternalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlin.coroutines.CoroutineContext

@OptIn(InternalCoroutinesApi::class)
internal class HeldDispatcher(private val delegate: CoroutineDispatcher) :
    CoroutineDispatcher(),
    Delay by delegate as Delay {
    private val held: MutableStateFlow<List<Pair<CoroutineContext, Runnable>>?> = MutableStateFlow(null)

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        val isHeld = held.getAndUpdate { found -> found?.plus(context to block) } != null
        if (!isHeld) delegate.dispatch(context, block)
    }

    fun hold() {
        held.update { found -> found.orEmpty() }
    }

    fun release() {
        val released = held.getAndUpdate { _ -> null }.orEmpty()
        released.forEach { (context, block) -> delegate.dispatch(context, block) }
    }

    override fun toString(): String = "HeldDispatcher(held=${held.value?.size ?: 0})"
}
