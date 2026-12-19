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
 * A button of a notification.
 *
 * @property id the id the application gave the button.
 * @property label the text of the button.
 * @since 1.0.0
 */
@DavilsInternal
@Immutable
public class NotificationButton(
    public val id: String,
    public val label: String,
) {
    /**
     * Returns a copy of this [NotificationButton] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(id: String = this.id, label: String = this.label): NotificationButton = NotificationButton(
        id = id,
        label = label,
    )

    override fun equals(other: Any?): Boolean = other is NotificationButton && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "NotificationButton(" +
        "id=$id, " +
        "label=$label)"

    private fun values(): List<Any?> = listOf(
        id,
        label,
    )
}
