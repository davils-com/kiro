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

package com.davils.kiro.application.addon.config.items

/**
 * One text of [ConfigItems].
 *
 * Immutable and thread-safe as far as [value] is.
 *
 * @param T the type of the model.
 * @property name the name of the text without its ending, such as `staging` for `hosts/staging.yaml`.
 * @property value its value.
 * @property origin who keeps it.
 * @since 1.0.0
 */
public class ConfigItem<out T>(public val name: String, public val value: T, public val origin: ConfigItemOrigin) {
    /**
     * Whether the user may change it.
     *
     * @since 1.0.0
     */
    public val isOwn: Boolean get() = origin == ConfigItemOrigin.User

    /**
     * Compares the name, the value and the origin.
     *
     * @param other the object to compare with.
     * @return whether [other] is the same item.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is ConfigItem<*> && values() == other.values()

    /**
     * Hashes the name, the value and the origin.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the name and the origin and never the value.
     *
     * @return the item as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ConfigItem($name, $origin)"

    private fun values(): List<Any?> = listOf(name, value, origin)
}
