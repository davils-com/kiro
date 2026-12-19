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

package com.davils.kiro.application.addon.shortcut

import com.davils.kiro.application.addon.shortcut.keymap.KeymapFinding
import com.davils.konfetti.core.Event
import com.davils.konfetti.core.TopicKey

/**
 * What the addon [Shortcuts] tells on the event bus of the application. It names actions and never a key that was
 * pressed.
 *
 * @since 1.0.0
 */
public sealed class ShortcutEvent : Event {
    internal abstract val parts: List<Any?>

    /**
     * Compares the kind and the values.
     *
     * @param other the other value.
     * @return whether [other] is the same event.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is ShortcutEvent && other::class == this::class && other.parts == parts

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
     * A key started an action.
     *
     * @property action the id of the action.
     * @since 1.0.0
     */
    public class Started(public val action: String) : ShortcutEvent() {
        override val parts: List<Any?> get() = listOf(action)
    }

    /**
     * A key was to start an action for which the principal lacks a role.
     *
     * @property action the id of the action.
     * @since 1.0.0
     */
    public class Denied(public val action: String) : ShortcutEvent() {
        override val parts: List<Any?> get() = listOf(action)
    }

    /**
     * A conflict or another remark about a binding appeared.
     *
     * @property finding the finding.
     * @since 1.0.0
     */
    public class Found(public val finding: KeymapFinding) : ShortcutEvent() {
        override val parts: List<Any?> get() = listOf(finding)
    }

    /**
     * Holds the topic.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The topic the events are published on.
         *
         * @since 1.0.0
         */
        public val TOPIC: TopicKey<ShortcutEvent> = TopicKey("kiro.shortcuts")
    }
}
