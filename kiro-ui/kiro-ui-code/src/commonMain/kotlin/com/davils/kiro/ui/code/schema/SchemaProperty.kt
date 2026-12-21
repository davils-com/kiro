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
 * One property of a body in a [SchemaDisplay], with the properties it holds.
 *
 * @property name the name of the property.
 * @property type the type of the property, such as `string`, `integer` or `array<Item>`.
 * @property isRequired whether the property has to be present.
 * @property description what the property means, or `null` for none.
 * @property properties the properties of an object or of the items of an array; a property with any is shown in a row
 * that shows and hides them.
 * @since 1.0.0
 */
@Immutable
public class SchemaProperty(
    public val name: String,
    public val type: String,
    public val isRequired: Boolean = false,
    public val description: String? = null,
    public val properties: List<SchemaProperty> = emptyList(),
) {
    /**
     * Returns a copy of this [SchemaProperty] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        name: String = this.name,
        type: String = this.type,
        isRequired: Boolean = this.isRequired,
        description: String? = this.description,
        properties: List<SchemaProperty> = this.properties,
    ): SchemaProperty = SchemaProperty(
        name = name,
        type = type,
        isRequired = isRequired,
        description = description,
        properties = properties,
    )

    override fun equals(other: Any?): Boolean = other is SchemaProperty && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SchemaProperty(" +
        "name=$name, " +
        "type=$type, " +
        "isRequired=$isRequired, " +
        "description=${description ?: "null"}, " +
        "properties=$properties)"

    private fun values(): List<Any?> = listOf(
        name,
        type,
        isRequired,
        description,
        properties,
    )
}
