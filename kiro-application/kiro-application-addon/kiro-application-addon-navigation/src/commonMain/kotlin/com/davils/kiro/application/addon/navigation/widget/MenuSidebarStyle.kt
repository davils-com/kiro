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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.sidebar.SidebarStyle

/**
 * The look of a [MenuSidebar].
 *
 * @property sidebar the style of the sidebar, its groups and its tree.
 * @since 1.0.0
 */
@Immutable
public class MenuSidebarStyle(
    public val sidebar: SidebarStyle,
) {
    /**
     * Returns a copy of this [MenuSidebarStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(sidebar: SidebarStyle = this.sidebar): MenuSidebarStyle = MenuSidebarStyle(
        sidebar = sidebar,
    )

    override fun equals(other: Any?): Boolean = other is MenuSidebarStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MenuSidebarStyle(" +
        "sidebar=$sidebar)"

    private fun values(): List<Any?> = listOf(
        sidebar,
    )
}
