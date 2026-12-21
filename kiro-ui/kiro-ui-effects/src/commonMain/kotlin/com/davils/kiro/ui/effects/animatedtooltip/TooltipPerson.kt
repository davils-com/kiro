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

package com.davils.kiro.ui.effects.animatedtooltip

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.painter.Painter

/**
 * A person of an [AnimatedTooltip]: the name and the description on the name tag and the picture of the avatar.
 *
 * @property name the name of the person.
 * @property description what the name tag says about the person, such as a role.
 * @property picture the picture of the avatar, or `null` for the initials of the name.
 * @since 1.0.0
 */
@Immutable
public class TooltipPerson(
    public val name: String,
    public val description: String,
    public val picture: Painter? = null,
) {
    /**
     * Returns a copy of this [TooltipPerson] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        name: String = this.name,
        description: String = this.description,
        picture: Painter? = this.picture,
    ): TooltipPerson = TooltipPerson(name = name, description = description, picture = picture)

    override fun equals(other: Any?): Boolean = other is TooltipPerson && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "TooltipPerson(name=$name, description=$description, picture=${picture ?: "null"})"

    private fun values(): List<Any?> = listOf(name, description, picture)
}
