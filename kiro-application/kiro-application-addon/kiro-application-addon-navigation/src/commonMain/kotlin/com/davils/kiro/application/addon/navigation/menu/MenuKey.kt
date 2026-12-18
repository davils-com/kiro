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
 * Names a menu, such as the sidebar or the menu bar of a window, a top-level value made with [menuKey].
 *
 * Two keys are equal when their ids are.
 *
 * @property id the id, a dotted name in lower case.
 * @since 1.0.0
 */
public class MenuKey internal constructor(public val id: String) {
    /**
     * Compares the ids.
     *
     * @param other the other value.
     * @return whether [other] is a key with the same id.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is MenuKey && other.id == id

    /**
     * Hashes the id.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = id.hashCode()

    /**
     * Shows the id.
     *
     * @return the key as text.
     * @since 1.0.0
     */
    override fun toString(): String = "MenuKey($id)"
}
