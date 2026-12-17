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

import com.davils.konfetti.core.Event
import com.davils.konfetti.core.TopicKey

/**
 * What an application publishes on its event bus, under [TOPIC].
 *
 * @since 1.0.0
 */
public sealed interface ApplicationEvent : Event {
    /**
     * The application the event is about.
     *
     * @since 1.0.0
     */
    public val application: ApplicationIdentity

    /**
     * Every plugin started and the application is running.
     *
     * @property application the application.
     * @property plugins the names of the plugins, in the order they started.
     * @since 1.0.0
     */
    public class Started(
        override val application: ApplicationIdentity,
        public val plugins: List<String>,
    ) : ApplicationEvent {
        override fun equals(other: Any?): Boolean =
            other is Started && other.application == application && other.plugins == plugins

        override fun hashCode(): Int = listOf(application, plugins).hashCode()

        override fun toString(): String = "Started(application=$application, plugins=$plugins)"
    }

    /**
     * The start of the application failed.
     *
     * @property application the application.
     * @property failure why it failed.
     * @since 1.0.0
     */
    public class StartFailed(
        override val application: ApplicationIdentity,
        public val failure: StartFailure,
    ) : ApplicationEvent {
        override fun equals(other: Any?): Boolean =
            other is StartFailed && other.application == application && other.failure == failure

        override fun hashCode(): Int = listOf(application, failure).hashCode()

        override fun toString(): String = "StartFailed(application=$application, failure=$failure)"
    }

    /**
     * A coroutine in the scope of a plugin failed; the plugin and the application keep running.
     *
     * @property application the application.
     * @property plugin the name of the plugin.
     * @property cause what the coroutine threw; [toString] shows only its type.
     * @since 1.0.0
     */
    public class PluginFailed(
        override val application: ApplicationIdentity,
        public val plugin: String,
        public val cause: Throwable,
    ) : ApplicationEvent {
        override fun equals(other: Any?): Boolean = other is PluginFailed &&
            other.application == application &&
            other.plugin == plugin &&
            other.cause == cause

        override fun hashCode(): Int = listOf(application, plugin, cause).hashCode()

        override fun toString(): String =
            "PluginFailed(application=$application, plugin=$plugin, cause=${typeName(cause)})"
    }

    /**
     * The shutdown of the application began.
     *
     * @property application the application.
     * @since 1.0.0
     */
    public class Stopping(override val application: ApplicationIdentity) : ApplicationEvent {
        override fun equals(other: Any?): Boolean = other is Stopping && other.application == application

        override fun hashCode(): Int = application.hashCode()

        override fun toString(): String = "Stopping(application=$application)"
    }

    /**
     * The topic of the events of applications.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The key of the topic.
         *
         * @since 1.0.0
         */
        public val TOPIC: TopicKey<ApplicationEvent> = TopicKey("kiro.application")
    }
}
