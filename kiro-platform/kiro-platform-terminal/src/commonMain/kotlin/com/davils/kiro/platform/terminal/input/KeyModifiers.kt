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

package com.davils.kiro.platform.terminal.input

/**
 * The keys that are held together with another one.
 *
 * @property isShift whether shift is held.
 * @property isAlt whether alt, or option on a Mac, is held.
 * @property isControl whether control is held.
 * @property isSuper whether the key of the system is held, such as command on a Mac.
 * @property isCapsLock whether capital letters are locked.
 * @property isNumLock whether the digits of the keypad are locked.
 * @constructor Names the keys.
 * @since 1.0.0
 */
public class KeyModifiers(
    public val isShift: Boolean = false,
    public val isAlt: Boolean = false,
    public val isControl: Boolean = false,
    public val isSuper: Boolean = false,
    public val isCapsLock: Boolean = false,
    public val isNumLock: Boolean = false,
) {
    /**
     * Whether none of shift, alt, control and the key of the system is held.
     *
     * @since 1.0.0
     */
    public val isNone: Boolean get() = !isShift && !isAlt && !isControl && !isSuper

    /**
     * Compares all keys.
     *
     * @param other what to compare with.
     * @return whether the same keys are held.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is KeyModifiers && values() == other.values()

    /**
     * Returns the hash of all keys.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the keys.
     *
     * @return the keys as text.
     * @since 1.0.0
     */
    override fun toString(): String = "KeyModifiers(shift=$isShift, alt=$isAlt, control=$isControl, super=$isSuper)"

    internal fun values(): List<Boolean> = listOf(isShift, isAlt, isControl, isSuper, isCapsLock, isNumLock)

    /**
     * Holds the usual case.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * No key is held.
         *
         * @since 1.0.0
         */
        public val None: KeyModifiers = KeyModifiers()
    }
}
