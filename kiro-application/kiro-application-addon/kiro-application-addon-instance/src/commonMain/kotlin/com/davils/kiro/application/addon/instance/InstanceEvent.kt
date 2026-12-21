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

package com.davils.kiro.application.addon.instance

import com.davils.kiro.application.core.activation.ActivationResult
import com.davils.konfetti.core.Event
import com.davils.konfetti.core.TopicKey

/**
 * What the addon [Instance] publishes on [TOPIC]. An event shows roles, counts and codes, never an argument, a file, a
 * link or a token.
 *
 * @since 1.0.0
 */
public sealed class InstanceEvent : Event {
    internal abstract val parts: List<Any>

    override fun equals(other: Any?): Boolean =
        other is InstanceEvent && other::class == this::class && other.parts == parts

    override fun hashCode(): Int = parts.hashCode()

    override fun toString(): String = "${this::class.simpleName.orEmpty()}(${parts.joinToString()})"

    /**
     * This instance took its role.
     *
     * @property role the role.
     * @since 1.0.0
     */
    public class Elected internal constructor(public val role: InstanceRole) : InstanceEvent() {
        override val parts: List<Any> get() = listOf(role)
    }

    /**
     * A later start handed over to this instance, which passed it on to the application.
     *
     * @property count how many arguments, files and links came together.
     * @property outcome what the application did with it.
     * @since 1.0.0
     */
    public class Forwarded internal constructor(
        public val count: Int,
        public val outcome: ActivationResult,
    ) : InstanceEvent() {
        override val parts: List<Any> get() = listOf(count, outcome)
    }

    /**
     * This instance refused what a later start handed over, or a connection to it.
     *
     * @property rejection why.
     * @since 1.0.0
     */
    public class Rejected internal constructor(public val rejection: ForwardRejection) : InstanceEvent() {
        override val parts: List<Any> get() = listOf(rejection)
    }

    /**
     * The own start of this instance carried arguments that the application did not declare; they were left out.
     *
     * @property count how many.
     * @since 1.0.0
     */
    public class Ignored internal constructor(public val count: Int) : InstanceEvent() {
        override val parts: List<Any> get() = listOf(count)
    }

    /**
     * This start could not hand over to the running instance and fails closed.
     *
     * @property failure why.
     * @since 1.0.0
     */
    public class HandoffFailed internal constructor(public val failure: HandoffFailure) : InstanceEvent() {
        override val parts: List<Any> get() = listOf(failure)
    }

    /**
     * The other side speaks a version of the protocol that this instance does not.
     *
     * @property protocol the version it named.
     * @since 1.0.0
     */
    public class ProtocolMismatch internal constructor(public val protocol: Int) : InstanceEvent() {
        override val parts: List<Any> get() = listOf(protocol)
    }

    /**
     * The topic of the events of the addon.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The topic `kiro.instance`.
         *
         * @since 1.0.0
         */
        public val TOPIC: TopicKey<InstanceEvent> = TopicKey("kiro.instance")
    }
}
