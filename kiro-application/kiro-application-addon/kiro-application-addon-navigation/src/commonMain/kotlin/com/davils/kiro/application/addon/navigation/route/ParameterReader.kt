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

import com.davils.kore.core.annotation.DavilsDsl
import kotlin.reflect.safeCast

/**
 * Where the decoder of a destination reads the values of a route, already decoded and checked by their types.
 *
 * Thread-safe and immutable; it lives for one call of the decoder.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ParameterReader internal constructor(private val values: Map<Parameter<*>, Any>) {
    /**
     * Returns the value of [parameter].
     *
     * @param T the type of the value.
     * @param parameter a parameter of this destination; a path parameter always has a value.
     * @return the value.
     * @throws NoSuchElementException if [parameter] is a query parameter absent from the link, or belongs to another
     *   destination; the decoder then fails, and so does the link.
     * @since 1.0.0
     */
    public operator fun <T : Any> get(parameter: Parameter<T>): T =
        getOrNull(parameter) ?: throw NoSuchElementException("The parameter ${parameter.name} has no value")

    /**
     * Returns the value of [parameter], or `null` if the link does not have it.
     *
     * @param T the type of the value.
     * @param parameter a parameter of this destination.
     * @return the value, or `null` if [parameter] is a query parameter absent from the link or belongs to another
     *   destination.
     * @since 1.0.0
     */
    public fun <T : Any> getOrNull(parameter: Parameter<T>): T? {
        val type = parameter.type
        return type.valueClass.safeCast(values[parameter])
    }
}
