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

/**
 * The plugins of an application as each of them sees the others through [Pipeline.plugins].
 *
 * A plugin sees every installed plugin and the instance of every plugin that started: during its start the plugins
 * that started before it, and from [PluginSetup.started] on, and while the application runs, all of them. A lookup
 * creates no order between plugins; a plugin that must start after another one declares it with
 * [PluginSetup.requires] or [PluginSetup.optional]. The lookup only reads: no plugin can replace or remove another one
 * through it.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface PluginLookup {
    /**
     * The names of the installed plugins, in the order they start.
     *
     * @since 1.0.0
     */
    public val installed: List<String>

    /**
     * The names of the plugins that started and have not stopped, in the order they started.
     *
     * @since 1.0.0
     */
    public val started: List<String>

    /**
     * Tells whether [plugin] is installed in the application.
     *
     * @param plugin the plugin.
     * @return `true` if it is installed.
     * @since 1.0.0
     */
    public fun isInstalled(plugin: Plugin<*, *, *>): Boolean

    /**
     * Returns the instance of [plugin].
     *
     * @param I the instance of the plugin.
     * @param plugin the plugin.
     * @return its instance, or null when it is not installed, has not started yet or stopped.
     * @since 1.0.0
     */
    public fun <I : Any> find(plugin: Plugin<*, *, I>): I?
}
