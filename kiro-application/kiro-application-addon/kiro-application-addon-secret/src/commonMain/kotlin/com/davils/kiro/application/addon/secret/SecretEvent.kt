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
package com.davils.kiro.application.addon.secret

import com.davils.konfetti.core.Event
import com.davils.konfetti.core.TopicKey

/**
 * What the addon [Secrets] tells on the event bus of the application. It names secrets and never a value.
 *
 * @since 1.0.0
 */
public sealed class SecretEvent : Event {
    internal abstract val parts: List<Any>

    /**
     * Compares the kind and the values.
     *
     * @param other the other value.
     * @return whether [other] is the same event.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is SecretEvent && other::class == this::class && other.parts == parts

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = parts.hashCode()

    /**
     * Shows the kind and the values.
     *
     * @return the event as text.
     * @since 1.0.0
     */
    override fun toString(): String = "${this::class.simpleName.orEmpty()}(${parts.joinToString()})"

    /**
     * A secret was written.
     *
     * @property name its name.
     * @property version its new version.
     * @since 1.0.0
     */
    public class Written(public val name: SecretName, public val version: Long) : SecretEvent() {
        override val parts: List<Any> get() = listOf(name, version)
    }

    /**
     * A secret was deleted.
     *
     * @property name its name.
     * @since 1.0.0
     */
    public class Deleted(public val name: SecretName) : SecretEvent() {
        override val parts: List<Any> get() = listOf(name)
    }

    /**
     * The state of the vault changed.
     *
     * @property state the new state.
     * @since 1.0.0
     */
    public class StateChanged(public val state: VaultState) : SecretEvent() {
        override val parts: List<Any> get() = listOf(state)
    }

    /**
     * Holds the topic.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The topic, `kiro.secrets`.
         *
         * @since 1.0.0
         */
        public val TOPIC: TopicKey<SecretEvent> = TopicKey("kiro.secrets")
    }
}
