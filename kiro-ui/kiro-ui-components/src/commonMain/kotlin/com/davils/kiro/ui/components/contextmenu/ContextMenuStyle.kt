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

package com.davils.kiro.ui.components.contextmenu

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.menu.MenuStyle

/**
 * The look of the menu of a [ContextMenu].
 *
 * @property menu the look of the panel, the entries and the submenus.
 * @property minWidth the smallest width of the menu.
 * @since 1.0.0
 */
@Immutable
public class ContextMenuStyle(
    public val menu: MenuStyle,
    public val minWidth: Dp,
) {
    /**
     * Returns a copy of this [ContextMenuStyle] with the given values replaced and every other value kept.
     *
     * @param menu the new value of [menu].
     * @param minWidth the new value of [minWidth].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(menu: MenuStyle = this.menu, minWidth: Dp = this.minWidth): ContextMenuStyle =
        ContextMenuStyle(menu = menu, minWidth = minWidth)

    override fun equals(other: Any?): Boolean = other is ContextMenuStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ContextMenuStyle(" +
        "menu=$menu, " +
        "minWidth=$minWidth)"

    private fun values(): List<Any?> = listOf(
        menu,
        minWidth,
    )
}
