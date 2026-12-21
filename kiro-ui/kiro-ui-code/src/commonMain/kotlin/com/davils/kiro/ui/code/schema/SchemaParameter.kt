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

package com.davils.kiro.ui.code.schema

import androidx.compose.runtime.Immutable

/**
 * One parameter of an endpoint in a [SchemaDisplay].
 *
 * @property name the name of the parameter.
 * @property type the type of the parameter, such as `string` or `integer`.
 * @property location where the parameter is sent.
 * @property isRequired whether the parameter has to be sent.
 * @property description what the parameter means, or `null` for none.
 * @since 1.0.0
 */
@Immutable
public class SchemaParameter(
    public val name: String,
    public val type: String,
    public val location: SchemaParameterLocation = SchemaParameterLocation.Query,
    public val isRequired: Boolean = false,
    public val description: String? = null,
) {
    /**
     * Returns a copy of this [SchemaParameter] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        name: String = this.name,
        type: String = this.type,
        location: SchemaParameterLocation = this.location,
        isRequired: Boolean = this.isRequired,
        description: String? = this.description,
    ): SchemaParameter = SchemaParameter(
        name = name,
        type = type,
        location = location,
        isRequired = isRequired,
        description = description,
    )

    override fun equals(other: Any?): Boolean = other is SchemaParameter && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SchemaParameter(" +
        "name=$name, " +
        "type=$type, " +
        "location=$location, " +
        "isRequired=$isRequired, " +
        "description=${description ?: "null"})"

    private fun values(): List<Any?> = listOf(
        name,
        type,
        location,
        isRequired,
        description,
    )
}
