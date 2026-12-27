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

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationIndex
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationLookup
import kotlinx.coroutines.flow.StateFlow

internal class Directory(
    private val index: DestinationIndex,
    private val gone: StateFlow<Set<Destination<*, *>>>,
) : DestinationLookup {
    override fun destinationOf(route: Route): Destination<*, *>? =
        index.destinationOf(route)?.takeIf { found -> found !in gone.value }

    override fun isKnown(destination: Destination<*, *>): Boolean =
        destination !in gone.value && index.isKnown(destination)
}
