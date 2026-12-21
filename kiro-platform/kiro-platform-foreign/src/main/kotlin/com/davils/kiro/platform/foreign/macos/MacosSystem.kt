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

import com.davils.kiro.platform.foreign.SystemLocale
import com.davils.kore.core.annotation.DavilsInternal

/**
 * The functions of macOS the addons of Kiro need for the power and the session. Every function answers `null`
 * instead of throwing when macOS refuses it or native access is not allowed.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface MacosSystem {
    /**
     * Follows the power management, `IORegisterForSystemPower`, with its port on a dispatch queue of its own.
     *
     * @param listener is told every message; what it throws is contained.
     * @return the registration, or `null` if macOS refused it.
     * @since 1.0.0
     */
    public fun followPower(listener: PowerListener): PowerRegistration?

    /**
     * Keeps the system or the display awake with a reason that macOS shows, `IOPMAssertionCreateWithName`.
     *
     * @param assertion what is kept awake.
     * @param reason the reason, at most [MAX_REASON] characters.
     * @return what releases it with `IOPMAssertionRelease`, or `null` if macOS refused it.
     * @throws IllegalArgumentException if the reason is empty, too long or holds a null character.
     * @since 1.0.0
     */
    public fun preventSleep(assertion: SleepAssertion, reason: String): AutoCloseable?

    /**
     * Follows a notification of a center, through an observer that a run loop of its own registers.
     *
     * @param center the center.
     * @param name the name of the notification, at most [MAX_REASON] characters.
     * @param listener is told every notification; what it throws is contained.
     * @return what removes the observer, or `null` if it could not be registered.
     * @throws IllegalArgumentException if the name is empty, too long or holds a null character.
     * @since 1.0.0
     */
    public fun observe(center: NotificationCenter, name: String, listener: () -> Unit): AutoCloseable?

    /**
     * Follows the path of the network, `nw_path_monitor_create`, on a dispatch queue of its own, starting with the path
     * of now.
     *
     * @param listener is handed every path; what it throws is contained.
     * @return what cancels the monitor, or `null` if macOS refused it.
     * @since 1.0.0
     */
    public fun followNetwork(listener: (NetworkPath) -> Unit): AutoCloseable?

    /**
     * Reads the name of the time zone of the system anew, `CFTimeZoneResetSystem` and `CFTimeZoneCopySystem`, such as
     * `Europe/Berlin`.
     *
     * @return the name, or `null` if macOS does not tell it.
     * @since 1.0.0
     */
    public fun timeZone(): String?

    /**
     * Reads the languages and the region of the user anew from the preferences `AppleLanguages` and `AppleLocale`.
     *
     * @return what the preferences name, or `null` if macOS does not tell it.
     * @since 1.0.0
     */
    public fun locale(): SystemLocale?

    /**
     * The bounds of the texts handed to macOS.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The most characters of a reason or a name, as `kIOPMAssertionNameKey` allows.
         *
         * @since 1.0.0
         */
        public const val MAX_REASON: Int = 128

        /**
         * Checks a reason or a name.
         *
         * @param text the text.
         * @throws IllegalArgumentException if it is empty, longer than [MAX_REASON] or holds a null character.
         * @since 1.0.0
         */
        public fun checkReason(text: String) {
            require(text.length in 1..MAX_REASON && '\u0000' !in text) { "A reason for macOS breaks its bounds" }
        }
    }
}
