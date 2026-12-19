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

import androidx.compose.runtime.Immutable
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Everything a [NotificationHost] needs to show a notification, resolved for the language of the application.
 *
 * @property id the id of the notification; one with the same id is replaced.
 * @property title the title.
 * @property message the text below the title, which may be empty.
 * @property urgency how important it is.
 * @property isSilent whether it makes no sound.
 * @property buttons its buttons, which the system may leave out.
 * @since 1.0.0
 */
@DavilsInternal
@Immutable
public class NotificationSpec(
    public val id: String,
    public val title: String,
    public val message: String,
    public val urgency: NotificationUrgency,
    public val isSilent: Boolean,
    public val buttons: List<NotificationButton>,
) {
    /**
     * Returns a copy of this [NotificationSpec] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        id: String = this.id,
        title: String = this.title,
        message: String = this.message,
        urgency: NotificationUrgency = this.urgency,
        isSilent: Boolean = this.isSilent,
        buttons: List<NotificationButton> = this.buttons,
    ): NotificationSpec = NotificationSpec(
        id = id,
        title = title,
        message = message,
        urgency = urgency,
        isSilent = isSilent,
        buttons = buttons,
    )

    override fun equals(other: Any?): Boolean = other is NotificationSpec && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "NotificationSpec(" +
        "id=$id, " +
        "title=$title, " +
        "message=$message, " +
        "urgency=$urgency, " +
        "isSilent=$isSilent, " +
        "buttons=$buttons)"

    private fun values(): List<Any?> = listOf(
        id,
        title,
        message,
        urgency,
        isSilent,
        buttons,
    )
}
