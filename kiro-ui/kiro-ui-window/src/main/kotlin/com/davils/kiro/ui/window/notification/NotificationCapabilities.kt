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

/**
 * What the system can do with the notifications of the application.
 *
 * @property hasButtons whether it shows buttons.
 * @property isReplacing whether a notification with the same tag takes the place of the one before.
 * @property isResponsive whether it tells when the person clicked a notification.
 * @since 1.0.0
 */
@Immutable
public class NotificationCapabilities(
    public val hasButtons: Boolean,
    public val isReplacing: Boolean,
    public val isResponsive: Boolean,
) {
    /**
     * Returns a copy of this [NotificationCapabilities] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        hasButtons: Boolean = this.hasButtons,
        isReplacing: Boolean = this.isReplacing,
        isResponsive: Boolean = this.isResponsive,
    ): NotificationCapabilities = NotificationCapabilities(
        hasButtons = hasButtons,
        isReplacing = isReplacing,
        isResponsive = isResponsive,
    )

    override fun equals(other: Any?): Boolean = other is NotificationCapabilities && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "NotificationCapabilities(" +
        "hasButtons=$hasButtons, " +
        "isReplacing=$isReplacing, " +
        "isResponsive=$isResponsive)"

    private fun values(): List<Any?> = listOf(
        hasButtons,
        isReplacing,
        isResponsive,
    )
}
