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

package com.davils.kiro.application.core

import kotlin.time.Duration

/**
 * Why [Application.start] did not start the application.
 *
 * @since 1.0.0
 */
public sealed interface StartFailure {
    /**
     * The application was started before.
     *
     * @since 1.0.0
     */
    public object AlreadyStarted : StartFailure {
        override fun toString(): String = "AlreadyStarted"
    }

    /**
     * The shutdown of the application had begun.
     *
     * @since 1.0.0
     */
    public object ShuttingDown : StartFailure {
        override fun toString(): String = "ShuttingDown"
    }

    /**
     * A plugin failed in its start or in the work it declared for after the start.
     *
     * @property plugin the name of the plugin.
     * @property cause what it threw; [toString] shows only its type.
     * @since 1.0.0
     */
    public class PluginFailed(public val plugin: String, public val cause: Throwable) : StartFailure {
        override fun equals(other: Any?): Boolean =
            other is PluginFailed && other.plugin == plugin && other.cause == cause

        override fun hashCode(): Int = listOf(plugin, cause).hashCode()

        override fun toString(): String = "PluginFailed(plugin=$plugin, cause=${typeName(cause)})"
    }

    /**
     * A plugin did not finish a phase of its start within its timeout.
     *
     * @property plugin the name of the plugin.
     * @property phase the phase.
     * @property timeout the timeout of the phase.
     * @since 1.0.0
     */
    public class TimedOut(
        public val plugin: String,
        public val phase: StartPhase,
        public val timeout: Duration,
    ) : StartFailure {
        override fun equals(other: Any?): Boolean =
            other is TimedOut && other.plugin == plugin && other.phase == phase && other.timeout == timeout

        override fun hashCode(): Int = listOf(plugin, phase, timeout).hashCode()

        override fun toString(): String = "TimedOut(plugin=$plugin, phase=$phase, timeout=$timeout)"
    }

    /**
     * The shutdown refused the tasks of a plugin, because it had begun or a task name was taken.
     *
     * @property plugin the name of the plugin.
     * @since 1.0.0
     */
    public class ShutdownRefused(public val plugin: String) : StartFailure {
        override fun equals(other: Any?): Boolean = other is ShutdownRefused && other.plugin == plugin

        override fun hashCode(): Int = plugin.hashCode()

        override fun toString(): String = "ShutdownRefused(plugin=$plugin)"
    }
}
