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

package com.davils.kiro.ui.components.docking.layout

import androidx.compose.runtime.Immutable

/**
 * A view on the stripe of an edge, which opens beside the tabs.
 *
 * @property view the id of the view.
 * @property edge the edge whose stripe holds the view.
 * @property isOpen whether the view is shown; the stripe holds it either way.
 * @property isIconShown whether the stripe shows its icon; an open view always has one in a [DockLayout].
 * @since 1.0.0
 */
@Immutable
public class DockPanel(
    public val view: String,
    public val edge: DockEdge,
    public val isOpen: Boolean = false,
    public val isIconShown: Boolean = true,
) {
    override fun equals(other: Any?): Boolean = other is DockPanel && other.values() == values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockPanel(edge=$edge, isOpen=$isOpen, isIconShown=$isIconShown)"

    private fun values(): List<Any?> = listOf(view, edge, isOpen, isIconShown)

    internal fun shown(isOpen: Boolean, isIconShown: Boolean = this.isIconShown): DockPanel =
        DockPanel(view = view, edge = edge, isOpen = isOpen, isIconShown = isOpen || isIconShown)
}
