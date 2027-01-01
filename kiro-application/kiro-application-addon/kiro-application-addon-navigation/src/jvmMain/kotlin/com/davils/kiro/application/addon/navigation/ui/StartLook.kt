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

package com.davils.kiro.application.addon.navigation.ui

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private val PATIENCE: Duration = 500.milliseconds

/**
 * How a [StartScreen] takes the appearance of the application, which is read from the settings while the screen is
 * already due.
 *
 * @since 1.0.0
 */
public sealed interface StartLook {
    /**
     * The screen opens at once and follows the appearance, so it changes its theme once the settings were read.
     *
     * @since 1.0.0
     */
    public data object Live : StartLook

    /**
     * The screen opens once the kept appearance and the preferences of the system are known, and shows the theme it
     * opened with until it closes. Nothing changes its colors or its scale while the application starts.
     *
     * Immutable.
     *
     * @property patience how long the screen waits for them at most; after that it opens with what is known by then.
     * @throws IllegalArgumentException if [patience] is negative or infinite.
     * @since 1.0.0
     */
    public class Settled(public val patience: Duration = PATIENCE) : StartLook {
        init {
            require(patience.isFinite() && !patience.isNegative()) { "The patience must be finite and not negative" }
        }

        /**
         * Compares the patience.
         *
         * @param other the object to compare with.
         * @return whether both wait for the same time.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Settled && other.patience == patience

        /**
         * Returns a hash code that fits [equals].
         *
         * @return the hash code.
         * @since 1.0.0
         */
        override fun hashCode(): Int = patience.hashCode()

        /**
         * Shows the patience.
         *
         * @return the look as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Settled(patience=$patience)"
    }
}
