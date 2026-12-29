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

package com.davils.kiro.application.addon.navigation.outlet.internal

import androidx.compose.runtime.State
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveGuard
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryLifecycle
import kotlinx.coroutines.DisposableHandle

internal class ComposedGuard(
    private val entry: Entry,
    private val isAskedWhenCovered: Boolean,
    private val decide: State<(suspend (LeaveRequest) -> LeaveDecision)?>,
) : LeaveGuard {
    override suspend fun check(request: LeaveRequest): LeaveDecision {
        val confirmation = entry.context.pages.confirmation
        val decision = decide.value ?: return confirmation.ask(request)
        return decision(request)
    }

    fun register(): DisposableHandle? {
        val registered = runCatching { entry.context.leaveGuard(guard = this, isAskedWhenCovered = isAskedWhenCovered) }
        return registered.getOrElse { cause ->
            if (entry.lifecycle.value != EntryLifecycle.Closed) throw cause
            null
        }
    }

    override fun toString(): String = "ComposedGuard(${entry.destination.id})"
}
