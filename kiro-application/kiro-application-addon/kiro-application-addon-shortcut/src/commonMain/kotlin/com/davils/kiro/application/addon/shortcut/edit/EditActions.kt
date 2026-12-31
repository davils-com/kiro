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

package com.davils.kiro.application.addon.shortcut.edit

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.addon.shortcut.texts.ShortcutTexts
import com.davils.kiro.ui.core.focus.TextEdit

/**
 * What a menu does with the text field the user worked in, such as the menu Edit of a menu bar. [EditShortcuts] carries
 * them out.
 *
 * A text field uses these keys itself while it has the focus, so the actions show the user its keys, and they work from
 * a menu, where the field has lost the focus.
 *
 * @since 1.0.0
 */
public object EditActions {
    /**
     * Takes back the last change, `edit.undo`: Primary+Z.
     *
     * @since 1.0.0
     */
    public val Undo: ShortcutAction = shortcutAction(id = "edit.undo", title = ShortcutTexts.edit.undo) {
        binding(shortcut("Z", KeyModifier.Primary))
    }

    /**
     * Makes the last change again, `edit.redo`: Primary+Shift+Z.
     *
     * @since 1.0.0
     */
    public val Redo: ShortcutAction = shortcutAction(id = "edit.redo", title = ShortcutTexts.edit.redo) {
        binding(shortcut("Z", KeyModifier.Primary, KeyModifier.Shift))
    }

    /**
     * Moves the selected text to the clipboard, `edit.cut`: Primary+X.
     *
     * @since 1.0.0
     */
    public val Cut: ShortcutAction = shortcutAction(id = "edit.cut", title = ShortcutTexts.edit.cut) {
        binding(shortcut("X", KeyModifier.Primary))
    }

    /**
     * Puts the selected text on the clipboard, `edit.copy`: Primary+C.
     *
     * @since 1.0.0
     */
    public val Copy: ShortcutAction = shortcutAction(id = "edit.copy", title = ShortcutTexts.edit.copy) {
        binding(shortcut("C", KeyModifier.Primary))
    }

    /**
     * Puts the text of the clipboard into the field, `edit.paste`: Primary+V.
     *
     * @since 1.0.0
     */
    public val Paste: ShortcutAction = shortcutAction(id = "edit.paste", title = ShortcutTexts.edit.paste) {
        binding(shortcut("V", KeyModifier.Primary))
    }

    /**
     * Selects the whole text, `edit.select-all`: Primary+A.
     *
     * @since 1.0.0
     */
    public val SelectAll: ShortcutAction =
        shortcutAction(id = "edit.select-all", title = ShortcutTexts.edit.selectAll) {
            binding(shortcut("A", KeyModifier.Primary))
        }

    internal val ALL: Map<TextEdit, ShortcutAction> = mapOf(
        TextEdit.Undo to Undo,
        TextEdit.Redo to Redo,
        TextEdit.Cut to Cut,
        TextEdit.Copy to Copy,
        TextEdit.Paste to Paste,
        TextEdit.SelectAll to SelectAll,
    )

    /**
     * Returns whether [action] is one of these.
     *
     * @param action the action.
     * @return whether [EditShortcuts] carries it out.
     * @since 1.0.0
     */
    public operator fun contains(action: ShortcutAction): Boolean = action in ALL.values
}
