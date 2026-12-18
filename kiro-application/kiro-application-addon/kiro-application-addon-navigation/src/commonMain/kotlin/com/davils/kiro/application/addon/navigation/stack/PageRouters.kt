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

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route

/**
 * Opens [route] of [destination] with the options [block] describes.
 *
 * @param R the class of the route.
 * @param destination the destination.
 * @param route the route.
 * @param block describes the options.
 * @return the result of [PageRouter.navigate].
 * @since 1.0.0
 */
public suspend fun <R : Route> PageRouter.navigate(
    destination: Destination<R, *>,
    route: R,
    block: NavigationOptionsBuilder.() -> Unit,
): NavigationResult {
    val options = NavigationOptionsBuilder().apply(block)
    return navigate(destination = destination, route = route, options = options.build())
}

/**
 * Replaces the whole stack with entries of [routes], bottom first.
 *
 * @param routes the routes.
 * @return the result of [PageRouter.setStack].
 * @throws IllegalArgumentException if [routes] is empty.
 * @since 1.0.0
 */
public suspend fun PageRouter.setStack(vararg routes: Route): NavigationResult = setStack(routes.toList())

/**
 * Makes the key of a result of the type [T].
 *
 * @param T the type of the result.
 * @param name the name of the key, shown by `toString`.
 * @return a new key, different from every other.
 * @since 1.0.0
 */
public inline fun <reified T : Any> resultKey(name: String): ResultKey<T> =
    ResultKey(name = name, valueClass = T::class)
