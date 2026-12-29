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

package com.davils.kiro.ui.components.sidebar.search

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.icons.IconGraphic

/**
 * What a search of a sidebar can find, such as a page or a heading on it.
 *
 * @param T the type of the value.
 * @property value the value that identifies the hit; it must be unique among the hits.
 * @property label the text of the hit, which is searched first.
 * @property path where the hit is found, from the outside to the inside, such as the names of the groups and of the
 * page above a heading; it is shown below the label and not searched.
 * @property icon the icon in front of the label, which also stands for the hit while the sidebar is collapsed to its
 * icons, or `null` for none.
 * @property keywords more texts the hit is found by, which are not shown.
 * @since 1.0.0
 */
@Immutable
public class SidebarSearchHit<T>(
    public val value: T,
    public val label: String,
    public val path: List<String> = emptyList(),
    public val icon: IconGraphic? = null,
    public val keywords: List<String> = emptyList(),
) {
    override fun equals(other: Any?): Boolean = other is SidebarSearchHit<*> && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SidebarSearchHit(path=${path.size}, keywords=${keywords.size})"

    private fun values(): List<Any?> = listOf(value, label, path, icon, keywords)
}
