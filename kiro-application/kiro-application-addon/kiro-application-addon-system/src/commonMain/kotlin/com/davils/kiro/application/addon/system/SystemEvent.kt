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

package com.davils.kiro.application.addon.system

import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.konfetti.core.Event
import com.davils.konfetti.core.TopicKey
import kotlinx.datetime.TimeZone
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * What the operating system or the browser did, as the addon [System] hands it out through [SystemSession.events] and
 * publishes on [TOPIC]. Its `toString` shows its kind and its source, never a zone, a language or another value.
 *
 * @property source who noticed it.
 * @property observedAt when it was noticed, on the clock of the application.
 * @since 1.0.0
 */
public sealed class SystemEvent(public val source: EventSource, public val observedAt: Instant) : Event {
    /**
     * The kind of the event, by which it is switched on and off.
     *
     * @since 1.0.0
     */
    public abstract val kind: SystemEventKind

    internal open val values: List<Any?> get() = emptyList()

    private val facts: List<Any?> get() = listOf(source, observedAt) + values

    override fun equals(other: Any?): Boolean =
        other is SystemEvent && other::class == this::class && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String = "${this::class.simpleName.orEmpty()}(source=$source)"

    /**
     * The system goes to sleep. The [SuspendTask]s run now.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @property deadline until when the system waits, or `null` when it does not wait.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class Suspending(
        source: EventSource,
        observedAt: Instant,
        public val deadline: Instant?,
    ) : SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.Power

        override val values: List<Any?> get() = listOf(deadline)
    }

    /**
     * The system woke up.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @property asleepFor how long it slept, or `null` when that is not known.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class Resumed(
        source: EventSource,
        observedAt: Instant,
        public val asleepFor: Duration?,
    ) : SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.Power

        override val values: List<Any?> get() = listOf(asleepFor)
    }

    /**
     * The screen was locked.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class ScreenLocked(source: EventSource, observedAt: Instant) :
        SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.Session
    }

    /**
     * The screen was unlocked.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class ScreenUnlocked(source: EventSource, observedAt: Instant) :
        SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.Session
    }

    /**
     * The session of the application became the active one, such as on the console after a switch of the user.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class SessionActive(source: EventSource, observedAt: Instant) :
        SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.Session
    }

    /**
     * The session of the application is no longer the active one.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class SessionInactive(source: EventSource, observedAt: Instant) :
        SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.Session
    }

    /**
     * The network changed.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @property connectivity how far it reaches now.
     * @property isMetered whether it costs by the amount of data, or `null` when the system does not tell it.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class ConnectivityChanged(
        source: EventSource,
        observedAt: Instant,
        public val connectivity: Connectivity,
        public val isMetered: Boolean?,
    ) : SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.Network

        override val values: List<Any?> get() = listOf(connectivity, isMetered)

        override fun toString(): String = "ConnectivityChanged(source=$source, connectivity=$connectivity)"
    }

    /**
     * The wall clock was set while no time passed on the monotonic time source.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @property delta how far it moved; positive when it was set forward.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class ClockJumped(
        source: EventSource,
        observedAt: Instant,
        public val delta: Duration,
    ) : SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.Clock

        override val values: List<Any?> get() = listOf(delta)
    }

    /**
     * The time zone of the system changed. The zone was read from the system itself; the default zone of the JVM is
     * never changed.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @property zone the new zone.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class TimeZoneChanged(
        source: EventSource,
        observedAt: Instant,
        public val zone: TimeZone,
    ) : SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.TimeZone

        override val values: List<Any?> get() = listOf(zone)
    }

    /**
     * The languages or the region of the system changed. They were read from the system itself; the default locale of
     * the JVM is never changed.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @property locales the languages, the preferred first, at most [Limits.MAX_LOCALES].
     * @property region the region of the formats, such as `DE`, or `null` when the system does not tell it.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class LocaleChanged(
        source: EventSource,
        observedAt: Instant,
        public val locales: List<LanguageTag>,
        public val region: String?,
    ) : SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.Locale

        override val values: List<Any?> get() = listOf(locales, region)

        override fun toString(): String = "LocaleChanged(source=$source, locales=${locales.size})"
    }

    /**
     * The system shuts down or the user logs out; the addon [System] starts the shutdown of the application.
     *
     * @param source who noticed it.
     * @param observedAt when it was noticed, on the clock of the application.
     * @constructor Describes the event.
     * @since 1.0.0
     */
    public class ShutdownPending(source: EventSource, observedAt: Instant) :
        SystemEvent(source, observedAt) {
        override val kind: SystemEventKind get() = SystemEventKind.Shutdown
    }

    /**
     * The topic of the events.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The topic `kiro.system`.
         *
         * @since 1.0.0
         */
        public val TOPIC: TopicKey<SystemEvent> = TopicKey("kiro.system")
    }
}
