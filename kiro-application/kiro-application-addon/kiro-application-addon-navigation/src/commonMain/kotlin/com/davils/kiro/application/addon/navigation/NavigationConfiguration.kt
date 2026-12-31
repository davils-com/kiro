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

package com.davils.kiro.application.addon.navigation

import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.internal.MenuSettings
import com.davils.kiro.application.addon.navigation.internal.RedirectRules
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.menu.MenuOrder
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.StackOverflow
import com.davils.kiro.application.addon.navigation.stack.internal.ConditionTargets
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationIndex
import com.davils.kiro.application.addon.navigation.stack.internal.RouterSettings
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.state.SnapshotStore
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.principal.Principal
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlinx.coroutines.flow.StateFlow

/**
 * The validated configuration of the addon [Navigation].
 *
 * Immutable and thread-safe.
 *
 * @param kinds the window kinds.
 * @param destinations the destinations.
 * @param menu the menus and the order of what other addons add to them.
 * @param rules the reactive redirects of every window and the page shown where nothing is left.
 * @property principal the principal whose roles the navigation checks.
 * @property store the snapshot store; `null` when the navigation keeps no snapshot.
 * @property timeouts the timeouts.
 * @property platform what the platform can do with windows.
 * @property overflow what a navigation does that would put more than [Limits.MAX_STACK_DEPTH] entries on a stack.
 * @param ui how the navigation shows the application; `null` when it draws nothing.
 * @since 1.0.0
 */
@OptIn(DavilsInternal::class)
public class NavigationConfiguration internal constructor(
    kinds: List<WindowKind<*>>,
    destinations: List<Destination<*, *>>,
    menu: MenuSettings,
    rules: RedirectRules,
    public val principal: StateFlow<Principal?>,
    public val store: SnapshotStore?,
    public val timeouts: Timeouts,
    public val platform: WindowPlatform,
    public val overflow: StackOverflow,
    internal val ui: InterfaceConfiguration?,
) : Validatable {
    /**
     * The window kinds; the first opens when the host started and no snapshot was restored.
     *
     * @since 1.0.0
     */
    public val kinds: List<WindowKind<*>> = kinds.immutableList()

    /**
     * The destinations.
     *
     * @since 1.0.0
     */
    public val destinations: List<Destination<*, *>> = destinations.immutableList()

    /**
     * The menus.
     *
     * @since 1.0.0
     */
    public val menus: List<Menu> = menu.menus.immutableList()

    /**
     * The order of what other addons add to a menu.
     *
     * @since 1.0.0
     */
    public val menuOrder: MenuOrder = menu.order

    internal val conditions: List<RedirectCondition> = rules.conditions.immutableList()

    internal val fallback: Target? = rules.fallback

    override fun ValidationScope.validate() {
        if (kinds.isEmpty()) fail(::kinds, "must declare a window kind", ViolationCodes.MISSING_WINDOW_KIND)
        val kindIds = kinds.map { kind -> kind.id }
        val areKindsUnique = kindIds.size == kindIds.toSet().size
        if (!areKindsUnique) fail(::kinds, "must declare every window kind once", ViolationCodes.DUPLICATE_KIND)
        validateDestinations()
        with(RouterSettings(fallback = fallback, starts = kinds.mapNotNull { kind -> kind.startTarget() })) {
            validate()
        }
        val scoped = kinds.flatMap { kind -> kind.conditions } + destinations.flatMap { found -> found.conditions }
        with(ConditionTargets(global = conditions, scoped = scoped, lookup = DestinationIndex(destinations))) {
            validate()
        }
        menus.forEach { menu -> with(menu) { validate() } }
    }

    /**
     * Shows the counts, never a route.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "NavigationConfiguration(kinds=${kinds.size}, " +
        "destinations=${destinations.size}, menus=${menus.size}, store=${store != null})"

    private fun ValidationScope.validateDestinations() {
        val hasTooMany = destinations.size > Limits.MAX_DESTINATIONS
        if (hasTooMany) fail(::destinations, "must hold at most ${Limits.MAX_DESTINATIONS}", ViolationCodes.TOO_MANY)
        val ids = destinations.map { destination -> destination.id }
        val classes = destinations.map { destination -> destination.routeClass }
        val isUnique = ids.size == ids.toSet().size && classes.size == classes.toSet().size
        if (!isUnique) {
            fail(
                ::destinations,
                "must declare every destination and route class once",
                ViolationCodes.DUPLICATE_DESTINATION,
            )
        }
        val shapes = destinations.map { destination -> destination.path.shape }
        val areShapesUnique = shapes.size == shapes.toSet().size
        if (!areShapesUnique) {
            fail(::destinations, "must give every destination a path of its own shape", ViolationCodes.DUPLICATE_PATH)
        }
    }
}
