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

import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.navigation.guard.ConditionBuilder
import com.davils.kiro.application.addon.navigation.guard.RouteGuard
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.route.internal.AdmissionSpec
import com.davils.kiro.application.addon.navigation.route.internal.CodecSpec
import com.davils.kiro.application.addon.navigation.route.internal.DestinationSpec
import com.davils.kiro.application.addon.navigation.route.internal.EntrySpec
import com.davils.kiro.application.addon.navigation.stack.EntryContext
import com.davils.kiro.application.addon.navigation.workspace.Tool
import com.davils.kiro.application.addon.navigation.workspace.ToolBuilder
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import kotlinx.coroutines.flow.StateFlow
import kotlin.experimental.ExperimentalTypeInference
import kotlin.jvm.JvmName
import kotlin.reflect.KClass

/**
 * Describes a [Destination]: its parameters, its codec, its presentation, its title, its controller and its content.
 *
 * Every rule is checked when the destination is built, and every problem is reported together. Not thread-safe; it
 * lives for one call of [destination].
 *
 * @param R the class of the routes of the destination.
 * @param C the class of the controller of an entry.
 * @since 1.0.0
 */
@DavilsDsl
public class DestinationBuilder<R : Route, C : Controller> internal constructor(
    private val id: String,
    private val path: String,
    private val routeClass: KClass<R>,
    private val controllerClass: KClass<C>,
) : ValidatingBuilder<Destination<R, C>>() {
    private val parameters: MutableList<Parameter<*>> = mutableListOf()
    private var encoder: (ParameterWriter.(R) -> Unit)? = null
    private var decoder: (ParameterReader.() -> R)? = null
    private var title: ((R) -> Message)? = null
    private var controller: ((EntryContext<R>) -> C)? = null
    private var content: (@Composable (C) -> Unit)? = null
    private var tool: Tool<C>? = null
    private val guards: MutableList<RouteGuard> = mutableListOf()
    private var sections: List<Section> = emptyList()
    private val roles: MutableSet<String> = linkedSetOf()
    private val conditions: MutableList<RedirectCondition> = mutableListOf()

    override val subject: String get() = "destination"

    /**
     * How the entries of the destination are shown; [Presentation.Page] by default.
     *
     * @since 1.0.0
     */
    public var presentation: Presentation = Presentation.Page
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Declares the path parameter [name], which a placeholder `{name}` of the path template must name.
     *
     * @param T the type of the value.
     * @param name the name, in lower case such as `id` or `server-id`, of at most
     *   [com.davils.kiro.application.addon.navigation.Limits.MAX_NAME_LENGTH] characters.
     * @param type how the value is written and read.
     * @return the parameter, for the encoder and the decoder.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun <T : Any> parameter(name: String, type: ParameterType<T>): Parameter<T> =
        declared(Parameter(name = name, type = type, kind = ParameterKind.Path))

    /**
     * Declares the optional query parameter [name].
     *
     * @param T the type of the value.
     * @param name the name, in lower case such as `tab` or `sort-by`, of at most
     *   [com.davils.kiro.application.addon.navigation.Limits.MAX_NAME_LENGTH] characters.
     * @param type how the value is written and read.
     * @return the parameter, for the encoder and the decoder.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun <T : Any> query(name: String, type: ParameterType<T>): Parameter<T> =
        declared(Parameter(name = name, type = type, kind = ParameterKind.Query))

    /**
     * Declares how a route is written as a link, replacing an encoder declared before. Required when the destination
     * has parameters.
     *
     * The block must be pure; it runs contained, so an exception makes the link fail.
     *
     * @param block writes every path parameter and the query parameters that have a value.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun encode(block: ParameterWriter.(route: R) -> Unit) {
        checkOpen()
        encoder = block
    }

    /**
     * Declares how a route is read from a link, replacing a decoder declared before. Required for every destination,
     * so that a link and a snapshot can open it.
     *
     * The block must be pure; it runs contained, so an exception makes the link fail.
     *
     * @param block creates the route from the values of its parameters.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun decode(block: ParameterReader.() -> R) {
        checkOpen()
        decoder = block
    }

    /**
     * Declares the title of an entry, replacing a title declared before; the id of the destination by default.
     *
     * The block runs contained; when it fails, the title is the id of the destination.
     *
     * @param block returns the title of a route.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun title(block: (route: R) -> String) {
        checkOpen()
        title = { route -> Message.of(block(route)) }
    }

    /**
     * Declares the translated title of an entry, which follows the language of the application, replacing a title
     * declared before.
     *
     * The block runs contained; when it fails, the title is the id of the destination.
     *
     * @param block returns the title of a route.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    @JvmName("translatedTitle")
    @OptIn(ExperimentalTypeInference::class)
    @OverloadResolutionByLambdaReturnType
    public fun title(block: (route: R) -> Message) {
        checkOpen()
        title = block
    }

    /**
     * Declares how the controller of an entry is created, replacing a factory declared before. Required unless the
     * controller class is [com.davils.kiro.application.core.controller.NoController].
     *
     * The factory runs contained when the entry is created, before the stack changes: an exception fails the
     * navigation with `Failed` and leaves the stack as it was. The controller lives as long as the entry; when it is
     * a [com.davils.kiro.application.addon.navigation.guard.LeaveGuard], it is asked before the entry is closed.
     *
     * @param factory creates the controller from the context of the entry.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun controller(factory: (context: EntryContext<R>) -> C) {
        checkOpen()
        controller = factory
    }

    /**
     * Makes the destination a tool window in every window with a workspace, replacing what was declared before. It must
     * be a page without parameters. In other windows it stays a page like every other one.
     *
     * @param block describes its button, its header and the edge it comes to first.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun tool(block: ToolBuilder<C>.() -> Unit = {}) {
        checkOpen()
        val builder = ToolBuilder<C>().apply(block)
        tool = builder.build()
    }

    /**
     * Declares what an entry of the destination shows, replacing content declared before. Required for every
     * destination.
     *
     * The outlet of a window calls it with the controller of the entry, inside the frame of the entry: a page fills
     * the outlet, a dialog or a sheet fills its overlay.
     *
     * @param block shows an entry from its controller.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun content(block: @Composable (controller: C) -> Unit) {
        checkOpen()
        content = block
    }

    /**
     * Adds [guard], which is asked before an entry of the destination is created, after the guards added before;
     * at most [com.davils.kiro.application.addon.navigation.Limits.MAX_GUARDS].
     *
     * @param guard the guard.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun guard(guard: RouteGuard) {
        checkOpen()
        guards += guard
    }

    /**
     * Declares the sections of the destination, replacing sections declared before.
     *
     * @param block declares the sections.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun sections(block: SectionsBuilder.() -> Unit) {
        checkOpen()
        val builder = SectionsBuilder().apply(block)
        sections = builder.sections.toList()
    }

    /**
     * Requires [roles] of the current [com.davils.kore.core.principal.Principal], in addition to the roles required
     * before. A route of the destination is denied with `ROLE_REQUIRED` without a principal or when it lacks one of
     * them, before any guard is asked; when the principal loses one, the entries of the destination are closed by
     * force and the fallback is opened.
     *
     * At most [com.davils.kiro.application.addon.navigation.Limits.MAX_ROLES] roles, each of at most
     * [com.davils.kiro.application.addon.navigation.Limits.MAX_ROLE_LENGTH] characters without whitespace.
     *
     * @param roles the roles.
     * @throws IllegalStateException if the destination was built already.
     * @since 1.0.0
     */
    public fun requires(vararg roles: String) {
        checkOpen()
        this.roles += roles
    }

    /**
     * Redirects the router of a window to [to] while [condition] is true and an entry of this destination is its top
     * page, as [ConditionBuilder] describes. The redirects of the navigation and of the window kind come first; among
     * those of this destination, the one declared first wins.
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

    override fun assemble(): Destination<R, C> = Destination(
        DestinationSpec(
            id = id,
            path = path,
            routeClass = routeClass,
            controllerClass = controllerClass,
            presentation = presentation,
            codec = CodecSpec(parameters = parameters, encoder = encoder, decoder = decoder),
            title = title,
            entry = EntrySpec(controller = controller, content = content, tool = tool),
            admission = AdmissionSpec(
                guards = guards.toList(),
                roles = roles.toSet(),
                conditions = conditions.toList(),
            ),
            sections = sections,
        ),
    )

    private fun <T : Any> declared(parameter: Parameter<T>): Parameter<T> {
        checkOpen()
        parameters += parameter
        return parameter
    }
}
