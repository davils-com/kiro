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

package com.davils.kiro.application.addon.shortcut.action

import com.davils.kiro.translation.core.message.Message

/**
 * Names a context, a top-level value such as `val Editor = shortcutContext("editor", title = "Editor")`. It is checked
 * when an action is described with it.
 *
 * @param id the id, a dotted name in lower case of at most
 *   [com.davils.kiro.application.addon.shortcut.Limits.MAX_ID_LENGTH] characters.
 * @param title the title the overview shows.
 * @param isLeading whether its shortcuts come before the focused element, see [ShortcutContext.isLeading].
 * @return the context.
 * @since 1.0.0
 */
public fun shortcutContext(id: String, title: String, isLeading: Boolean = false): ShortcutContext =
    shortcutContext(id = id, title = Message.of(title), isLeading = isLeading)

/**
 * Names a context with a translated title. It is checked when an action is described with it.
 *
 * @param id the id, a dotted name in lower case of at most
 *   [com.davils.kiro.application.addon.shortcut.Limits.MAX_ID_LENGTH] characters.
 * @param title the translated title, which follows the language of the application.
 * @param isLeading whether its shortcuts come before the focused element, see [ShortcutContext.isLeading].
 * @return the context.
 * @since 1.0.0
 */
public fun shortcutContext(id: String, title: Message, isLeading: Boolean = false): ShortcutContext =
    ShortcutContext(id = id, title = title, isLeading = isLeading)

/**
 * Describes an action, a top-level value such as `val Save = shortcutAction("editor.save", "Save", Editor) { … }`.
 *
 * @param id the id, a dotted name in lower case, stable over versions because the configuration names the action by it.
 * @param title the title the overview shows, the same in every language.
 * @param context where it applies, or null for the whole application.
 * @param block describes its default bindings and its options.
 * @return the action.
 * @throws com.davils.kore.core.validation.report.ValidationException if the description is invalid.
 * @since 1.0.0
 */
public fun shortcutAction(
    id: String,
    title: String,
    context: ShortcutContext? = null,
    block: ShortcutActionBuilder.() -> Unit = {},
): ShortcutAction = shortcutAction(id = id, title = Message.of(title), context = context, block = block)

/**
 * Describes an action with a translated title.
 *
 * @param id the id, a dotted name in lower case, stable over versions because the configuration names the action by it.
 * @param title the translated title, which follows the language of the application.
 * @param context where it applies, or null for the whole application.
 * @param block describes its default bindings and its options.
 * @return the action.
 * @throws com.davils.kore.core.validation.report.ValidationException if the description is invalid.
 * @since 1.0.0
 */
public fun shortcutAction(
    id: String,
    title: Message,
    context: ShortcutContext? = null,
    block: ShortcutActionBuilder.() -> Unit = {},
): ShortcutAction {
    val builder = ShortcutActionBuilder(id = id, title = title, context = context)
    builder.block()
    return builder.build()
}
