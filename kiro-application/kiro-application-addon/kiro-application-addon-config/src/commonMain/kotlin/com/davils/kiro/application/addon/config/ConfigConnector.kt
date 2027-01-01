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

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonSetup
import com.davils.kiro.application.addon.config.items.ConfigItemsDeclaration

/**
 * Makes a part of an application configurable in the block of [Config], such as its logging; a function that a module
 * adds to [ConfigBuilder] hands it to [ConfigBuilder.connect].
 *
 * It lives as long as the addon: [declare] runs in its setup, [start] when it starts, after every configuration is
 * open, and its work runs in the scope of the context and ends with it.
 *
 * @since 1.0.0
 */
public interface ConfigConnector {
    /**
     * The name of the part, unique within an application, such as `logging`.
     *
     * @since 1.0.0
     */
    public val name: String

    /**
     * The configurations of the part, which the addon opens like those of the application.
     *
     * @since 1.0.0
     */
    public val configurations: List<ConfigDeclaration<*>>

    /**
     * The configurations of the part of which the user keeps any number.
     *
     * @since 1.0.0
     */
    public val items: List<ConfigItemsDeclaration<*>> get() = emptyList()

    /**
     * Whether the part took the last value of its configuration; `false` degrades the health of the addon.
     *
     * @since 1.0.0
     */
    public val isApplied: Boolean

    /**
     * Declares what the part needs of the host, such as the addon it configures, or extends its points.
     *
     * @since 1.0.0
     */
    public fun AddonSetup<ConfigConfiguration, Configs>.declare()

    /**
     * Applies the configurations and begins to follow them. What it throws refuses the start of the application.
     *
     * @param context the context of the addon.
     * @param configs the open configurations.
     * @since 1.0.0
     */
    public suspend fun start(context: AddonContext, configs: Configs)
}
