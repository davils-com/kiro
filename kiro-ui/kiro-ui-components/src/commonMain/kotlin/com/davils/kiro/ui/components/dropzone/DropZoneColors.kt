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

package com.davils.kiro.ui.components.dropzone

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The colors of a [DropZone] in one of its states.
 *
 * @property container the color of the area.
 * @property border the color of its dashed outline.
 * @property content the color of the title.
 * @property icon the color of the icon.
 * @since 1.0.0
 */
@Immutable
public class DropZoneColors(
    public val container: Color,
    public val border: Color,
    public val content: Color,
    public val icon: Color,
) {
    /**
     * Returns a copy of this [DropZoneColors] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        border: Color = this.border,
        content: Color = this.content,
        icon: Color = this.icon,
    ): DropZoneColors = DropZoneColors(
        container = container,
        border = border,
        content = content,
        icon = icon,
    )

    override fun equals(other: Any?): Boolean = other is DropZoneColors && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DropZoneColors(" +
        "container=$container, " +
        "border=$border, " +
        "content=$content, " +
        "icon=$icon)"

    private fun values(): List<Any?> = listOf(
        container,
        border,
        content,
        icon,
    )
}
