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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageHold
import com.davils.kiro.application.addon.navigation.stack.PageResult
import com.davils.kiro.application.addon.navigation.stack.ResultKey
import com.davils.kiro.application.addon.navigation.stack.internal.Holding
import com.davils.kiro.application.addon.navigation.stack.internal.PageRouterImpl
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.stack.internal.TargetRouter
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class WorkspacePages(private val fronts: WorkspaceFronts, private val part: Int?) : TargetRouter {
    private val stacks: MutableStateFlow<BackStack> = MutableStateFlow(BackStack.EMPTY)
    private val holds: MutableStateFlow<PageHold?> = MutableStateFlow(null)
    private val titles: MutableStateFlow<Message> = MutableStateFlow(Message.of(""))
    val title: StateFlow<Message> = titles.asStateFlow()
    override val stack: StateFlow<BackStack> = stacks.asStateFlow()
    override val hold: StateFlow<PageHold?> = holds.asStateFlow()
    override val confirmation: LeaveConfirmation get() = fronts.root.confirmation
    private val current: PageRouterImpl get() = fronts.routerIn(part)
    override val holding: Holding get() = current.holding

    fun refresh() {
        stacks.update { _ -> current.stack.value }
        holds.update { _ -> current.hold.value }
        titles.update { shown -> fronts.titleIn(part) ?: shown }
    }

    override suspend fun <R : Route> navigate(
        destination: Destination<R, *>,
        route: R,
        options: NavigationOptions,
    ): NavigationResult = navigated(target = fronts.targetOf(destination, route), options = options)

    override suspend fun navigate(route: Route, options: NavigationOptions): NavigationResult =
        navigated(target = fronts.targetOf(route), options = options)

    override suspend fun navigateTo(
        target: Target,
        options: NavigationOptions,
        kind: NavigationKind,
    ): NavigationResult = opened(target = target, options = options, kind = kind, isBeside = false)

    override suspend fun navigateBeside(
        target: Target,
        options: NavigationOptions,
        kind: NavigationKind,
    ): NavigationResult = opened(target = target, options = options, kind = kind, isBeside = true)

    override suspend fun replace(targets: List<Target>, kind: NavigationKind): NavigationResult {
        if (fronts.isCovered) return fronts.root.replace(targets = targets, kind = kind)
        return fronts.views.open(targets = fronts.pagesOf(targets), kind = kind, place = OpenPlace(part))
    }

    override suspend fun <R : Route, T : Any> navigateForResult(
        destination: Destination<R, *>,
        route: R,
        key: ResultKey<T>,
        options: NavigationOptions,
    ): PageResult<T> = current.navigateForResult(
        destination = destination,
        route = route,
        key = key,
        options = options,
    )

    override suspend fun back(): NavigationResult = refreshed { router -> router.back() }

    override suspend fun forward(): NavigationResult = refreshed { router -> router.forward() }

    override suspend fun backTo(id: EntryId): NavigationResult = refreshed { router -> router.backTo(id) }

    override suspend fun setStack(routes: List<Route>): NavigationResult {
        require(routes.isNotEmpty()) { "A stack needs at least one route" }
        if (routes.size > Limits.MAX_STACK_DEPTH) return NavigationResult.Denied(Denial.STACK_FULL)
        val targets = routes.mapNotNull(fronts::targetOf)
        return when (targets.size == routes.size) {
            true -> replace(targets = targets, kind = NavigationKind.Navigate)
            false -> NavigationResult.NotFound
        }
    }

    override fun toString(): String = "WorkspacePages(part=${part ?: "null"}, ${stacks.value})"

    private suspend fun navigated(target: Target?, options: NavigationOptions): NavigationResult {
        val found = target ?: return NavigationResult.NotFound
        return navigateTo(target = found, options = options, kind = NavigationKind.Navigate)
    }

    private suspend fun opened(
        target: Target,
        options: NavigationOptions,
        kind: NavigationKind,
        isBeside: Boolean,
    ): NavigationResult {
        val isPage = target.destination.presentation == Presentation.Page
        val isWithin = fronts.isCovered || !isPage
        if (isWithin) return refreshed { router -> router.navigateTo(target = target, options = options, kind = kind) }
        val place = OpenPlace(part = part, isBeside = isBeside)
        return fronts.startOf(target = target, part = part)
            ?: fronts.views.open(targets = listOf(target), kind = kind, place = place)
    }

    private suspend fun refreshed(work: suspend (PageRouterImpl) -> NavigationResult): NavigationResult {
        val result = work(current)
        refresh()
        return result
    }
}
