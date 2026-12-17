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

package com.davils.kiro.application.core.kontext

import com.davils.kiro.application.core.plugin.Plugin
import com.davils.kontext.core.Container
import com.davils.kontext.core.Module
import com.davils.kontext.core.Profile
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes the container of the plugin [Kontext]: its profile, its modules and the plugins whose instances it holds.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class KontextBuilder internal constructor() : ValidatingBuilder<KontextConfiguration>() {
    private val modules: MutableList<Module> = mutableListOf()

    private val bindings: MutableList<Binding<*>> = mutableListOf()

    override val subject: String get() = "kontext"

    /**
     * The profile of the container, which picks between the live and the mock variants of a module;
     * [Profiles.LIVE] by default.
     *
     * @since 1.0.0
     */
    public var profile: Profile = Profiles.LIVE
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Adds [modules] to the container.
     *
     * @param modules the modules.
     * @since 1.0.0
     */
    public fun modules(vararg modules: Module) {
        checkOpen()
        this.modules += modules
    }

    /**
     * Declares the instance of [plugin] in the container as a single of type [I]; the container then starts after
     * the plugin, and the application refuses to be described without it. Every plugin is bound once.
     *
     * @param I the instance of the plugin.
     * @param plugin the plugin.
     * @since 1.0.0
     */
    public inline fun <reified I : Any> bind(plugin: Plugin<*, *, I>) {
        bound(plugin) { instance -> val _ = declare(instance) }
    }

    @PublishedApi
    internal fun <I : Any> bound(plugin: Plugin<*, *, I>, declaration: suspend Container.(I) -> Unit) {
        checkOpen()
        bindings += Binding(plugin, declaration)
    }

    override fun assemble(): KontextConfiguration = KontextConfiguration(
        modules = modules,
        bindings = bindings,
        profile = profile,
    )
}
