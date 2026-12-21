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

package com.davils.kiro.ui.data.typetable

import androidx.compose.runtime.Immutable

/**
 * One row of a [TypeTable]: a property, a parameter or a function of an API with its type and what there is to say
 * about it.
 *
 * @property name the name of the entry, which identifies its row.
 * @property type the type of the entry as it is written in code.
 * @property description says what the entry is for; empty for none.
 * @property defaultValue the value the entry has when none is given, as it is written in code; empty for none.
 * @property isRequired whether the entry must be given.
 * @property parameters the parameters of the entry, if its type is a function.
 * @property returns says what the entry returns, if its type is a function; empty for none.
 * @since 1.0.0
 */
@Immutable
public class TypeEntry(
    public val name: String,
    public val type: String,
    public val description: String = "",
    public val defaultValue: String = "",
    public val isRequired: Boolean = false,
    public val parameters: List<TypeParameter> = emptyList(),
    public val returns: String = "",
) {
    /**
     * Returns a copy of this [TypeEntry] with the given values replaced and every other value kept.
     *
     * @param name the new value of [name].
     * @param type the new value of [type].
     * @param description the new value of [description].
     * @param defaultValue the new value of [defaultValue].
     * @param isRequired the new value of [isRequired].
     * @param parameters the new value of [parameters].
     * @param returns the new value of [returns].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        name: String = this.name,
        type: String = this.type,
        description: String = this.description,
        defaultValue: String = this.defaultValue,
        isRequired: Boolean = this.isRequired,
        parameters: List<TypeParameter> = this.parameters,
        returns: String = this.returns,
    ): TypeEntry = TypeEntry(
        name = name,
        type = type,
        description = description,
        defaultValue = defaultValue,
        isRequired = isRequired,
        parameters = parameters,
        returns = returns,
    )

    override fun equals(other: Any?): Boolean = other is TypeEntry && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TypeEntry(" +
        "name=$name, " +
        "type=$type, " +
        "description=$description, " +
        "defaultValue=$defaultValue, " +
        "isRequired=$isRequired, " +
        "parameters=$parameters, " +
        "returns=$returns)"

    private fun values(): List<Any> = listOf(name, type, description, defaultValue, isRequired, parameters, returns)
}
