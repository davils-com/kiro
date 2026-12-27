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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageHold
import com.davils.kiro.application.addon.navigation.stack.PageResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.ResultKey
import com.davils.kiro.application.testing.internal.IdlePageRouter
import com.davils.kiro.application.testing.internal.Log
import kotlinx.coroutines.flow.StateFlow

/**
 * A [PageRouter] that records every request in [calls] before it hands the request to [delegate].
 *
 * Wrap the pages of a window of [testNavigation] to see what a shell, a menu or a controller asked for while the
 * real router answers:
 *
 * ```
 * val pages = RecordingPageRouter(window.pages)
 * ServersController(pages).open(id = 3)
 * pages.calls.value shouldBe listOf(PageCall.Navigate(ServerPage, Server(id = 3), NavigationOptions.DEFAULT))
 * ```
 *
 * Without a delegate the router is idle: its stack stays [BackStack.EMPTY], every navigation is answered with
 * [NavigationResult.NotFound], going back or forward with [NavigationResult.NoHistory], a navigation for a result with
 * [PageResult.Dismissed], and its [confirmation] asks no one and stays.
 *
 * Thread-safe.
 *
 * @param delegate the router that answers the requests.
 * @since 1.0.0
 */
public class RecordingPageRouter(private val delegate: PageRouter = IdlePageRouter) : PageRouter {
    private val log: Log<PageCall> = Log()

    /**
     * The requests this router received, in the order they came.
     *
     * @since 1.0.0
     */
    public val calls: StateFlow<List<PageCall>> = log.all

    override val stack: StateFlow<BackStack> get() = delegate.stack

    override val confirmation: LeaveConfirmation get() = delegate.confirmation

    override val hold: StateFlow<PageHold?> get() = delegate.hold

    override suspend fun <R : Route> navigate(
        destination: Destination<R, *>,
        route: R,
        options: NavigationOptions,
    ): NavigationResult {
        log.add(PageCall.Navigate(destination = destination, route = route, options = options))
        return delegate.navigate(destination = destination, route = route, options = options)
    }

    override suspend fun navigate(route: Route, options: NavigationOptions): NavigationResult {
        log.add(PageCall.Navigate(destination = null, route = route, options = options))
        return delegate.navigate(route = route, options = options)
    }

    override suspend fun back(): NavigationResult {
        log.add(PageCall.Back)
        return delegate.back()
    }

    override suspend fun forward(): NavigationResult {
        log.add(PageCall.Forward)
        return delegate.forward()
    }

    override suspend fun backTo(id: EntryId): NavigationResult {
        log.add(PageCall.BackTo(id))
        return delegate.backTo(id)
    }

    override suspend fun setStack(routes: List<Route>): NavigationResult {
        log.add(PageCall.SetStack(routes))
        return delegate.setStack(routes)
    }

    override suspend fun <R : Route, T : Any> navigateForResult(
        destination: Destination<R, *>,
        route: R,
        key: ResultKey<T>,
        options: NavigationOptions,
    ): PageResult<T> {
        log.add(PageCall.NavigateForResult(destination = destination, route = route, key = key, options = options))
        return delegate.navigateForResult(destination = destination, route = route, key = key, options = options)
    }

    /**
     * Forgets the recorded requests.
     *
     * @since 1.0.0
     */
    public fun clear() {
        log.clear()
    }

    override fun toString(): String = "RecordingPageRouter(calls=${calls.value.size}, delegate=$delegate)"
}
