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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * A registry in memory for tests, which treats keys and names without regard to case like Windows and checks them
 * like [WindowsRegistry].
 *
 * @constructor Creates an empty registry.
 * @since 1.0.0
 */
@DavilsInternal
public class FakeRegistry : Registry {
    private val values: MutableMap<String, RegistryValue> = ConcurrentHashMap()

    /**
     * Whether every read and write fails, as when the registry refuses access.
     *
     * @since 1.0.0
     */
    @Volatile
    public var isRefusing: Boolean = false

    /**
     * Sets a value below any root, such as a policy below [RegistryRoot.LocalMachine].
     *
     * @param root the root.
     * @param key the path of the key.
     * @param name the name of the value.
     * @param value the value.
     * @since 1.0.0
     */
    public fun put(root: RegistryRoot, key: String, name: String, value: RegistryValue) {
        RegistryFormat.check(key = key, name = name)
        values[idOf(root, key, name)] = value
    }

    override fun read(root: RegistryRoot, key: String, name: String): RegistryValue? {
        RegistryFormat.check(key = key, name = name)
        check(!isRefusing) { "The registry refused to read a value" }
        return values[idOf(root, key, name)]
    }

    override fun write(key: String, name: String, value: RegistryValue) {
        RegistryFormat.check(key = key, name = name)
        val _ = RegistryFormat.encoded(value)
        check(!isRefusing) { "The registry refused to write a value" }
        values[idOf(RegistryRoot.CurrentUser, key, name)] = value
    }

    override fun delete(key: String, name: String): Boolean {
        RegistryFormat.check(key = key, name = name)
        check(!isRefusing) { "The registry refused to delete a value" }
        return values.remove(idOf(RegistryRoot.CurrentUser, key, name)) != null
    }

    /**
     * Shows the number of values.
     *
     * @return the registry as text.
     * @since 1.0.0
     */
    override fun toString(): String = "FakeRegistry(values=${values.size})"

    private fun idOf(root: RegistryRoot, key: String, name: String): String =
        "${root.name}\u0000${key.lowercase(Locale.ROOT)}\u0000${name.lowercase(Locale.ROOT)}"
}
