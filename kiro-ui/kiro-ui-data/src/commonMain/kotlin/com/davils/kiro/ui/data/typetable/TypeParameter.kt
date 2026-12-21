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
 * A parameter of the function that a [TypeEntry] describes.
 *
 * @property name the name of the parameter.
 * @property description says what the parameter is for.
 * @since 1.0.0
 */
@Immutable
public class TypeParameter(public val name: String, public val description: String) {
    /**
     * Returns a copy of this [TypeParameter] with the given values replaced and every other value kept.
     *
     * @param name the new value of [name].
     * @param description the new value of [description].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(name: String = this.name, description: String = this.description): TypeParameter =
        TypeParameter(name = name, description = description)

    override fun equals(other: Any?): Boolean =
        other is TypeParameter && name == other.name && description == other.description

    override fun hashCode(): Int = listOf(name, description).hashCode()

    override fun toString(): String = "TypeParameter(name=$name, description=$description)"
}
