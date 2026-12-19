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

import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.translation.core.message.Message

/**
 * A button of a [Notification].
 *
 * Immutable.
 *
 * @property id the id of the action, unique in its notification.
 * @property label the text of the button.
 * @param run carries the action out.
 * @since 1.0.0
 */
public class NotificationAction internal constructor(
    public val id: String,
    public val label: Message,
    internal val run: suspend DesktopSession.() -> Unit,
) {
    /**
     * Shows the id of the action.
     *
     * @return the action as text.
     * @since 1.0.0
     */
    override fun toString(): String = "NotificationAction($id)"
}
