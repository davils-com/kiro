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

/**
 * An edge on a [NodeCanvas] from the right side of one node to the left side of another.
 *
 * @property from the identifier of the node the edge starts at.
 * @property to the identifier of the node the edge ends at.
 * @property kind how the edge is drawn.
 * @since 1.0.0
 */
@Immutable
public class CanvasEdge(
    public val from: String,
    public val to: String,
    public val kind: CanvasEdgeKind = CanvasEdgeKind.Solid,
) {
    /**
     * Returns a copy of this [CanvasEdge] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(from: String = this.from, to: String = this.to, kind: CanvasEdgeKind = this.kind): CanvasEdge =
        CanvasEdge(from = from, to = to, kind = kind)

    override fun equals(other: Any?): Boolean = other is CanvasEdge && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CanvasEdge(" +
        "from=$from, " +
        "to=$to, " +
        "kind=$kind)"

    private fun values(): List<Any?> = listOf(
        from,
        to,
        kind,
    )
}
