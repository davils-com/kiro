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

package com.davils.kiro.application.addon.desktop.notification

import com.davils.konfetti.core.Event
import com.davils.konfetti.core.TopicKey

/**
 * What the addon Desktop tells about notifications on the event bus of the application. It shows no text of one.
 *
 * @since 1.0.0
 */
public sealed class NotificationEvent : Event {
    internal abstract val parts: List<Any?>

    /**
     * Compares the kind and the values.
     *
     * @param other the other value.
     * @return whether [other] is the same event.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is NotificationEvent && other::class == this::class && other.parts == parts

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
     * A notification was sent.
     *
     * @property route the way it took.
     * @since 1.0.0
     */
    public class Sent(public val route: NotificationRoute) : NotificationEvent() {
        override val parts: List<Any?> get() = listOf(route)
    }

    /**
     * A notification was not sent.
     *
     * @property refusal why.
     * @since 1.0.0
     */
    public class Refused(public val refusal: NotificationRefusal) : NotificationEvent() {
        override val parts: List<Any?> get() = listOf(refusal)
    }

    /**
     * A person clicked a notification.
     *
     * @property action the id of the action, or `null` for the notification itself.
     * @since 1.0.0
     */
    public class Clicked(public val action: String?) : NotificationEvent() {
        override val parts: List<Any?> get() = listOf(action)
    }

    /**
     * Holds the topic of the events.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The topic the events are published on.
         *
         * @since 1.0.0
         */
        public val TOPIC: TopicKey<NotificationEvent> = TopicKey("kiro.desktop.notifications")
    }
}
