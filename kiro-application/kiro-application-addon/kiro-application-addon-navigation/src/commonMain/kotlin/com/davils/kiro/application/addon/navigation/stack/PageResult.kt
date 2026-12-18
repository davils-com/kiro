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

package com.davils.kiro.application.addon.navigation.stack

/**
 * What [PageRouter.navigateForResult] gives back.
 *
 * @param T the type of the result.
 * @since 1.0.0
 */
public sealed interface PageResult<out T : Any> {
    /**
     * The entry set [value] and was closed.
     *
     * @param T the type of the result.
     * @property value the result.
     * @since 1.0.0
     */
    public class Delivered<out T : Any> internal constructor(public val value: T) : PageResult<T> {
        /**
         * Compares the value.
         *
         * @param other the object to compare with.
         * @return whether [other] delivered an equal value.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Delivered<*> && other.value == value

        /**
         * Hashes the value.
         *
         * @return the hash code.
         * @since 1.0.0
         */
        override fun hashCode(): Int = value.hashCode()

        /**
         * Hides the value.
         *
         * @return `Delivered`.
         * @since 1.0.0
         */
        override fun toString(): String = "Delivered"
    }

    /**
     * The entry was closed without a result.
     *
     * @since 1.0.0
     */
    public object Dismissed : PageResult<Nothing> {
        /**
         * Names the result.
         *
         * @return `Dismissed`.
         * @since 1.0.0
         */
        override fun toString(): String = "Dismissed"
    }

    /**
     * The entry was not opened.
     *
     * @property result why.
     * @since 1.0.0
     */
    public class NotOpened internal constructor(public val result: NavigationResult) : PageResult<Nothing> {
        /**
         * Shows the result of the navigation.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "NotOpened($result)"
    }
}
