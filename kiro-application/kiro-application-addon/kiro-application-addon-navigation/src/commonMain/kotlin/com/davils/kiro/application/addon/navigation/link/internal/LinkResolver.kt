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

package com.davils.kiro.application.addon.navigation.link.internal

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.route.internal.TemplateSegment
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kore.core.outcome.getOrNull

internal class LinkResolver(destinations: Collection<Destination<*, *>>) {
    private val ordered: List<Destination<*, *>> = destinations.sortedByDescending { destination ->
        destination.path.segments.count { segment -> segment is TemplateSegment.Literal }
    }

    fun targetOf(link: RouteLink): Target? = ordered.firstNotNullOfOrNull { destination ->
        destination.routeOf(link)?.let { route -> destination.targetOf(route) }
    }

    fun stackOf(link: RouteLink): List<Target> {
        val top = targetOf(link) ?: return emptyList()
        val prefixes = link.segments.indices.mapNotNull { count ->
            val prefix = RouteLink.of(link.segments.take(count)).getOrNull()
            prefix?.let(::targetOf)
        }
        return prefixes + top
    }

    override fun toString(): String = "LinkResolver(destinations=${ordered.size})"
}
