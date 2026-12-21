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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.macos

import com.davils.kore.core.annotation.DavilsInternal

/**
 * A message of the power management of macOS, as `IOMessage.h` numbers it.
 *
 * @property code the number of the message.
 * @property isAnswered whether macOS waits for [PowerRegistration.allow] or [PowerRegistration.cancel].
 * @since 1.0.0
 */
@DavilsInternal
public enum class PowerMessage(public val code: Int, public val isAnswered: Boolean) {
    /**
     * `kIOMessageCanSystemSleep`: macOS asks whether it may sleep when idle.
     *
     * @since 1.0.0
     */
    CanSleep(code = 0xE0000270.toInt(), isAnswered = true),

    /**
     * `kIOMessageSystemWillSleep`: macOS goes to sleep.
     *
     * @since 1.0.0
     */
    WillSleep(code = 0xE0000280.toInt(), isAnswered = true),

    /**
     * `kIOMessageSystemWillNotSleep`: an idle sleep was cancelled.
     *
     * @since 1.0.0
     */
    WillNotSleep(code = 0xE0000290.toInt(), isAnswered = false),

    /**
     * `kIOMessageSystemHasPoweredOn`: macOS woke up.
     *
     * @since 1.0.0
     */
    HasPoweredOn(code = 0xE0000300.toInt(), isAnswered = false),

    /**
     * `kIOMessageSystemWillRestart`: macOS restarts.
     *
     * @since 1.0.0
     */
    WillRestart(code = 0xE0000310.toInt(), isAnswered = false),

    /**
     * `kIOMessageSystemWillPowerOn`: macOS begins to wake up.
     *
     * @since 1.0.0
     */
    WillPowerOn(code = 0xE0000320.toInt(), isAnswered = false),
    ;

    /**
     * Finds messages by their number.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Finds the message of a number.
         *
         * @param code the number.
         * @return the message, or `null` for one Kiro does not follow.
         * @since 1.0.0
         */
        public fun of(code: Int): PowerMessage? = entries.firstOrNull { message -> message.code == code }
    }
}
