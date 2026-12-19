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

package com.davils.kiro.ui.window.notification

import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.notification.linux.internal.FreedesktopNotifications
import com.davils.kiro.ui.window.notification.macos.internal.MacosNotifications
import com.davils.kiro.ui.window.notification.windows.internal.WindowsNotifications
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineScope

/**
 * Opens the notifications of the system; [System] opens the real ones, and a test passes another.
 *
 * @since 1.0.0
 */
@DavilsInternal
public fun interface NotificationHosts {
    /**
     * Opens the notifications.
     *
     * @param identity who sends them.
     * @param scope runs what waits for the system, until the host is closed.
     * @param onSignal called with what a person did, on any thread.
     * @return the open notifications, or why they cannot be used.
     * @since 1.0.0
     */
    public suspend fun open(
        identity: NotificationIdentity,
        scope: CoroutineScope,
        onSignal: (NotificationSignal) -> Unit,
    ): Outcome<NotificationHost, NotificationObstacle>

    /**
     * Holds the notifications of the system.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The service of the desktop on Linux, the notification center on macOS and the toasts of Windows.
         *
         * @since 1.0.0
         */
        public val System: NotificationHosts = hostsOf(DesktopPlatform.current())

        private val unknown: NotificationHosts =
            NotificationHosts { _, _, _ -> Outcome.Failure(NotificationObstacle.UnknownSystem) }

        internal fun hostsOf(platform: DesktopPlatform): NotificationHosts = when (platform) {
            DesktopPlatform.Linux -> FreedesktopNotifications()
            DesktopPlatform.MacOs -> MacosNotifications
            DesktopPlatform.Windows -> WindowsNotifications()
            DesktopPlatform.Other -> unknown
        }
    }
}
