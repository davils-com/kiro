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

package com.davils.kiro.ui.core.focus

/**
 * What a menu can do with the text field the user worked in, through [FocusScopeState.edit].
 *
 * @since 1.0.0
 */
public enum class TextEdit {
    /**
     * Takes back the last change of the user.
     *
     * @since 1.0.0
     */
    Undo,

    /**
     * Makes the change again that was taken back last.
     *
     * @since 1.0.0
     */
    Redo,

    /**
     * Moves the selected text to the clipboard.
     *
     * @since 1.0.0
     */
    Cut,

    /**
     * Puts the selected text on the clipboard.
     *
     * @since 1.0.0
     */
    Copy,

    /**
     * Puts the text of the clipboard in place of the selected one.
     *
     * @since 1.0.0
     */
    Paste,

    /**
     * Selects the whole text.
     *
     * @since 1.0.0
     */
    SelectAll,
}
