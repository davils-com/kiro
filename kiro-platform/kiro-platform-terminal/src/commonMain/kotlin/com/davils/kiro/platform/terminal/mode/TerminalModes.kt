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

package com.davils.kiro.platform.terminal.mode

/**
 * What a program wants from the terminal at the moment.
 *
 * @property keys how it reads the keys.
 * @property mouse how it reads the mouse.
 * @property isPasteMarked whether a pasted text is marked as one.
 * @property isFocusTold whether it hears of the focus.
 * @property isLookTold whether it hears when the colors turn light or dark.
 * @property isReversed whether the colors of text and background are exchanged on the whole screen.
 * @property isSynchronized whether it is in the middle of a picture that should not be shown yet.
 * @since 1.0.0
 */
public class TerminalModes(
    public val keys: KeyModes = KeyModes(),
    public val mouse: MouseModes = MouseModes(),
    public val isPasteMarked: Boolean = false,
    public val isFocusTold: Boolean = false,
    public val isLookTold: Boolean = false,
    public val isReversed: Boolean = false,
    public val isSynchronized: Boolean = false,
) {
    /**
     * Shows what is told.
     *
     * @return the modes as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalModes($keys, $mouse)"
}
