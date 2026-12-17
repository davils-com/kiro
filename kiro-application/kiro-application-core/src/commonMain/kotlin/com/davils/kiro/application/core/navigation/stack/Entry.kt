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

package com.davils.kiro.application.core.navigation.stack

import com.davils.kiro.application.core.navigation.route.Destination
import com.davils.kiro.application.core.navigation.route.Route
import com.davils.kiro.application.core.navigation.stack.internal.EntryState
import com.davils.kiro.application.core.navigation.stack.internal.Target
import com.davils.kore.core.identity.UuidV7
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.reflect.safeCast

/**
 * One open route in a stack: its destination, its route, its controller, its title and its lifecycle. Created only
 * by a [PageRouter], and closed for good when it leaves its stack; going forward opens a new entry.
 *
 * Thread-safe; compared by identity. Its `toString` shows the id of its destination and its id, never the route.
 *
 * @since 1.0.0
 */
public class Entry internal constructor(internal val target: Target, internal val scope: CoroutineScope) {
    internal val state: EntryState = EntryState(target.titleOf())

    /**
     * The id of the entry.
     *
     * @since 1.0.0
     */
    public val id: EntryId = EntryId(UuidV7.random())

    /**
     * The destination of the entry.
     *
     * @since 1.0.0
     */
    public val destination: Destination<*, *> get() = target.destination

    /**
     * The route of the entry, an instance of the route class of [destination].
     *
     * @since 1.0.0
     */
    public val route: Route get() = target.route

    /**
     * The title, from the destination at first and from `EntryContext.title` after that.
     *
     * @since 1.0.0
     */
    public val title: StateFlow<String> = state.title.asStateFlow()

    /**
     * The lifecycle.
     *
     * @since 1.0.0
     */
    public val lifecycle: StateFlow<EntryLifecycle> = state.lifecycle.asStateFlow()

    /**
     * The routers of the sections of the entry, or `null` when its destination has no sections.
     *
     * @since 1.0.0
     */
    public val sections: SectionRouter? get() = state.sections.value

    /**
     * Returns the controller of the entry, checked against the controller class of [destination].
     *
     * @param C the class of the controller.
     * @param destination the destination of the entry.
     * @return the controller, or `null` if [destination] is not the destination of this entry.
     * @since 1.0.0
     */
    public fun <C : Any> controllerOf(destination: Destination<*, C>): C? {
        val controller = destination.controllerClass.safeCast(state.controller.value)
        return controller.takeIf { destination === target.destination }
    }

    /**
     * Shows the id of the destination and the id of the entry.
     *
     * @return the entry as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Entry(${destination.id}, ${id.value})"
}
