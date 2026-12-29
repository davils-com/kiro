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

package com.davils.kiro.ui.motion.art.swarm

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.motion.art.Art
import com.davils.kiro.ui.motion.art.ArtContext
import com.davils.kiro.ui.motion.art.ArtRenderer

/**
 * A swarm of symbols or dots that forms a figure in space and flies from one figure to the next. At rest the figure
 * sways and breathes, a light runs over it and its symbols change now and then, and the particles give way to the
 * pointer.
 *
 * [Swarm] draws it on a canvas of its own and flies whenever its figure changes. Use the art itself to put a swarm into
 * a scene with other layers.
 *
 * @property state the figure the particles form or fly to. One state belongs to one layer.
 * @property style the style of the art, or `null` for the style of the theme under [SwarmArtStyleKey].
 * @since 1.0.0
 */
@Immutable
public class SwarmArt(public val state: SwarmState, public val style: SwarmArtStyle? = null) : Art {
    /**
     * Returns a copy of this [SwarmArt] with the given values replaced and every other value kept.
     *
     * @param state the new value of [state].
     * @param style the new value of [style].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(state: SwarmState = this.state, style: SwarmArtStyle? = this.style): SwarmArt =
        SwarmArt(state = state, style = style)

    override fun equals(other: Any?): Boolean = other is SwarmArt && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SwarmArt(state=$state, style=${style ?: "null"})"

    private fun values(): List<Any?> = listOf(state, style)

    override fun prepare(context: ArtContext): ArtRenderer = SwarmRenderer(
        state = state,
        style = style ?: context.styles(SwarmArtStyleKey).resolve(context.theme),
        measurer = context.textMeasurer,
    )
}
