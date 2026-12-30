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

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.internal.Holding
import com.davils.kiro.application.addon.navigation.stack.internal.Homes
import com.davils.kiro.application.addon.navigation.stack.internal.PageRouterImpl
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.window.internal.WindowHandleImpl
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet

internal class WorkspaceFronts(
    private val host: WindowHandleImpl,
    val views: WorkspaceViews,
    private val board: WorkspaceBoard,
) {
    private val routing: RouterEnvironment get() = host.routing
    private val idle: PageRouterImpl =
        PageRouterImpl(host.routing.copy(homes = Homes(), holding = Holding(host.routing.destinations)))
    private val known: MutableStateFlow<Map<Int?, WorkspacePages>> = MutableStateFlow(emptyMap())
    private val covers: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val covered: StateFlow<Boolean> = covers.asStateFlow()
    val root: PageRouterImpl get() = host.router
    val isCovered: Boolean get() = root.holding.current != null || root.stack.value.entries.size > 1

    fun of(part: Int?): WorkspacePages {
        val fresh = WorkspacePages(fronts = this, part = part)
        val stored = known.updateAndGet { found -> mapOf(part to fresh) + found }
        return stored.getValue(part).also { front -> front.refresh() }
    }

    fun retain(parts: Set<Int>) {
        known.update { found -> found.filterKeys { part -> part == null || part in parts } }
    }

    fun refresh() {
        covers.update { _ -> isCovered }
        known.value.values.forEach { front -> front.refresh() }
    }

    fun titleIn(part: Int?): Message? {
        val title = viewIn(part)?.run { title.value }
        return title ?: host.rootTitle.takeIf { part == null }
    }

    fun routerIn(part: Int?): PageRouterImpl {
        val view = viewIn(part) ?: return root
        return view.router ?: idle
    }

    fun startOf(target: Target, part: Int?): NavigationResult? {
        val stack = root.stack.value
        val isStart = stack.page?.run { this.target.isSameAs(target) } == true
        val isMain = part == null || !board.layout.rules.isWindowShared
        val isShown = isMain && viewIn(part = null) == null
        return stack.page?.takeIf { isStart && isShown }?.let { page -> NavigationResult.Navigated(page) }
    }

    fun targetOf(route: Route): Target? = routing.destinations.targetOf(route)

    fun <R : Route> targetOf(destination: Destination<R, *>, route: R): Target? =
        destination.targetOf(route).takeIf { routing.destinations.isKnown(destination) }

    fun pagesOf(targets: List<Target>): List<Target> {
        val entries = root.stack.value.entries
        val start = entries.firstOrNull()
        return targets.dropWhile { target -> target.destination === start?.destination }.ifEmpty { targets.takeLast(1) }
    }

    private fun viewIn(part: Int?): HeldView? = board.viewIn(part).takeUnless { isCovered }

    override fun toString(): String = "WorkspaceFronts(${known.value.size})"
}
