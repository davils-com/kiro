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

import com.davils.kiro.application.addon.navigation.guard.ConditionBuilder
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.internal.MenuSettings
import com.davils.kiro.application.addon.navigation.internal.RedirectRules
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.menu.MenuBuilder
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.MenuOrder
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.StackOverflow
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.state.SnapshotStore
import com.davils.kiro.application.addon.navigation.ui.InterfaceBuilder
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.kore.core.principal.Principal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Describes the addon [Navigation]: its window kinds, destinations, fallback, principal, menus, snapshot store,
 * timeouts, platform, overflow policy, reactive redirects and how it shows the application.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class NavigationBuilder internal constructor() : ValidatingBuilder<NavigationConfiguration>() {
    private val kinds: MutableList<WindowKind<*>> = mutableListOf()
    private val destinations: MutableList<Destination<*, *>> = mutableListOf()
    private val menus: MutableList<Menu> = mutableListOf()
    private val conditions: MutableList<RedirectCondition> = mutableListOf()
    private var fallback: Target? = null
    private var principal: StateFlow<Principal?> = MutableStateFlow(null)
    private var store: SnapshotStore? = null
    private var timeouts: Timeouts = Timeouts.DEFAULT
    private var ui: InterfaceConfiguration? = null
    private var declaredPlatform: WindowPlatform? = null

    override val subject: String get() = "navigation"

    /**
     * What the platform can do with windows. Unless it is set, it is that of the platform the [ui] shows on, such as
     * one window and tabs in the browser, and [WindowPlatform.MULTIPLE] without a [ui].
     *
     * @since 1.0.0
     */
    public var platform: WindowPlatform
        get() {
            val shown = ui?.platform
            return declaredPlatform ?: shown?.windows ?: WindowPlatform.MULTIPLE
        }
        set(value) {
            checkOpen()
            declaredPlatform = value
        }

    /**
     * What a navigation does that would put more than [Limits.MAX_STACK_DEPTH] entries on a stack;
     * [StackOverflow.Refuse] by default.
     *
     * @since 1.0.0
     */
    public var overflow: StackOverflow = StackOverflow.Refuse
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The order of what other addons add to a menu; [MenuOrder.Installed] by default.
     *
     * @since 1.0.0
     */
    public var menuOrder: MenuOrder = MenuOrder.Installed
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Adds window kinds; the first opens when the host started and no snapshot was restored.
     *
     * The first is the main kind of the application. A window of any other kind, also of one an addon contributes,
     * opens in the middle of the window it was opened from and its place is not kept, unless its
     * [WindowKind.origin] and [WindowKind.memory] say otherwise.
     *
     * @param kinds the kinds.
     * @since 1.0.0
     */
    public fun windows(vararg kinds: WindowKind<*>) {
        checkOpen()
        this.kinds += kinds
    }

    /**
     * Adds destinations.
     *
     * @param destinations the destinations.
     * @since 1.0.0
     */
    public fun destinations(vararg destinations: Destination<*, *>) {
        checkOpen()
        this.destinations += destinations
    }

    /**
     * Shows [route] of [destination] where an entry was revoked or withdrawn and nothing is left, and for a link no
     * destination matches.
     *
     * @param R the class of the route.
     * @param destination the destination, a page that needs no role.
     * @param route the route.
     * @since 1.0.0
     */
    public fun <R : Route> fallback(destination: Destination<R, *>, route: R) {
        checkOpen()
        fallback = Target.of(destination, route)
    }

    /**
     * Checks the roles of the navigation against [principal]; a navigation without one knows no principal, so only
     * destinations without roles open.
     *
     * When another person signs in, or nobody is signed in anymore, what belonged to the person before ends: the pages
     * kept for a step forward, the navigation that runs and those that wait. The pages that are open stay as long as
     * the roles allow them. To begin anew for the next person, describe a [redirectWhen] with `isForced` and
     * `Launch.Reset`, or set the stack.
     *
     * @param principal the principal, `null` while nobody is signed in.
     * @since 1.0.0
     */
    public fun principal(principal: StateFlow<Principal?>) {
        checkOpen()
        this.principal = principal
    }

    /**
     * Describes the menu of [key]; a menu described twice is shown as one.
     *
     * @param key the key.
     * @param block describes the entries.
     * @since 1.0.0
     */
    public fun menu(key: MenuKey, block: MenuBuilder.() -> Unit) {
        checkOpen()
        val builder = MenuBuilder()
        builder.block()
        menus += Menu(key = key, entries = builder.entries())
    }

    /**
     * Adds menus described with [com.davils.kiro.application.addon.navigation.menu.menu].
     *
     * @param menus the menus.
     * @since 1.0.0
     */
    public fun menus(vararg menus: Menu) {
        checkOpen()
        this.menus += menus
    }

    /**
     * Keeps a snapshot of the windows in [store] when the addon stops and restores it when the host started.
     *
     * @param store the store.
     * @since 1.0.0
     */
    public fun snapshots(store: SnapshotStore) {
        checkOpen()
        this.store = store
    }

    /**
     * Describes the timeouts.
     *
     * @param block describes the timeouts.
     * @since 1.0.0
     */
    public fun timeouts(block: TimeoutsBuilder.() -> Unit) {
        checkOpen()
        val builder = TimeoutsBuilder()
        builder.block()
        timeouts = builder.build()
    }

    /**
     * Redirects the router of every window to [to] while [condition] is true, as [ConditionBuilder] describes. The
     * redirects of the navigation come first, in the order they are declared, then those of the window kind, then
     * those of the top page.
     *
     * @param condition the condition; a flow that fails counts as false.
     * @param to the route to show, of a destination of the navigation that is a page and needs no role.
     * @param block describes how the redirect behaves.
     * @since 1.0.0
     */
    public fun redirectWhen(condition: StateFlow<Boolean>, to: Route, block: ConditionBuilder.() -> Unit = {}) {
        checkOpen()
        conditions += ConditionBuilder.conditionOf(condition = condition, to = to, block = block)
    }

    /**
     * Shows the application to its user, at most once: `run()` of the application then shows its windows on the desktop
     * or in the browser, with the theme, the shell and the titles described here. Without it the navigation draws
     * nothing, and the application shows the [Router] itself.
     *
     * Only an application described with `kiro { }` can show itself; a plain host refuses the addon with a `ui`.
     *
     * @param block describes the interface.
     * @since 1.0.0
     */
    public fun ui(block: InterfaceBuilder.() -> Unit) {
        val described = nested(builder = InterfaceBuilder(), property = NavigationConfiguration::ui, block = block)
        ui = described ?: ui
    }

    override fun assemble(): NavigationConfiguration = NavigationConfiguration(
        kinds = kinds.toList(),
        destinations = destinations.toList(),
        menu = MenuSettings(menus = menus.toList(), order = menuOrder),
        rules = RedirectRules(conditions = conditions.toList(), fallback = fallback),
        principal = principal,
        store = store,
        timeouts = timeouts,
        platform = platform,
        overflow = overflow,
        ui = ui,
    )
}
