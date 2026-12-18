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

package com.davils.kiro.application.testing.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.ResultKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal object IdlePageRouter : PageRouter {
    override val stack: StateFlow<BackStack> = MutableStateFlow(BackStack.EMPTY).asStateFlow()

    override val confirmation: LeaveConfirmation get() = IdleConfirmation

    override suspend fun <R : Route> navigate(
        destination: Destination<R, *>,
        route: R,
        options: NavigationOptions,
    ): NavigationResult = NavigationResult.NotFound

    override suspend fun navigate(route: Route, options: NavigationOptions): NavigationResult =
        NavigationResult.NotFound

    override suspend fun back(): NavigationResult = NavigationResult.NoHistory

    override suspend fun forward(): NavigationResult = NavigationResult.NoHistory

    override suspend fun backTo(id: EntryId): NavigationResult = NavigationResult.NotFound

    override suspend fun setStack(routes: List<Route>): NavigationResult = NavigationResult.NotFound

    override suspend fun <R : Route, T : Any> navigateForResult(
        destination: Destination<R, *>,
        route: R,
        key: ResultKey<T>,
        options: NavigationOptions,
    ): PageResult<T> = PageResult.Dismissed

    override fun toString(): String = "PageRouter(idle)"
}
