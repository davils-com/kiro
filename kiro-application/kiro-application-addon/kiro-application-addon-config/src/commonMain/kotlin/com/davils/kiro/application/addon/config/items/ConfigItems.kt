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

import com.davils.konfig.store.ConfigResult
import kotlinx.coroutines.flow.StateFlow

/**
 * The configurations of one definition with one text each in a folder, such as the hosts a user keeps in
 * `hosts/staging.yaml` and `hosts/production.yaml`. It follows the folder while the application runs. A text that
 * cannot be read is not among them and is told in [com.davils.kiro.application.addon.config.Configs.faults].
 *
 * Thread-safe.
 *
 * @param T the type of the model.
 * @since 1.0.0
 */
public interface ConfigItems<T> {
    /**
     * The name of the folder, such as `hosts`.
     *
     * @since 1.0.0
     */
    public val directory: String

    /**
     * The items by their names. Of several items with one name only the one that counts is here.
     *
     * @since 1.0.0
     */
    public val all: StateFlow<List<ConfigItem<T>>>

    /**
     * The names of the items whose text cannot be read. None of them is free for a new item, since [put] never
     * overwrites such a text.
     *
     * @since 1.0.0
     */
    public val refused: Set<String>

    /**
     * Writes an item of the user, a new one or a new value of one. An item of the administrator with the same name
     * stays above it.
     *
     * @param name the name, a lower-case kebab name.
     * @param value the value.
     * @return the result; [ConfigResult.Rejected] for a name or a value that is not valid.
     * @since 1.0.0
     */
    public suspend fun put(name: String, value: T): ConfigResult

    /**
     * Deletes an item of the user.
     *
     * @param name the name.
     * @return the result; [ConfigResult.Unchanged] when the user keeps none of this name.
     * @since 1.0.0
     */
    public suspend fun remove(name: String): ConfigResult
}
