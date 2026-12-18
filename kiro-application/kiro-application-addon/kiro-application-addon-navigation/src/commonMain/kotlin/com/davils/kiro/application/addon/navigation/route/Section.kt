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

package com.davils.kiro.application.addon.navigation.route

import com.davils.kiro.application.addon.navigation.stack.internal.Target

/**
 * A section of a destination, such as a tab: a [destination] that is opened with [start] in a stack of its own when
 * an entry of the destination is created. Declared with `sections { }` of [DestinationBuilder].
 *
 * Immutable; compared by identity. Its `toString` shows the id of its destination, never the route.
 *
 * @property destination the destination of the first entry of the section.
 * @property start the route of the first entry of the section.
 * @since 1.0.0
 */
public class Section internal constructor(public val destination: Destination<*, *>, public val start: Route) {
    internal val target: Target = checkNotNull(destination.targetOf(start)) { "The start is no route of the section" }

    /**
     * Shows the id of the destination.
     *
     * @return the section as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Section(${destination.id})"
}
