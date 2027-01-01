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

import com.davils.kiro.application.addon.config.items.ConfigItemsDeclaration
import com.davils.kiro.application.addon.config.items.itemsOf
import com.davils.knot.environment.Environment
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.SecretsBuilder
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes the configurations of the addon [Config].
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ConfigBuilder internal constructor() : ValidatingBuilder<ConfigConfiguration>() {
    private val declarations: MutableList<ConfigDeclaration<*>> = mutableListOf()
    private val items: MutableList<ConfigItemsDeclaration<*>> = mutableListOf()
    private val connectors: MutableList<ConfigConnector> = mutableListOf()
    private val secrets: MutableList<SecretsBuilder.() -> Unit> = mutableListOf()
    private var profiles: ProfilesConfiguration? = null

    override val subject: String get() = "config"

    /**
     * The environment the overrides, the active profiles and the secrets of `environment` are read from;
     * [Environment.SYSTEM] by default.
     *
     * @since 1.0.0
     */
    public var environment: Environment = Environment.SYSTEM
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Declares a configuration of the application.
     *
     * @param T the type of the model.
     * @param definition the definition of konfig, a top-level value, with which the configuration is found again.
     * @param defaults the defaults of the application, or `null` for those of the model.
     * @param block describes how it is opened.
     * @since 1.0.0
     */
    public fun <T> configuration(
        definition: ConfigDefinition<T>,
        defaults: T? = null,
        block: ConfigDeclarationBuilder<T>.() -> Unit = {},
    ) {
        collect(
            target = declarations,
            builder = ConfigDeclarationBuilder(definition = definition, defaults = defaults),
            property = ConfigConfiguration::declarations,
            block = block,
        )
    }

    /**
     * Declares configurations of which the user keeps any number, one text each in a folder, such as
     * `items(hostConfiguration, directory = "hosts")` for `hosts/staging.yaml`. [Configs.items] finds them.
     *
     * @param T the type of the model.
     * @param definition the definition of each item, a top-level value.
     * @param directory the name of the folder, a lower-case kebab name.
     * @since 1.0.0
     */
    public fun <T> items(definition: ConfigDefinition<T>, directory: String) {
        checkOpen()
        items += itemsOf(definition = definition, directory = directory)
    }

    /**
     * Declares the profiles of the application, at most once. Only a declared profile can be active.
     *
     * @param names the names, lower-case kebab names such as `production`.
     * @param block describes which are active.
     * @since 1.0.0
     */
    public fun profiles(vararg names: String, block: ProfilesBuilder.() -> Unit = {}) {
        val builder = ProfilesBuilder(names.toList())
        val described = nested(builder = builder, property = ConfigConfiguration::profiles, block = block)
        profiles = described ?: profiles
    }

    /**
     * Declares where the references to secrets are resolved, such as `resolver(environmentSecrets())` for
     * `${'$'}{env:DB_PASSWORD}`. A text never holds a secret itself.
     *
     * @param block the resolvers, as konfig describes them.
     * @since 1.0.0
     */
    public fun secrets(block: SecretsBuilder.() -> Unit) {
        checkOpen()
        secrets += block
    }

    /**
     * Makes a part of the application configurable, each at most once; the functions of the modules of Kiro call it.
     *
     * @param connector the part.
     * @since 1.0.0
     */
    public fun connect(connector: ConfigConnector) {
        checkOpen()
        connectors += connector
    }

    override fun assemble(): ConfigConfiguration = ConfigConfiguration(
        declarations = declarations.toList(),
        items = items.toList(),
        connectors = connectors.toList(),
        profiles = profiles ?: ProfilesBuilder(emptyList()).build(),
        environment = environment,
        secrets = secrets.toList(),
    )
}
