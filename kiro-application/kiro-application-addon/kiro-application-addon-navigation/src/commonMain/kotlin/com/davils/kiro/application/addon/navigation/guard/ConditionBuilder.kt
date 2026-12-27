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

import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kore.core.annotation.DavilsDsl
import kotlinx.coroutines.flow.StateFlow

/**
 * Describes how a reactive redirect behaves, the block of `redirectWhen`.
 *
 * While its condition is true, the page router of each window it applies to shows the route it redirects to. The
 * redirect is a navigation of the kind [NavigationKind.Condition]: it runs through the pipeline, the roles and the
 * route guards of its destination like any other. The defaults suit a lock screen: the user is sent there, may go
 * nowhere else while the condition holds, and comes back to the page they left once it ends, with the dialogs and
 * sheets above it.
 *
 * With [isHolding] the redirect holds the window from the moment its condition is true, also before its page is open
 * and when that page fails to open:
 *
 * - every navigation to a destination that is not allowed is denied, also where a route guard leads there, and a
 *   request that still runs is cancelled with its question;
 * - the actions of the menus do not run, neither by a click nor by their shortcut, unless [allowAction] lists them,
 *   and the menus show only what is allowed;
 * - the pages under its page are not asked whether they may close, so a window with unsaved changes stays open;
 * - a new window for a page that is not allowed is refused.
 *
 * It covers the navigation. Actions the application registers with the addon Shortcuts itself, jobs and everything
 * the application starts on its own keep running, and an allowed page keeps the shortcuts it handles.
 *
 * Not thread-safe; it lives for one description.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ConditionBuilder internal constructor() {
    private val allowed: MutableSet<Destination<*, *>> = linkedSetOf()
    private val actions: MutableSet<String> = linkedSetOf()

    /**
     * Whether the redirect closes what it replaces by force, without asking the leave guards, like a revocation;
     * `false` by default. Without force, a leave guard may keep an entry, and the redirect is tried again each time
     * the router settles a request, for as long as the condition holds.
     *
     * @since 1.0.0
     */
    public var isForced: Boolean = false

    /**
     * Whether the router returns to the page it showed before the redirect when the condition turns false again,
     * closing the redirect; `true` by default. Only the leave guards of allowed pages opened above the redirect are
     * asked, and when one refuses, only the redirect closes. When the page before was closed in between, nothing
     * happens.
     *
     * @since 1.0.0
     */
    public var isReturning: Boolean = true

    /**
     * Whether every other navigation is denied with [Denial.CONDITION_ACTIVE] while the condition is true, except
     * to the destination of the redirect and to the destinations of [allow]; `true` by default. The section of an
     * allowed page shows its first page, and any other page there needs [allow] as well.
     *
     * @since 1.0.0
     */
    public var isHolding: Boolean = true

    /**
     * How the redirect is put on the stack; [Launch.Push] by default.
     *
     * @since 1.0.0
     */
    public var launch: Launch = Launch.Push

    /**
     * Allows navigation to [destinations] while the condition holds the router.
     *
     * @param destinations the destinations.
     * @since 1.0.0
     */
    public fun allow(vararg destinations: Destination<*, *>) {
        allowed += destinations
    }

    /**
     * Lets the actions of the menus with the given ids run while the condition holds the router, such as one that
     * signs the person out.
     *
     * @param actions the ids of the actions, as [com.davils.kiro.application.addon.navigation.menu.MenuBuilder.action]
     *   declares them.
     * @since 1.0.0
     */
    public fun allowAction(vararg actions: String) {
        this.actions += actions
    }

    internal fun build(condition: StateFlow<Boolean>, to: Route): RedirectCondition = RedirectCondition(
        condition = condition,
        to = to,
        isForced = isForced,
        isReturning = isReturning,
        isHolding = isHolding,
        launch = launch,
        allowed = allowed.toSet(),
        actions = actions.toSet(),
    )

    internal companion object {
        fun conditionOf(
            condition: StateFlow<Boolean>,
            to: Route,
            block: ConditionBuilder.() -> Unit,
        ): RedirectCondition {
            val builder = ConditionBuilder()
            builder.block()
            return builder.build(condition = condition, to = to)
        }
    }
}
