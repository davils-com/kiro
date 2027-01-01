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

package com.davils.kiro.platform.terminal.input

import com.davils.kiro.platform.terminal.input.internal.KeyWriter
import com.davils.kiro.platform.terminal.input.internal.KittyWriter
import com.davils.kiro.platform.terminal.input.internal.MouseWriter
import com.davils.kiro.platform.terminal.mode.TerminalModes

/**
 * Writes what a person does in the way a program asked for.
 *
 * @property modes what the program asked for.
 * @constructor Writes for one state of a terminal. It changes nothing and can be used by every thread.
 * @since 1.0.0
 */
public class InputWriter(public val modes: TerminalModes) {
    /**
     * Writes a key.
     *
     * @param press what was done with the key.
     * @return what the program reads, or `null` when it hears nothing of it.
     * @since 1.0.0
     */
    public fun key(press: KeyPress): String? {
        val isKitty = modes.keys.kittyFlags != 0
        val isUntold = press.kind == KeyKind.Release && !isKitty
        if (isUntold || modes.keys.isLocked) return null
        return when (isKitty) {
            true -> KittyWriter(modes).write(press)
            false -> KeyWriter(modes).write(press)
        }
    }

    /**
     * Writes an action of the mouse.
     *
     * @param action what was done with the mouse.
     * @return what the program reads, or `null` when it does not want to hear of it.
     * @since 1.0.0
     */
    public fun mouse(action: MouseAction): String? = MouseWriter(modes).write(action)

    /**
     * Writes a pasted text. Control characters are left out, so that a text can neither leave its frame nor press a
     * key, and every line ends as if enter was pressed.
     *
     * @param paste the text.
     * @return what the program reads.
     * @since 1.0.0
     */
    public fun paste(paste: TerminalPaste): String {
        val lines = paste.cleaned.replace(oldChar = '\n', newChar = '\r')
        if (!modes.isPasteMarked) return lines
        return "\u001B[200~$lines\u001B[201~"
    }

    /**
     * Shows the modes.
     *
     * @return the writer as text.
     * @since 1.0.0
     */
    override fun toString(): String = "InputWriter($modes)"
}
