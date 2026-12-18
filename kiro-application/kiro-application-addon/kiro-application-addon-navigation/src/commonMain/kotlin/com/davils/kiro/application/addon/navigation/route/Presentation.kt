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

package com.davils.kiro.application.addon.navigation.route

/**
 * How the entries of a destination are shown: as a page that fills the outlet, or as a dialog or a sheet over the
 * page below it.
 *
 * A dialog or a sheet is an entry of the back stack like a page, so back closes it, but it never is the root of a
 * stack: a request that would put one at the bottom is denied.
 *
 * @since 1.0.0
 */
public sealed interface Presentation {
    /**
     * A page that fills the outlet.
     *
     * @since 1.0.0
     */
    public object Page : Presentation {
        /**
         * Names the presentation.
         *
         * @return `Page`.
         * @since 1.0.0
         */
        override fun toString(): String = "Page"
    }

    /**
     * A dialog over the page below it.
     *
     * @since 1.0.0
     */
    public object Dialog : Presentation {
        /**
         * Names the presentation.
         *
         * @return `Dialog`.
         * @since 1.0.0
         */
        override fun toString(): String = "Dialog"
    }

    /**
     * A sheet over the page below it, sliding in from [side].
     *
     * @property side the edge the sheet slides in from.
     * @since 1.0.0
     */
    public class Sheet(public val side: SheetSide) : Presentation {
        /**
         * Compares the side.
         *
         * @param other the object to compare with.
         * @return whether [other] is a sheet on the same side.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Sheet && other.side == side

        /**
         * Hashes the side.
         *
         * @return the hash code.
         * @since 1.0.0
         */
        override fun hashCode(): Int = side.hashCode()

        /**
         * Shows the side.
         *
         * @return the presentation as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Sheet($side)"
    }
}
