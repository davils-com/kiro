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

import com.davils.kiro.ui.window.notification.NotificationHosts
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes the notifications of the system that the addon Desktop offers; every value has a default.
 *
 * On macOS they need an application that runs from its bundle, and on macOS and Windows a JVM with
 * `--enable-native-access=ALL-UNNAMED`. Without them they go to the tray.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@OptIn(DavilsInternal::class)
@DavilsDsl
public class NotificationsBuilder internal constructor() : ValidatingBuilder<NotificationsConfiguration>() {
    internal var hosts: NotificationHosts = NotificationHosts.System

    override val subject: String get() = "notifications"

    /**
     * The id under which the system knows the application: the AppUserModelID of Windows, which is the one of its
     * shortcut in the start menu when its installer creates one, and the name of the desktop entry of Linux without its
     * ending. macOS takes the id of the bundle. The name of the host by default.
     *
     * @since 1.0.0
     */
    public var applicationId: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The name the system shows with the notifications on Windows and Linux; the name of the host by default.
     *
     * @since 1.0.0
     */
    public var name: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * When the person is asked whether the application may send notifications.
     *
     * @since 1.0.0
     */
    public var permission: PermissionRequest = PermissionRequest.OnFirstNotification
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The most notifications within a minute, so that a failure that repeats does not flood the person.
     *
     * @since 1.0.0
     */
    public var maximumPerMinute: Int = DEFAULT_RATE
        set(value) {
            checkOpen()
            field = value
        }

    override fun assemble(): NotificationsConfiguration = NotificationsConfiguration(
        applicationId = applicationId,
        name = name,
        permission = permission,
        maximumPerMinute = maximumPerMinute,
        hosts = hosts,
    )

    internal companion object {
        const val DEFAULT_RATE: Int = 30
    }
}
