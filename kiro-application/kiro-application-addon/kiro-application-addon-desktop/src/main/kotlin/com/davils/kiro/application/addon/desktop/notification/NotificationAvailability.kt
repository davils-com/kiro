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

import com.davils.kiro.ui.window.notification.NotificationCapabilities
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kiro.ui.window.notification.NotificationPermission

/**
 * Which notifications the application has now.
 *
 * Immutable.
 *
 * @property route the way they take.
 * @property capabilities what the system can do with them.
 * @property permission whether the person allows them, as it was seen last.
 * @property obstacle why the notifications of the system are not used, or `null` when they are or nobody tried.
 * @since 1.0.0
 */
public class NotificationAvailability internal constructor(
    public val route: NotificationRoute,
    public val capabilities: NotificationCapabilities,
    public val permission: NotificationPermission,
    public val obstacle: NotificationObstacle?,
) {
    override fun equals(other: Any?): Boolean = other is NotificationAvailability && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "NotificationAvailability(route=$route, permission=$permission)"

    private fun values(): List<Any?> = listOf(route, capabilities, permission, obstacle)
}
