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

package com.davils.kiro.application.addon.shortcut.fixture

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.ShortcutActionBuilder
import com.davils.kiro.application.addon.shortcut.action.ShortcutContext
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutContext
import com.davils.kiro.application.addon.shortcut.key.KeySequence

internal val Editor: ShortcutContext = shortcutContext("editor", title = "Editor")

internal val Listing: ShortcutContext = shortcutContext("listing", title = "List")

internal val Console: ShortcutContext = shortcutContext("console", title = "Console", isLeading = true)

internal fun keys(text: String): KeySequence = checkNotNull(KeySequence.parse(text)) { "No binding: $text" }

internal fun actionOf(
    id: String,
    vararg bindings: String,
    context: ShortcutContext? = null,
    block: ShortcutActionBuilder.() -> Unit = {},
): ShortcutAction = shortcutAction(id = id, title = "Title of $id", context = context) {
    bindings.forEach { text -> binding(keys(text)) }
    block()
}
