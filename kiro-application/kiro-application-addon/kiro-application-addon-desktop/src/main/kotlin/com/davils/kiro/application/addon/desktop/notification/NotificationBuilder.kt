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
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes a [Notification].
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class NotificationBuilder internal constructor(private val title: Message) : ValidatingBuilder<Notification>() {
    private val actions: MutableList<NotificationAction> = mutableListOf()
    private var message: Message? = null
    private var activation: suspend DesktopSession.() -> Unit = { show() }

    override val subject: String get() = "notification"

    /**
     * What the notification is about, such as `export`; one with the same tag takes its place, also one of an earlier
     * run of the application where the system keeps it. `null`, the default, for a notification of its own.
     *
     * @since 1.0.0
     */
    public var tag: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How important the notification is.
     *
     * @since 1.0.0
     */
    public var urgency: NotificationUrgency = NotificationUrgency.Normal
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether the notification makes no sound.
     *
     * @since 1.0.0
     */
    public var isSilent: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Sets the text below the title.
     *
     * @param text the text.
     * @since 1.0.0
     */
    public fun message(text: String) {
        message(Message.of(text))
    }

    /**
     * Sets the text below the title.
     *
     * @param text the translated text.
     * @since 1.0.0
     */
    public fun message(text: Message) {
        checkOpen()
        message = text
    }

    /**
     * Adds a button.
     *
     * @param id the id of the action, unique in the notification.
     * @param label the text of the button.
     * @param run carries the action out, on the thread of the user interface.
     * @since 1.0.0
     */
    public fun action(id: String, label: String, run: suspend DesktopSession.() -> Unit) {
        action(id = id, label = Message.of(label), run = run)
    }

    /**
     * Adds a button.
     *
     * @param id the id of the action, unique in the notification.
     * @param label the translated text of the button.
     * @param run carries the action out, on the thread of the user interface.
     * @since 1.0.0
     */
    public fun action(id: String, label: Message, run: suspend DesktopSession.() -> Unit) {
        checkOpen()
        actions += NotificationAction(id = id, label = label, run = run)
    }

    /**
     * Sets what happens when the person clicks the notification itself; by default the application shows its window.
     *
     * @param run carries it out, on the thread of the user interface.
     * @since 1.0.0
     */
    public fun onActivate(run: suspend DesktopSession.() -> Unit) {
        checkOpen()
        activation = run
    }

    override fun assemble(): Notification = Notification(
        title = title,
        message = message,
        tag = tag,
        urgency = urgency,
        isSilent = isSilent,
        actions = actions,
        activation = activation,
    )
}
