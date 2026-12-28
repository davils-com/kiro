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

package com.davils.kiro.application.addon.navigation.window.internal

import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationLookup
import com.davils.kiro.application.addon.navigation.window.WindowKind

internal class WindowDestinations(
    private val base: DestinationLookup,
    private val kind: WindowKind<*>,
    private val redirects: List<RedirectCondition> = emptyList(),
) : DestinationLookup {
    override fun destinationOf(route: Route): Destination<*, *>? = base.destinationOf(route)?.takeIf(::isAllowed)

    override fun isKnown(destination: Destination<*, *>): Boolean = isAllowed(destination) && base.isKnown(destination)

    private fun isAllowed(destination: Destination<*, *>): Boolean =
        kind.allows(destination) || redirects.any { redirect -> base.destinationOf(redirect.to) === destination }
}
