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
import com.davils.kiro.ui.components.Orientation

/**
 * Parts of an area that lie beside or below each other.
 *
 * @property orientation whether the parts lie in a row or in a column.
 * @property parts the parts, at least two of them within a layout.
 * @property sizes the share of each part, in percent.
 * @since 1.0.0
 */
@Immutable
public class DockSplit internal constructor(
    override val id: Int,
    public val orientation: Orientation,
    public val parts: List<DockNode>,
    public val sizes: List<Float>,
) : DockNode {
    /**
     * Creates a split that no layout holds yet.
     *
     * @param orientation whether the parts lie in a row or in a column.
     * @param parts the parts.
     * @param sizes the share of each part; a layout turns them into percent and shares the space equally where they are
     * not given for every part.
     * @since 1.0.0
     */
    public constructor(orientation: Orientation, parts: List<DockNode>, sizes: List<Float> = emptyList()) :
        this(id = 0, orientation = orientation, parts = parts, sizes = sizes)

    override fun equals(other: Any?): Boolean = other is DockSplit && other.values() == values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockSplit(id=$id, orientation=$orientation, parts=${parts.size})"

    private fun values(): List<Any?> = listOf(id, orientation, parts, sizes)
}
