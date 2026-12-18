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

package com.davils.kiro.application.addon.navigation.link

import com.davils.kiro.application.addon.navigation.window.WindowId

/**
 * Where [Links.open] shows a link.
 *
 * @since 1.0.0
 */
public sealed interface LinkTarget {
    /**
     * The focused window, when its kind may show the destination of the link; otherwise a new window of the first
     * kind that may.
     *
     * @since 1.0.0
     */
    public object Focused : LinkTarget {
        /**
         * Shows the kind of the target.
         *
         * @return the target as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Focused"
    }

    /**
     * A new window of the first kind that may show the destination of the link, or the open window of a kind with a
     * single instance.
     *
     * @since 1.0.0
     */
    public object NewWindow : LinkTarget {
        /**
         * Shows the kind of the target.
         *
         * @return the target as text.
         * @since 1.0.0
         */
        override fun toString(): String = "NewWindow"
    }

    /**
     * The open window with [id].
     *
     * @property id the id of the window.
     * @since 1.0.0
     */
    public class Window(public val id: WindowId) : LinkTarget {
        /**
         * Compares the ids.
         *
         * @param other the other value.
         * @return whether [other] targets the same window.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Window && other.id == id

        /**
         * Hashes the id.
         *
         * @return the hash.
         * @since 1.0.0
         */
        override fun hashCode(): Int = id.hashCode()

        /**
         * Shows the id of the window.
         *
         * @return the target as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Window($id)"
    }
}
