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

package com.davils.kiro.application.addon.shortcut.dispatch.internal

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.principal.Principal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ActionRunner(private val principal: StateFlow<Principal?>, val observer: KeymapObserver) {
    private val running: MutableStateFlow<Set<Any>> = MutableStateFlow(emptySet())
    private val handlings: MutableStateFlow<Map<String, GlobalHandling>> = MutableStateFlow(emptyMap())

    fun handle(found: Map<String, GlobalHandling>) {
        handlings.value = found
    }

    fun handlingOf(action: ShortcutAction): GlobalHandling? = handlings.value[action.id]

    fun run(run: ActionRun, scope: CoroutineScope) {
        val action = run.action
        if (!isPermitted(action)) return observer.denied(action)
        val isBusy = run.owner in running.getAndUpdate { owners -> owners + run.owner }
        if (isBusy) return
        val job = scope.launch {
            observer.started(action)
            val result = attempted { run.onTrigger() }
            result.onFailure { cause -> observer.failed(action = action, cause = cause) }
        }
        val _ = job.invokeOnCompletion { _ -> running.update { owners -> owners - run.owner } }
    }

    override fun toString(): String = "ActionRunner(handlings=${handlings.value.size})"

    private fun isPermitted(action: ShortcutAction): Boolean {
        val required = action.roles
        return required.isEmpty() || principal.value?.hasAllRoles(required) == true
    }
}
