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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.internal.ConditionWatcher
import com.davils.kiro.application.addon.navigation.stack.internal.Holding
import com.davils.kiro.application.addon.navigation.stack.internal.Homes
import com.davils.kiro.application.addon.navigation.stack.internal.PageRouterImpl
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.stack.internal.child
import com.davils.kiro.application.addon.navigation.stack.internal.rootRouterOf
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

internal class LiveView(environment: RouterEnvironment) {
    private val scope: CoroutineScope = environment.scope.child()
    private val holding: Holding = Holding(environment.destinations)
    private val routing: RouterEnvironment = environment.copy(scope = scope, homes = Homes(), holding = holding)
    val router: PageRouterImpl = rootRouterOf(routing)
    private val watcher: ConditionWatcher =
        ConditionWatcher(router = router, environment = routing, fixed = emptyList())
    val entries: List<Entry> get() = router.stack.value.entries

    suspend fun open(targets: List<Target>, kind: NavigationKind): NavigationResult {
        val result = router.replace(targets = targets, kind = kind)
        if (result.isSuccess) watcher.settle()
        return result
    }

    fun follow(onStack: (BackStack) -> Unit, onTitle: (Message) -> Unit) {
        watcher.start()
        scope.launch(start = CoroutineStart.UNDISPATCHED) { router.stack.collect(onStack) }
        scope.launch {
            router.stack.collectLatest { stack -> stack.page?.run { title.collect(onTitle) } }
        }
    }

    fun hides(entry: Entry): Boolean? = holding.isHidden(entry).takeIf { holds(entry) }

    fun holds(entry: Entry): Boolean = entries.any { found ->
        val sections = found.state.sections.value
        val nested = sections?.entriesTopDown().orEmpty()
        found === entry || nested.any { inner -> inner === entry }
    }

    suspend fun close(reason: LeaveReason) {
        router.closeAll(reason)
        scope.cancel()
    }

    override fun toString(): String = "LiveView(entries=${entries.size})"
}
