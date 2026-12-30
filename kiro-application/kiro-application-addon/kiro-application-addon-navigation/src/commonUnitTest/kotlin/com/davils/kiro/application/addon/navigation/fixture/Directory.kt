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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kiro.application.addon.navigation.link.internal.LinkResolver
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationIndex
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationLookup
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.workspace.internal.DestinationDirectory
import kotlinx.coroutines.flow.StateFlow

internal class Directory(
    private val known: List<Destination<*, *>>,
    private val gone: StateFlow<Set<Destination<*, *>>>,
) : DestinationLookup, DestinationDirectory {
    private val index: DestinationIndex = DestinationIndex(known)
    private val resolver: LinkResolver = LinkResolver(known)
    override val all: List<Destination<*, *>> get() = known.filter { found -> found !in gone.value }

    override fun targetOf(link: RouteLink): Target? =
        resolver.targetOf(link)?.takeIf { found -> found.destination !in gone.value }

    override fun destinationOf(route: Route): Destination<*, *>? =
        index.destinationOf(route)?.takeIf { found -> found !in gone.value }

    override fun isKnown(destination: Destination<*, *>): Boolean =
        destination !in gone.value && index.isKnown(destination)
}
