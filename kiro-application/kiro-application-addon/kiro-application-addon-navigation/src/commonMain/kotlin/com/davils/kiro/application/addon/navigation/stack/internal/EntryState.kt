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

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.guard.LeaveGuard
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.stack.EntryLifecycle
import com.davils.kiro.application.addon.navigation.stack.ResultKey
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.core.controller.ControllerLifetime
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.DisposableHandle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

private const val CLOSED: String = "The entry is closed"

@OptIn(DavilsInternal::class)
internal class EntryState(title: Message) {
    val title: MutableStateFlow<Message> = MutableStateFlow(title)
    val lifecycle: MutableStateFlow<EntryLifecycle> = MutableStateFlow(EntryLifecycle.Inactive)
    val controller: MutableStateFlow<Controller?> = MutableStateFlow(null)
    val lifetime: MutableStateFlow<ControllerLifetime?> = MutableStateFlow(null)
    val sections: MutableStateFlow<SectionRouterImpl?> = MutableStateFlow(null)
    val leaveGuards: MutableStateFlow<List<LeaveGuard>> = MutableStateFlow(emptyList())
    val coverGuards: MutableStateFlow<List<LeaveGuard>> = MutableStateFlow(emptyList())
    private val kept: MutableStateFlow<List<DisposableHandle>> = MutableStateFlow(emptyList())
    val closers: MutableStateFlow<List<suspend (LeaveReason) -> Unit>> = MutableStateFlow(emptyList())
    val results: MutableStateFlow<Map<ResultKey<*>, Any>> = MutableStateFlow(emptyMap())
    val waiters: MutableStateFlow<List<Waiter<*>>> = MutableStateFlow(emptyList())

    val isClosed: Boolean get() = lifecycle.value == EntryLifecycle.Closed

    fun addLeaveGuard(guard: LeaveGuard, isAskedWhenCovered: Boolean) {
        checkOpen()
        leaveGuards.update { guards ->
            check(guards.size < Limits.MAX_GUARDS) { "The entry holds ${Limits.MAX_GUARDS} leave guards already" }
            guards + guard
        }
        if (isAskedWhenCovered) coverGuards.update { guards -> guards + guard }
    }

    fun removeLeaveGuard(guard: LeaveGuard) {
        leaveGuards.update { guards -> guards.filterNot { found -> found === guard } }
        coverGuards.update { guards -> guards.filterNot { found -> found === guard } }
    }

    fun keepGuards(handles: List<DisposableHandle>) {
        val before = kept.getAndUpdate { handles }
        before.forEach(DisposableHandle::dispose)
    }

    fun addCloser(closer: suspend (LeaveReason) -> Unit) {
        checkOpen()
        closers.update { handlers ->
            check(handlers.size < Limits.MAX_CLOSE_HANDLERS) {
                "The entry holds ${Limits.MAX_CLOSE_HANDLERS} close handlers already"
            }
            handlers + closer
        }
    }

    fun <T : Any> setResult(key: ResultKey<T>, value: T) {
        checkOpen()
        results.update { values ->
            val isFull = key !in values && values.size >= Limits.MAX_RESULTS
            check(!isFull) { "The entry holds ${Limits.MAX_RESULTS} results already" }
            values + (key to value)
        }
    }

    fun addWaiter(waiter: Waiter<*>) {
        val isAdded = waiters.value.size < Limits.MAX_RESULTS
        if (isAdded) waiters.update { found -> found + waiter }
        if (!isAdded) waiter.deliver(emptyMap())
    }

    fun close(): Boolean = lifecycle.getAndUpdate { EntryLifecycle.Closed } != EntryLifecycle.Closed

    private fun checkOpen() {
        check(!isClosed) { CLOSED }
    }
}
