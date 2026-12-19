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

import com.davils.kore.core.annotation.DavilsInternal

/**
 * The notifications of the system, opened by a [NotificationHosts].
 *
 * Every function is thread-safe, and none throws for what the system refuses.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface NotificationHost {
    /**
     * What the system can do.
     *
     * @since 1.0.0
     */
    public val capabilities: NotificationCapabilities

    /**
     * Tells whether the application may send notifications.
     *
     * @return the permission now.
     * @since 1.0.0
     */
    public suspend fun permission(): NotificationPermission

    /**
     * Asks the person for the permission, if nobody did yet; it waits for the answer.
     *
     * @return the permission after the answer.
     * @since 1.0.0
     */
    public suspend fun requestPermission(): NotificationPermission

    /**
     * Shows a notification in place of the one with the same id.
     *
     * @param spec the notification.
     * @return whether the system took it.
     * @since 1.0.0
     */
    public suspend fun show(spec: NotificationSpec): Boolean

    /**
     * Takes a notification back; one that is gone already is ignored.
     *
     * @param id the id of the notification.
     * @since 1.0.0
     */
    public suspend fun withdraw(id: String)

    /**
     * Ends the connection to the system; no signal comes after it.
     *
     * @since 1.0.0
     */
    public suspend fun close()
}
