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

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.translation.core.message.Message

internal class Target private constructor(
    val destination: Destination<*, *>,
    val route: Route,
    private val opener: (ContextSource) -> Result<Controller>,
    private val titler: () -> Result<Message>,
    private val linker: () -> RouteLink?,
) {
    fun open(contexts: ContextSource): Result<Controller> = opener(contexts)

    fun titled(): Result<Message> = titler()

    fun linkOf(): RouteLink? = linker()

    fun isSameAs(other: Target): Boolean = other.destination === destination && other.route == route

    override fun toString(): String = "Target(${destination.id})"

    companion object {
        fun <R : Route> of(destination: Destination<R, *>, route: R): Target = Target(
            destination = destination,
            route = route,
            opener = { contexts -> destination.open(route = route, contexts = contexts) },
            titler = { destination.titled(route) },
            linker = { destination.linkOf(route) },
        )
    }
}
