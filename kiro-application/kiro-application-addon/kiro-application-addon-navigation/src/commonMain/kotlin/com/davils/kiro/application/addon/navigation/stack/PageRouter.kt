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

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private val UNHELD: StateFlow<PageHold?> = MutableStateFlow(null)

/**
 * The stack of pages, dialogs and sheets of one window or one section.
 *
 * Every request is queued and handled one after another, in the order they came; while one runs, at most
 * [com.davils.kiro.application.addon.navigation.Limits.MAX_PENDING] wait behind it, and any beyond that get
 * [NavigationResult.Busy] at once. A caller that is cancelled withdraws its request, a pending question of
 * [confirmation] included. A request is transactional: the new entry is created first, and only then are the
 * entries it replaces closed and the stack published, so a failure leaves the stack as it was.
 *
 * Going back closes the entry on top for good. Going forward opens its route anew, with every route guard asked
 * again; any other change of the stack clears what going forward would open, and so does another person at the
 * principal of the navigation. A request of the person before is then answered with [NavigationResult.Cancelled].
 *
 * Once its window or the entry around its section closed, a router opens nothing any more and answers every request
 * with [NavigationResult.Cancelled].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface PageRouter {
    /**
     * The stack, published after every change.
     *
     * @since 1.0.0
     */
    public val stack: StateFlow<BackStack>

    /**
     * The question of the leave guards of this router, for the user interface.
     *
     * @since 1.0.0
     */
    public val confirmation: LeaveConfirmation

    /**
     * What a reactive redirect with `isHolding` leaves open while its condition is true, and `null` while none holds
     * the window. The routers of the sections show the hold of their window.
     *
     * @since 1.0.0
     */
    public val hold: StateFlow<PageHold?> get() = UNHELD

    /**
     * Opens [route] of [destination] as [options] say.
     *
     * @param R the class of the route.
     * @param destination the destination, one the router knows.
     * @param route the route.
     * @param options how the stack changes.
     * @return the result; only [NavigationResult.Navigated] and [NavigationResult.Redirected] changed the stack.
     * @since 1.0.0
     */
    public suspend fun <R : Route> navigate(
        destination: Destination<R, *>,
        route: R,
        options: NavigationOptions = NavigationOptions.DEFAULT,
    ): NavigationResult

    /**
     * Opens [route] with the destination of its class as [options] say.
     *
     * @param route the route.
     * @param options how the stack changes.
     * @return the result, [NavigationResult.NotFound] when no destination has the class of [route].
     * @since 1.0.0
     */
    public suspend fun navigate(route: Route, options: NavigationOptions = NavigationOptions.DEFAULT): NavigationResult

    /**
     * Closes the entry on top, after asking its leave guards, and keeps its route for [forward].
     *
     * @return the result, [NavigationResult.NoHistory] when the stack holds one entry or none.
     * @since 1.0.0
     */
    public suspend fun back(): NavigationResult

    /**
     * Opens the nearest route that going back closed, anew and with every route guard asked again.
     *
     * @return the result, [NavigationResult.NoHistory] when there is nothing to open again.
     * @since 1.0.0
     */
    public suspend fun forward(): NavigationResult

    /**
     * Closes every entry above the entry [id], after asking their leave guards from the top down, and keeps their
     * routes for [forward].
     *
     * @param id the id of an entry of the stack.
     * @return the result, [NavigationResult.NotFound] when no entry has [id].
     * @since 1.0.0
     */
    public suspend fun backTo(id: EntryId): NavigationResult

    /**
     * Replaces the whole stack with entries of [routes], bottom first, after asking the route guards of every new
     * entry and the leave guards of every old one.
     *
     * @param routes the routes, at least one; more than
     *   [com.davils.kiro.application.addon.navigation.Limits.MAX_STACK_DEPTH] are denied with `STACK_FULL`.
     * @return the result, [NavigationResult.NotFound] when a route has no destination.
     * @throws IllegalArgumentException if [routes] is empty.
     * @since 1.0.0
     */
    public suspend fun setStack(routes: List<Route>): NavigationResult

    /**
     * Opens [route] of [destination] and suspends until its entry is closed, for the result it set for [key].
     *
     * @param R the class of the route.
     * @param T the type of the result.
     * @param destination the destination.
     * @param route the route.
     * @param key the key of the result.
     * @param options how the stack changes.
     * @return the result, or why the entry was not opened.
     * @since 1.0.0
     */
    public suspend fun <R : Route, T : Any> navigateForResult(
        destination: Destination<R, *>,
        route: R,
        key: ResultKey<T>,
        options: NavigationOptions = NavigationOptions.DEFAULT,
    ): PageResult<T>
}
