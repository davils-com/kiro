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

/**
 * The registry of Windows. Every key, name and value is checked against [RegistryFormat] before the registry is
 * touched, and a value that breaks it is refused.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface Registry {
    /**
     * Reads a value, in the 64-bit view of the registry.
     *
     * @param root the root.
     * @param key the path of the key below the root, such as `Software\Davils`.
     * @param name the name of the value, empty for the default value.
     * @return the value, or `null` if the key or the value does not exist.
     * @throws IllegalArgumentException if the key or the name breaks [RegistryFormat].
     * @throws IllegalStateException if the registry refused the read, the value is larger than
     * [RegistryFormat.MAX_DATA] or of another kind.
     * @since 1.0.0
     */
    public fun read(root: RegistryRoot, key: String, name: String): RegistryValue?

    /**
     * Writes a value below [RegistryRoot.CurrentUser] and creates its key if needed.
     *
     * @param key the path of the key.
     * @param name the name of the value.
     * @param value the value.
     * @throws IllegalArgumentException if the key, the name or the value breaks [RegistryFormat].
     * @throws IllegalStateException if the registry refused the write.
     * @since 1.0.0
     */
    public fun write(key: String, name: String, value: RegistryValue)

    /**
     * Deletes a value below [RegistryRoot.CurrentUser].
     *
     * @param key the path of the key.
     * @param name the name of the value.
     * @return whether there was such a value.
     * @throws IllegalArgumentException if the key or the name breaks [RegistryFormat].
     * @throws IllegalStateException if the registry refused the deletion.
     * @since 1.0.0
     */
    public fun delete(key: String, name: String): Boolean
}
