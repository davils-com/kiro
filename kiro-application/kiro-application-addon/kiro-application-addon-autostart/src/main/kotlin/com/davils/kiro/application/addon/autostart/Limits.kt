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

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * The bounds of the addon [Autostart], checked before anything is done.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The most characters of the `launcher`.
     *
     * @since 1.0.0
     */
    public const val MAX_LAUNCHER: Int = 4_096

    /**
     * The most characters of the `appId`, which names the entry.
     *
     * @since 1.0.0
     */
    public const val MAX_APP_ID: Int = 255

    /**
     * The most characters of the `name` an entry shows.
     *
     * @since 1.0.0
     */
    public const val MAX_NAME: Int = 128

    /**
     * The most characters of the `reason` the background portal of Flatpak shows.
     *
     * @since 1.0.0
     */
    public const val MAX_REASON: Int = 256

    /**
     * The most bytes of an entry the addon reads; a larger one is not its own and is replaced or removed, see
     * [AutostartEvent.Tampered].
     *
     * @since 1.0.0
     */
    public const val MAX_ENTRY_BYTES: Int = 65_536

    /**
     * How long the addon waits for the answer of the background portal of Flatpak, which may ask the user.
     *
     * @since 1.0.0
     */
    public val PORTAL_TIMEOUT: Duration = 2.minutes

    /**
     * How long opening the session bus and every call on it may take.
     *
     * @since 1.0.0
     */
    public val BUS_TIMEOUT: Duration = 5.seconds
}
