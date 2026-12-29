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

package com.davils.kiro.ui.effects.reveal

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset

/**
 * Where the circle of a [Reveal] opens.
 *
 * @since 1.0.0
 */
@Immutable
public sealed interface RevealOrigin {
    /**
     * Opens where the content was pressed last, such as at the button that made the change, and in the middle when a
     * key was pressed since.
     *
     * @since 1.0.0
     */
    public data object LastPress : RevealOrigin

    /**
     * Opens at a fixed place.
     *
     * @property x the place as a share of the width, from the left.
     * @property y the place as a share of the height, from the top.
     * @since 1.0.0
     */
    @Immutable
    public class At(public val x: Float, public val y: Float) : RevealOrigin {
        override fun equals(other: Any?): Boolean = other is At && place() == other.place()

        override fun hashCode(): Int = place().hashCode()

        override fun toString(): String = "At(x=$x, y=$y)"

        private fun place(): Offset = Offset(x = x, y = y)
    }

    /**
     * Holds the middle of a reveal.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Opens in the middle.
         *
         * @since 1.0.0
         */
        public val Center: RevealOrigin = At(x = 0.5f, y = 0.5f)
    }
}
