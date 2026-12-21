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

package com.davils.kiro.ui.code.environment

import androidx.compose.runtime.Immutable

/**
 * One variable of an environment, as [EnvironmentVariables] lists it.
 *
 * The value is a secret: [toString] names the variable and never its value.
 *
 * @property name the name of the variable.
 * @property value the value of the variable, or `null` if it has none.
 * @property isRequired whether the variable has to be set, which a badge says.
 * @since 1.0.0
 */
@Immutable
public class EnvironmentVariable(
    public val name: String,
    public val value: String? = null,
    public val isRequired: Boolean = false,
) {
    /**
     * Returns a copy of this [EnvironmentVariable] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        name: String = this.name,
        value: String? = this.value,
        isRequired: Boolean = this.isRequired,
    ): EnvironmentVariable = EnvironmentVariable(
        name = name,
        value = value,
        isRequired = isRequired,
    )

    override fun equals(other: Any?): Boolean = other is EnvironmentVariable && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "EnvironmentVariable(" +
        "name=$name, " +
        "isSet=${value != null}, " +
        "isRequired=$isRequired)"

    private fun values(): List<Any?> = listOf(
        name,
        value,
        isRequired,
    )
}
