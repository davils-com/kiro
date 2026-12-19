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
 * Who sends a notification.
 *
 * @property applicationId the id under which the system knows the application, such as `com.acme.studio`.
 * @property name the name the system shows.
 * @since 1.0.0
 */
@DavilsInternal
@Immutable
public class NotificationIdentity(
    public val applicationId: String,
    public val name: String,
) {
    /**
     * Returns a copy of this [NotificationIdentity] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(applicationId: String = this.applicationId, name: String = this.name): NotificationIdentity =
        NotificationIdentity(applicationId = applicationId, name = name)

    override fun equals(other: Any?): Boolean = other is NotificationIdentity && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "NotificationIdentity(" +
        "applicationId=$applicationId, " +
        "name=$name)"

    private fun values(): List<Any?> = listOf(
        applicationId,
        name,
    )
}
