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

package com.davils.kiro.application.addon.navigation.route

import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.guard.RouteGuard
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.internal.Names
import com.davils.kiro.application.addon.navigation.route.internal.DestinationSpec
import com.davils.kiro.application.addon.navigation.stack.EntryContext
import com.davils.kiro.application.addon.navigation.stack.internal.ContextSource
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.workspace.Tool
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.collection.immutableSet
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlin.reflect.KClass
import kotlin.reflect.safeCast

private const val MISSING_DECODER: String = "The destination has no decoder"

private const val MISSING_CONTROLLER: String = "The destination has no controller"

private const val PAGE_MESSAGE: String = "must be shown as a page when it has sections"
private const val TOOL_MESSAGE: String = "must be shown as a page when it is a tool window"

/**
 * A destination of the navigation: what a route of the class [R] opens, with its path, codec, presentation and the
 * controller of type [C] each of its entries gets and the content it shows. Made by [destination] as a top-level
 * value, like an addon.
 *
 * The [id] is the stable key of the destination in links and snapshots; it never changes once released. A
 * destination is compared by identity and is immutable and thread-safe. Its `toString` shows its id only.
 *
 * @param R the class of the routes of this destination; looked up exactly, never by a supertype.
 * @param C the class of the controller of an entry; [NoController] for a destination without one.
 * @since 1.0.0
 */
public class Destination<R : Route, C : Controller> internal constructor(spec: DestinationSpec<R, C>) : Validatable {
    /**
     * The id, a dotted name in lower case of at most [Limits.MAX_ID_LENGTH] characters, such as
     * `servers.detail`.
     *
     * @since 1.0.0
     */
    public val id: String = spec.id

    /**
     * The class of the routes of this destination.
     *
     * @since 1.0.0
     */
    public val routeClass: KClass<R> = spec.routeClass

    /**
     * The class every controller of this destination is checked against.
     *
     * @since 1.0.0
     */
    public val controllerClass: KClass<C> = spec.controllerClass

    /**
     * How the entries of this destination are shown.
     *
     * @since 1.0.0
     */
    public val presentation: Presentation = spec.presentation

    private val parsedPath: PathTemplate? = PathTemplate.parseOrNull(spec.path)
    private val encoder: (ParameterWriter.(R) -> Unit)? = spec.codec.encoder
    private val hasDecoder: Boolean = spec.codec.decoder != null
    private val decoder: ParameterReader.() -> R =
        spec.codec.decoder ?: { throw NoSuchElementException(MISSING_DECODER) }
    private val title: ((R) -> Message)? = spec.title
    private val hasController: Boolean = spec.entry.controller != null || controllerClass == NoController::class
    private val controller: (EntryContext<R>) -> C = spec.entry.controller ?: noController()
    private val hasContent: Boolean = spec.entry.content != null

    /**
     * What an entry of this destination shows, called by the outlet of a window with the controller of the entry.
     *
     * @since 1.0.0
     */
    public val content: @Composable (controller: C) -> Unit = spec.entry.content ?: { _ -> }

    /**
     * What makes this destination a tool window in a window with a workspace, or `null` for a page.
     *
     * @since 1.0.0
     */
    public val tool: Tool<C>? = spec.entry.tool

    internal val guards: List<RouteGuard> = spec.admission.guards.immutableList()

    internal val conditions: List<RedirectCondition> = spec.admission.conditions.immutableList()

    /**
     * The roles of the current principal that a route of this destination requires; empty for a destination anyone
     * may open.
     *
     * @since 1.0.0
     */
    public val roles: Set<String> = spec.admission.roles.immutableSet()

    /**
     * The sections of this destination, in the order they are shown; empty for a destination without sections.
     *
     * @since 1.0.0
     */
    public val sections: List<Section> = spec.sections.immutableList()

    /**
     * The path template of this destination.
     *
     * @since 1.0.0
     */
    public val path: PathTemplate = parsedPath ?: PathTemplate.ROOT

    /**
     * The parameters of this destination, path parameters and query parameters, in the order they were declared.
     *
     * @since 1.0.0
     */
    public val parameters: List<Parameter<*>> = spec.codec.parameters.immutableList()

    /**
     * Writes [route] as a link with the encoder of this destination.
     *
     * The encoder and the parameter types run contained, so an exception of theirs makes the result `null`.
     *
     * @param route the route.
     * @return the link, or `null` if the encoder failed, left a path parameter unwritten, or a value was refused by
     *   its type or by the rules of [RouteLink].
     * @since 1.0.0
     */
    public fun linkOf(route: R): RouteLink? {
        val values = writtenValuesOf(route) ?: return null
        val segments = path.fill(valuesOf(values = values, kind = ParameterKind.Path))
        val query = valuesOf(values = values, kind = ParameterKind.Query)
        return segments?.let { filled -> RouteLink.of(segments = filled, query = query).getOrNull() }
    }

    /**
     * Reads the route of [link] with the decoder of this destination.
     *
     * The path must match the template exactly, every query parameter must be declared, and every value must be
     * read by its type; the parameter types and the decoder run contained, so an exception of theirs makes the
     * result `null`.
     *
     * @param link the link, which may come from an attacker; it was checked by the rules of [RouteLink].
     * @return the route, or `null` if [link] is no link of this destination.
     * @since 1.0.0
     */
    public fun routeOf(link: RouteLink): R? {
        val texts = textsOf(link) ?: return null
        val values = parameters.mapNotNull { parameter -> decodedOrNull(parameter = parameter, texts = texts) }
        val reader = ParameterReader(values.toMap()).takeIf { values.size == texts.size }
        return reader?.let(::decodedRouteOf)
    }

    /**
     * Returns the title of an entry of [route]: the title function of this destination, or the [id] when it has
     * none or it fails; it runs contained.
     *
     * @param route the route.
     * @return the title.
     * @since 1.0.0
     */
    public fun titleOf(route: R): Message = titled(route).getOrDefault(Message.of(id))

    internal fun titled(route: R): Result<Message> {
        val written = title ?: return Result.success(Message.of(id))
        return isolated { written(route) }
    }

    internal fun targetOf(route: Route): Target? = routeClass.safeCast(route)?.let { typed -> Target.of(this, typed) }

    internal fun open(route: R, contexts: ContextSource): Result<C> {
        val context = contexts.contextOf(route)
        return isolated { controller(context) }
    }

    override fun ValidationScope.validate() {
        if (!Names.DESTINATION.matches(id)) fail(::id, "must be a dotted name in lower case", ViolationCodes.INVALID_ID)
        if (parsedPath == null) fail(::path, "must be a path template", ViolationCodes.INVALID_PATH)
        validateParameters()
        if (!hasDecoder) fail("must declare a decoder", ViolationCodes.MISSING_DECODER)
        val isEncoderMissing = parameters.isNotEmpty() && encoder == null
        if (isEncoderMissing) fail("must declare an encoder for its parameters", ViolationCodes.MISSING_ENCODER)
        if (!hasController) fail("must declare a controller", ViolationCodes.MISSING_CONTROLLER)
        if (!hasContent) fail("must declare its content", ViolationCodes.MISSING_CONTENT)
        val hasTooManyGuards = guards.size > Limits.MAX_GUARDS
        if (hasTooManyGuards) fail("must have at most ${Limits.MAX_GUARDS} guards", ViolationCodes.TOO_MANY)
        validateSections()
        validateTool()
        validateRoles()
        val hasTooManyConditions = conditions.size > Limits.MAX_CONDITIONS
        if (hasTooManyConditions) {
            fail("must redirect at most ${Limits.MAX_CONDITIONS} times", ViolationCodes.TOO_MANY_CONDITIONS)
        }
    }

    /**
     * Shows the id of the destination.
     *
     * @return the destination as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Destination($id)"

    private fun ValidationScope.validateParameters() {
        if (parameters.size > Limits.MAX_QUERY_PARAMETERS) {
            fail(::parameters, "must hold at most ${Limits.MAX_QUERY_PARAMETERS} parameters", ViolationCodes.TOO_MANY)
            return
        }
        each(::parameters, parameters) { parameter ->
            val isNamed = Names.PARAMETER.matches(parameter.name)
            if (!isNamed) fail("must be named in lower case", ViolationCodes.INVALID_PARAMETER)
        }
        val names = parameters.map { parameter -> parameter.name }
        if (names.distinct().size != names.size) {
            fail(::parameters, "must name every parameter once", ViolationCodes.DUPLICATE_PARAMETER)
        }
        val pathParameters = parameters.filter { parameter -> parameter.kind == ParameterKind.Path }
        val pathNames = pathParameters.map { parameter -> parameter.name }
        val isBound = parsedPath == null || pathNames.toSet() == parsedPath.parameterNames.toSet()
        if (!isBound) fail(::parameters, "must match the placeholders of the path", ViolationCodes.UNBOUND_PARAMETER)
    }

    private fun ValidationScope.validateSections() {
        if (sections.size > Limits.MAX_SECTIONS) {
            fail(::sections, "must hold at most ${Limits.MAX_SECTIONS} sections", ViolationCodes.TOO_MANY)
        }
        val destinations = sections.map { section -> section.destination }
        val distinct = destinations.distinctBy { destination -> destination.id }
        if (distinct.size != destinations.size) {
            fail(::sections, "must open a different destination in each section", ViolationCodes.DUPLICATE_SECTION)
        }
        val isNested = destinations.any { destination -> destination.sections.isNotEmpty() }
        if (isNested) fail(::sections, "must not have sections of their own", ViolationCodes.NESTED_SECTIONS)
        val isPage = presentation == Presentation.Page || sections.isEmpty()
        if (!isPage) fail(::presentation, PAGE_MESSAGE, ViolationCodes.INVALID_PRESENTATION)
        val arePages = destinations.all { destination -> destination.presentation == Presentation.Page }
        if (!arePages) fail(::sections, "must be shown as pages", ViolationCodes.INVALID_PRESENTATION)
        val arePublic = destinations.all { destination -> destination.roles.isEmpty() }
        if (!arePublic) fail(::sections, "must start without a role", ViolationCodes.START_REQUIRES_ROLE)
    }

    private fun ValidationScope.validateTool() {
        if (tool == null) return
        val isPage = presentation == Presentation.Page
        if (!isPage) fail(::presentation, TOOL_MESSAGE, ViolationCodes.INVALID_PRESENTATION)
        if (parameters.isNotEmpty()) {
            fail(::parameters, "must be empty for a tool window", ViolationCodes.TOOL_WITH_PARAMETERS)
        }
    }

    private fun ValidationScope.validateRoles() {
        val hasTooManyRoles = roles.size > Limits.MAX_ROLES
        if (hasTooManyRoles) fail(::roles, "must hold at most ${Limits.MAX_ROLES} roles", ViolationCodes.TOO_MANY)
        val areValid = roles.all { role -> Names.isRole(role) }
        if (!areValid) fail(::roles, "must be roles without whitespace", ViolationCodes.INVALID_ROLE)
    }

    private fun noController(): (EntryContext<R>) -> C {
        val none = controllerClass.safeCast(NoController)
            ?: return { _ -> throw IllegalStateException(MISSING_CONTROLLER) }
        return { _ -> none }
    }

    private fun valuesOf(values: Map<Parameter<*>, String>, kind: ParameterKind): Map<String, String> =
        values.filterKeys { parameter -> parameter.kind == kind }.mapKeys { [parameter, _] -> parameter.name }

    private fun parameterOf(name: String, kind: ParameterKind): Parameter<*>? =
        parameters.firstOrNull { parameter -> parameter.name == name && parameter.kind == kind }

    private fun writtenValuesOf(route: R): Map<Parameter<*>, String>? {
        val writer = ParameterWriter(parameters)
        val encode: ParameterWriter.(R) -> Unit = encoder ?: { _ -> }
        val written = isolated { writer.encode(route) }
        return writer.valuesOrNull().takeIf { written.isSuccess }
    }

    private fun textsOf(link: RouteLink): Map<String, String>? {
        val isDeclared = link.query.keys.all { name -> parameterOf(name = name, kind = ParameterKind.Query) != null }
        val matched = path.match(link.segments) ?: return null
        return (matched + link.query).takeIf { isDeclared }
    }

    private fun decodedRouteOf(reader: ParameterReader): R? {
        val route = isolated { reader.decoder() }
        return routeClass.safeCast(route.getOrNull())
    }

    private fun decodedOrNull(parameter: Parameter<*>, texts: Map<String, String>): Pair<Parameter<*>, Any>? {
        val text = texts[parameter.name] ?: return null
        val type = parameter.type
        val decoded = isolated { type.decode(text) }
        return decoded.getOrNull()?.let { value -> parameter to value }
    }
}
