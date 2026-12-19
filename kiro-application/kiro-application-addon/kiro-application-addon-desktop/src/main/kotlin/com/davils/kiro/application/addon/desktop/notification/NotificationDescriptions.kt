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

import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.validation.report.ValidationException

/**
 * Describes a notification.
 *
 * @param title the title.
 * @param block describes the rest of it.
 * @return the notification.
 * @throws ValidationException if a text is blank or too long, or the actions break one of the limits.
 * @since 1.0.0
 */
public fun notification(title: String, block: NotificationBuilder.() -> Unit = {}): Notification =
    notification(title = Message.of(title), block = block)

/**
 * Describes a notification whose texts follow the language of the application when it is sent.
 *
 * @param title the translated title.
 * @param block describes the rest of it.
 * @return the notification.
 * @throws ValidationException if a text is blank or too long, or the actions break one of the limits.
 * @since 1.0.0
 */
public fun notification(title: Message, block: NotificationBuilder.() -> Unit = {}): Notification {
    val builder = NotificationBuilder(title)
    builder.block()
    return builder.build()
}
