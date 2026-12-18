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

package com.davils.kiro.application.addon.navigation.menu

/**
 * The mark beside a menu entry, such as the count of unread messages.
 *
 * @since 1.0.0
 */
public sealed interface Badge {
    /**
     * A count.
     *
     * @property value the count.
     * @since 1.0.0
     */
    public class Count(public val value: Int) : Badge {
        /**
         * Compares the counts.
         *
         * @param other the other value.
         * @return whether [other] is a count of the same value.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Count && other.value == value

        /**
         * Hashes the count.
         *
         * @return the hash.
         * @since 1.0.0
         */
        override fun hashCode(): Int = value

        /**
         * Shows the count.
         *
         * @return the badge as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Count($value)"
    }

    /**
     * A dot without a value, which says that something is new.
     *
     * @since 1.0.0
     */
    public object Dot : Badge {
        /**
         * Shows the kind of the badge.
         *
         * @return the badge as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Dot"
    }

    /**
     * A short text, such as `beta`.
     *
     * @property text the text.
     * @since 1.0.0
     */
    public class Text(public val text: String) : Badge {
        /**
         * Compares the texts.
         *
         * @param other the other value.
         * @return whether [other] is a text badge with the same text.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Text && other.text == text

        /**
         * Hashes the text.
         *
         * @return the hash.
         * @since 1.0.0
         */
        override fun hashCode(): Int = text.hashCode()

        /**
         * Shows the kind of the badge, never its text.
         *
         * @return the badge as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Text"
    }
}
