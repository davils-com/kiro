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
import com.davils.kore.core.failure.isolated

/**
 * Where the encoder of a destination writes the values of a route, one per parameter.
 *
 * Every path parameter must be written; a query parameter that is not written stays out of the link. A value that
 * its type refuses to write makes the whole link fail. Not thread-safe: it lives for one call of the encoder.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ParameterWriter internal constructor(private val parameters: List<Parameter<*>>) {
    private val written: MutableMap<Parameter<*>, String> = LinkedHashMap()
    private var isRefused: Boolean = false

    /**
     * Writes [value] for [parameter], replacing a value written before.
     *
     * @param T the type of the value.
     * @param parameter a parameter of this destination.
     * @param value the value.
     * @throws IllegalArgumentException if [parameter] belongs to another destination.
     * @since 1.0.0
     */
    public operator fun <T : Any> set(parameter: Parameter<T>, value: T) {
        require(parameters.any { declared -> declared === parameter }) {
            "The parameter ${parameter.name} belongs to another destination"
        }
        val text = encodedOrNull(type = parameter.type, value = value)
        if (text == null) {
            isRefused = true
            return
        }
        written[parameter] = text
    }

    private fun <T : Any> encodedOrNull(type: ParameterType<T>, value: T): String? {
        val encoded = isolated { type.encode(value) }
        return encoded.getOrNull()
    }

    internal fun valuesOrNull(): Map<Parameter<*>, String>? = written.takeUnless { isRefused }
}
