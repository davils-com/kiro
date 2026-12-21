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

package com.davils.kiro.application.addon.autostart

import com.davils.konfetti.core.Event
import com.davils.konfetti.core.TopicKey

/**
 * What the addon [Autostart] publishes on [TOPIC]. An event shows states, codes and refusals, never a path, a command
 * line or a value of the settings.
 *
 * @since 1.0.0
 */
public sealed class AutostartEvent : Event {
    internal abstract val parts: List<Any>

    override fun equals(other: Any?): Boolean =
        other is AutostartEvent && other::class == this::class && other.parts == parts

    override fun hashCode(): Int = parts.hashCode()

    override fun toString(): String = "${this::class.simpleName.orEmpty()}(${parts.joinToString()})"

    /**
     * [AutostartControl.enable] wrote the entry.
     *
     * @since 1.0.0
     */
    public class Enabled internal constructor() : AutostartEvent() {
        override val parts: List<Any> get() = emptyList()
    }

    /**
     * [AutostartControl.disable] removed the entry.
     *
     * @since 1.0.0
     */
    public class Disabled internal constructor() : AutostartEvent() {
        override val parts: List<Any> get() = emptyList()
    }

    /**
     * The entry differed from the wish, at the start or after a change of the settings, and was written or removed.
     *
     * @since 1.0.0
     */
    public class Repaired internal constructor() : AutostartEvent() {
        override val parts: List<Any> get() = emptyList()
    }

    /**
     * The entry of the application pointed to another program or held other values, because somebody changed it or an
     * older installation left it; the addon replaced or removed it. This is an audit event.
     *
     * @since 1.0.0
     */
    public class Tampered internal constructor() : AutostartEvent() {
        override val parts: List<Any> get() = emptyList()
    }

    /**
     * [AutostartControl.enable] or [AutostartControl.disable] was refused.
     *
     * @property refusal why.
     * @since 1.0.0
     */
    public class Refused internal constructor(public val refusal: AutostartRefusal) : AutostartEvent() {
        override val parts: List<Any> get() = listOf(refusal)
    }

    /**
     * The state of the autostart changed.
     *
     * @property state the new state.
     * @since 1.0.0
     */
    public class StateChanged internal constructor(public val state: AutostartState) : AutostartEvent() {
        override val parts: List<Any> get() = listOf(state)
    }

    /**
     * The topic of the events of the addon.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The topic `kiro.autostart`.
         *
         * @since 1.0.0
         */
        public val TOPIC: TopicKey<AutostartEvent> = TopicKey("kiro.autostart")
    }
}
