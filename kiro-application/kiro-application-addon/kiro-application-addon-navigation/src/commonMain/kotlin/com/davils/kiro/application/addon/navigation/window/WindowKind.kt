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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.internal.Names
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.window.internal.WindowKindSpec
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceSettings
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.collection.immutableSet
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlin.reflect.KClass
import kotlin.reflect.safeCast

/**
 * A kind of window, a top-level value made with [windowKind]: the destination it starts with, the destinations it
 * may show, how many of it may be open, what closing the last window does and the controller each window gets.
 *
 * A kind is its own key: the navigation finds it by identity, and its [id] names it in snapshots and telemetry.
 * Immutable and thread-safe.
 *
 * @param C the class of the controller of a window; [NoController] for a kind without one.
 * @since 1.0.0
 */
public class WindowKind<C : Controller> internal constructor(spec: WindowKindSpec<C>) : Validatable {
    private val startOrNull: Destination<*, *>? = spec.start

    internal val startRoute: Route? = spec.startRoute
    internal val workspace: WorkspaceSettings<C>? = spec.kept.workspace

    private val store: ((C) -> WindowStore?)? = spec.kept.store

    internal val conditions: List<RedirectCondition> = spec.conditions.immutableList()

    private val hasController: Boolean = spec.controller != null || spec.controllerClass == NoController::class

    private val controller: (WindowContext) -> C = spec.controller ?: noController(spec.controllerClass)

    private val allowed: Set<Destination<*, *>> = allowedOf(spec.destinations)

    /**
     * The id of the kind, a dotted name in lower case such as `main` or `projects.window`.
     *
     * @since 1.0.0
     */
    public val id: String = spec.id

    /**
     * The class every controller of a window of this kind is checked against.
     *
     * @since 1.0.0
     */
    public val controllerClass: KClass<C> = spec.controllerClass

    /**
     * The destination a window of this kind starts with, which must be a page that needs no role.
     *
     * @since 1.0.0
     */
    public val start: Destination<*, *> get() = checkNotNull(startOrNull) { "The window kind has no start" }

    /**
     * The destinations a window of this kind may show, the destinations of their sections included; empty for every
     * destination of the navigation.
     *
     * @since 1.0.0
     */
    public val destinations: Set<Destination<*, *>> = spec.destinations.immutableSet()

    /**
     * How many windows of this kind may be open at a time.
     *
     * @since 1.0.0
     */
    public val instances: WindowInstances = spec.behavior.instances

    /**
     * What happens when the user closes the last window and it is of this kind.
     *
     * @since 1.0.0
     */
    public val onLastClosed: LastWindowPolicy = spec.behavior.onLastClosed

    /**
     * Which other windows close together with a window of this kind.
     *
     * @since 1.0.0
     */
    public val closing: WindowClosing = spec.behavior.closing

    /**
     * Where a window of this kind opens.
     *
     * @since 1.0.0
     */
    public val origin: WindowOrigin = spec.behavior.origin

    /**
     * Whether the place of a window of this kind is recorded and restored.
     *
     * @since 1.0.0
     */
    public val memory: WindowMemory = spec.behavior.memory

    /**
     * Where a window of this kind opens when the place kept for it is out of reach.
     *
     * @since 1.0.0
     */
    public val rescue: WindowRescue = spec.behavior.rescue

    /**
     * Whether a window of this kind that opens at a kept place shrinks to the work area of its screen.
     *
     * @since 1.0.0
     */
    public val isFitted: Boolean = spec.behavior.isFitted

    /**
     * The menus the windows of the kind show; every menu of the navigation when it is empty.
     *
     * @since 1.0.0
     */
    public val menus: Set<MenuKey> = spec.menus.immutableSet()

    internal fun shows(menu: MenuKey): Boolean = menus.isEmpty() || menu in menus

    internal fun allows(destination: Destination<*, *>): Boolean = allowed.isEmpty() || destination in allowed

    internal fun startTarget(): Target? {
        val route = startRoute ?: return null
        return startOrNull?.targetOf(route)
    }

    internal fun open(context: WindowContext): Result<C> = isolated { controller(context) }

    internal fun storeOf(controller: Controller): Result<WorkspaceStore?> = isolated {
        val typed = controllerClass.safeCast(controller)
        val stored = workspace?.store
        typed?.let { found -> stored?.invoke(found) }
    }

    internal fun placesOf(controller: Controller): Result<WindowStore?> = isolated {
        val typed = controllerClass.safeCast(controller)
        typed?.let { found -> store?.invoke(found) }
    }

    override fun ValidationScope.validate() {
        if (!Names.DESTINATION.matches(id)) fail(::id, "must be a dotted name in lower case", ViolationCodes.INVALID_ID)
        if (!hasController) fail("must declare a controller", ViolationCodes.MISSING_CONTROLLER)
        val first = startOrNull
        if (first == null) {
            fail(::start, "must be declared", ViolationCodes.MISSING_START)
            return
        }
        if (first.presentation != Presentation.Page) {
            fail(::start, "must be shown as a page", ViolationCodes.INVALID_PRESENTATION)
        }
        if (first.roles.isNotEmpty()) fail(::start, "must need no role", ViolationCodes.START_REQUIRES_ROLE)
        if (!allows(first)) fail(::start, "must be one of the destinations", ViolationCodes.START_NOT_ALLOWED)
        val hasTooManyConditions = conditions.size > Limits.MAX_CONDITIONS
        if (hasTooManyConditions) {
            fail("must redirect at most ${Limits.MAX_CONDITIONS} times", ViolationCodes.TOO_MANY_CONDITIONS)
        }
        val hasTooMany = destinations.size > Limits.MAX_DESTINATIONS
        if (hasTooMany) {
            fail(::destinations, "must hold at most ${Limits.MAX_DESTINATIONS}", ViolationCodes.TOO_MANY)
        }
    }

    /**
     * Shows the id.
     *
     * @return the kind as text.
     * @since 1.0.0
     */
    override fun toString(): String = "WindowKind($id)"

    private companion object {
        const val MISSING_CONTROLLER: String = "The window kind has no controller"

        fun <C : Controller> noController(controllerClass: KClass<C>): (WindowContext) -> C {
            val none = controllerClass.safeCast(NoController)
                ?: return { _ -> throw IllegalStateException(MISSING_CONTROLLER) }
            return { _ -> none }
        }

        fun allowedOf(destinations: Set<Destination<*, *>>): Set<Destination<*, *>> {
            val sections = destinations.flatMap { destination -> destination.sections }
            return destinations + sections.map { section -> section.destination }
        }
    }
}
