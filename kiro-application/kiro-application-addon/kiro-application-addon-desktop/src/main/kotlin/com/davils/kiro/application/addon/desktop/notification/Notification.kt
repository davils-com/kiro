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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.desktop.notification

import com.davils.kiro.application.addon.desktop.Limits
import com.davils.kiro.application.addon.desktop.ViolationCodes
import com.davils.kiro.application.addon.desktop.internal.isLine
import com.davils.kiro.application.addon.desktop.internal.line
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * A notification of the operating system, which a person sees while they use another application.
 *
 * It may show on a locked screen and stays in a list of the system, so it must hold nothing secret.
 *
 * Immutable. [notification] creates one.
 *
 * @property title the title.
 * @property message the text below the title, or `null` for none.
 * @property tag what the notification is about; one with the same tag takes its place. `null` for one of its own.
 * @property urgency how important it is.
 * @property isSilent whether it makes no sound.
 * @param actions its actions.
 * @param activation runs when the person clicks the notification itself.
 * @since 1.0.0
 */
public class Notification internal constructor(
    public val title: Message,
    public val message: Message?,
    public val tag: String?,
    public val urgency: NotificationUrgency,
    public val isSilent: Boolean,
    actions: List<NotificationAction>,
    internal val activation: suspend DesktopSession.() -> Unit,
) : Validatable {
    /**
     * Its actions, in the order of their buttons. A system without buttons leaves them out, so a click on the
     * notification must lead to the same place.
     *
     * @since 1.0.0
     */
    public val actions: List<NotificationAction> = actions.immutableList()

    override fun ValidationScope.validate() {
        line(::tag, tag)
        within(::title) { literal(title) }
        message?.let { text -> within(::message) { literal(text, Limits.MAX_MESSAGE_LENGTH) } }
        if (actions.size > Limits.MAX_ACTIONS) {
            fail(::actions, "must be at most ${Limits.MAX_ACTIONS}", ViolationCodes.TOO_MANY_ACTIONS)
        }
        val ids = actions.map(NotificationAction::id)
        val isDistinct = ids.toSet().size == ids.size
        if (!isDistinct) fail(::actions, "must have distinct ids", ViolationCodes.DUPLICATE_ACTION)
        each(::actions, actions) { action ->
            if (!isLine(action.id)) fail("must have an id of one line", ViolationCodes.INVALID_TEXT)
            literal(action.label)
        }
    }

    /**
     * Shows how many actions the notification has, never a text of it.
     *
     * @return the notification as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Notification(urgency=$urgency, actions=${actions.size})"
}

private fun ValidationScope.literal(text: Message, limit: Int = Limits.MAX_TEXT_LENGTH) {
    val literal = text.literal ?: return
    if (isText(literal, limit)) return
    fail("must be a text of at most $limit characters and not blank", ViolationCodes.INVALID_TEXT)
}

internal fun isText(text: String, limit: Int): Boolean = text.isNotBlank() && text.length <= limit
