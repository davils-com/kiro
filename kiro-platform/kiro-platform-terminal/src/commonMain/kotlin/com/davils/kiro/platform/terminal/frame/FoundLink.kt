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

package com.davils.kiro.platform.terminal.frame

/**
 * A link that was found at a place of a terminal.
 *
 * @property target where it leads, as the program wrote it. Nobody has checked it.
 * @property range the cells it covers.
 * @constructor Describes the link.
 * @since 1.0.0
 */
public class FoundLink(public val target: String, public val range: TerminalRange) {
    /**
     * Compares the target and the cells.
     *
     * @param other what to compare with.
     * @return whether both are the same link at the same place.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is FoundLink && target == other.target && range == other.range

    /**
     * Returns the hash of the target and the cells.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(target, range).hashCode()

    /**
     * Shows the cells, never where it leads.
     *
     * @return the link as text.
     * @since 1.0.0
     */
    override fun toString(): String = "FoundLink($range)"
}
