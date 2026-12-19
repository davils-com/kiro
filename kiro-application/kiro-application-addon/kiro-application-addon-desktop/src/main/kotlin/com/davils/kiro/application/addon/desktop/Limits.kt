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

package com.davils.kiro.application.addon.desktop

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * The hard limits of the addon [Desktop]. What breaks one is refused, never truncated.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The longest text of a splash screen, a tooltip and a notification, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_TEXT_LENGTH: Int = 256

    /**
     * The most steps of a splash screen.
     *
     * @since 1.0.0
     */
    public const val MAX_STEPS: Int = 64

    /**
     * The longest time a splash screen may ask to show at least.
     *
     * @since 1.0.0
     */
    public val MAX_MINIMUM_DURATION: Duration = 1.minutes
}
