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

/**
 * A notification that was sent.
 *
 * Thread-safe.
 *
 * @property route the way it took.
 * @since 1.0.0
 */
public class SentNotification internal constructor(
    public val route: NotificationRoute,
    private val onWithdraw: suspend () -> Unit,
) {
    /**
     * Takes the notification back, such as when its reason is gone. It has no effect once the notification is gone or
     * another took its place, and none at the tray.
     *
     * @since 1.0.0
     */
    public suspend fun withdraw() {
        onWithdraw()
    }

    /**
     * Shows the way the notification took.
     *
     * @return the notification as text.
     * @since 1.0.0
     */
    override fun toString(): String = "SentNotification($route)"
}
