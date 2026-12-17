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

package com.davils.kiro.application.core.navigation.route

import com.davils.kiro.application.core.navigation.route.internal.DestinationSpec
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import kotlin.reflect.KClass

/**
 * Describes a [Destination]: its parameters, its codec, its presentation and its title.
 *
 * Every rule is checked when the destination is built, and every problem is reported together. Not thread-safe; it
 * lives for one call of [destination].
 *
 * @param R the class of the routes of the destination.
 * @param C the class of the controller of an entry.
 * @since 1.0.0
 */
@DavilsDsl
public class DestinationBuilder<R : Route, C : Any> internal constructor(
    private val id: String,
    private val path: String,
    private val routeClass: KClass<R>,
    private val controllerClass: KClass<C>,
) : ValidatingBuilder<Destination<R, C>>() {
    private val parameters: MutableList<Parameter<*>> = mutableListOf()
    private var encoder: (ParameterWriter.(R) -> Unit)? = null
    private var decoder: (ParameterReader.() -> R)? = null
    private var title: ((R) -> String)? = null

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
     *   [com.davils.kiro.application.core.navigation.Limits.MAX_NAME_LENGTH] characters.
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
     *   [com.davils.kiro.application.core.navigation.Limits.MAX_NAME_LENGTH] characters.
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
        title = block
    }

    override fun assemble(): Destination<R, C> = Destination(
        DestinationSpec(
            id = id,
            path = path,
            routeClass = routeClass,
            controllerClass = controllerClass,
            presentation = presentation,
            parameters = parameters,
            encoder = encoder,
            decoder = decoder,
            title = title,
        ),
    )

    private fun <T : Any> declared(parameter: Parameter<T>): Parameter<T> {
        checkOpen()
        parameters += parameter
        return parameter
    }
}
