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
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.stack.internal.isPermittedFor

internal class ViewSource(val routing: RouterEnvironment, private val directory: DestinationDirectory) {
    val tools: List<Destination<*, *>> get() = directory.all.filter { found -> found.tool != null && isOffered(found) }

    fun isKnown(destination: Destination<*, *>): Boolean = routing.destinations.isKnown(destination)

    fun targetsOf(links: List<RouteLink>): List<Target> {
        val found = links.map(directory::targetOf).takeWhile { target ->
            target != null && isKnown(target.destination)
        }
        return found.filterNotNull()
    }

    override fun toString(): String = "ViewSource(tools=${tools.size})"

    private fun isOffered(destination: Destination<*, *>): Boolean =
        isKnown(destination) && destination.isPermittedFor(routing.principal.value)
}
