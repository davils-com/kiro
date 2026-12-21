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

/**
 * What the platform an application runs on lets the addon [System] tell or do. What a platform cannot do is missing
 * from [SystemSession.capabilities] and logged once when the addon starts, never left out silently.
 *
 * @since 1.0.0
 */
public enum class SystemCapability {
    /**
     * The system tells [SystemEvent.Suspending] and [SystemEvent.Resumed].
     *
     * @since 1.0.0
     */
    SuspendEvents,

    /**
     * The system waits for the [SuspendTask]s before it sleeps, up to a deadline of its own.
     *
     * @since 1.0.0
     */
    SuspendDelay,

    /**
     * The system tells [SystemEvent.ScreenLocked] and [SystemEvent.ScreenUnlocked].
     *
     * @since 1.0.0
     */
    LockEvents,

    /**
     * The system tells [SystemEvent.SessionActive] and [SystemEvent.SessionInactive].
     *
     * @since 1.0.0
     */
    SessionEvents,

    /**
     * The system tells [SystemEvent.ConnectivityChanged].
     *
     * @since 1.0.0
     */
    NetworkEvents,

    /**
     * The system tells when its wall clock was set, which becomes [SystemEvent.ClockJumped].
     *
     * @since 1.0.0
     */
    ClockEvents,

    /**
     * The system tells [SystemEvent.TimeZoneChanged] with the new zone.
     *
     * @since 1.0.0
     */
    TimeZoneEvents,

    /**
     * The system tells [SystemEvent.LocaleChanged] with the new languages.
     *
     * @since 1.0.0
     */
    LocaleEvents,

    /**
     * The system tells [SystemEvent.ShutdownPending].
     *
     * @since 1.0.0
     */
    ShutdownEvents,

    /**
     * The system waits a bounded time for the shutdown of the application once it told [SystemEvent.ShutdownPending].
     *
     * @since 1.0.0
     */
    ShutdownDelay,

    /**
     * [Inhibition.Sleep] can be held.
     *
     * @since 1.0.0
     */
    InhibitSleep,

    /**
     * [Inhibition.Idle] can be held.
     *
     * @since 1.0.0
     */
    InhibitIdle,

    /**
     * [Inhibition.Shutdown] can be held.
     *
     * @since 1.0.0
     */
    InhibitShutdown,

    /**
     * [Inhibition.Display] can be held.
     *
     * @since 1.0.0
     */
    InhibitDisplay,

    /**
     * The detector compares the wall clock with a monotonic time source and reports what the system did not; it runs on
     * every platform.
     *
     * @since 1.0.0
     */
    Detector,
}
