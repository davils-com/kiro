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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.SystemLocale
import com.davils.kore.core.annotation.DavilsInternal

/**
 * The functions of Windows the addons of Kiro need for the session, the power and the network. Every function answers
 * `null` or `false` instead of throwing when Windows refuses it or native access is not allowed.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface WindowsSystem {
    /**
     * Opens a window that receives messages on a thread of its own.
     *
     * @param name the name of the window, at most [MAX_REASON] characters.
     * @param scope which messages it receives.
     * @param handler answers its messages.
     * @return the window, or `null` if it could not be created.
     * @since 1.0.0
     */
    public fun window(name: String, scope: WindowScope, handler: MessageHandler): MessageWindow?

    /**
     * Sends the changes of this session to a window as [WindowsMessages.WTS_SESSION_CHANGE],
     * `WTSRegisterSessionNotification`.
     *
     * @param window the window.
     * @return what ends it with `WTSUnRegisterSessionNotification`, or `null` if Windows refused it.
     * @since 1.0.0
     */
    public fun followSessions(window: MessageWindow): AutoCloseable?

    /**
     * Sends suspend and resume to a window as [WindowsMessages.POWER_BROADCAST], also to a message-only one,
     * `RegisterSuspendResumeNotification`.
     *
     * @param window the window.
     * @return what ends it with `UnregisterSuspendResumeNotification`, or `null` if Windows refused it.
     * @since 1.0.0
     */
    public fun followSuspend(window: MessageWindow): AutoCloseable?

    /**
     * Creates a power request with a reason that Windows shows, `PowerCreateRequest`.
     *
     * @param reason the reason, at most [MAX_REASON] characters.
     * @return the request, or `null` if Windows refused it.
     * @throws IllegalArgumentException if the reason is empty, too long or holds a null character.
     * @since 1.0.0
     */
    public fun powerRequest(reason: String): PowerRequest?

    /**
     * Asks Windows to wait with the shutdown and shows the reason, `ShutdownBlockReasonCreate` on the thread of a
     * window of the [WindowScope.TopLevel].
     *
     * @param window the window.
     * @param reason the reason, at most [MAX_REASON] characters.
     * @return what ends it with `ShutdownBlockReasonDestroy`, or `null` if Windows refused it.
     * @throws IllegalArgumentException if the reason is empty, too long or holds a null character.
     * @since 1.0.0
     */
    public fun blockShutdown(window: MessageWindow, reason: String): AutoCloseable?

    /**
     * Follows the hints of Windows about the network, `NotifyNetworkConnectivityHintChange`, starting with the hint
     * of now. The listener runs on a thread of Windows and must not close what this returns.
     *
     * @param listener is handed every hint; what it throws is contained.
     * @return what ends it with `CancelMibChangeNotify2`, or `null` if Windows refused it.
     * @since 1.0.0
     */
    public fun followNetwork(listener: (NetworkHint) -> Unit): AutoCloseable?

    /**
     * Lets another process take the foreground, `AllowSetForegroundWindow`, such as the first instance an activation
     * is forwarded to.
     *
     * @param processId the process, or [WindowsMessages.ANY_PROCESS].
     * @return whether Windows allowed it.
     * @since 1.0.0
     */
    public fun allowForeground(processId: Int): Boolean

    /**
     * Reads the time zone of the system anew, `GetDynamicTimeZoneInformation`, and names it as the time zone database
     * of IANA does, through `ucal_getTimeZoneIDForWindowsID` of the ICU that Windows ships, such as `Europe/Berlin`
     * for `W. Europe Standard Time`.
     *
     * @return the name, or `null` if Windows does not tell it or has no ICU.
     * @since 1.0.0
     */
    public fun timeZone(): String?

    /**
     * Reads the languages of the user anew, `GetUserPreferredUILanguages`, and the region of the formats,
     * `GetUserDefaultLocaleName`.
     *
     * @return what Windows names, or `null` if it does not tell it.
     * @since 1.0.0
     */
    public fun locale(): SystemLocale?

    /**
     * The bounds of the texts handed to Windows.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The most characters of a reason or a name, `MAX_STR_BLOCKREASON`.
         *
         * @since 1.0.0
         */
        public const val MAX_REASON: Int = 256

        /**
         * Checks a reason or a name.
         *
         * @param text the text.
         * @throws IllegalArgumentException if it is empty, longer than [MAX_REASON] or holds a null character.
         * @since 1.0.0
         */
        public fun checkReason(text: String) {
            require(text.length in 1..MAX_REASON && '\u0000' !in text) { "A reason for Windows breaks its bounds" }
        }
    }
}
