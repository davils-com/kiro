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

package com.davils.kiro.application.addon.desktop.notification

import com.davils.kiro.ui.window.notification.NotificationPermission
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.flow.StateFlow

/**
 * The notifications of an application, part of its [com.davils.kiro.application.addon.desktop.DesktopShell].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface Notifications {
    /**
     * Which notifications the application has. The route is [NotificationRoute.None] until the system answered.
     *
     * @since 1.0.0
     */
    public val availability: StateFlow<NotificationAvailability>

    /**
     * Sends a notification. Where the system has none, it goes to the tray, and without one it is refused, so that
     * the application shows a message of its own.
     *
     * With [PermissionRequest.OnFirstNotification] the first one asks the person for the permission and waits two
     * seconds for the answer. While the question is open, it and every other one are refused with
     * [NotificationRefusal.NoPermission]; only [requestPermission] waits for the person.
     *
     * What an action or the click does runs on the thread of the user interface; what it throws is contained, logged
     * and reported to the failure handler. A click before the application shows itself waits until it does.
     *
     * @param notification the notification.
     * @return the notification that was sent, or why it was not.
     * @since 1.0.0
     */
    public suspend fun send(notification: Notification): Outcome<SentNotification, NotificationRefusal>

    /**
     * Asks the person whether the application may send notifications, if nobody did yet, and waits for the answer.
     *
     * @return the permission.
     * @since 1.0.0
     */
    public suspend fun requestPermission(): NotificationPermission
}
