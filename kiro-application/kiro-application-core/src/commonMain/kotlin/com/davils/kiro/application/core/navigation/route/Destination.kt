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

package com.davils.kiro.application.core.navigation.route

import com.davils.kiro.application.core.navigation.Limits
import com.davils.kiro.application.core.navigation.ViolationCodes
import com.davils.kiro.application.core.navigation.internal.Names
import com.davils.kiro.application.core.navigation.route.internal.DestinationSpec
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlin.reflect.KClass
import kotlin.reflect.safeCast

private const val MISSING_DECODER: String = "The destination has no decoder"

/**
 * A destination of the navigation: what a route of the class [R] opens, with its path, codec, presentation and the
 * controller of type [C] each of its entries gets. Made by [destination] as a top-level value, like an addon.
 *
 * The [id] is the stable key of the destination in links and snapshots; it never changes once released. A
 * destination is compared by identity and is immutable and thread-safe. Its `toString` shows its id only.
 *
 * @param R the class of the routes of this destination; looked up exactly, never by a supertype.
 * @param C the class of the controller of an entry; [Unit] for a destination without one.
 * @since 1.0.0
 */
public class Destination<R : Route, C : Any> internal constructor(spec: DestinationSpec<R, C>) : Validatable {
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
    private val encoder: (ParameterWriter.(R) -> Unit)? = spec.encoder
    private val hasDecoder: Boolean = spec.decoder != null
    private val decoder: ParameterReader.() -> R = spec.decoder ?: { throw NoSuchElementException(MISSING_DECODER) }
    private val title: ((R) -> String)? = spec.title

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
    public val parameters: List<Parameter<*>> = spec.parameters.immutableList()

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
    public fun titleOf(route: R): String {
        val titled = title ?: return id
        val written = isolated { titled(route) }
        return written.getOrNull() ?: id
    }

    override fun ValidationScope.validate() {
        if (!Names.DESTINATION.matches(id)) fail(::id, "must be a dotted name in lower case", ViolationCodes.INVALID_ID)
        if (parsedPath == null) fail(::path, "must be a path template", ViolationCodes.INVALID_PATH)
        validateParameters()
        if (!hasDecoder) fail("must declare a decoder", ViolationCodes.MISSING_DECODER)
        val isEncoderMissing = parameters.isNotEmpty() && encoder == null
        if (isEncoderMissing) fail("must declare an encoder for its parameters", ViolationCodes.MISSING_ENCODER)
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
