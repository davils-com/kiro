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

package com.davils.kiro.application.addon.config

import com.davils.kiro.application.addon.config.items.ConfigItemsDeclaration
import com.davils.knot.environment.Environment
import com.davils.konfig.store.SecretsBuilder
import com.davils.konfig.store.StoreLimits
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * The validated configuration of the addon [Config].
 *
 * Immutable and thread-safe.
 *
 * @param declarations the configurations of the application.
 * @param items the configurations of which the user keeps any number.
 * @param connectors the parts of the application that are configurable.
 * @property profiles the profiles.
 * @property environment the environment the overrides and the active profiles are read from.
 * @param secrets the resolvers of the references to secrets.
 * @since 1.0.0
 */
public class ConfigConfiguration internal constructor(
    declarations: List<ConfigDeclaration<*>>,
    items: List<ConfigItemsDeclaration<*>>,
    connectors: List<ConfigConnector>,
    public val profiles: ProfilesConfiguration,
    public val environment: Environment,
    secrets: List<SecretsBuilder.() -> Unit>,
) : Validatable {
    /**
     * The configurations of the application, without those of other addons and of the parts of Kiro.
     *
     * @since 1.0.0
     */
    public val declarations: List<ConfigDeclaration<*>> = declarations.immutableList()

    /**
     * The configurations of which the user keeps any number, without those of the parts of Kiro.
     *
     * @since 1.0.0
     */
    public val items: List<ConfigItemsDeclaration<*>> = items.immutableList()

    internal val connectors: List<ConfigConnector> = connectors.immutableList()

    private val secrets: List<SecretsBuilder.() -> Unit> = secrets.immutableList()

    internal val all: List<ConfigDeclaration<*>>
        get() = declarations + connectors.flatMap { connector -> connector.configurations }

    internal val allItems: List<ConfigItemsDeclaration<*>>
        get() = items + connectors.flatMap { connector -> connector.items }

    internal fun resolve(builder: SecretsBuilder) {
        secrets.forEach { block -> builder.block() }
    }

    override fun ValidationScope.validate() {
        val kept = allItems.map { items -> items.declaration }
        val ids = (all + kept).map { declaration -> declaration.definition.id }
        val isUnique = ids.distinct().size == ids.size
        if (!isUnique) fail(::declarations, "must declare every id once", ViolationCodes.DUPLICATE)
        if (ids.size > StoreLimits.MAX_OPEN) {
            fail(::declarations, "may hold at most ${StoreLimits.MAX_OPEN}", ViolationCodes.TOO_MANY)
        }
        val directories = allItems.map { items -> items.directory }
        val isSeparate = directories.distinct().size == directories.size
        if (!isSeparate) fail(::items, "must declare every folder once", ViolationCodes.DUPLICATE)
        val areNamed = directories.all { directory -> DIRECTORY.matches(directory) }
        if (!areNamed) fail(::items, "must lie in kebab-case folders", ViolationCodes.INVALID_DIRECTORY)
        val names = connectors.map { connector -> connector.name }
        val isConnectedOnce = names.distinct().size == names.size
        if (!isConnectedOnce) fail(::connectors, "must connect every part once", ViolationCodes.DUPLICATE)
    }

    /**
     * Shows the ids, the parts and the profiles.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String {
        val ids = declarations.map { declaration -> declaration.definition.id }
        val parts = connectors.map { connector -> connector.name }
        return "ConfigConfiguration(configurations=$ids, parts=$parts, profiles=${profiles.names})"
    }

    private companion object {
        val DIRECTORY: Regex = Regex("[a-z][a-z0-9-]{0,63}")
    }
}
