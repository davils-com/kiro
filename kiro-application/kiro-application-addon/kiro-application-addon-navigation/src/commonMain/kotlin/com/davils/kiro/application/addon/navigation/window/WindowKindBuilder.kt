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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.guard.ConditionBuilder
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.internal.routeWithoutParameters
import com.davils.kiro.application.addon.navigation.window.internal.WindowBehavior
import com.davils.kiro.application.addon.navigation.window.internal.WindowKept
import com.davils.kiro.application.addon.navigation.window.internal.WindowKindSpec
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceBuilder
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceSettings
import com.davils.kiro.application.core.controller.Controller
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import kotlinx.coroutines.flow.StateFlow
import kotlin.reflect.KClass

/**
 * Describes a [WindowKind]; [windowKind] makes one.
 *
 * Not thread-safe; it lives for one description.
 *
 * @param C the class of the controller of a window.
 * @since 1.0.0
 */
@DavilsDsl
public class WindowKindBuilder<C : Controller> internal constructor(
    private val id: String,
    private val controllerClass: KClass<C>,
) : ValidatingBuilder<WindowKind<C>>() {
    private var start: Destination<*, *>? = null
    private var startRoute: Route? = null
    private var controller: ((WindowContext) -> C)? = null
    private val destinations: MutableSet<Destination<*, *>> = linkedSetOf()
    private val conditions: MutableList<RedirectCondition> = mutableListOf()
    private val menus: MutableSet<MenuKey> = linkedSetOf()
    private var workspace: WorkspaceSettings<C>? = null
    private var store: ((C) -> WindowStore?)? = null

    override val subject: String get() = "window kind"

    /**
     * How many windows of the kind may be open at a time; [WindowInstances.Multiple] by default.
     *
     * @since 1.0.0
     */
    public var instances: WindowInstances = WindowInstances.Multiple
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * What happens when the user closes the last window and it is of the kind; [LastWindowPolicy.Exit] by default.
     *
     * @since 1.0.0
     */
    public var onLastClosed: LastWindowPolicy = LastWindowPolicy.Exit
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Which other windows close together with a window of the kind; [WindowClosing.Alone] by default.
     *
     * @since 1.0.0
     */
    public var closing: WindowClosing = WindowClosing.Alone
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Where a window of the kind opens; [WindowOrigin.Automatic] by default, which puts a window of every kind but the
     * main one in the middle of the window it was opened from.
     *
     * @since 1.0.0
     */
    public var origin: WindowOrigin = WindowOrigin.Automatic
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * What is recorded and restored of the place of a window of the kind; [WindowMemory.Automatic] by default, which
     * keeps only that of the main kind.
     *
     * @since 1.0.0
     */
    public var memory: WindowMemory = WindowMemory.Automatic
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Where a window of the kind opens when the place kept for it is out of reach, because its screen is gone or the
     * resolution changed; [WindowRescue.Center] by default.
     *
     * @since 1.0.0
     */
    public var rescue: WindowRescue = WindowRescue.Center
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether a window of the kind that opens at a kept place shrinks to the work area of its screen, such as after a
     * change to a lower resolution; `true` by default.
     *
     * @since 1.0.0
     */
    public var isFitted: Boolean = true
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Starts each window of the kind with [route] of [destination], unless it is opened with a route of [destination]
     * itself.
     *
     * @param R the class of the route.
     * @param destination the destination, a page that needs no role.
     * @param route the route.
     * @since 1.0.0
     */
    public fun <R : Route> start(destination: Destination<R, *>, route: R) {
        checkOpen()
        start = destination
        startRoute = route
    }

    /**
     * Starts each window of the kind with [destination]. A destination without parameters starts with the route its
     * decoder makes from no parameters; a window of a destination with parameters must be opened with one of its
     * routes.
     *
     * @param destination the destination, a page that needs no role.
     * @since 1.0.0
     */
    public fun start(destination: Destination<*, *>) {
        checkOpen()
        start = destination
        startRoute = destination.routeWithoutParameters()
    }

    /**
     * Declares how the controller of a window is created, replacing a factory declared before. Required unless the
     * controller class is [com.davils.kiro.application.core.controller.NoController].
     *
     * The factory runs contained when a window opens, before its first entry is created, so that the controllers of its
     * pages find it through [WindowHandle.controllerOf]: an exception refuses the window with `Failed`. The controller
     * lives as long as the window. It is asked nothing when the window closes; that is up to the leave guards of the
     * pages.
     *
     * @param factory creates the controller from the context of the window.
     * @throws IllegalStateException if the kind was built already.
     * @since 1.0.0
     */
    public fun controller(factory: (context: WindowContext) -> C) {
        checkOpen()
        controller = factory
    }

    /**
     * Limits the windows of the kind to [destinations] and the destinations of their sections; a window may show
     * every destination of the navigation when this is never called.
     *
     * @param destinations the destinations, the start among them.
     * @since 1.0.0
     */
    public fun destinations(vararg destinations: Destination<*, *>) {
        checkOpen()
        this.destinations += destinations
    }

    /**
     * Redirects the router of every window of the kind to [to] while [condition] is true, as [ConditionBuilder]
     * describes. The redirects of the navigation come first, then those of the kind in the order they are declared,
     * then those of the top page.
     *
     * @param condition the condition; a flow that fails counts as false.
     * @param to the route to show, of a page that needs no role.
     * @param block describes how the redirect behaves.
     * @since 1.0.0
     */
    public fun redirectWhen(condition: StateFlow<Boolean>, to: Route, block: ConditionBuilder.() -> Unit = {}) {
        checkOpen()
        conditions += ConditionBuilder.conditionOf(condition = condition, to = to, block = block)
    }

    /**
     * Limits the windows of the kind to the menus of [keys]; a window shows every menu of the navigation when this is
     * never called.
     *
     * @param keys the keys of the menus.
     * @since 1.0.0
     */
    public fun menus(vararg keys: MenuKey) {
        checkOpen()
        menus += keys
    }

    /**
     * Gives every window of the kind a [com.davils.kiro.application.addon.navigation.workspace.Workspace], replacing
     * one declared before: its pages become tabs that the user splits, moves and takes out as windows of their own, and
     * destinations with a [com.davils.kiro.application.addon.navigation.workspace.Tool] become tool windows.
     *
     * The start stays the page a window shows while no tab is open. Without this call a window shows one page at a
     * time.
     *
     * @param block describes the workspace.
     * @throws IllegalStateException if the kind was built already.
     * @since 1.0.0
     */
    public fun workspace(block: WorkspaceBuilder<C>.() -> Unit = {}) {
        checkOpen()
        val builder = WorkspaceBuilder<C>().apply(block)
        workspace = builder.build()
    }

    /**
     * Declares where the place of a window is kept beyond the life of the application, replacing what was declared
     * before. Without it only a snapshot keeps it. A kind whose [memory] forgets the place never asks it.
     *
     * @param factory returns the store for the controller of the window, or `null` to keep nothing. It runs contained,
     *   once for each window before it opens.
     * @throws IllegalStateException if the kind was built already.
     * @since 1.0.0
     */
    public fun store(factory: (controller: C) -> WindowStore?) {
        checkOpen()
        store = factory
    }

    override fun assemble(): WindowKind<C> = WindowKind(
        WindowKindSpec(
            id = id,
            start = start,
            startRoute = startRoute,
            destinations = destinations.toSet(),
            behavior = WindowBehavior(
                instances = instances,
                onLastClosed = onLastClosed,
                closing = closing,
                origin = origin,
                memory = memory,
                rescue = rescue,
                isFitted = isFitted,
            ),
            conditions = conditions.toList(),
            menus = menus.toSet(),
            controllerClass = controllerClass,
            controller = controller,
            kept = WindowKept(workspace = workspace, store = store),
        ),
    )
}
