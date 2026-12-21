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

package com.davils.kiro.ui.ai.canvas

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.DpOffset

/**
 * A node on a [NodeCanvas] at the position the caller keeps.
 *
 * @property id the identifier of the node, which edges name.
 * @property position the top left corner of the node on the canvas, unscaled and unpanned.
 * @property label the name of the node, which a screen reader says.
 * @since 1.0.0
 */
@Immutable
public class CanvasNode(
    public val id: String,
    public val position: DpOffset,
    public val label: String,
) {
    /**
     * Returns a copy of this [CanvasNode] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(id: String = this.id, position: DpOffset = this.position, label: String = this.label): CanvasNode =
        CanvasNode(id = id, position = position, label = label)

    override fun equals(other: Any?): Boolean = other is CanvasNode && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CanvasNode(" +
        "id=$id, " +
        "position=$position, " +
        "label=$label)"

    private fun values(): List<Any?> = listOf(
        id,
        position,
        label,
    )
}
