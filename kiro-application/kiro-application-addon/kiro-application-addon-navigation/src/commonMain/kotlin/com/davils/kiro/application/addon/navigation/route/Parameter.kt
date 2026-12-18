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

/**
 * A parameter of a destination, declared by [DestinationBuilder.parameter] or [DestinationBuilder.query], through
 * which the codec of the destination writes and reads one value of a route.
 *
 * A parameter belongs to the destination that declared it; it is compared by identity. Its `toString` shows its name,
 * type and kind, never a value.
 *
 * @param T the type of the value.
 * @property name the name of the parameter: the placeholder of the path template, or the name in the query.
 * @property type how the value is written to and read from a link.
 * @property kind whether the value is a segment of the path or a parameter of the query.
 * @since 1.0.0
 */
public class Parameter<T : Any> internal constructor(
    public val name: String,
    public val type: ParameterType<T>,
    public val kind: ParameterKind,
) {
    /**
     * Shows the name, type and kind of the parameter.
     *
     * @return the parameter as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Parameter($name, ${type.name}, $kind)"
}
