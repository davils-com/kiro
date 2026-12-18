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

package com.davils.kiro.application.addon.navigation.guard

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.Entry

/**
 * A request to open [to], as the guards and the pipeline of the navigation see it.
 *
 * Immutable. Its `toString` shows the id of the destination and the kind, never the route.
 *
 * @property from the entry on top of the stack when the request was made, or `null` for an empty stack.
 * @property to the route to open.
 * @property destination the destination of [to].
 * @property kind what caused the request.
 * @since 1.0.0
 */
public class NavigationRequest internal constructor(
    public val from: Entry?,
    public val to: Route,
    public val destination: Destination<*, *>,
    public val kind: NavigationKind,
) {
    /**
     * Shows the id of the destination and the kind.
     *
     * @return the request as text.
     * @since 1.0.0
     */
    override fun toString(): String = "NavigationRequest(${destination.id}, $kind)"
}
