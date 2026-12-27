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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.principal.Principal

/**
 * The entries of a [PageRouter], bottom first, and what going forward would open again.
 *
 * Immutable. Its `toString` shows counts only.
 *
 * @since 1.0.0
 */
public class BackStack internal constructor(
    entries: List<Entry>,
    internal val forwardTargets: List<Target>,
    internal val owner: Principal? = null,
) {
    /**
     * The entries, the bottom first and the top last.
     *
     * @since 1.0.0
     */
    public val entries: List<Entry> = entries.immutableList()

    /**
     * The destinations going forward would open again, the nearest first; at most
     * [com.davils.kiro.application.addon.navigation.Limits.MAX_FORWARD].
     *
     * @since 1.0.0
     */
    public val forward: List<Destination<*, *>> = destinationsOf(forwardTargets)

    /**
     * The entry on top, or `null` for an empty stack.
     *
     * @since 1.0.0
     */
    public val top: Entry? get() = entries.lastOrNull()

    /**
     * The topmost entry shown as a page, which the dialogs and sheets above it cover; `null` for an empty stack.
     *
     * @since 1.0.0
     */
    public val page: Entry? get() = entries.lastOrNull { entry -> entry.destination.presentation == Presentation.Page }

    /**
     * The dialogs and sheets above [page], the bottom first.
     *
     * @since 1.0.0
     */
    public val overlays: List<Entry> get() = entries.takeLastWhile { entry -> entry !== page }

    /**
     * Whether [PageRouter.back] has an entry to go back to.
     *
     * @since 1.0.0
     */
    public val hasBack: Boolean get() = entries.size > 1

    /**
     * Whether [PageRouter.forward] has something to open again.
     *
     * @since 1.0.0
     */
    public val hasForward: Boolean get() = forwardTargets.isNotEmpty()

    /**
     * Shows the number of entries and of forward steps.
     *
     * @return the stack as text.
     * @since 1.0.0
     */
    override fun toString(): String = "BackStack(entries=${entries.size}, forward=${forward.size})"

    /**
     * The empty stack.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The stack without entries.
         *
         * @since 1.0.0
         */
        public val EMPTY: BackStack = BackStack(entries = emptyList(), forwardTargets = emptyList())

        private fun destinationsOf(targets: List<Target>): List<Destination<*, *>> {
            val destinations = targets.map { target -> target.destination }
            return destinations.immutableList()
        }
    }
}
