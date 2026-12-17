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

import com.davils.kiro.application.core.ApplicationIdentity
import com.davils.knot.shutdown.ShutdownPlanBuilder
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.validation.Validatable

/**
 * The setup of a plugin: what it needs, what it contributes and how it starts and stops. The setup runs once, when the
 * application is described, before anything starts; it only declares and never does work.
 *
 * Every problem the setups of an application reveal, a missing dependency, a cycle, a missing or a second [start], is
 * reported at once by [com.davils.kiro.application.core.kiro]. Not thread-safe: a setup is used only while it runs.
 *
 * @param C the validated configuration of the plugin.
 * @param I the instance the plugin provides.
 * @since 1.0.0
 */
@DavilsDsl
public interface PluginSetup<C : Validatable, I : Any> {
    /**
     * The configuration the plugin was installed with, already validated.
     *
     * @since 1.0.0
     */
    public val configuration: C

    /**
     * The identity of the application the plugin is installed in.
     *
     * @since 1.0.0
     */
    public val identity: ApplicationIdentity

    /**
     * Declares that this plugin needs [plugin]: it starts after it, and the application refuses to be described
     * without it.
     *
     * @param D the instance of the needed plugin.
     * @param plugin the needed plugin.
     * @return its instance, available from [start] on.
     * @since 1.0.0
     */
    public fun <D : Any> requires(plugin: Plugin<*, *, D>): Dependency<D>

    /**
     * Declares that this plugin uses [plugin] when it is installed: it then starts after it.
     *
     * @param D the instance of the used plugin.
     * @param plugin the used plugin.
     * @return its instance, available from [start] on, or null when the plugin is not installed.
     * @since 1.0.0
     */
    public fun <D : Any> optional(plugin: Plugin<*, *, D>): Dependency<D?>

    /**
     * Contributes [contribution] under [key] for every plugin that collects [key]. A contribution creates no order
     * between plugins. All plugins of an application contribute at most
     * [com.davils.kiro.application.core.Limits.MAX_CONTRIBUTIONS_PER_KEY] values under one key.
     *
     * @param T the type of the contributions.
     * @param key the key.
     * @param contribution the contribution.
     * @throws IllegalStateException when it is called after the setup ran.
     * @since 1.0.0
     */
    public fun <T : Any> contribute(key: ContributionKey<T>, contribution: T)

    /**
     * Collects everything every plugin of the application contributes under [key].
     *
     * @param T the type of the contributions.
     * @param key the key.
     * @return the contributions, complete from [start] on.
     * @since 1.0.0
     */
    public fun <T : Any> collect(key: ContributionKey<T>): Contributions<T>

    /**
     * Adds tasks of this plugin to the coordinated shutdown of the application, registered when the plugin started,
     * with the instance its start returned. The phases of Knot order the shutdown: announce, drain, stop, release and
     * flush. Tasks of one phase run concurrently unless a task names the tasks it follows with `after`. Task names are
     * unique within an application; by convention they start with the name of the plugin.
     *
     * @param block the tasks, in the phases of Knot, with the instance of the plugin.
     * @since 1.0.0
     */
    public fun shutdown(block: ShutdownPlanBuilder<*>.(instance: I) -> Unit)

    /**
     * Declares how the plugin starts: [block] runs once, after every plugin this one needs started, on the dispatcher
     * of the application and within [com.davils.kiro.application.core.Timeouts.start], and returns the instance the
     * plugin provides. A failure of [block] stops the start of the application, and every plugin that already started
     * is stopped again. Exactly one start is required.
     *
     * @param block the start, with the pipeline of the application.
     * @since 1.0.0
     */
    public fun start(block: suspend Pipeline.() -> I)

    /**
     * Declares work that runs once every plugin of the application started, before the application is running, in
     * the order the plugins started and within [com.davils.kiro.application.core.Timeouts.started], such as showing
     * the first window once every menu entry is in place. A failure of [block] stops the start of the application,
     * and every plugin is stopped again.
     *
     * @param block the work, with the pipeline of the application.
     * @since 1.0.0
     */
    public fun started(block: suspend Pipeline.() -> Unit)
}
