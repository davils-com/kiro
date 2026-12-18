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

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.ResultKey

/**
 * A request that a [RecordingPageRouter] received, with the values it was called with.
 *
 * Two calls are equal when they are of the same kind and hold equal values; a route is compared by its own `equals`.
 * The text of a call shows destination ids, route classes and counts, never the values of a route.
 *
 * @since 1.0.0
 */
public sealed interface PageCall {
    /**
     * A call of [com.davils.kiro.application.addon.navigation.stack.PageRouter.navigate].
     *
     * @property destination the destination the caller named, or `null` if it navigated by the route alone.
     * @property route the route.
     * @property options how the stack was to change.
     * @since 1.0.0
     */
    public class Navigate(
        public val destination: Destination<*, *>?,
        public val route: Route,
        public val options: NavigationOptions,
    ) : PageCall {
        override fun equals(other: Any?): Boolean =
            other is Navigate && other.destination == destination && other.route == route && other.options == options

        override fun hashCode(): Int = listOf(destination, route, options).hashCode()

        override fun toString(): String = "Navigate(${idOf(destination)}, ${classOf(route)}, ${options.launch})"
    }

    /**
     * A call of [com.davils.kiro.application.addon.navigation.stack.PageRouter.navigateForResult].
     *
     * @property destination the destination.
     * @property route the route.
     * @property key the key of the result the caller waited for.
     * @property options how the stack was to change.
     * @since 1.0.0
     */
    public class NavigateForResult(
        public val destination: Destination<*, *>,
        public val route: Route,
        public val key: ResultKey<*>,
        public val options: NavigationOptions,
    ) : PageCall {
        override fun equals(other: Any?): Boolean = other is NavigateForResult && other.values() == values()

        override fun hashCode(): Int = values().hashCode()

        override fun toString(): String = "NavigateForResult(${destination.id}, ${classOf(route)}, ${key.name})"

        private fun values(): List<Any> = listOf(destination, route, key, options)
    }

    /**
     * A call of [com.davils.kiro.application.addon.navigation.stack.PageRouter.back].
     *
     * @since 1.0.0
     */
    public object Back : PageCall {
        /**
         * Shows the kind of the call.
         *
         * @return the call as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Back"
    }

    /**
     * A call of [com.davils.kiro.application.addon.navigation.stack.PageRouter.forward].
     *
     * @since 1.0.0
     */
    public object Forward : PageCall {
        /**
         * Shows the kind of the call.
         *
         * @return the call as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Forward"
    }

    /**
     * A call of [com.davils.kiro.application.addon.navigation.stack.PageRouter.backTo].
     *
     * @property id the id of the entry to go back to.
     * @since 1.0.0
     */
    public class BackTo(public val id: EntryId) : PageCall {
        override fun equals(other: Any?): Boolean = other is BackTo && other.id == id

        override fun hashCode(): Int = id.hashCode()

        override fun toString(): String = "BackTo($id)"
    }

    /**
     * A call of [com.davils.kiro.application.addon.navigation.stack.PageRouter.setStack].
     *
     * @param routes the routes of the new stack, from the bottom to the top.
     * @since 1.0.0
     */
    public class SetStack(routes: List<Route>) : PageCall {
        /**
         * The routes of the new stack, from the bottom to the top.
         *
         * @since 1.0.0
         */
        public val routes: List<Route> = routes.toList()

        override fun equals(other: Any?): Boolean = other is SetStack && other.routes == routes

        override fun hashCode(): Int = routes.hashCode()

        override fun toString(): String = "SetStack(routes=${routes.size})"
    }
}

private fun idOf(destination: Destination<*, *>?): String = destination?.id ?: "route"

private fun classOf(route: Route): String = route::class.simpleName.orEmpty()
