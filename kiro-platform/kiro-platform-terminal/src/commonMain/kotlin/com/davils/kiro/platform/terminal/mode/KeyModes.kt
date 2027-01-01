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
 * What a program wants from the keys.
 *
 * @property isCursorKeysApplication whether the arrows write the sequences for applications.
 * @property isKeypadApplication whether the keypad writes sequences and no digits.
 * @property isNewLine whether enter also moves to the next line.
 * @property isBackspaceControl whether backspace writes the control character of the past.
 * @property isLocked whether the program wants to hear of no key.
 * @property kittyFlags what the program wants to know by the protocol of Kitty, 0 for nothing.
 * @property otherKeys how much xterm tells of other keys, from 0 to 2.
 * @since 1.0.0
 */
public class KeyModes(
    public val isCursorKeysApplication: Boolean = false,
    public val isKeypadApplication: Boolean = false,
    public val isNewLine: Boolean = false,
    public val isBackspaceControl: Boolean = false,
    public val isLocked: Boolean = false,
    public val kittyFlags: Int = 0,
    public val otherKeys: Int = 0,
) {
    /**
     * Shows what is told.
     *
     * @return the modes as text.
     * @since 1.0.0
     */
    override fun toString(): String = "KeyModes(kittyFlags=$kittyFlags, otherKeys=$otherKeys)"
}
