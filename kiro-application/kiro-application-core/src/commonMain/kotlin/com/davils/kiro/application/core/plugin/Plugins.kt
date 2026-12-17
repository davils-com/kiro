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

package com.davils.kiro.application.core.plugin

import com.davils.kiro.application.core.Limits
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.kore.core.naming.NameRule
import com.davils.kore.core.naming.nameRule
import com.davils.kore.core.validation.Validatable
import kotlin.reflect.KClass

private val pluginNames: NameRule = nameRule {
    isStrict = true
    maxLength = Limits.MAX_PLUGIN_NAME_LENGTH
    example = "navigation"
}

/**
 * Creates a plugin with a configuration, in the manner of `createApplicationPlugin` of Ktor.
 *
 * ```
 * val Greeter = createPlugin<GreeterBuilder, GreeterConfiguration, Greeter>(
 *     name = "greeter",
 *     configuration = ::GreeterBuilder,
 * ) {
 *     val navigation = requires(Navigation)
 *     start { Greeter(configuration.greeting, navigation.get()) }
 * }
 * ```
 *
 * [configuration] is called once for every installation, so that every installation gets a builder of its own.
 *
 * @param B the builder of the configuration.
 * @param C the validated configuration.
 * @param I the instance the plugin provides, a class or an interface.
 * @param name the name of the plugin: lower-case letters, digits and single dashes, starting with a letter, at most
 *   [Limits.MAX_PLUGIN_NAME_LENGTH] characters, such as `navigation` or `window-state`.
 * @param configuration creates a new builder of the configuration.
 * @param setup declares what the plugin needs, contributes and does.
 * @return the plugin.
 * @throws IllegalArgumentException when [name] is not such a name.
 * @since 1.0.0
 */
public inline fun <B : ValidatingBuilder<C>, C : Validatable, reified I : Any> createPlugin(
    name: String,
    noinline configuration: () -> B,
    noinline setup: PluginSetup<C, I>.() -> Unit,
): Plugin<B, C, I> = pluginOf(name = name, type = I::class, configuration = configuration, setup = setup)

/**
 * Creates a plugin without a configuration.
 *
 * ```
 * val Clipboard = createPlugin<Clipboard>(name = "clipboard") {
 *     start { Clipboard(scope) }
 * }
 * ```
 *
 * @param I the instance the plugin provides, a class or an interface.
 * @param name the name of the plugin, as for the plugin with a configuration.
 * @param setup declares what the plugin needs, contributes and does.
 * @return the plugin.
 * @throws IllegalArgumentException when [name] is not a valid name of a plugin.
 * @since 1.0.0
 */
public inline fun <reified I : Any> createPlugin(
    name: String,
    noinline setup: PluginSetup<Unconfigured, I>.() -> Unit,
): Plugin<UnconfiguredBuilder, Unconfigured, I> = unconfiguredPluginOf(name = name, type = I::class, setup = setup)

@PublishedApi
internal fun <B : ValidatingBuilder<C>, C : Validatable, I : Any> pluginOf(
    name: String,
    type: KClass<I>,
    configuration: () -> B,
    setup: PluginSetup<C, I>.() -> Unit,
): Plugin<B, C, I> {
    require(pluginNames.matches(name)) { "A plugin name must be like ${pluginNames.example}" }
    return Plugin(name = name, type = type, configuration = configuration, setup = setup)
}

@PublishedApi
internal fun <I : Any> unconfiguredPluginOf(
    name: String,
    type: KClass<I>,
    setup: PluginSetup<Unconfigured, I>.() -> Unit,
): Plugin<UnconfiguredBuilder, Unconfigured, I> = pluginOf(
    name = name,
    type = type,
    configuration = ::UnconfiguredBuilder,
    setup = setup,
)
