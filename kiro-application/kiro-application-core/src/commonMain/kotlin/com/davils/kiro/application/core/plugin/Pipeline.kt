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
import com.davils.knot.failure.FailureHandler
import com.davils.knot.shutdown.Shutdown
import com.davils.kollect.core.MeterRegistry
import com.davils.kollect.core.trace.Tracer
import com.davils.konfetti.core.EventBus
import com.davils.kore.core.random.Entropy
import com.davils.kore.kheck.Logger
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Clock
import kotlin.time.TimeSource

/**
 * The pipeline of an application: everything a plugin may use while it starts and runs. A plugin takes all it needs
 * from here and from its dependencies, and from nowhere else; no plugin reaches another one by a global, a static or a
 * side channel.
 *
 * Thread-safe. Every value is shared by all plugins of the application, except [scope] and [logger], which belong to
 * the plugin.
 *
 * @since 1.0.0
 */
public interface Pipeline {
    /**
     * The identity of the application.
     *
     * @since 1.0.0
     */
    public val identity: ApplicationIdentity

    /**
     * The scope of the plugin, a child of the scope of the application: every coroutine the plugin keeps running
     * belongs here. A failure in it is reported to [failures] and stays with the plugin, and the scope is cancelled
     * once the application stopped.
     *
     * @since 1.0.0
     */
    public val scope: CoroutineScope

    /**
     * The dispatcher the application was given, for the work of the plugin.
     *
     * @since 1.0.0
     */
    public val dispatcher: CoroutineDispatcher

    /**
     * The event bus of the application.
     *
     * @since 1.0.0
     */
    public val events: EventBus

    /**
     * The meters of the application.
     *
     * @since 1.0.0
     */
    public val meters: MeterRegistry

    /**
     * The tracer of the application.
     *
     * @since 1.0.0
     */
    public val tracer: Tracer

    /**
     * The clock of the application, for every wall-clock time.
     *
     * @since 1.0.0
     */
    public val clock: Clock

    /**
     * The time source of the application, for every duration and deadline.
     *
     * @since 1.0.0
     */
    public val timeSource: TimeSource.WithComparableMarks

    /**
     * The secure randomness of the application.
     *
     * @since 1.0.0
     */
    public val entropy: Entropy

    /**
     * The coordinated shutdown of the application. A plugin declares its tasks with [PluginSetup.shutdown] instead of
     * registering them here.
     *
     * @since 1.0.0
     */
    public val shutdown: Shutdown

    /**
     * The failure handler of the application, for failures the plugin catches and wants reported.
     *
     * @since 1.0.0
     */
    public val failures: FailureHandler

    /**
     * The logger of the plugin, named `kiro.plugin.<name>` below the logger of the application.
     *
     * @since 1.0.0
     */
    public val logger: Logger

    /**
     * Every plugin of the application: which are installed and the instance of every one that started, so that each
     * plugin can see each other one without declaring it.
     *
     * @since 1.0.0
     */
    public val plugins: PluginLookup
}
