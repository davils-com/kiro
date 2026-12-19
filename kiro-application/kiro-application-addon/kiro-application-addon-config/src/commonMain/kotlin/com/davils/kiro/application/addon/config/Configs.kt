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

package com.davils.kiro.application.addon.config

import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.Config as LiveConfig

/**
 * The open configurations of an application, the instance of the addon [Config].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface Configs {
    /**
     * The active profiles, a later one above an earlier one.
     *
     * @since 1.0.0
     */
    public val profiles: List<String>

    /**
     * Returns the open configuration of [definition]: its live value, its changes and the ways to change it.
     *
     * @param T the type of the model.
     * @param definition the definition it was declared with.
     * @return the configuration, or `null` when none of this definition is open.
     * @since 1.0.0
     */
    public fun <T> find(definition: ConfigDefinition<T>): LiveConfig<T>?

    /**
     * Waits until the configuration of [definition] is open, for an addon that contributes it while the host runs.
     *
     * @param T the type of the model.
     * @param definition the definition it was contributed with.
     * @return the configuration.
     * @throws com.davils.konfig.store.ConfigOpenException if it cannot be opened.
     * @since 1.0.0
     */
    public suspend fun <T> await(definition: ConfigDefinition<T>): LiveConfig<T>
}
