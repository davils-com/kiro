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
 * Names the icon of a menu entry without drawing it; the user interface maps the name to an icon of its own, such as
 * one of Lucide. Two keys are equal when their names are.
 *
 * @property name the name, a dotted name in lower case such as `server` or `lucide.server`; it is checked when a
 *   menu is described with it.
 * @since 1.0.0
 */
public class IconKey(public val name: String) {
    /**
     * Compares the names.
     *
     * @param other the other value.
     * @return whether [other] is a key with the same name.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is IconKey && other.name == name

    /**
     * Hashes the name.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = name.hashCode()

    /**
     * Shows the name.
     *
     * @return the key as text.
     * @since 1.0.0
     */
    override fun toString(): String = "IconKey($name)"
}
