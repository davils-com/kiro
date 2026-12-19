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

import com.davils.kiro.ui.window.tray.TrayNotification
import kotlinx.coroutines.flow.StateFlow

/**
 * The desktop of an application, the instance of the addon [Desktop].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface DesktopShell {
    /**
     * Whether the tray shows now; `false` while the application starts, on a desktop without a tray and without one in
     * the description.
     *
     * @since 1.0.0
     */
    public val trayVisibility: StateFlow<Boolean>

    /**
     * Sends a notification, which the operating system shows next to the tray. One that is sent while the application
     * starts waits for the tray.
     *
     * @param notification the notification.
     * @return whether it was sent; `false` when the application has no tray, the desktop offers none or a text of the
     *   notification is longer than [Limits.MAX_TEXT_LENGTH].
     * @since 1.0.0
     */
    public fun notify(notification: TrayNotification): Boolean
}
