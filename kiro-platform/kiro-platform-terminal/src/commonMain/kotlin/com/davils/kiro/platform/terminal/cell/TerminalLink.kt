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

package com.davils.kiro.platform.terminal.cell

/**
 * A link a program put behind its text.
 *
 * @property target where it leads, as the program wrote it. Nobody has checked it.
 * @property id what ties the cells of one link together, or `null` when the program gave none.
 * @constructor Describes a link.
 * @since 1.0.0
 */
public class TerminalLink(public val target: String, public val id: String? = null) {
    /**
     * Compares the target and the id.
     *
     * @param other what to compare with.
     * @return whether both are the same link.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is TerminalLink && target == other.target && id == other.id

    /**
     * Returns the hash of the target and the id.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(target, id).hashCode()

    /**
     * Shows that it is a link, never where it leads.
     *
     * @return the link as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalLink(length=${target.length})"
}
