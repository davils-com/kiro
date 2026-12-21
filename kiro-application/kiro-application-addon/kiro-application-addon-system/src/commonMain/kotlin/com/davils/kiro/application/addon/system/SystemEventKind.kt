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
 * The kinds of [SystemEvent], which the application and the settings of an administrator switch on and off.
 *
 * @since 1.0.0
 */
public enum class SystemEventKind {
    /**
     * [SystemEvent.Suspending] and [SystemEvent.Resumed]; switched off, no [SuspendTask] runs either.
     *
     * @since 1.0.0
     */
    Power,

    /**
     * [SystemEvent.ScreenLocked], [SystemEvent.ScreenUnlocked], [SystemEvent.SessionActive] and
     * [SystemEvent.SessionInactive].
     *
     * @since 1.0.0
     */
    Session,

    /**
     * [SystemEvent.ConnectivityChanged].
     *
     * @since 1.0.0
     */
    Network,

    /**
     * [SystemEvent.ClockJumped].
     *
     * @since 1.0.0
     */
    Clock,

    /**
     * [SystemEvent.TimeZoneChanged].
     *
     * @since 1.0.0
     */
    TimeZone,

    /**
     * [SystemEvent.LocaleChanged].
     *
     * @since 1.0.0
     */
    Locale,

    /**
     * [SystemEvent.ShutdownPending]; switched off, a pending shutdown of the system no longer starts the shutdown of
     * the application either.
     *
     * @since 1.0.0
     */
    Shutdown,
}
