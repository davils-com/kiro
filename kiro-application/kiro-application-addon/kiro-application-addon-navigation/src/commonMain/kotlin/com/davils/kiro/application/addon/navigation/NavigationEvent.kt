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

package com.davils.kiro.application.addon.navigation

import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.LinkRefusal
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.workspace.ViewChange
import com.davils.konfetti.core.Event
import com.davils.konfetti.core.TopicKey

/**
 * What the addon [Navigation] reports on the topic [TOPIC], `kiro.navigation`, of the event bus of its host.
 *
 * An event names windows, destinations, kinds and codes only, never a route, a link or a title. Two events are equal
 * when they are of the same class with the same values.
 *
 * @since 1.0.0
 */
public sealed class NavigationEvent : Event {
    internal abstract val parts: List<Any?>

    /**
     * Compares the class and the values.
     *
     * @param other the other value.
     * @return whether [other] is the same event.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is NavigationEvent && other::class == this::class && other.parts == parts

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = parts.hashCode()

    /**
     * Shows the class and the values.
     *
     * @return the event as text.
     * @since 1.0.0
     */
    override fun toString(): String = "${this::class.simpleName.orEmpty()}(${parts.joinToString()})"

    /**
     * A page router navigated.
     *
     * @property window the window; `null` outside a window.
     * @property destination the id of the destination it shows now.
     * @property kind the kind of the navigation.
     * @since 1.0.0
     */
    public class Navigated(
        public val window: WindowId?,
        public val destination: String,
        public val kind: NavigationKind,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, destination, kind)
    }

    /**
     * A route guard redirected a navigation.
     *
     * @property window the window; `null` outside a window.
     * @property from the id of the destination that was asked for.
     * @property destination the id of the destination it shows now.
     * @since 1.0.0
     */
    public class Redirected(
        public val window: WindowId?,
        public val from: String,
        public val destination: String,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, from, destination)
    }

    /**
     * A navigation was denied.
     *
     * @property window the window; `null` outside a window.
     * @property destination the id of the destination that was asked for.
     * @property denial the denial.
     * @since 1.0.0
     */
    public class Denied(
        public val window: WindowId?,
        public val destination: String,
        public val denial: Denial,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, destination, denial)
    }

    /**
     * A view of a workspace changed, such as a tab that opened or a tool window that failed.
     *
     * @property window the window that owns the workspace.
     * @property destination the id of the destination the view began with, or the id of the view if nobody declares it.
     * @property change what happened to the view.
     * @since 1.0.0
     */
    public class ViewChanged(
        public val window: WindowId,
        public val destination: String,
        public val change: ViewChange,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, destination, change)
    }

    /**
     * A leave guard kept an entry, so a navigation did not happen.
     *
     * @property window the window; `null` outside a window.
     * @property destination the id of the destination that was asked for.
     * @since 1.0.0
     */
    public class Blocked(
        public val window: WindowId?,
        public val destination: String,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, destination)
    }

    /**
     * Entries closed because the principal lost a role they need.
     *
     * @property window the window; `null` outside a window.
     * @property entries how many entries closed.
     * @since 1.0.0
     */
    public class Revoked(
        public val window: WindowId?,
        public val entries: Int,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, entries)
    }

    /**
     * Entries closed because the addon that added their destination unloaded.
     *
     * @property window the window; `null` outside a window.
     * @property entries how many entries closed.
     * @since 1.0.0
     */
    public class Withdrawn(
        public val window: WindowId?,
        public val entries: Int,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, entries)
    }

    /**
     * A window opened.
     *
     * @property window the window.
     * @property kind the id of its kind.
     * @since 1.0.0
     */
    public class WindowOpened(
        public val window: WindowId,
        public val kind: String,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, kind)
    }

    /**
     * A window closed.
     *
     * @property window the window.
     * @property kind the id of its kind.
     * @property reason why.
     * @since 1.0.0
     */
    public class WindowClosed(
        public val window: WindowId,
        public val kind: String,
        public val reason: LeaveReason,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, kind, reason)
    }

    /**
     * A link was refused before any other work.
     *
     * @property refusal why.
     * @since 1.0.0
     */
    public class LinkRejected(
        public val refusal: LinkRefusal,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(refusal)
    }

    /**
     * A snapshot was restored.
     *
     * @property windows how many windows it opened.
     * @since 1.0.0
     */
    public class Restored(
        public val windows: Int,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(windows)
    }

    /**
     * A reactive redirect began to show its route.
     *
     * @property window the window; `null` outside a window.
     * @property destination the id of the destination of the redirect.
     * @since 1.0.0
     */
    public class ConditionEntered(
        public val window: WindowId?,
        public val destination: String,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, destination)
    }

    /**
     * A reactive redirect ended.
     *
     * @property window the window; `null` outside a window.
     * @property destination the id of the destination of the redirect.
     * @since 1.0.0
     */
    public class ConditionLeft(
        public val window: WindowId?,
        public val destination: String,
    ) : NavigationEvent() {
        override val parts: List<Any?> get() = listOf(window, destination)
    }

    /**
     * The topic of the events.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The key of the topic, `kiro.navigation`.
         *
         * @since 1.0.0
         */
        public val TOPIC: TopicKey<NavigationEvent> = TopicKey("kiro.navigation")
    }
}
