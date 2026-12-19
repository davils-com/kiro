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

import com.davils.kiro.application.addon.desktop.Limits
import com.davils.kiro.application.addon.desktop.ViolationCodes
import com.davils.kiro.ui.window.notification.NotificationHosts
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * The validated description of the notifications, as [NotificationsBuilder] describes them.
 *
 * Immutable.
 *
 * @property applicationId the id under which the system knows the application, or `null` for the name of the host.
 * @property name the name the system shows, or `null` for the name of the host.
 * @property permission when the person is asked.
 * @property maximumPerMinute the most notifications within a minute.
 * @param hosts opens the notifications of the system.
 * @since 1.0.0
 */
@OptIn(DavilsInternal::class)
public class NotificationsConfiguration internal constructor(
    public val applicationId: String?,
    public val name: String?,
    public val permission: PermissionRequest,
    public val maximumPerMinute: Int,
    internal val hosts: NotificationHosts,
) : Validatable {
    override fun ValidationScope.validate() {
        val isKnown = applicationId == null || isApplicationId(applicationId)
        if (!isKnown) {
            fail(
                ::applicationId,
                "must have 1 to ${Limits.MAX_APPLICATION_ID_LENGTH} letters, digits, dots, hyphens or underscores",
                ViolationCodes.INVALID_APPLICATION_ID,
            )
        }
        if (name != null && !isShort(name)) {
            fail(::name, "must be a short line and not blank", ViolationCodes.INVALID_TEXT)
        }
        if (maximumPerMinute !in 1..Limits.MAX_PER_MINUTE) {
            fail(::maximumPerMinute, "must be 1 to ${Limits.MAX_PER_MINUTE}", ViolationCodes.INVALID_RATE)
        }
    }

    /**
     * Shows the settings without the id and the name.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "NotificationsConfiguration(permission=$permission, maximumPerMinute=$maximumPerMinute)"
}

private val symbols: Set<Char> = setOf('.', '-', '_')

private fun isShort(name: String): Boolean = isText(name, Limits.MAX_TEXT_LENGTH) && name.none(Char::isISOControl)

internal fun isApplicationId(text: String): Boolean {
    val isSized = text.length in 1..Limits.MAX_APPLICATION_ID_LENGTH
    return isSized && text.all(::isAllowed)
}

internal fun applicationIdOf(name: String): String {
    val characters = name.map { character -> character.takeIf(::isAllowed) ?: '-' }
    val id = characters.joinToString(separator = "")
    return id.take(Limits.MAX_APPLICATION_ID_LENGTH)
}

private fun isAllowed(character: Char): Boolean {
    val isAlphanumeric = character in 'a'..'z' || character in 'A'..'Z' || character in '0'..'9'
    return isAlphanumeric || character in symbols
}
