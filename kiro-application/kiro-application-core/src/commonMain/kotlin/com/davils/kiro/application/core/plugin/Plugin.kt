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

import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.kore.core.validation.Validatable
import kotlin.reflect.KClass
import kotlin.reflect.safeCast

/**
 * A plugin of an application, in the manner of a plugin of Ktor: a name, a validated configuration and a setup that
 * declares what the plugin needs and provides, made with [createPlugin] and installed with
 * [com.davils.kiro.application.core.ApplicationBuilder.install].
 *
 * A plugin is also the key under which its instance is found: other plugins name it in [PluginSetup.requires],
 * [PluginSetup.optional] and [PluginLookup.find], and a running application hands its instance out through
 * [com.davils.kiro.application.core.Application.plugin]. Two plugins are the same only when they are the same object,
 * so a plugin is declared once, as a top-level value. The instance is checked against its class whenever it is handed
 * out, so no plugin can receive an instance of another type.
 *
 * Immutable and thread-safe.
 *
 * @param B the builder of the configuration.
 * @param C the validated configuration.
 * @param I the instance the plugin provides once it started.
 * @property name the name of the plugin, unique within an application.
 * @param type the class of the instance, against which every instance handed out is checked.
 * @param configuration creates a new builder of the configuration for every installation.
 * @param setup declares what the plugin needs, contributes and does.
 * @since 1.0.0
 */
public class Plugin<B : ValidatingBuilder<C>, C : Validatable, I : Any> internal constructor(
    public val name: String,
    private val type: KClass<I>,
    internal val configuration: () -> B,
    internal val setup: PluginSetup<C, I>.() -> Unit,
) {
    internal fun instanceOf(value: Any?): I? = type.safeCast(value)

    override fun toString(): String = "Plugin($name)"
}
