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

package com.davils.kiro.ui.components.tour

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.Side

/**
 * A step of a [Tour]: the target it points at and what the panel says about it.
 *
 * @property key the key of the target, as given to [tourTarget].
 * @property title the title of the step.
 * @property description the text below the title.
 * @property side the side of the target the panel opens on; it opens on the opposite side when it does not fit.
 * @property align how the panel lines up with the target along that side.
 * @since 1.0.0
 */
@Immutable
public class TourStep(
    public val key: String,
    public val title: String,
    public val description: String,
    public val side: Side = Side.Bottom,
    public val align: Align = Align.Center,
) {
    /**
     * Returns a copy of this [TourStep] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        key: String = this.key,
        title: String = this.title,
        description: String = this.description,
        side: Side = this.side,
        align: Align = this.align,
    ): TourStep = TourStep(
        key = key,
        title = title,
        description = description,
        side = side,
        align = align,
    )

    override fun equals(other: Any?): Boolean = other is TourStep && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TourStep(" +
        "key=$key, " +
        "title=$title, " +
        "description=$description, " +
        "side=$side, " +
        "align=$align)"

    private fun values(): List<Any?> = listOf(
        key,
        title,
        description,
        side,
        align,
    )
}
